package com.scripturepath.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.scripturepath.app.BuildConfig
import com.scripturepath.app.data.learning.ReadingPlansCatalog
import com.scripturepath.app.data.prefs.ThemeMode
import com.scripturepath.app.ui.components.MilestoneBadge
import com.scripturepath.app.ui.components.UpdateDialog
import com.scripturepath.app.ui.components.WeeklyReadingChartCard
import com.scripturepath.app.viewmodel.MilestonesViewModel
import java.util.Locale

@Composable
fun MilestonesScreen(
    viewModel: MilestonesViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val totalMinutes = state.totalSeconds / 60
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val repoUrl = "https://github.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}"
    val releasesUrl = "$repoUrl/releases"

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setReminderEnabled(granted)
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(uri)
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(uri)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    state.updateResult?.let { result ->
        UpdateDialog(
            result = result,
            onDismiss = viewModel::dismissUpdateResult,
            onDownloadAndInstall = viewModel::downloadAndInstall
        )
    }

    val formattedReminderTime = remember(state.settings.reminderHour, state.settings.reminderMinute) {
        val h24 = state.settings.reminderHour
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        String.format(Locale.US, "%d:%02d %s", h12, state.settings.reminderMinute, amPm)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Milestones & Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Stats Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MilestoneBadge(
                            title = "${state.completedHeroes}/${state.totalHeroes}",
                            subtitle = "Heroes Read",
                            unlocked = state.completedHeroes >= 1,
                            modifier = Modifier.weight(1f)
                        )
                        MilestoneBadge(
                            title = "${state.masteredHeroes}/${state.totalHeroes}",
                            subtitle = "Quizzes Mastered",
                            unlocked = state.masteredHeroes >= 1,
                            modifier = Modifier.weight(1f)
                        )
                        MilestoneBadge(
                            title = "${state.memorizedVerses}/${state.totalHeroes}",
                            subtitle = "Verses Learned",
                            unlocked = state.memorizedVerses >= 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MilestoneBadge(
                            title = "${totalMinutes}m",
                            subtitle = "Total Time",
                            unlocked = totalMinutes >= 10,
                            modifier = Modifier.weight(1f)
                        )
                        MilestoneBadge(
                            title = "${state.cachedChapters}",
                            subtitle = "Offline Ch.",
                            unlocked = state.cachedChapters >= 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Last 7 Days Animated Bar Chart
            if (state.weeklyReadingBars.isNotEmpty()) {
                item {
                    WeeklyReadingChartCard(
                        bars = state.weeklyReadingBars,
                        dailyGoalMinutes = state.settings.dailyGoalMinutes
                    )
                }
            }

            // Biblical Era Mastery Progress
            if (state.eraProgress.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Bible Era Mastery (Genesis to Revelation)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            state.eraProgress.forEach { era ->
                                val ratio = if (era.totalCount > 0) {
                                    era.completedCount.toFloat() / era.totalCount.toFloat()
                                } else {
                                    0f
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = era.eraName,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "${era.completedCount}/${era.totalCount} read • ${era.masteredCount} mastered",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Goal & Reminder Settings
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Daily Reading Goal: ${state.settings.dailyGoalMinutes} minutes",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Slider(
                            value = state.settings.dailyGoalMinutes.toFloat(),
                            onValueChange = { viewModel.setDailyGoalMinutes(it.toInt()) },
                            valueRange = 5f..60f,
                            steps = 10
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Text Size",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Slider(
                            value = state.settings.fontScale,
                            onValueChange = { viewModel.setFontScale(it) },
                            valueRange = 0.85f..1.4f
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Reading Theme",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Unedited Bible Translation",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReadingPlansCatalog.translations.forEach { trans ->
                                FilterChip(
                                    selected = state.settings.bibleTranslation.equals(trans.code, ignoreCase = true),
                                    onClick = { viewModel.setBibleTranslation(trans.code) },
                                    label = { Text(trans.shortLabel) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Read-Aloud Audio Speed",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.8f to "0.8x", 1.0f to "1.0x", 1.25f to "1.25x").forEach { (rate, label) ->
                                FilterChip(
                                    selected = kotlin.math.abs(state.settings.ttsSpeechRate - rate) < 0.05f,
                                    onClick = { viewModel.setTtsSpeechRate(rate) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Daily Reminder ($formattedReminderTime)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TextButton(
                                    onClick = {
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                viewModel.setReminderTime(hourOfDay, minute)
                                            },
                                            state.settings.reminderHour,
                                            state.settings.reminderMinute,
                                            false
                                        ).show()
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Change reminder time")
                                }
                            }
                            Switch(
                                checked = state.settings.reminderEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            viewModel.setReminderEnabled(true)
                                        } else {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        viewModel.setReminderEnabled(enable)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Offline Scripture Pack
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Offline Bible Pack",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Download all ${state.totalHeroes} hero Bible chapters now so you can read completely offline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val sync = state.offlineSyncProgress
                        if (sync != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (sync.second > 0) sync.first.toFloat() / sync.second.toFloat() else 0f
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Caching chapter ${sync.first} of ${sync.second}...",
                                style = MaterialTheme.typography.labelMedium
                            )
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = viewModel::downloadAllOfflineChapters,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save All Hero Chapters Offline")
                            }
                        }
                    }
                }
            }

            // App Updates (GitHub Releases)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "App Updates",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Current version: v${BuildConfig.VERSION_NAME} • Updates via GitHub Releases",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.isDownloadingUpdate) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Downloading APK from GitHub Releases...",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = viewModel::checkForUpdates,
                            enabled = !state.isCheckingUpdate && !state.isDownloadingUpdate,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.height(18.dp).width(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check for Updates")
                            }
                        }
                    }
                }
            }

            // About ScripturePath
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "About ScripturePath",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ScripturePath bridges authentic, unedited Bible chapters (Genesis to Revelation) with elaborate, easy-to-read character stories anyone can understand, complete with daily reading goals, a live timer, read-aloud audio, offline chapter caching, and automatic GitHub Releases updates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Version v${BuildConfig.VERSION_NAME} • Scripture: World English Bible (WEB) • Offline-first",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releasesUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("View Releases on GitHub")
                        }
                    }
                }
            }

            // Backup, Restore & Export Study Journal
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { createBackupLauncher.launch("scripturepath-backup.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Backup")
                        }
                        OutlinedButton(
                            onClick = { openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Restore Backup")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val exportText = viewModel.buildStudyJournalExportText()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "My ScripturePath Study Journal")
                                putExtra(Intent.EXTRA_TEXT, exportText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export Study Journal"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export & Share Study Journal")
                    }
                }
            }

            // My Reflection Journal
            if (state.journalEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "My Reflection Journal",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(state.journalEntries, key = { "journal_${it.characterId}" }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${entry.heroName} (${entry.bookAndChapter})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.note,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Saved Bookmarks
            if (state.bookmarks.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Verses",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(state.bookmarks, key = { it.id }) { bm ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bm.reference,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = bm.verseText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            IconButton(onClick = { viewModel.deleteBookmark(bm.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove bookmark")
                            }
                        }
                    }
                }
            }
        }
    }
}
