package com.example.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object AppPreferences {

    private val KEY_THEME_SELECTED = booleanPreferencesKey("theme_selected")
    private val KEY_IS_REGISTERED = booleanPreferencesKey("is_registered")
    private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")

    fun isThemeSelected(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[KEY_THEME_SELECTED] ?: false }

    fun isRegistered(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[KEY_IS_REGISTERED] ?: false }

    suspend fun setThemeSelectionDone(context: Context) {
        context.dataStore.edit { it[KEY_THEME_SELECTED] = true }
    }

    suspend fun setRegistered(context: Context) {
        context.dataStore.edit { it[KEY_IS_REGISTERED] = true }
    }

    // 🔥 FIXED: Logout ONLY clears registration, keeps theme status
    suspend fun logout(context: Context) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_REGISTERED] = false
        }
    }

    fun isDarkMode(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[KEY_DARK_MODE] ?: false }

    suspend fun setDarkMode(context: Context, isDark: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = isDark }
    }

    private val KEY_USER_EMAIL = stringPreferencesKey("user_email")

    fun getUserEmail(context: Context): Flow<String> =
        context.dataStore.data.map { it[KEY_USER_EMAIL] ?: "no-email@example.com" }

    suspend fun setUserEmail(context: Context, email: String) {
        context.dataStore.edit { it[KEY_USER_EMAIL] = email }
    }
}