package com.example.unitrack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitrack.data.UserPreferencesRepository
import com.example.unitrack.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserPreferencesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserPreferencesRepository(application)

    private val _isPreferencesLoaded = MutableStateFlow(false)
    val isPreferencesLoaded: StateFlow<Boolean> = _isPreferencesLoaded.asStateFlow()

    val userSettings: StateFlow<UserSettings> = repository.userSettingsFlow
        .onEach { _isPreferencesLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    fun completeOnboarding(
        isDark: Boolean,
        name: String,
        course: String,
        year: String,
        dailyHours: Int,
        bestTime: String,
    ) {
        viewModelScope.launch {
            repository.saveAllSettings(
                hasCompleted = true,
                isDark = isDark,
                name = name,
                courseStr = course,
                yearStr = year,
                dailyHours = dailyHours,
                bestTime = bestTime
            )
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            repository.updateIsDarkTheme(isDark)
        }
    }

    fun setTargetWeeklyHours(hours: Float) {
        viewModelScope.launch {
            repository.updateTargetWeeklyHours(hours)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRemindersEnabled(enabled)
        }
    }

    fun updateProfileAndHabits(
        name: String,
        course: String,
        year: String,
        dailyHours: Int,
        bestTime: String,
    ) {
        viewModelScope.launch {
            repository.updateProfile(name, course, year)
            repository.updateHabits(dailyHours, bestTime)
        }
    }
}
