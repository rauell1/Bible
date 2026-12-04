package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.learning.QuizQuestion
import com.scripturepath.app.data.learning.ReadingPlan
import com.scripturepath.app.data.learning.ReadingPlansCatalog
import com.scripturepath.app.data.repository.BibleRepository
import com.scripturepath.app.data.repository.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class DailyRecallItem(
    val heroId: Int,
    val heroName: String,
    val bookAndChapter: String,
    val question: QuizQuestion
)

data class TodayUiState(
    val dailyCharacter: CharacterEntity? = null,
    val dailyRecall: DailyRecallItem? = null,
    val activePlan: ReadingPlan = ReadingPlansCatalog.plans.last(),
    val planCompletedCount: Int = 0,
    val planTotalCount: Int = 40,
    val nextPlanHero: CharacterEntity? = null,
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
        val byId = all.associateBy { it.id }
        val activePlan = ReadingPlansCatalog.planById(settings.activePlanId)
        val planHeroes = activePlan.heroIds.mapNotNull { byId[it] }
        val planDone = planHeroes.count { it.isCompleted }
        val nextPlanHero = planHeroes.firstOrNull { !it.isCompleted } ?: planHeroes.firstOrNull()
        val dailyChar = nextPlanHero ?: rec ?: all.firstOrNull { !it.isCompleted } ?: all.firstOrNull()
        TodayUiState(
            dailyCharacter = dailyChar,
            dailyRecall = pickDailyRecall(all, dailyChar),
            activePlan = activePlan,
            planCompletedCount = planDone,
            planTotalCount = planHeroes.size.coerceAtLeast(1),
            nextPlanHero = nextPlanHero,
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

    fun selectReadingPlan(planId: String) {
        viewModelScope.launch {
            prefs.setActivePlanId(planId)
        }
    }

    private fun pickDailyRecall(
        all: List<CharacterEntity>,
        fallbackHero: CharacterEntity?
    ): DailyRecallItem? {
        val pool = all.filter { it.isCompleted }.ifEmpty { listOfNotNull(fallbackHero) }
        if (pool.isEmpty()) return null
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val chosenHero = pool[daySeed % pool.size]
        val pack = HeroLearningCatalog.getPack(chosenHero.id) ?: return null
        if (pack.quiz.isEmpty()) return null
        val q = pack.quiz[daySeed % pack.quiz.size]
        return DailyRecallItem(
            heroId = chosenHero.id,
            heroName = chosenHero.name,
            bookAndChapter = chosenHero.bookAndChapter,
            question = q
        )
    }

    private fun calculateStreak(datesDesc: List<String>): Int {
        return StreakCalculator.calculate(datesDesc, BibleRepository.todayIso())
    }
}
