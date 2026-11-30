package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "fridge_elf_settings")

enum class ThemeMode(val label: String) {
    SYSTEM("跟隨系統"),
    LIGHT("淺色晨霧"),
    DARK("深色靜夜")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val expiringThresholdDays: Int = 3,
    val customGeminiApiKey: String = "",
    val spiritBondPoints: Int = 0
) {
    val effectiveGeminiApiKey: String
        get() {
            if (customGeminiApiKey.isNotBlank()) return customGeminiApiKey.trim()
            val buildKey = runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault("")
            return if (buildKey.isNotBlank() && buildKey != "MY_GEMINI_API_KEY") buildKey.trim() else ""
        }

    val hasGeminiApiKey: Boolean get() = effectiveGeminiApiKey.isNotBlank()

    val spiritLevel: Int
        get() = when {
            spiritBondPoints >= 120 -> 5
            spiritBondPoints >= 70 -> 4
            spiritBondPoints >= 35 -> 3
            spiritBondPoints >= 12 -> 2
            else -> 1
        }

    val spiritTitle: String
        get() = when (spiritLevel) {
            5 -> "Lv.5 傳說惜食守護神"
            4 -> "Lv.4 暖心料理魔法師"
            3 -> "Lv.3 溫室保鮮小達人"
            2 -> "Lv.2 勤勞冷藏小管家"
            else -> "Lv.1 見習雪球精靈"
        }

    val nextLevelTarget: Int
        get() = when (spiritLevel) {
            1 -> 12
            2 -> 35
            3 -> 70
            4 -> 120
            else -> 120
        }
}

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val EXPIRING_THRESHOLD_DAYS = intPreferencesKey("expiring_threshold_days")
        val CUSTOM_GEMINI_API_KEY = stringPreferencesKey("custom_gemini_api_key")
        val SPIRIT_BOND_POINTS = intPreferencesKey("spirit_bond_points")
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val modeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val themeMode = runCatching { ThemeMode.valueOf(modeStr) }.getOrDefault(ThemeMode.SYSTEM)
            UserSettings(
                themeMode = themeMode,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                expiringThresholdDays = (prefs[Keys.EXPIRING_THRESHOLD_DAYS] ?: 3).coerceIn(1, 7),
                customGeminiApiKey = prefs[Keys.CUSTOM_GEMINI_API_KEY] ?: "",
                spiritBondPoints = (prefs[Keys.SPIRIT_BOND_POINTS] ?: 0).coerceAtLeast(0)
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setExpiringThresholdDays(days: Int) {
        dataStore.edit { it[Keys.EXPIRING_THRESHOLD_DAYS] = days.coerceIn(1, 7) }
    }

    suspend fun setCustomGeminiApiKey(apiKey: String) {
        dataStore.edit { it[Keys.CUSTOM_GEMINI_API_KEY] = apiKey.trim() }
    }

    suspend fun addSpiritBondPoints(delta: Int) {
        if (delta <= 0) return
        dataStore.edit { prefs ->
            val current = prefs[Keys.SPIRIT_BOND_POINTS] ?: 0
            prefs[Keys.SPIRIT_BOND_POINTS] = current + delta
        }
    }
}
