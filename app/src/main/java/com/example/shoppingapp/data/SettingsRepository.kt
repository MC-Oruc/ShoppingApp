package com.example.shoppingapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shoppingapp.localization.AppLanguage
import com.example.shoppingapp.ui.theme.SummaryCardDensity
import com.example.shoppingapp.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_prefs")

class SettingsRepository(
    private val dataStore: DataStore<Preferences>
    ) {

    private val themeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("app_language")
    private val summaryCardDensityKey = stringPreferencesKey("summary_card_density")
    private val scaleFollowSystemKey = booleanPreferencesKey("scale_follow_system")
    private val uiScaleFactorKey = floatPreferencesKey("ui_scale_factor")
    private val textScaleFactorKey = floatPreferencesKey("text_scale_factor")

    val themeFlow: Flow<ThemeMode> = dataStore.data.map { prefs ->
        prefs[themeKey]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }

    val languageFlow: Flow<AppLanguage> = dataStore.data.map { prefs ->
        prefs[languageKey]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.TURKISH
    }

    val summaryCardDensityFlow: Flow<SummaryCardDensity> = dataStore.data.map { prefs ->
        prefs[summaryCardDensityKey]
            ?.let { runCatching { SummaryCardDensity.valueOf(it) }.getOrNull() }
            ?: SummaryCardDensity.COMFORTABLE
    }

    /**
     * If true, the app follows OS scaling (default).
     * If false, [uiScaleFactorFlow] and [textScaleFactorFlow] are applied as multipliers.
     */
    val scaleFollowSystemFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[scaleFollowSystemKey] ?: true
    }

    /** Multiplier for dp-based UI sizing. Applied as Density.density = systemDensity * factor. */
    val uiScaleFactorFlow: Flow<Float> = dataStore.data.map { prefs ->
        prefs[uiScaleFactorKey] ?: 1f
    }

    /** Multiplier for sp-based text sizing. Applied as Density.fontScale = systemFontScale * factor. */
    val textScaleFactorFlow: Flow<Float> = dataStore.data.map { prefs ->
        prefs[textScaleFactorKey] ?: 1f
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[themeKey] = themeMode.name }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        dataStore.edit { it[languageKey] = language.name }
    }

    suspend fun saveSummaryCardDensity(density: SummaryCardDensity) {
        dataStore.edit { it[summaryCardDensityKey] = density.name }
    }

    suspend fun saveScaleFollowSystem(followSystem: Boolean) {
        dataStore.edit { it[scaleFollowSystemKey] = followSystem }
    }

    suspend fun saveUiScaleFactor(factor: Float) {
        dataStore.edit { it[uiScaleFactorKey] = factor }
    }

    suspend fun saveTextScaleFactor(factor: Float) {
        dataStore.edit { it[textScaleFactorKey] = factor }
    }
}
