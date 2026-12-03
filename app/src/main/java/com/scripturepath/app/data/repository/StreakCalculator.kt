package com.scripturepath.app.data.repository

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object StreakCalculator {
    /**
     * Computes consecutive active reading days ending on [todayIso] or yesterday.
     * Input [activeDates] may be unsorted or contain duplicates (YYYY-MM-DD).
     */
    fun calculate(activeDates: Collection<String>, todayIso: String): Int {
        if (activeDates.isEmpty()) return 0
        val dateSet = activeDates.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        if (dateSet.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val today = runCatching { sdf.parse(todayIso) }.getOrNull() ?: return 0
        val cal = Calendar.getInstance().apply { time = today }

        // If user hasn't read yet today, allow streak to continue from yesterday
        if (!dateSet.contains(todayIso)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayIso = sdf.format(cal.time)
            if (!dateSet.contains(yesterdayIso)) return 0
        }

        var streak = 0
        while (streak < 3650) {
            val iso = sdf.format(cal.time)
            if (!dateSet.contains(iso)) break
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }
}
