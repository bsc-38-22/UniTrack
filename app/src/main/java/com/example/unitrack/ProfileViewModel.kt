package com.example.unitrack

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ==========================================
// STUDENT PROFILE DATA CLASS
// ==========================================
data class StudentProfile(
    val name: String = "Alex",
    val studentId: String = "",
    val course: String = "B.Sc. Computer Science",
    val year: String = "Year 2"
)

// ==========================================
// PROFILE VIEW MODEL WITH SHAREDPREFERENCES
// ==========================================

fun cleanProfile(profile: StudentProfile): StudentProfile {
    val validatedName = if (profile.name.isBlank()) "Student" else profile.name.trim()
    return profile.copy(
        name = validatedName,
        studentId = profile.studentId.trim(),
        course = profile.course.trim(),
        year = profile.year.trim()
    )
}

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("unitrack_profile", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<StudentProfile> = _profile.asStateFlow()

    private fun loadProfile(): StudentProfile {
        val name = prefs.getString("name", "Alex") ?: "Alex"
        val studentId = prefs.getString("student_id", "") ?: ""
        val course = prefs.getString("course", "B.Sc. Computer Science") ?: "B.Sc. Computer Science"
        val year = prefs.getString("year", "Year 2") ?: "Year 2"
        return StudentProfile(name = name, studentId = studentId, course = course, year = year)
    }

    fun saveProfile(newProfile: StudentProfile) {

        val updated = cleanProfile(newProfile)
        prefs.edit()
            .putString("name", updated.name)
            .putString("student_id", updated.studentId)
            .putString("course", updated.course)
            .putString("year", updated.year)
            .apply()

        _profile.value = updated
    }
}
