package com.scripturepath.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.scripturepath.app.data.prefs.UserSettings
import com.scripturepath.app.ui.navigation.ScripturePathNavHost
import com.scripturepath.app.ui.theme.ScripturePathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ScripturePathApp
        setContent {
            val settings by app.preferences.settingsFlow.collectAsState(initial = UserSettings())
            ScripturePathTheme(
                themeMode = settings.themeMode,
                fontScale = settings.fontScale
            ) {
                ScripturePathNavHost()
            }
        }
    }
}
