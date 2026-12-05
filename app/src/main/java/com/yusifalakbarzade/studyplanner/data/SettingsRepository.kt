package com.yusifalakbarzade.studyplanner.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "study_planner_settings",
)

@Immutable
data class PlannerSettings(
    val isDarkMode: Boolean? = null,
    val isDynamicColor: Boolean = true,
    val isReminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
)

class SettingsRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    private val dataStore = context.applicationContext.settingsDataStore

    val settingsFlow: Flow<PlannerSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            PlannerSettings(
                isDarkMode = preferences[IS_DARK_MODE],
                isDynamicColor = preferences[IS_DYNAMIC_COLOR] ?: true,
                isReminderEnabled = preferences[IS_REMINDER_ENABLED] ?: false,
                reminderHour = preferences[REMINDER_HOUR] ?: 20,
                reminderMinute = preferences[REMINDER_MINUTE] ?: 0,
            )
        }
        .flowOn(ioDispatcher)

    suspend fun getReminderSettings(): Triple<Boolean, Int, Int> = withContext(ioDispatcher) {
        val preferences = dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .first()
        Triple(
            preferences[IS_REMINDER_ENABLED] ?: false,
            preferences[REMINDER_HOUR] ?: 20,
            preferences[REMINDER_MINUTE] ?: 0,
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences[IS_DARK_MODE] = enabled
            }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences[IS_DYNAMIC_COLOR] = enabled
            }
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences[IS_REMINDER_ENABLED] = enabled
            }
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences[REMINDER_HOUR] = hour
                preferences[REMINDER_MINUTE] = minute
            }
        }
    }

    suspend fun hasSeededStarterItems(): Boolean = withContext(ioDispatcher) {
        val preferences = dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .first()
        preferences[HAS_SEEDED_STARTER_ITEMS] ?: false
    }

    suspend fun markStarterItemsSeeded() {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences[HAS_SEEDED_STARTER_ITEMS] = true
            }
        }
    }

    private companion object {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val IS_DYNAMIC_COLOR = booleanPreferencesKey("is_dynamic_color")
        val HAS_SEEDED_STARTER_ITEMS = booleanPreferencesKey("has_seeded_starter_items")
        val IS_REMINDER_ENABLED = booleanPreferencesKey("is_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }
}
