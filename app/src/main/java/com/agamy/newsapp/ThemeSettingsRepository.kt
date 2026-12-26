package com.agamy.newsapp

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


private val Context.dataStore by preferencesDataStore(
    name = "settings"
)


interface ThemeSettingsRepository {
    val darkMode: Flow<Boolean>
    suspend fun setDarkMode(enabled: Boolean)
}

@Singleton
class DataStoreThemeSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : ThemeSettingsRepository {

    private val darkModeKey = booleanPreferencesKey("dark_mode")

    override val darkMode: Flow<Boolean> =
        context.dataStore.data.map { preferences ->
            preferences[darkModeKey] ?: false
        }

    override suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[darkModeKey] = enabled
        }
    }
}
