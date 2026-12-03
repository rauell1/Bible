package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.db.BookmarkEntity
import com.scripturepath.app.data.prefs.ThemeMode
import com.scripturepath.app.data.prefs.UserSettings
import com.scripturepath.app.updater.GitHubReleaseUpdater
import com.scripturepath.app.updater.UpdateCheckResult
import com.scripturepath.app.worker.DailyReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MilestonesUiState(
    val settings: UserSettings = UserSettings(),
    val todaySeconds: Int = 0,
    val totalSeconds: Int = 0,
    val completedHeroes: Int = 0,
    val totalHeroes: Int = 26,
    val cachedChapters: Int = 0,
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val isCheckingUpdate: Boolean = false,
    val updateResult: UpdateCheckResult? = null
)

class MilestonesViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository
    private val prefs = app.preferences
    private val updater = GitHubReleaseUpdater(application)

    private val isCheckingUpdate = MutableStateFlow(false)
    private val updateResult = MutableStateFlow<UpdateCheckResult?>(null)

    val uiState: StateFlow<MilestonesUiState> = combine(
        prefs.settingsFlow,
        repo.observeTodaySeconds(),
        repo.observeTotalSeconds(),
        repo.observeCompletedCount(),
        repo.observeTotalCount(),
        repo.observeCachedChapterCount(),
        repo.observeBookmarks(),
        isCheckingUpdate,
        updateResult
    ) { values ->
        val settings = values[0] as UserSettings
        val todaySec = values[1] as Int
        val totalSec = values[2] as Int
        val completed = values[3] as Int
        val total = values[4] as Int
        val cached = values[5] as Int
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[6] as List<BookmarkEntity>
        val checking = values[7] as Boolean
        val update = values[8] as UpdateCheckResult?

        MilestonesUiState(
            settings = settings,
            todaySeconds = todaySec,
            totalSeconds = totalSec,
            completedHeroes = completed,
            totalHeroes = total,
            cachedChapters = cached,
            bookmarks = bookmarks,
            isCheckingUpdate = checking,
            updateResult = update
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MilestonesUiState())

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { prefs.setDailyGoalMinutes(minutes) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefs.setFontScale(scale) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setReminderEnabled(enabled)
            val s = uiState.value.settings
            if (enabled) {
                DailyReminderWorker.schedule(app, s.reminderHour, s.reminderMinute)
            } else {
                DailyReminderWorker.cancel(app)
            }
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repo.deleteBookmark(id) }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            isCheckingUpdate.value = true
            updateResult.value = updater.checkForUpdate()
            isCheckingUpdate.value = false
        }
    }

    fun dismissUpdateResult() {
        updateResult.value = null
    }

    fun downloadAndInstall(url: String) {
        viewModelScope.launch {
            updater.downloadAndInstallApk(url)
        }
    }
}
