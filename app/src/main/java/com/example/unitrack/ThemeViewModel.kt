package com.example.unitrack

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ==========================================
// THEME VIEW MODEL WITH SHAREDPREFERENCES
// ==========================================
class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("unitrack_theme", Context.MODE_PRIVATE)

    private val _isDark = MutableStateFlow(prefs.getBoolean("dark", true))
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    fun setDark(value: Boolean) {
        prefs.edit().putBoolean("dark", value).apply()
        _isDark.value = value
    }
}
