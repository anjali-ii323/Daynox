package com.example.daywell.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "daywell_preferences")

@Singleton
class DataStoreManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val KEY_REMINDER_MODE = stringPreferencesKey("reminder_mode")
        val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val LEGACY_KEY_USER_PASSWORD = stringPreferencesKey("user_password")
        val KEY_USER_UID = stringPreferencesKey("user_uid")
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_LAST_BACKUP = stringPreferencesKey("last_backup")
        val KEY_HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val KEY_USER_AVATAR = stringPreferencesKey("user_avatar")
        val KEY_WEEK_STARTS_ON = stringPreferencesKey("week_starts_on")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: isOnboardingCompletedSync
    }

    val isOnboardingCompletedSync: Boolean
        get() {
            val sp = context.getSharedPreferences("daynox_onboarding", Context.MODE_PRIVATE)
            return sp.getBoolean("onboarding_completed", false)
        }

    fun setOnboardingCompletedSync(completed: Boolean = true) {
        context.getSharedPreferences("daynox_onboarding", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("onboarding_completed", completed)
            .apply()
    }

    val userAvatar: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_USER_AVATAR] ?: ""
    }

    val weekStartsOn: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_WEEK_STARTS_ON] ?: "Monday"
    }

    val hapticEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_HAPTIC_ENABLED] ?: true
    }

    val reminderEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_REMINDER_ENABLED] ?: true
    }

    val reminderMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_REMINDER_MODE] ?: "3_TIMES"
    }

    val reminderHour: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_REMINDER_HOUR] ?: 20 // Default 8:00 PM
    }

    val reminderMinute: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_REMINDER_MINUTE] ?: 0
    }

    val userName: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_USER_EMAIL] ?: ""
    }

    val userUid: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_USER_UID] ?: ""
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_IS_LOGGED_IN] ?: false
    }

    val lastBackup: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_LAST_BACKUP] ?: "Active"
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setReminderMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[KEY_REMINDER_MODE] = mode
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_REMINDER_HOUR] = hour
            preferences[KEY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_HAPTIC_ENABLED] = enabled
        }
    }

    suspend fun saveUserProfile(name: String, email: String, uid: String = "") {
        dataStore.edit { preferences ->
            val trimmedName = name.trim()
            if (trimmedName.isNotEmpty()) {
                preferences[KEY_USER_NAME] = trimmedName
            }
            val trimmedEmail = email.trim()
            if (trimmedEmail.isNotEmpty()) {
                preferences[KEY_USER_EMAIL] = trimmedEmail
            }
            if (uid.isNotEmpty()) {
                preferences[KEY_USER_UID] = uid
            }
            preferences.remove(LEGACY_KEY_USER_PASSWORD)
            preferences[KEY_IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences[KEY_USER_UID] = ""
            preferences.remove(LEGACY_KEY_USER_PASSWORD)
        }
    }

    suspend fun clearAccountData() {
        dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences[KEY_USER_UID] = ""
            preferences[KEY_USER_NAME] = ""
            preferences[KEY_USER_EMAIL] = ""
            preferences[KEY_USER_AVATAR] = ""
            preferences[KEY_LAST_BACKUP] = "Active"
            preferences[KEY_REMINDER_ENABLED] = false
            preferences.remove(LEGACY_KEY_USER_PASSWORD)
        }
    }

    suspend fun updateBackupStatus(status: String) {
        dataStore.edit { preferences ->
            preferences[KEY_LAST_BACKUP] = status
        }
    }

    suspend fun setUserAvatar(avatar: String) {
        dataStore.edit { preferences ->
            preferences[KEY_USER_AVATAR] = avatar
        }
    }

    suspend fun setWeekStartsOn(weekStartsOn: String) {
        dataStore.edit { preferences ->
            preferences[KEY_WEEK_STARTS_ON] = weekStartsOn
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        setOnboardingCompletedSync(completed)
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }
}
