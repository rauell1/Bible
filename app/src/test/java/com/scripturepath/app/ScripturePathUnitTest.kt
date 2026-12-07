package com.scripturepath.app

import com.scripturepath.app.data.backup.BackupBookmark
import com.scripturepath.app.data.backup.JourneyBackupManager
import com.scripturepath.app.data.backup.JourneyBackupPayload
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.learning.BibleBookOverviewCatalog
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.learning.ReadingPlansCatalog
import com.scripturepath.app.data.repository.StreakCalculator
import com.scripturepath.app.ui.components.VerseHighlightPalette
import com.scripturepath.app.updater.GitHubReleaseUpdater
import com.scripturepath.app.viewmodel.BibleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScripturePathUnitTest {

    @Test
    fun semVerComparisonDetectsNewerVersions() {
        assertTrue(GitHubReleaseUpdater.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(GitHubReleaseUpdater.isNewerVersion("1.2.0", "1.1.0"))
        assertTrue(GitHubReleaseUpdater.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(GitHubReleaseUpdater.isNewerVersion("1.2.0", "1.2.0"))
        assertFalse(GitHubReleaseUpdater.isNewerVersion("1.0.0", "1.2.0"))
    }

    @Test
    fun streakCalculatorCountsConsecutiveDays() {
        assertEquals(0, StreakCalculator.calculate(emptyList(), "2026-12-03"))
        assertEquals(1, StreakCalculator.calculate(listOf("2026-12-03"), "2026-12-03"))
        assertEquals(
            3,
            StreakCalculator.calculate(
                listOf("2026-12-01", "2026-12-02", "2026-12-03"),
                "2026-12-03"
            )
        )
        assertEquals(
            2,
            StreakCalculator.calculate(
                listOf("2026-12-01", "2026-12-02"),
                "2026-12-03"
            )
        )
        assertEquals(
            1,
            StreakCalculator.calculate(
                listOf("2026-11-28", "2026-12-03"),
                "2026-12-03"
            )
        )
        assertEquals(
            0,
            StreakCalculator.calculate(
                listOf("2026-11-30", "2026-12-01"),
                "2026-12-03"
            )
        )
    }

    @Test
    fun characterSeedIntegrityElaborateAndNoEmDashes() {
        val heroes = BibleCharacterSeed.characters
        assertEquals(40, heroes.size)
        assertEquals(40, heroes.map { it.id }.toSet().size)
        assertEquals((1..40).toList(), heroes.map { it.sortOrder })
        assertTrue(heroes.first().bookAndChapter.startsWith("Genesis"))
        assertTrue(heroes.last().bookAndChapter.startsWith("Revelation"))

        heroes.forEach { hero ->
            assertTrue("Story too short for ${hero.name}", hero.simpleStory.length >= 3000)
            val blocks = hero.simpleStory.split("\n\n").map { it.trim() }.filter { it.isNotBlank() }
            val headings = blocks.count { it.startsWith("## ") }
            val bodyParagraphs = blocks.count { !it.startsWith("## ") }
            assertTrue("Expected 4 part headings for ${hero.name}", headings >= 4)
            assertTrue("Expected at least 10 body paragraphs for ${hero.name}", bodyParagraphs >= 10)

            val allText = listOf(
                hero.name,
                hero.title,
                hero.summary,
                hero.simpleStory,
                hero.lifeLesson,
                hero.reflectionQuestion
            ).joinToString(" ")
            assertFalse("Em dash found in ${hero.name}", allText.contains('\u2014'))
            assertFalse("En dash found in ${hero.name}", allText.contains('\u2013'))
        }
    }

    @Test
    fun bibleCatalogContainsAll66BooksGenesisToRevelation() {
        val books = BibleCatalog.books
        assertEquals(66, books.size)
        assertEquals(39, books.count { it.testament == "OT" })
        assertEquals(27, books.count { it.testament == "NT" })
        assertEquals("Genesis", books.first().name)
        assertEquals(50, books.first().chapters)
        assertEquals("Revelation", books.last().name)
        assertEquals(22, books.last().chapters)
        assertEquals(1189, books.sumOf { it.chapters })
    }

    @Test
    fun learningCatalogCoversAll40HeroesWithValidQuizzesAndNoDashes() {
        val validHeroIds = BibleCharacterSeed.characters.map { it.id }.toSet()
        val packs = HeroLearningCatalog.allPacks
        assertEquals(40, packs.size)
        assertEquals(validHeroIds, packs.map { it.characterId }.toSet())

        packs.forEach { pack ->
            assertTrue(pack.memoryVerseRef.isNotBlank())
            assertTrue(pack.memoryVerseText.isNotBlank())
            assertTrue(pack.connectedHeroIds.size in 2..4)
            assertTrue(pack.connectedHeroIds.all { it in validHeroIds && it != pack.characterId })
            assertEquals("Expected 3 quiz questions for hero ${pack.characterId}", 3, pack.quiz.size)

            pack.quiz.forEach { q ->
                assertTrue(q.question.isNotBlank())
                assertEquals(4, q.options.size)
                assertTrue(q.options.all { it.isNotBlank() })
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.explanation.isNotBlank())
                val combined = (listOf(q.question, q.explanation) + q.options).joinToString(" ")
                assertFalse("Em dash in quiz for ${pack.characterId}", combined.contains('\u2014'))
                assertFalse("En dash in quiz for ${pack.characterId}", combined.contains('\u2013'))
            }

            assertFalse(pack.memoryVerseText.contains('\u2014'))
            assertFalse(pack.memoryVerseText.contains('\u2013'))
        }

        val masked = HeroLearningCatalog.maskMemoryVerse("For God so loved the world that he gave his one and only Son")
        assertTrue(masked.contains("_____"))
    }

    @Test
    fun readingPlansAndTranslationsAreValidAndDashFree() {
        val validHeroIds = BibleCharacterSeed.characters.map { it.id }.toSet()
        assertEquals(16, ReadingPlansCatalog.plans.size)
        assertEquals(16, ReadingPlansCatalog.plans.map { it.id }.toSet().size)
        ReadingPlansCatalog.plans.forEach { plan ->
            assertTrue(plan.heroIds.isNotEmpty())
            assertTrue(plan.category.isNotBlank())
            assertEquals(plan.heroIds.size, plan.heroIds.toSet().size)
            assertTrue(plan.heroIds.all { it in validHeroIds })
            val text = "${plan.title} ${plan.subtitle} ${plan.category}"
            assertFalse(text.contains('\u2014'))
            assertFalse(text.contains('\u2013'))
        }
        assertEquals(28, ReadingPlansCatalog.planById("old_testament_28").heroIds.size)
        assertEquals(12, ReadingPlansCatalog.planById("new_testament_12").heroIds.size)
        assertEquals(40, ReadingPlansCatalog.planById("genesis_to_revelation").heroIds.size)
        assertEquals(listOf("web", "bbe", "kjv"), ReadingPlansCatalog.translations.map { it.code })

        assertEquals("GOLD", VerseHighlightPalette.nextColor(null))
        assertEquals("MINT", VerseHighlightPalette.nextColor("GOLD"))
        assertEquals("SKY", VerseHighlightPalette.nextColor("MINT"))
        assertEquals("ROSE", VerseHighlightPalette.nextColor("SKY"))
        assertEquals(null, VerseHighlightPalette.nextColor("ROSE"))
    }

    @Test
    fun all66BibleBooksHaveOverviewsAndBackupRoundTrips() {
        assertEquals(66, BibleBookOverviewCatalog.all.size)
        BibleCatalog.books.forEach { book ->
            val overview = BibleBookOverviewCatalog.forBook(book.name)
            assertTrue("Missing overview for ${book.name}", overview != null)
            val ov = overview!!
            assertTrue(ov.category.isNotBlank())
            assertTrue(ov.bigIdea.isNotBlank())
            assertTrue(ov.keyVerseRef.isNotBlank())
            val text = "${ov.bookName} ${ov.category} ${ov.bigIdea} ${ov.keyVerseRef}"
            assertFalse("Em dash in ${book.name}", text.contains('\u2014'))
            assertFalse("En dash in ${book.name}", text.contains('\u2013'))
        }

        val sample = JourneyBackupPayload(
            completedHeroIds = listOf(1, 13, 23),
            bookmarks = listOf(BackupBookmark("John 3:16", "For God so loved the world..."))
        )
        val encoded = JourneyBackupManager.encodePayload(sample)
        val decoded = JourneyBackupManager.decodePayload(encoded)
        assertEquals(listOf(1, 13, 23), decoded.completedHeroIds)
        assertEquals(1, decoded.bookmarks.size)
        assertEquals("John 3:16", decoded.bookmarks.first().reference)
    }
}
