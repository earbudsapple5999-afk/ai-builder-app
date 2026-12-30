package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aiBuilderDataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_builder_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REQUIRE_APPROVAL_BEFORE_PATCH = booleanPreferencesKey("require_approval_patch")
        val BIOMETRIC_LOCK_PLACEHOLDER = booleanPreferencesKey("biometric_lock_pref")
        val TELEMETRY_OPT_IN = booleanPreferencesKey("telemetry_opt_in")
    }

    val themeMode: Flow<ThemeMode> = context.aiBuilderDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.DARK)
    }

    val notificationsEnabled: Flow<Boolean> = context.aiBuilderDataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    val requireApprovalBeforePatch: Flow<Boolean> = context.aiBuilderDataStore.data.map { prefs ->
        prefs[Keys.REQUIRE_APPROVAL_BEFORE_PATCH] ?: true
    }

    val telemetryOptIn: Flow<Boolean> = context.aiBuilderDataStore.data.map { prefs ->
        prefs[Keys.TELEMETRY_OPT_IN] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.aiBuilderDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.aiBuilderDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setRequireApprovalBeforePatch(enabled: Boolean) {
        context.aiBuilderDataStore.edit { it[Keys.REQUIRE_APPROVAL_BEFORE_PATCH] = enabled }
    }

    suspend fun setTelemetryOptIn(enabled: Boolean) {
        context.aiBuilderDataStore.edit { it[Keys.TELEMETRY_OPT_IN] = enabled }
    }
}
