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
    val totalHeroes: Int = 40,
    val cachedChapters: Int = 0,
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val isCheckingUpdate: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val updateResult: UpdateCheckResult? = null,
    val offlineSyncProgress: Pair<Int, Int>? = null,
    val snackbarMessage: String? = null
)

class MilestonesViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository
    private val prefs = app.preferences
    private val updater = GitHubReleaseUpdater(application)

    private val isCheckingUpdate = MutableStateFlow(false)
    private val isDownloadingUpdate = MutableStateFlow(false)
    private val updateResult = MutableStateFlow<UpdateCheckResult?>(null)
    private val offlineSyncProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private val coreStatsFlow = combine(
        prefs.settingsFlow,
        repo.observeTodaySeconds(),
        repo.observeTotalSeconds(),
        repo.observeCompletedCount(),
        repo.observeTotalCount()
    ) { settings, todaySec, totalSec, completed, total ->
        CoreStats(settings, todaySec, totalSec, completed, total)
    }

    private val extrasFlow = combine(
        repo.observeCachedChapterCount(),
        repo.observeBookmarks(),
        isCheckingUpdate,
        isDownloadingUpdate,
        updateResult
    ) { cached, bookmarks, checking, downloading, update ->
        ExtraState(cached, bookmarks, checking, downloading, update)
    }

    val uiState: StateFlow<MilestonesUiState> = combine(
        coreStatsFlow,
        extrasFlow,
        offlineSyncProgress,
        snackbarMessage
    ) { core, extra, syncProgress, message ->
        MilestonesUiState(
            settings = core.settings,
            todaySeconds = core.todaySec,
            totalSeconds = core.totalSec,
            completedHeroes = core.completed,
            totalHeroes = core.total.coerceAtLeast(1),
            cachedChapters = extra.cached,
            bookmarks = extra.bookmarks,
            isCheckingUpdate = extra.checking,
            isDownloadingUpdate = extra.downloading,
            updateResult = extra.update,
            offlineSyncProgress = syncProgress,
            snackbarMessage = message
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
                snackbarMessage.value = "Daily reminder scheduled"
            } else {
                DailyReminderWorker.cancel(app)
                snackbarMessage.value = "Daily reminder turned off"
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setReminderTime(hour, minute)
            if (uiState.value.settings.reminderEnabled) {
                DailyReminderWorker.schedule(app, hour, minute)
            }
            snackbarMessage.value = "Reminder time updated"
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repo.deleteBookmark(id)
            snackbarMessage.value = "Bookmark removed"
        }
    }

    fun downloadAllOfflineChapters() {
        if (offlineSyncProgress.value != null) return
        viewModelScope.launch {
            offlineSyncProgress.value = 0 to uiState.value.totalHeroes
            val (succeeded, total) = repo.cacheAllHeroChapters { done, all ->
                offlineSyncProgress.value = done to all
            }
            offlineSyncProgress.value = null
            snackbarMessage.value = if (succeeded == total) {
                "All $total hero chapters saved for offline reading!"
            } else {
                "Saved $succeeded of $total chapters offline. Connect to Wi-Fi and retry for the rest."
            }
        }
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
        if (isDownloadingUpdate.value) return
        viewModelScope.launch {
            isDownloadingUpdate.value = true
            snackbarMessage.value = "Downloading update APK..."
            val result = updater.downloadAndInstallApk(url)
            isDownloadingUpdate.value = false
            result.onFailure { err ->
                snackbarMessage.value = "Update download failed: ${err.localizedMessage ?: "Check connection"}"
            }
        }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    private data class CoreStats(
        val settings: UserSettings,
        val todaySec: Int,
        val totalSec: Int,
        val completed: Int,
        val total: Int
    )

    private data class ExtraState(
        val cached: Int,
        val bookmarks: List<BookmarkEntity>,
        val checking: Boolean,
        val downloading: Boolean,
        val update: UpdateCheckResult?
    )
}
