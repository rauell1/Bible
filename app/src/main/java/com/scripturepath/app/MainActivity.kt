package com.scripturepath.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.scripturepath.app.data.prefs.UserSettings
import com.scripturepath.app.ui.components.UpdateDialog
import com.scripturepath.app.ui.navigation.ScripturePathNavHost
import com.scripturepath.app.ui.theme.ScripturePathTheme
import com.scripturepath.app.updater.GitHubReleaseUpdater
import com.scripturepath.app.updater.UpdateCheckResult
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ScripturePathApp
        setContent {
            val settings by app.preferences.settingsFlow.collectAsState(initial = UserSettings())
            val updater = remember { GitHubReleaseUpdater(app) }
            val scope = rememberCoroutineScope()
            var startupUpdate by remember { mutableStateOf<UpdateCheckResult.UpdateAvailable?>(null) }

            LaunchedEffect(Unit) {
                val result = updater.checkForUpdate()
                if (result is UpdateCheckResult.UpdateAvailable) {
                    startupUpdate = result
                }
            }

            ScripturePathTheme(
                themeMode = settings.themeMode,
                fontScale = settings.fontScale
            ) {
                ScripturePathNavHost()

                startupUpdate?.let { available ->
                    UpdateDialog(
                        result = available,
                        onDismiss = { startupUpdate = null },
                        onDownloadAndInstall = { url ->
                            scope.launch { updater.downloadAndInstallApk(url) }
                        }
                    )
                }
            }
        }
    }
}
