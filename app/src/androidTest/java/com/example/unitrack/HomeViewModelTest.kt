package com.example.unitrack

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unitrack.screens.CourseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun activeCoursesCount_returnsCorrectSize() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val appVm = AppDataViewModel(app)
        val vm = HomeViewModel(appVm)
        testScheduler.advanceUntilIdle()
        assertEquals(0, vm.activeCoursesCount.value)

        appVm.addCourse(
            CourseItem(
                id = 1,
                code = "CS201",
                title = "Data Structures & Algorithms",
                professor = "Dr. Sarah Jenkins",
                credits = 4,
                room = "Lab 3B",
                colorHex = 0xFF4F7CFF,
                description = "Fundamental data structures",
                officeHours = "Mon"
            )
        )
        testScheduler.advanceUntilIdle()
        Thread.sleep(200)
        assertEquals(1, vm.activeCoursesCount.value)
    }
}
