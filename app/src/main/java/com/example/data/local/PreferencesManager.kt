package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.freeStudyDataStore: DataStore<Preferences> by preferencesDataStore(name = "free_study_prefs")

data class LocalUserSettings(
    val appearanceMode: String = "light",
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val language: String = "en",
    val whatsappPopupDismissed: Boolean = false,
    val searchHistory: List<String> = emptyList(),
    val localFavoriteIds: Set<String> = emptySet()
)

class PreferencesManager(context: Context) {
    private val dataStore = context.applicationContext.freeStudyDataStore

    private object Keys {
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val WHATSAPP_DISMISSED = booleanPreferencesKey("whatsapp_popup_dismissed")
        val SEARCH_HISTORY = stringSetPreferencesKey("search_history")
        val LOCAL_FAVORITES = stringSetPreferencesKey("local_favorite_ids")
    }

    val settingsFlow: Flow<LocalUserSettings> = dataStore.data.map { prefs ->
        LocalUserSettings(
            appearanceMode = prefs[Keys.APPEARANCE_MODE] ?: "light",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            language = prefs[Keys.LANGUAGE] ?: "en",
            whatsappPopupDismissed = prefs[Keys.WHATSAPP_DISMISSED] ?: false,
            searchHistory = (prefs[Keys.SEARCH_HISTORY] ?: emptySet()).toList(),
            localFavoriteIds = prefs[Keys.LOCAL_FAVORITES] ?: emptySet()
        )
    }

    suspend fun setAppearanceMode(mode: String) {
        dataStore.edit { it[Keys.APPEARANCE_MODE] = mode }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: String) {
        dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setWhatsAppPopupDismissed(dismissed: Boolean) {
        dataStore.edit { it[Keys.WHATSAPP_DISMISSED] = dismissed }
    }

    suspend fun addSearchQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        dataStore.edit { prefs ->
            val current = (prefs[Keys.SEARCH_HISTORY] ?: emptySet()).toMutableList()
            current.remove(cleaned)
            current.add(0, cleaned)
            prefs[Keys.SEARCH_HISTORY] = current.take(8).toSet()
        }
    }

    suspend fun removeSearchQuery(query: String) {
        dataStore.edit { prefs ->
            val current = (prefs[Keys.SEARCH_HISTORY] ?: emptySet()).toMutableSet()
            current.remove(query)
            prefs[Keys.SEARCH_HISTORY] = current
        }
    }

    suspend fun clearSearchHistory() {
        dataStore.edit { it.remove(Keys.SEARCH_HISTORY) }
    }

    suspend fun setLocalFavoriteIds(ids: Set<String>) {
        dataStore.edit { it[Keys.LOCAL_FAVORITES] = ids }
    }
}
