package com.scripturepath.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val title: String,
    val testament: String,
    val era: String,
    val bookAndChapter: String,
    val additionalRefs: String,
    val summary: String,
    val simpleStory: String,
    val lifeLesson: String,
    val reflectionQuestion: String,
    val estimatedMinutes: Int,
    val sortOrder: Int,
    val isCompleted: Boolean = false
)

@Entity(tableName = "chapter_cache")
data class ChapterCacheEntity(
    @PrimaryKey val referenceKey: String,
    val bookName: String,
    val chapterNumber: Int,
    val translationName: String,
    val versesJson: String,
    val cachedAtMillis: Long
)

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val secondsRead: Int,
    val characterId: Int? = null,
    val chapterRef: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val verseText: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "hero_learning")
data class HeroLearningEntity(
    @PrimaryKey val characterId: Int,
    val reflectionNote: String = "",
    val quizBestScore: Int = 0,
    val quizTotalQuestions: Int = 3,
    val isQuizMastered: Boolean = false,
    val isVerseMemorized: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "verse_highlights")
data class VerseHighlightEntity(
    @PrimaryKey val reference: String,
    val colorName: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
