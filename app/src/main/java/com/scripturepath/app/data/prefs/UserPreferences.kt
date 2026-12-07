package com.scripturepath.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scripturepath_prefs")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class UserSettings(
    val dailyGoalMinutes: Int = 10,
    val fontScale: Float = 1.0f,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val bibleTranslation: String = "web",
    val activePlanId: String = "genesis_to_revelation",
    val ttsSpeechRate: Float = 1.0f
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val BIBLE_TRANSLATION = stringPreferencesKey("bible_translation")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        UserSettings(
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 10,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            themeMode = themeMode,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 19,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            bibleTranslation = prefs[Keys.BIBLE_TRANSLATION] ?: "web",
            activePlanId = prefs[Keys.ACTIVE_PLAN_ID] ?: "genesis_to_revelation",
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 1.0f
        )
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(1, 120) }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.5f) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setBibleTranslation(code: String) {
        val normalized = code.lowercase().takeIf { it in setOf("web", "bbe", "kjv") } ?: "web"
        context.dataStore.edit { it[Keys.BIBLE_TRANSLATION] = normalized }
    }

    suspend fun setActivePlanId(planId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PLAN_ID] = planId }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.75f, 1.5f) }
    }
}
