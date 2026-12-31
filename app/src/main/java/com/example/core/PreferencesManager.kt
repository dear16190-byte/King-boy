package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sheerazDataStore: DataStore<Preferences> by preferencesDataStore(name = "sheeraz_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.EN,
    val notificationsEnabled: Boolean = true,
    val privacyAutoDeletePhotos: Boolean = false,
    val downloadsCount: Int = 0,
    val recentProductIds: List<String> = emptyList()
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val AUTO_DELETE_PHOTOS = booleanPreferencesKey("auto_delete_photos")
        val DOWNLOADS_COUNT = intPreferencesKey("downloads_count")
        val RECENT_IDS = stringPreferencesKey("recent_product_ids")
    }

    val preferencesFlow: Flow<UserPreferences> = context.sheerazDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.key),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            privacyAutoDeletePhotos = prefs[Keys.AUTO_DELETE_PHOTOS] ?: false,
            downloadsCount = prefs[Keys.DOWNLOADS_COUNT] ?: 0,
            recentProductIds = prefs[Keys.RECENT_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                .orEmpty()
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.sheerazDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sheerazDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.sheerazDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setAutoDeletePhotos(enabled: Boolean) {
        context.sheerazDataStore.edit { it[Keys.AUTO_DELETE_PHOTOS] = enabled }
    }

    suspend fun incrementDownloads() {
        context.sheerazDataStore.edit { prefs ->
            prefs[Keys.DOWNLOADS_COUNT] = (prefs[Keys.DOWNLOADS_COUNT] ?: 0) + 1
        }
    }

    suspend fun addRecentProduct(productId: String) {
        if (productId.isBlank()) return
        context.sheerazDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_IDS]?.split(",")?.filter { it.isNotBlank() }.orEmpty()
            val updated = (listOf(productId) + current.filterNot { it == productId }).take(10)
            prefs[Keys.RECENT_IDS] = updated.joinToString(",")
        }
    }
}
