package com.scripturepath.app

import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.repository.StreakCalculator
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
            assertTrue("Story too short for ${hero.name}", hero.simpleStory.length >= 1200)
            val paragraphs = hero.simpleStory.split("\n\n").filter { it.isNotBlank() }
            assertTrue("Expected at least 5 paragraphs for ${hero.name}", paragraphs.size >= 5)

            val allText = listOf(
                hero.name,
                hero.title,
                hero.summary,
                hero.simpleStory,
                hero.lifeLesson,
                hero.reflectionQuestion
            ).joinToString(" ")
            assertFalse("Em dash found in ${hero.name}", allText.contains('\u2014'))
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
}
