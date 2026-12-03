package com.scripturepath.app.data.repository

import com.scripturepath.app.data.db.AppDatabase
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.db.BookmarkEntity
import com.scripturepath.app.data.db.ChapterCacheEntity
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.db.ReadingSessionEntity
import com.scripturepath.app.data.remote.BibleApiService
import com.scripturepath.app.data.remote.VerseItem
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChapterResult(
    val reference: String,
    val translationName: String,
    val verses: List<VerseItem>,
    val isFromCache: Boolean
)

class BibleRepository(
    private val db: AppDatabase,
    private val apiService: BibleApiService = BibleApiService()
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun observeAllCharacters(): Flow<List<CharacterEntity>> = db.characterDao().observeAll()

    fun observeCharacter(id: Int): Flow<CharacterEntity?> = db.characterDao().observeById(id)

    fun observeCompletedCount(): Flow<Int> = db.characterDao().observeCompletedCount()

    fun observeTotalCount(): Flow<Int> = db.characterDao().observeTotalCount()

    fun observeCachedChapterCount(): Flow<Int> = db.chapterCacheDao().observeCachedCount()

    fun observeTodaySeconds(): Flow<Int> = db.readingSessionDao().observeSecondsForDate(todayIso())

    fun observeTotalSeconds(): Flow<Int> = db.readingSessionDao().observeTotalSeconds()

    fun observeActiveDates(): Flow<List<String>> = db.readingSessionDao().observeActiveDates()

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAll()

    suspend fun ensureSeeded() {
        if (db.characterDao().count() == 0) {
            db.characterDao().insertAll(BibleCharacterSeed.characters)
        }
    }

    suspend fun getDailyRecommendedCharacter(): CharacterEntity {
        ensureSeeded()
        return db.characterDao().getNextUnread() ?: BibleCharacterSeed.characters.first()
    }

    suspend fun setCharacterCompleted(id: Int, completed: Boolean) {
        db.characterDao().setCompleted(id, completed)
    }

    suspend fun recordReadingSeconds(seconds: Int, characterId: Int? = null, chapterRef: String? = null) {
        if (seconds <= 0) return
        db.readingSessionDao().insert(
            ReadingSessionEntity(
                dateIso = todayIso(),
                secondsRead = seconds,
                characterId = characterId,
                chapterRef = chapterRef
            )
        )
    }

    suspend fun addBookmark(reference: String, verseText: String, note: String = "") {
        db.bookmarkDao().insert(
            BookmarkEntity(
                reference = reference,
                verseText = verseText,
                note = note
            )
        )
    }

    suspend fun deleteBookmark(id: Long) {
        db.bookmarkDao().deleteById(id)
    }

    suspend fun getChapter(reference: String): Result<ChapterResult> {
        val key = reference.trim()
        val cached = db.chapterCacheDao().getByReference(key)
        if (cached != null) {
            val verses = runCatching {
                json.decodeFromString<List<VerseItem>>(cached.versesJson)
            }.getOrDefault(emptyList())
            if (verses.isNotEmpty()) {
                return Result.success(
                    ChapterResult(
                        reference = cached.referenceKey,
                        translationName = cached.translationName,
                        verses = verses,
                        isFromCache = true
                    )
                )
            }
        }

        return apiService.fetchChapter(key).map { apiResp ->
            val verseItems = apiResp.verses.map {
                VerseItem(verse = it.verse, text = it.text.trim())
            }
            val firstVerse = apiResp.verses.firstOrNull()
            db.chapterCacheDao().upsert(
                ChapterCacheEntity(
                    referenceKey = key,
                    bookName = firstVerse?.bookName ?: key.substringBeforeLast(" "),
                    chapterNumber = firstVerse?.chapter ?: 1,
                    translationName = apiResp.translationName,
                    versesJson = json.encodeToString(verseItems),
                    cachedAtMillis = System.currentTimeMillis()
                )
            )
            ChapterResult(
                reference = key,
                translationName = apiResp.translationName,
                verses = verseItems,
                isFromCache = false
            )
        }
    }

    companion object {
        fun todayIso(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(Date())
        }
    }
}
