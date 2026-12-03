package com.scripturepath.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scripturepath.app.BuildConfig
import com.scripturepath.app.data.prefs.ThemeMode
import com.scripturepath.app.ui.components.MilestoneBadge
import com.scripturepath.app.ui.components.UpdateDialog
import com.scripturepath.app.viewmodel.MilestonesViewModel

@Composable
fun MilestonesScreen(
    viewModel: MilestonesViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val totalMinutes = state.totalSeconds / 60
    val context = LocalContext.current
    val repoUrl = "https://github.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}"
    val releasesUrl = "$repoUrl/releases"

    state.updateResult?.let { result ->
        UpdateDialog(
            result = result,
            onDismiss = viewModel::dismissUpdateResult,
            onDownloadAndInstall = viewModel::downloadAndInstall
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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

        // Daily Goal Setting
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Reminder (7:00 PM)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Switch(
                            checked = state.settings.reminderEnabled,
                            onCheckedChange = viewModel::setReminderEnabled
                        )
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
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = viewModel::checkForUpdates,
                        enabled = !state.isCheckingUpdate,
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
                        text = "ScripturePath bridges authentic, unedited Bible chapters (Genesis to Revelation) with ultra-simple character stories anyone can understand—complete with daily reading goals, a live timer, offline chapter caching, and automatic GitHub Releases updates.",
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
