package com.scripturepath.app.data.learning

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class HeroLearningPack(
    val characterId: Int,
    val memoryVerseRef: String,
    val memoryVerseText: String,
    val connectedHeroIds: List<Int>,
    val quiz: List<QuizQuestion>
)
