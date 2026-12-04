package com.scripturepath.app.data.learning

import com.scripturepath.app.data.db.BibleCharacterSeed

data class ReadingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val heroIds: List<Int>
)

data class BibleTranslationOption(
    val code: String,
    val shortLabel: String,
    val fullName: String,
    val description: String
)

object ReadingPlansCatalog {
    val planCategories: List<String> = listOf("All", "Life & Growth", "People", "Bible Journeys")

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
        val otIds = BibleCharacterSeed.characters
            .filter { it.testament == "Old Testament" }
            .map { it.id }
        val ntIds = BibleCharacterSeed.characters
            .filter { it.testament == "New Testament" }
            .map { it.id }

        listOf(
            // Life & Growth
            ReadingPlan(
                id = "courage_7",
                title = "7 Days of Courage",
                subtitle = "Stand firm when facing giants, fear, or pressure.",
                category = "Life & Growth",
                heroIds = listOf(8, 9, 10, 13, 17, 20, 37)
            ),
            ReadingPlan(
                id = "peace_7",
                title = "7 Days of Peace in Hard Times",
                subtitle = "Find steady hope in God during grief, waiting, and trials.",
                category = "Life & Growth",
                heroIds = listOf(6, 31, 15, 18, 32, 35, 26)
            ),
            ReadingPlan(
                id = "forgiveness_7",
                title = "7 Days of Forgiveness & Second Chances",
                subtitle = "Discover how God restores broken lives and heals regrets.",
                category = "Life & Growth",
                heroIds = listOf(5, 6, 30, 13, 21, 24, 25)
            ),
            ReadingPlan(
                id = "prayer_7",
                title = "7 Days of Prayer That Moves Mountains",
                subtitle = "Learn honest, bold prayer from the Bible's great intercessors.",
                category = "Life & Growth",
                heroIds = listOf(3, 7, 31, 14, 15, 20, 33)
            ),
            ReadingPlan(
                id = "wisdom_7",
                title = "7 Days of Wisdom & Good Choices",
                subtitle = "Build daily discernment, integrity, and steady habits.",
                category = "Life & Growth",
                heroIds = listOf(2, 6, 9, 11, 14, 20, 39)
            ),
            ReadingPlan(
                id = "family_6",
                title = "6 Days of Family, Friendship & Loyalty",
                subtitle = "See how love, kindness, and teamwork bless homes and churches.",
                category = "Life & Growth",
                heroIds = listOf(4, 11, 35, 38, 39, 40)
            ),

            // People & Roles
            ReadingPlan(
                id = "women_of_faith_8",
                title = "8 Women of Faith & Courage",
                subtitle = "Walk with remarkable women who shaped Biblical history.",
                category = "People",
                heroIds = listOf(28, 4, 29, 9, 11, 31, 17, 22)
            ),
            ReadingPlan(
                id = "young_leaders_7",
                title = "7 Young People God Used Mightily",
                subtitle = "See how God calls and strengthens young hearts to lead.",
                category = "People",
                heroIds = listOf(6, 12, 13, 32, 20, 22, 40)
            ),
            ReadingPlan(
                id = "prophets_8",
                title = "8 Prophets & Messengers of God",
                subtitle = "Hear the bold voices who spoke God's truth and foretold Jesus.",
                category = "People",
                heroIds = listOf(7, 12, 15, 16, 19, 32, 21, 34)
            ),
            ReadingPlan(
                id = "outsiders_welcomed_7",
                title = "7 Unexpected Outsiders God Welcomed",
                subtitle = "Watch God's grace transform people others wrote off.",
                category = "People",
                heroIds = listOf(29, 11, 16, 21, 36, 25, 38)
            ),

            // Bible Journeys
            ReadingPlan(
                id = "faith_10",
                title = "10 Days of Unshakable Faith",
                subtitle = "Walk with men and women who trusted God step by step.",
                category = "Bible Journeys",
                heroIds = listOf(2, 3, 28, 7, 29, 11, 12, 16, 33, 25)
            ),
            ReadingPlan(
                id = "jesus_10",
                title = "10 Days Walking With Jesus",
                subtitle = "Follow Jesus and the early church from Bethlehem to Ephesus.",
                category = "Bible Journeys",
                heroIds = listOf(22, 34, 23, 35, 36, 24, 37, 25, 38, 40)
            ),
            ReadingPlan(
                id = "miracles_12",
                title = "12 Days of Miracles & God's Power",
                subtitle = "Trace God's greatest wonders from Creation to Easter.",
                category = "Bible Journeys",
                heroIds = listOf(1, 2, 28, 7, 8, 10, 15, 16, 20, 21, 23, 24)
            ),
            ReadingPlan(
                id = "old_testament_28",
                title = "28-Day Old Testament Foundations",
                subtitle = "Read every Old Testament hero from Adam & Eve to Nehemiah.",
                category = "Bible Journeys",
                heroIds = otIds
            ),
            ReadingPlan(
                id = "new_testament_12",
                title = "12-Day New Testament Essentials",
                subtitle = "Journey through the Gospels, Acts, and Revelation.",
                category = "Bible Journeys",
                heroIds = ntIds
            ),
            ReadingPlan(
                id = "genesis_to_revelation",
                title = "40-Day Genesis to Revelation",
                subtitle = "Read every single hero in chronological Bible order.",
                category = "Bible Journeys",
                heroIds = BibleCharacterSeed.characters.map { it.id }
            )
        )
    }

    fun planById(id: String): ReadingPlan {
        return plans.firstOrNull { it.id == id } ?: plans.last()
    }
}
