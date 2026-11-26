package com.example.unitrack

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unitrack.screens.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDataViewModelTest {

    @Test
    fun addCourse_increasesCourseCount() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = AppDataViewModel(app)
        val initialSize = vm.courses.value.size
        val newCourse = CourseItem(
            id = 99,
            code = "TEST101",
            title = "Test Course",
            professor = "Dr. Test",
            credits = 3,
            room = "Room 1",
            colorHex = 0xFF4F7CFF,
            description = "Test",
            officeHours = "None"
        )
        vm.addCourse(newCourse)
        Thread.sleep(200)
        assertEquals(initialSize + 1, vm.courses.value.size)
        assertTrue(vm.courses.value.any { it.code == "TEST101" })
    }

    @Test
    fun toggleDeadlineCompletion_togglesStatus() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = AppDataViewModel(app)
        val deadline = DeadlineItem(
            id = 1,
            title = "Test Assignment",
            courseCode = "CS101",
            dueDate = "Tomorrow",
            priority = PriorityLevel.MEDIUM,
            isCompleted = false,
            notes = "Notes"
        )
        vm.addDeadline(deadline)
        Thread.sleep(200)
        val addedDeadline = vm.deadlines.value.first()
        val initialStatus = addedDeadline.isCompleted
        vm.toggleDeadlineCompletion(addedDeadline.id)
        Thread.sleep(200)
        val updatedDeadline = vm.deadlines.value.find { it.id == addedDeadline.id }
        assertEquals(!initialStatus, updatedDeadline?.isCompleted)
    }
}
