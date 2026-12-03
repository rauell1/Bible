package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.repository.BibleRepository
import com.scripturepath.app.data.repository.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val dailyCharacter: CharacterEntity? = null,
    val allCharacters: List<CharacterEntity> = emptyList(),
    val todaySeconds: Int = 0,
    val dailyGoalMinutes: Int = 10,
    val streakDays: Int = 0,
    val completedCount: Int = 0,
    val totalCount: Int = 40
)

class TodayViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository
    private val prefs = app.preferences

    private val recommendedCharacter = MutableStateFlow<CharacterEntity?>(null)

    val uiState: StateFlow<TodayUiState> = combine(
        recommendedCharacter,
        repo.observeAllCharacters(),
        repo.observeTodaySeconds(),
        prefs.settingsFlow,
        repo.observeActiveDates()
    ) { rec, all, todaySec, settings, activeDates ->
        val completed = all.count { it.isCompleted }
        TodayUiState(
            dailyCharacter = rec ?: all.firstOrNull { !it.isCompleted } ?: all.firstOrNull(),
            allCharacters = all,
            todaySeconds = todaySec,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            streakDays = calculateStreak(activeDates),
            completedCount = completed,
            totalCount = all.size.coerceAtLeast(1)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodayUiState())

    init {
        viewModelScope.launch {
            recommendedCharacter.value = repo.getDailyRecommendedCharacter()
        }
    }

    private fun calculateStreak(datesDesc: List<String>): Int {
        return StreakCalculator.calculate(datesDesc, BibleRepository.todayIso())
    }
}
