package com.scripturepath.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.backup.JourneyBackupManager
import com.scripturepath.app.data.db.BookmarkEntity
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.db.DailySecondsRow
import com.scripturepath.app.data.db.HeroLearningEntity
import com.scripturepath.app.data.prefs.ThemeMode
import com.scripturepath.app.data.prefs.UserSettings
import com.scripturepath.app.ui.components.DailyMinutesBar
import com.scripturepath.app.updater.GitHubReleaseUpdater
import com.scripturepath.app.updater.UpdateCheckResult
import com.scripturepath.app.worker.DailyReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class EraProgressItem(
    val eraName: String,
    val completedCount: Int,
    val masteredCount: Int,
    val totalCount: Int
)

data class JournalEntryItem(
    val characterId: Int,
    val heroName: String,
    val bookAndChapter: String,
    val note: String
)

data class MilestonesUiState(
    val settings: UserSettings = UserSettings(),
    val todaySeconds: Int = 0,
    val totalSeconds: Int = 0,
    val completedHeroes: Int = 0,
    val masteredHeroes: Int = 0,
    val memorizedVerses: Int = 0,
    val totalHeroes: Int = 40,
    val cachedChapters: Int = 0,
    val weeklyReadingBars: List<DailyMinutesBar> = emptyList(),
    val eraProgress: List<EraProgressItem> = emptyList(),
    val journalEntries: List<JournalEntryItem> = emptyList(),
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
        repo.observeAllCharacters(),
        repo.observeAllHeroLearning()
    ) { settings, todaySec, totalSec, heroes, learningList ->
        CoreStats(settings, todaySec, totalSec, heroes, learningList)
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
        repo.observeDailySecondsLast7Days(),
        offlineSyncProgress,
        snackbarMessage
    ) { core, extra, dailyRows, syncProgress, message ->
        val learningById = core.learningList.associateBy { it.characterId }
        val completed = core.heroes.count { it.isCompleted }
        val mastered = core.learningList.count { it.isQuizMastered }
        val memorized = core.learningList.count { it.isVerseMemorized }
        val weeklyBars = buildWeeklyBars(dailyRows)

        val eras = core.heroes
            .groupBy { it.era }
            .map { (era, list) ->
                EraProgressItem(
                    eraName = era,
                    completedCount = list.count { it.isCompleted },
                    masteredCount = list.count { learningById[it.id]?.isQuizMastered == true },
                    totalCount = list.size
                )
            }

        val journal = core.heroes.mapNotNull { hero ->
            val note = learningById[hero.id]?.reflectionNote.orEmpty().trim()
            if (note.isNotEmpty()) {
                JournalEntryItem(
                    characterId = hero.id,
                    heroName = hero.name,
                    bookAndChapter = hero.bookAndChapter,
                    note = note
                )
            } else {
                null
            }
        }

        MilestonesUiState(
            settings = core.settings,
            todaySeconds = core.todaySec,
            totalSeconds = core.totalSec,
            completedHeroes = completed,
            masteredHeroes = mastered,
            memorizedVerses = memorized,
            totalHeroes = core.heroes.size.coerceAtLeast(1),
            cachedChapters = extra.cached,
            weeklyReadingBars = weeklyBars,
            eraProgress = eras,
            journalEntries = journal,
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

    fun setBibleTranslation(code: String) {
        viewModelScope.launch {
            prefs.setBibleTranslation(code)
            snackbarMessage.value = "Bible translation updated to ${code.uppercase()}"
        }
    }

    fun setTtsSpeechRate(rate: Float) {
        viewModelScope.launch {
            prefs.setTtsSpeechRate(rate)
            snackbarMessage.value = "Read-aloud speed set to ${rate}x"
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val payloadJson = JourneyBackupManager.exportToJson(app.database)
                app.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payloadJson.toByteArray(Charsets.UTF_8))
                } ?: error("Could not open backup destination")
            }.onSuccess {
                snackbarMessage.value = "Full backup saved successfully!"
            }.onFailure { err ->
                snackbarMessage.value = "Backup failed: ${err.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read backup file")
                JourneyBackupManager.importFromJson(app.database, raw).getOrThrow()
            }.onSuccess { summary ->
                snackbarMessage.value = summary
            }.onFailure { err ->
                snackbarMessage.value = "Restore failed: ${err.localizedMessage ?: "Invalid backup file"}"
            }
        }
    }

    fun buildStudyJournalExportText(): String {
        val state = uiState.value
        val sb = StringBuilder()
        sb.appendLine("ScripturePath Study Journal")
        sb.appendLine("===========================")
        sb.appendLine("Heroes Read: ${state.completedHeroes}/${state.totalHeroes}")
        sb.appendLine("Quizzes Mastered: ${state.masteredHeroes}/${state.totalHeroes}")
        sb.appendLine("Memory Verses Learned: ${state.memorizedVerses}/${state.totalHeroes}")
        sb.appendLine("Total Reading Time: ${state.totalSeconds / 60} minutes")
        sb.appendLine()
        if (state.journalEntries.isNotEmpty()) {
            sb.appendLine("MY REFLECTIONS")
            sb.appendLine("--------------")
            state.journalEntries.forEach { entry ->
                sb.appendLine("${entry.heroName} (${entry.bookAndChapter}):")
                sb.appendLine(entry.note)
                sb.appendLine()
            }
        }
        if (state.bookmarks.isNotEmpty()) {
            sb.appendLine("SAVED VERSES")
            sb.appendLine("------------")
            state.bookmarks.forEach { bm ->
                sb.appendLine("${bm.reference}: \"${bm.verseText}\"")
            }
            sb.appendLine()
        }
        sb.appendLine("Exported from ScripturePath")
        return sb.toString()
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

    private fun buildWeeklyBars(rows: List<DailySecondsRow>): List<DailyMinutesBar> {
        val byDate = rows.associate { it.dateIso to it.totalSeconds }
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFormat = SimpleDateFormat("EEE", Locale.US)
        return (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val iso = isoFormat.format(cal.time)
            val secs = byDate[iso] ?: 0
            DailyMinutesBar(
                dayLabel = if (daysAgo == 0) "Today" else dayFormat.format(cal.time),
                minutes = (secs + 29) / 60
            )
        }
    }

    private data class CoreStats(
        val settings: UserSettings,
        val todaySec: Int,
        val totalSec: Int,
        val heroes: List<CharacterEntity>,
        val learningList: List<HeroLearningEntity>
    )

    private data class ExtraState(
        val cached: Int,
        val bookmarks: List<BookmarkEntity>,
        val checking: Boolean,
        val downloading: Boolean,
        val update: UpdateCheckResult?
    )
}
