package com.scripturepath.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters ORDER BY sortOrder ASC")
    suspend fun getAllOnce(): List<CharacterEntity>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    fun observeById(id: Int): Flow<CharacterEntity?>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): CharacterEntity?

    @Query("SELECT * FROM characters WHERE isCompleted = 0 ORDER BY sortOrder ASC LIMIT 1")
    suspend fun getNextUnread(): CharacterEntity?

    @Query("SELECT COUNT(*) FROM characters WHERE isCompleted = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM characters")
    fun observeTotalCount(): Flow<Int>

    @Query("UPDATE characters SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Int, completed: Boolean)

    @Query("UPDATE characters SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Int, sortOrder: Int)

    @Query(
        """
        UPDATE characters SET
            name = :name,
            title = :title,
            testament = :testament,
            era = :era,
            bookAndChapter = :bookAndChapter,
            additionalRefs = :additionalRefs,
            summary = :summary,
            simpleStory = :simpleStory,
            lifeLesson = :lifeLesson,
            reflectionQuestion = :reflectionQuestion,
            estimatedMinutes = :estimatedMinutes,
            sortOrder = :sortOrder
        WHERE id = :id
        """
    )
    suspend fun updateSeedContent(
        id: Int,
        name: String,
        title: String,
        testament: String,
        era: String,
        bookAndChapter: String,
        additionalRefs: String,
        summary: String,
        simpleStory: String,
        lifeLesson: String,
        reflectionQuestion: String,
        estimatedMinutes: Int,
        sortOrder: Int
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(characters: List<CharacterEntity>)

    @Query("SELECT * FROM characters WHERE sortOrder > :currentOrder ORDER BY sortOrder ASC LIMIT 1")
    suspend fun getNextAfter(currentOrder: Int): CharacterEntity?

    @Query("SELECT COUNT(*) FROM characters")
    suspend fun count(): Int
}

@Dao
interface ChapterCacheDao {
    @Query("SELECT * FROM chapter_cache WHERE referenceKey = :key LIMIT 1")
    suspend fun getByReference(key: String): ChapterCacheEntity?

    @Query("SELECT * FROM chapter_cache")
    suspend fun getAll(): List<ChapterCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chapter: ChapterCacheEntity)

    @Query("SELECT COUNT(*) FROM chapter_cache")
    fun observeCachedCount(): Flow<Int>
}

data class DailySecondsRow(
    val dateIso: String,
    val totalSeconds: Int
)

@Dao
interface ReadingSessionDao {
    @Insert
    suspend fun insert(session: ReadingSessionEntity)

    @Query("SELECT COALESCE(SUM(secondsRead), 0) FROM reading_sessions WHERE dateIso = :dateIso")
    fun observeSecondsForDate(dateIso: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(secondsRead), 0) FROM reading_sessions")
    fun observeTotalSeconds(): Flow<Int>

    @Query("SELECT DISTINCT dateIso FROM reading_sessions ORDER BY dateIso DESC")
    fun observeActiveDates(): Flow<List<String>>

    @Query("SELECT * FROM reading_sessions ORDER BY timestampMillis ASC")
    suspend fun getAllOnce(): List<ReadingSessionEntity>

    @Query(
        """
        SELECT dateIso, COALESCE(SUM(secondsRead), 0) AS totalSeconds
        FROM reading_sessions
        WHERE dateIso >= :sinceDateIso
        GROUP BY dateIso
        ORDER BY dateIso ASC
        """
    )
    fun observeDailySecondsSince(sinceDateIso: String): Flow<List<DailySecondsRow>>
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    suspend fun getAllOnce(): List<BookmarkEntity>

    @Query("SELECT reference FROM bookmarks")
    fun observeReferences(): Flow<List<String>>

    @Query("SELECT * FROM bookmarks WHERE reference = :reference LIMIT 1")
    suspend fun getByReference(reference: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM bookmarks WHERE reference = :reference")
    suspend fun deleteByReference(reference: String)
}

@Dao
interface HeroLearningDao {
    @Query("SELECT * FROM hero_learning")
    fun observeAll(): Flow<List<HeroLearningEntity>>

    @Query("SELECT * FROM hero_learning")
    suspend fun getAllOnce(): List<HeroLearningEntity>

    @Query("SELECT * FROM hero_learning WHERE characterId = :characterId LIMIT 1")
    fun observeByCharacterId(characterId: Int): Flow<HeroLearningEntity?>

    @Query("SELECT * FROM hero_learning WHERE characterId = :characterId LIMIT 1")
    suspend fun getByCharacterId(characterId: Int): HeroLearningEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(learning: HeroLearningEntity)

    @Query("SELECT COUNT(*) FROM hero_learning WHERE isQuizMastered = 1")
    fun observeMasteredCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM hero_learning WHERE isVerseMemorized = 1")
    fun observeMemorizedCount(): Flow<Int>
}

@Dao
interface VerseHighlightDao {
    @Query("SELECT * FROM verse_highlights")
    fun observeAll(): Flow<List<VerseHighlightEntity>>

    @Query("SELECT * FROM verse_highlights")
    suspend fun getAllOnce(): List<VerseHighlightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(highlight: VerseHighlightEntity)

    @Query("DELETE FROM verse_highlights WHERE reference = :reference")
    suspend fun deleteByReference(reference: String)
}
