package com.budgetflow.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.budgetflow.app.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val monthlyBudgetCents: Long = 150_000, // 1 500 € par défaut
    val currency: String = "EUR",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val BUDGET = longPreferencesKey("monthly_budget_cents")
        val CURRENCY = stringPreferencesKey("currency")
        val THEME = stringPreferencesKey("theme_mode")
        val NOTIFS = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val ALERT_MONTH = stringPreferencesKey("alert_month")
        val ALERT_LEVEL = intPreferencesKey("alert_level")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            monthlyBudgetCents = p[Keys.BUDGET] ?: 150_000L,
            currency = p[Keys.CURRENCY] ?: "EUR",
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            notificationsEnabled = p[Keys.NOTIFS] ?: true,
            language = p[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.SYSTEM,
        )
    }

    suspend fun current(): Settings = settings.first()

    suspend fun setBudget(cents: Long) = context.dataStore.edit { it[Keys.BUDGET] = cents }
    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME] = mode.name }
    suspend fun setNotifications(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIFS] = enabled }
    suspend fun setLanguage(language: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = language.name }

    /** Dernier palier d'alerte (0, 50, 75, 100) déjà notifié pour le mois donné ("2026-12"). */
    suspend fun lastAlertLevel(monthKey: String): Int {
        val p = context.dataStore.data.first()
        return if (p[Keys.ALERT_MONTH] == monthKey) p[Keys.ALERT_LEVEL] ?: 0 else 0
    }

    suspend fun setAlertLevel(monthKey: String, level: Int) = context.dataStore.edit {
        it[Keys.ALERT_MONTH] = monthKey
        it[Keys.ALERT_LEVEL] = level
    }
}
