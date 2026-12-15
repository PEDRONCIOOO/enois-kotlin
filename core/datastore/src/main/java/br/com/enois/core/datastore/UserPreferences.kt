package br.com.enois.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val THEME_COLLECTION = stringPreferencesKey("theme_collection")
    }

    val isDarkTheme: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME]
    }

    val themeCollection: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_COLLECTION]
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setThemeCollection(id: String) {
        context.dataStore.edit { it[Keys.THEME_COLLECTION] = id }
    }
}
