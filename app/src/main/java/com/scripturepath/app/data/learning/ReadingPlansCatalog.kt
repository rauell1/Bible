package com.scripturepath.app.data.learning

import com.scripturepath.app.data.db.BibleCharacterSeed

data class ReadingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val heroIds: List<Int>
)

data class BibleTranslationOption(
    val code: String,
    val shortLabel: String,
    val fullName: String,
    val description: String
)

object ReadingPlansCatalog {
    val translations: List<BibleTranslationOption> = listOf(
        BibleTranslationOption(
            code = "web",
            shortLabel = "WEB",
            fullName = "World English Bible",
            description = "Clear modern public-domain English"
        ),
        BibleTranslationOption(
            code = "bbe",
            shortLabel = "BBE",
            fullName = "Bible in Basic English",
            description = "Extra-simple everyday vocabulary"
        ),
        BibleTranslationOption(
            code = "kjv",
            shortLabel = "KJV",
            fullName = "King James Version",
            description = "Classic traditional English"
        )
    )

    fun translationByCode(code: String): BibleTranslationOption {
        return translations.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: translations.first()
    }

    val plans: List<ReadingPlan> by lazy {
        listOf(
            ReadingPlan(
                id = "courage_7",
                title = "7 Days of Courage",
                subtitle = "Stand firm when facing giants, fear, or pressure.",
                heroIds = listOf(8, 9, 10, 13, 17, 20, 37)
            ),
            ReadingPlan(
                id = "peace_7",
                title = "7 Days of Peace in Hard Times",
                subtitle = "Find steady hope in God during grief, waiting, and trials.",
                heroIds = listOf(6, 31, 15, 18, 32, 35, 26)
            ),
            ReadingPlan(
                id = "faith_10",
                title = "10 Days of Unshakable Faith",
                subtitle = "Walk with men and women who trusted God step by step.",
                heroIds = listOf(2, 3, 28, 7, 29, 11, 12, 16, 33, 25)
            ),
            ReadingPlan(
                id = "jesus_10",
                title = "10 Days Walking With Jesus",
                subtitle = "Follow Jesus and the early church from Bethlehem to Ephesus.",
                heroIds = listOf(22, 34, 23, 35, 36, 24, 37, 25, 38, 40)
            ),
            ReadingPlan(
                id = "genesis_to_revelation",
                title = "40-Day Genesis to Revelation",
                subtitle = "Read every single hero in chronological Bible order.",
                heroIds = BibleCharacterSeed.characters.map { it.id }
            )
        )
    }

    fun planById(id: String): ReadingPlan {
        return plans.firstOrNull { it.id == id } ?: plans.last()
    }
}
