package com.scripturepath.app.data.repository

import com.scripturepath.app.data.db.AppDatabase
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.db.BookmarkEntity
import com.scripturepath.app.data.db.ChapterCacheEntity
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.db.DailySecondsRow
import com.scripturepath.app.data.db.HeroLearningEntity
import com.scripturepath.app.data.db.ReadingSessionEntity
import com.scripturepath.app.data.db.VerseHighlightEntity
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

    fun observeDailySecondsLast7Days(): Flow<List<DailySecondsRow>> =
        db.readingSessionDao().observeDailySecondsSince(daysAgoIso(6))

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAll()

    fun observeBookmarkedReferences(): Flow<List<String>> = db.bookmarkDao().observeReferences()

    fun observeHeroLearning(characterId: Int): Flow<HeroLearningEntity?> =
        db.heroLearningDao().observeByCharacterId(characterId)

    fun observeAllHeroLearning(): Flow<List<HeroLearningEntity>> =
        db.heroLearningDao().observeAll()

    fun observeMasteredCount(): Flow<Int> = db.heroLearningDao().observeMasteredCount()

    fun observeMemorizedCount(): Flow<Int> = db.heroLearningDao().observeMemorizedCount()

    fun observeVerseHighlights(): Flow<List<VerseHighlightEntity>> =
        db.verseHighlightDao().observeAll()

    suspend fun setVerseHighlight(reference: String, colorName: String?) {
        if (colorName.isNullOrBlank()) {
            db.verseHighlightDao().deleteByReference(reference)
        } else {
            db.verseHighlightDao().upsert(
                VerseHighlightEntity(
                    reference = reference,
                    colorName = colorName,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun searchOfflineCachedVerses(query: String, limit: Int = 20): List<Pair<String, String>> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val matches = mutableListOf<Pair<String, String>>()
        val chapters = db.chapterCacheDao().getAll()
        for (ch in chapters) {
            val cleanRef = ch.referenceKey.substringAfter("|", ch.referenceKey)
            val verses = runCatching {
                json.decodeFromString<List<VerseItem>>(ch.versesJson)
            }.getOrDefault(emptyList())
            for (v in verses) {
                if (v.text.contains(q, ignoreCase = true)) {
                    matches.add("$cleanRef:${v.verse}" to v.text)
                    if (matches.size >= limit) return matches
                }
            }
        }
        return matches
    }

    suspend fun saveReflectionNote(characterId: Int, note: String) {
        val existing = db.heroLearningDao().getByCharacterId(characterId)
            ?: HeroLearningEntity(characterId = characterId)
        db.heroLearningDao().upsert(
            existing.copy(
                reflectionNote = note.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordQuizResult(characterId: Int, score: Int, total: Int) {
        val existing = db.heroLearningDao().getByCharacterId(characterId)
            ?: HeroLearningEntity(characterId = characterId)
        val bestScore = maxOf(existing.quizBestScore, score)
        val mastered = existing.isQuizMastered || (total > 0 && score >= total - 1 && score >= 2)
        db.heroLearningDao().upsert(
            existing.copy(
                quizBestScore = bestScore,
                quizTotalQuestions = total,
                isQuizMastered = mastered,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleVerseMemorized(characterId: Int): Boolean {
        val existing = db.heroLearningDao().getByCharacterId(characterId)
            ?: HeroLearningEntity(characterId = characterId)
        val nextValue = !existing.isVerseMemorized
        db.heroLearningDao().upsert(
            existing.copy(
                isVerseMemorized = nextValue,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return nextValue
    }

    suspend fun ensureSeeded() {
        db.characterDao().insertAll(BibleCharacterSeed.characters)
        BibleCharacterSeed.characters.forEach { seed ->
            db.characterDao().updateSeedContent(
                id = seed.id,
                name = seed.name,
                title = seed.title,
                testament = seed.testament,
                era = seed.era,
                bookAndChapter = seed.bookAndChapter,
                additionalRefs = seed.additionalRefs,
                summary = seed.summary,
                simpleStory = seed.simpleStory,
                lifeLesson = seed.lifeLesson,
                reflectionQuestion = seed.reflectionQuestion,
                estimatedMinutes = seed.estimatedMinutes,
                sortOrder = seed.sortOrder
            )
        }
    }

    suspend fun getNextCharacterAfter(sortOrder: Int): CharacterEntity? {
        return db.characterDao().getNextAfter(sortOrder)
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

    /**
     * Toggles a verse bookmark. Returns true if saved, false if removed.
     */
    suspend fun toggleBookmark(reference: String, verseText: String, note: String = ""): Boolean {
        val existing = db.bookmarkDao().getByReference(reference)
        return if (existing != null) {
            db.bookmarkDao().deleteByReference(reference)
            false
        } else {
            db.bookmarkDao().insert(
                BookmarkEntity(
                    reference = reference,
                    verseText = verseText,
                    note = note
                )
            )
            true
        }
    }

    suspend fun addBookmark(reference: String, verseText: String, note: String = "") {
        if (db.bookmarkDao().getByReference(reference) != null) return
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

    suspend fun cacheAllHeroChapters(onProgress: (completed: Int, total: Int) -> Unit): Pair<Int, Int> {
        val refs = BibleCharacterSeed.characters.map { it.bookAndChapter }.distinct()
        var succeeded = 0
        refs.forEachIndexed { idx, ref ->
            if (getChapter(ref).isSuccess) {
                succeeded++
            }
            onProgress(idx + 1, refs.size)
        }
        return succeeded to refs.size
    }

    suspend fun getChapter(
        reference: String,
        translationCode: String = "web",
        forceRefresh: Boolean = false
    ): Result<ChapterResult> {
        val key = reference.trim()
        val trans = translationCode.lowercase().ifBlank { "web" }
        val cacheKey = "$trans|$key"
        if (!forceRefresh) {
            val cached = db.chapterCacheDao().getByReference(cacheKey)
                ?: if (trans == "web") db.chapterCacheDao().getByReference(key) else null
            if (cached != null) {
                val verses = runCatching {
                    json.decodeFromString<List<VerseItem>>(cached.versesJson)
                }.getOrDefault(emptyList())
                if (verses.isNotEmpty()) {
                    return Result.success(
                        ChapterResult(
                            reference = key,
                            translationName = cached.translationName,
                            verses = verses,
                            isFromCache = true
                        )
                    )
                }
            }
        }

        return apiService.fetchChapter(key, trans).map { apiResp ->
            val verseItems = apiResp.verses.map {
                VerseItem(verse = it.verse, text = it.text.trim())
            }
            val firstVerse = apiResp.verses.firstOrNull()
            db.chapterCacheDao().upsert(
                ChapterCacheEntity(
                    referenceKey = cacheKey,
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

        fun daysAgoIso(daysAgo: Int): String {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(cal.time)
        }
    }
}
