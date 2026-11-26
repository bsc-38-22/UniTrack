package com.example.unitrack.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserSettings(
    val hasCompletedOnboarding: Boolean = false,
    val isDarkTheme: Boolean = true,
    val userName: String = "Alex",
    val course: String = "B.Sc. Computer Science",
    val yearOfStudy: String = "Year 2",
    val dailyGoalHours: Int = 3,
    val bestStudyTime: String = "Evening",
    val targetWeeklyHours: Float = 25.0f,
    val areRemindersEnabled: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {
    companion object {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val USER_NAME = stringPreferencesKey("user_name")
        val COURSE = stringPreferencesKey("course")
        val YEAR_OF_STUDY = stringPreferencesKey("year_of_study")
        val DAILY_GOAL_HOURS = intPreferencesKey("daily_goal_hours")
        val BEST_STUDY_TIME = stringPreferencesKey("best_study_time")
        val TARGET_WEEKLY_HOURS = floatPreferencesKey("target_weekly_hours")
        val ARE_REMINDERS_ENABLED = booleanPreferencesKey("are_reminders_enabled")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            hasCompletedOnboarding = prefs[HAS_COMPLETED_ONBOARDING] ?: false,
            isDarkTheme = prefs[IS_DARK_THEME] ?: true,
            userName = prefs[USER_NAME] ?: "Alex",
            course = prefs[COURSE] ?: "B.Sc. Computer Science",
            yearOfStudy = prefs[YEAR_OF_STUDY] ?: "Year 2",
            dailyGoalHours = prefs[DAILY_GOAL_HOURS] ?: 3,
            bestStudyTime = prefs[BEST_STUDY_TIME] ?: "Evening",
            targetWeeklyHours = prefs[TARGET_WEEKLY_HOURS] ?: 25.0f,
            areRemindersEnabled = prefs[ARE_REMINDERS_ENABLED] ?: false
        )
    }

    suspend fun updateHasCompletedOnboarding(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    suspend fun updateIsDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_DARK_THEME] = isDark
        }
    }

    suspend fun updateProfile(name: String, courseStr: String, yearStr: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[COURSE] = courseStr
            prefs[YEAR_OF_STUDY] = yearStr
        }
    }

    suspend fun updateHabits(dailyHours: Int, bestTime: String) {
        context.dataStore.edit { prefs ->
            prefs[DAILY_GOAL_HOURS] = dailyHours
            prefs[BEST_STUDY_TIME] = bestTime
        }
    }

    suspend fun updateTargetWeeklyHours(hours: Float) {
        context.dataStore.edit { prefs ->
            prefs[TARGET_WEEKLY_HOURS] = hours
        }
    }

    suspend fun updateRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ARE_REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun saveAllSettings(
        hasCompleted: Boolean,
        isDark: Boolean,
        name: String,
        courseStr: String,
        yearStr: String,
        dailyHours: Int,
        bestTime: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[HAS_COMPLETED_ONBOARDING] = hasCompleted
            prefs[IS_DARK_THEME] = isDark
            prefs[USER_NAME] = name
            prefs[COURSE] = courseStr
            prefs[YEAR_OF_STUDY] = yearStr
            prefs[DAILY_GOAL_HOURS] = dailyHours
            prefs[BEST_STUDY_TIME] = bestTime
        }
    }
}
