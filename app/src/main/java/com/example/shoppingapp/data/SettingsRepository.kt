package com.example.shoppingapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shoppingapp.ui.strings.AppLanguage
import com.example.shoppingapp.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_prefs")

class SettingsRepository(
    private val dataStore: DataStore<Preferences>
    ) {

    private val themeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("app_language")

    val themeFlow: Flow<ThemeMode> = dataStore.data.map { prefs ->
        prefs[themeKey]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }

    val languageFlow: Flow<AppLanguage> = dataStore.data.map { prefs ->
        prefs[languageKey]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.TURKISH
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[themeKey] = themeMode.name }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        dataStore.edit { it[languageKey] = language.name }
    }
}
