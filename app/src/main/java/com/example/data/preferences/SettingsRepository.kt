package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taka_track_settings")

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currency: CurrencyOption = SupportedCurrencies.BDT,
    val monthlyBudget: Double? = null
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = ThemeMode.fromString(prefs[Keys.THEME_MODE]),
            currency = SupportedCurrencies.fromCode(prefs[Keys.CURRENCY_CODE]),
            monthlyBudget = prefs[Keys.MONTHLY_BUDGET]?.takeIf { it > 0.0 }
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = SupportedCurrencies.fromCode(code).code
        }
    }

    suspend fun setMonthlyBudget(amount: Double?) {
        context.dataStore.edit { prefs ->
            if (amount == null || amount <= 0.0) {
                prefs.remove(Keys.MONTHLY_BUDGET)
            } else {
                prefs[Keys.MONTHLY_BUDGET] = amount
            }
        }
    }
}
