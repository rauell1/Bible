package com.scripturepath.app.data.backup

import com.scripturepath.app.data.db.AppDatabase
import com.scripturepath.app.data.db.BookmarkEntity
import com.scripturepath.app.data.db.HeroLearningEntity
import com.scripturepath.app.data.db.ReadingSessionEntity
import com.scripturepath.app.data.db.VerseHighlightEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupHeroLearning(
    val characterId: Int,
    val reflectionNote: String = "",
    val quizBestScore: Int = 0,
    val quizTotalQuestions: Int = 3,
    val isQuizMastered: Boolean = false,
    val isVerseMemorized: Boolean = false
)

@Serializable
data class BackupBookmark(
    val reference: String,
    val verseText: String,
    val note: String = ""
)

@Serializable
data class BackupHighlight(
    val reference: String,
    val colorName: String
)

@Serializable
data class BackupReadingSession(
    val dateIso: String,
    val secondsRead: Int,
    val characterId: Int? = null,
    val chapterRef: String? = null
)

@Serializable
data class JourneyBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val completedHeroIds: List<Int> = emptyList(),
    val heroLearning: List<BackupHeroLearning> = emptyList(),
    val bookmarks: List<BackupBookmark> = emptyList(),
    val highlights: List<BackupHighlight> = emptyList(),
    val readingSessions: List<BackupReadingSession> = emptyList()
)

object JourneyBackupManager {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodePayload(payload: JourneyBackupPayload): String = json.encodeToString(payload)

    fun decodePayload(rawJson: String): JourneyBackupPayload = json.decodeFromString(rawJson)

    suspend fun exportToJson(db: AppDatabase): String = withContext(Dispatchers.IO) {
        val completedIds = db.characterDao().getAllOnce().filter { it.isCompleted }.map { it.id }
        val learning = db.heroLearningDao().getAllOnce().map {
            BackupHeroLearning(
                characterId = it.characterId,
                reflectionNote = it.reflectionNote,
                quizBestScore = it.quizBestScore,
                quizTotalQuestions = it.quizTotalQuestions,
                isQuizMastered = it.isQuizMastered,
                isVerseMemorized = it.isVerseMemorized
            )
        }
        val bookmarks = db.bookmarkDao().getAllOnce().map {
            BackupBookmark(reference = it.reference, verseText = it.verseText, note = it.note)
        }
        val highlights = db.verseHighlightDao().getAllOnce().map {
            BackupHighlight(reference = it.reference, colorName = it.colorName)
        }
        val sessions = db.readingSessionDao().getAllOnce().map {
            BackupReadingSession(
                dateIso = it.dateIso,
                secondsRead = it.secondsRead,
                characterId = it.characterId,
                chapterRef = it.chapterRef
            )
        }
        encodePayload(
            JourneyBackupPayload(
                completedHeroIds = completedIds,
                heroLearning = learning,
                bookmarks = bookmarks,
                highlights = highlights,
                readingSessions = sessions
            )
        )
    }

    suspend fun importFromJson(db: AppDatabase, rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = decodePayload(rawJson)
            payload.completedHeroIds.forEach { heroId ->
                db.characterDao().setCompleted(heroId, true)
            }
            payload.heroLearning.forEach { item ->
                val existing = db.heroLearningDao().getByCharacterId(item.characterId)
                db.heroLearningDao().upsert(
                    HeroLearningEntity(
                        characterId = item.characterId,
                        reflectionNote = item.reflectionNote.ifBlank { existing?.reflectionNote.orEmpty() },
                        quizBestScore = maxOf(item.quizBestScore, existing?.quizBestScore ?: 0),
                        quizTotalQuestions = item.quizTotalQuestions,
                        isQuizMastered = item.isQuizMastered || (existing?.isQuizMastered == true),
                        isVerseMemorized = item.isVerseMemorized || (existing?.isVerseMemorized == true),
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            payload.bookmarks.forEach { bm ->
                if (db.bookmarkDao().getByReference(bm.reference) == null) {
                    db.bookmarkDao().insert(
                        BookmarkEntity(
                            reference = bm.reference,
                            verseText = bm.verseText,
                            note = bm.note
                        )
                    )
                }
            }
            payload.highlights.forEach { hl ->
                db.verseHighlightDao().upsert(
                    VerseHighlightEntity(
                        reference = hl.reference,
                        colorName = hl.colorName,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            val existingSessions = db.readingSessionDao().getAllOnce()
            if (existingSessions.isEmpty()) {
                payload.readingSessions.forEach { s ->
                    db.readingSessionDao().insert(
                        ReadingSessionEntity(
                            dateIso = s.dateIso,
                            secondsRead = s.secondsRead,
                            characterId = s.characterId,
                            chapterRef = s.chapterRef
                        )
                    )
                }
            }
            "Restored ${payload.completedHeroIds.size} heroes, ${payload.bookmarks.size} bookmarks, and ${payload.heroLearning.size} learning records."
        }
    }
}
