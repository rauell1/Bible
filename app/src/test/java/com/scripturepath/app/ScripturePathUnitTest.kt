package com.scripturepath.app

import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.repository.StreakCalculator
import com.scripturepath.app.updater.GitHubReleaseUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScripturePathUnitTest {

    @Test
    fun semVerComparisonDetectsNewerVersions() {
        assertTrue(GitHubReleaseUpdater.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(GitHubReleaseUpdater.isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(GitHubReleaseUpdater.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(GitHubReleaseUpdater.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(GitHubReleaseUpdater.isNewerVersion("1.0.0", "1.0.1"))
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
        // Continues from yesterday if not yet read today
        assertEquals(
            2,
            StreakCalculator.calculate(
                listOf("2026-12-01", "2026-12-02"),
                "2026-12-03"
            )
        )
        // Gap breaks streak
        assertEquals(
            1,
            StreakCalculator.calculate(
                listOf("2026-11-28", "2026-12-03"),
                "2026-12-03"
            )
        )
        // Old dates without yesterday or today yield 0
        assertEquals(
            0,
            StreakCalculator.calculate(
                listOf("2026-11-30", "2026-12-01"),
                "2026-12-03"
            )
        )
    }

    @Test
    fun characterSeedIntegrityGenesisToRevelation() {
        val heroes = BibleCharacterSeed.characters
        assertEquals(40, heroes.size)
        assertEquals(40, heroes.map { it.id }.toSet().size)
        assertEquals((1..40).toList(), heroes.map { it.sortOrder })
        assertTrue(heroes.first().bookAndChapter.startsWith("Genesis"))
        assertTrue(heroes.last().bookAndChapter.startsWith("Revelation"))
        assertTrue(heroes.all {
            it.name.isNotBlank() &&
                it.simpleStory.isNotBlank() &&
                it.lifeLesson.isNotBlank() &&
                it.reflectionQuestion.isNotBlank() &&
                it.bookAndChapter.isNotBlank()
        })
    }
}
