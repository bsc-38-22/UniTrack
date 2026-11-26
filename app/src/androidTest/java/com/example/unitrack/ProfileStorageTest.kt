package com.example.unitrack

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileStorageTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("unitrack_profile", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun freshInstall_loadsDefaults() {
        val vm = ProfileViewModel(app)
        assertEquals("Alex", vm.profile.value.name)
        assertEquals("Year 2", vm.profile.value.year)
    }

    @Test
    fun savedProfile_isLoadedByNewViewModel() {
        ProfileViewModel(app).saveProfile(
            StudentProfile(name = "  Harriet ", studentId = "BSC-38-22", year = "Year 4")
        )

        val reloaded = ProfileViewModel(app)
        assertEquals("Harriet", reloaded.profile.value.name)
        assertEquals("BSC-38-22", reloaded.profile.value.studentId)
        assertEquals("Year 4", reloaded.profile.value.year)
    }
}