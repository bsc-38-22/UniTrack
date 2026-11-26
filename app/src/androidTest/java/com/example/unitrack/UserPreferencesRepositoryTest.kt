package com.example.unitrack.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserPreferencesRepositoryTest {

    private lateinit var repository: UserPreferencesRepository
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        repository = UserPreferencesRepository(context)
    }

    @Test
    fun saveAndRetrieveTargetWeeklyHours() = runBlocking {
        repository.updateTargetWeeklyHours(35.5f)
        val settings = repository.userSettingsFlow.first()
        assertEquals(35.5f, settings.targetWeeklyHours, 0.01f)
    }
}
