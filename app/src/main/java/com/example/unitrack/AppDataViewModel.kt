package com.example.unitrack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitrack.data.AppRepository
import com.example.unitrack.screens.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FocusSession(
    val id: Int,
    val courseCode: String,
    val durationMinutes: Int,
    val date: LocalDate
)

class AppDataViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application)

    val courses: StateFlow<List<CourseItem>> = repository.courses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val timetableSlots: StateFlow<List<TimetableSlotItem>> = repository.timetableSlots.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val deadlines: StateFlow<List<DeadlineItem>> = repository.assignments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val exams: StateFlow<List<ExamItem>> = repository.exams.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val studySessions: StateFlow<List<StudySessionItem>> = repository.studySessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val resources: StateFlow<List<ResourceItem>> = repository.resources.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _focusSessions = MutableStateFlow<List<FocusSession>>(emptyList())
    val focusSessions: StateFlow<List<FocusSession>> = _focusSessions.asStateFlow()

    // Course actions
    fun addCourse(course: CourseItem) {
        viewModelScope.launch {
            repository.insertCourse(course)
        }
    }

    fun updateCourse(course: CourseItem) {
        viewModelScope.launch {
            repository.insertCourse(course)
        }
    }

    fun deleteCourse(id: Int) {
        viewModelScope.launch {
            val course = courses.value.find { it.id == id }
            if (course != null) {
                repository.deleteCourse(id, course.code)
            }
        }
    }

    // Timetable actions
    fun addTimetableSlot(slot: TimetableSlotItem) {
        viewModelScope.launch {
            repository.insertSlot(slot)
        }
    }

    fun updateTimetableSlot(slot: TimetableSlotItem) {
        viewModelScope.launch {
            repository.updateSlot(slot)
        }
    }

    fun deleteTimetableSlot(id: Int) {
        viewModelScope.launch {
            repository.deleteSlot(id)
        }
    }

    // Deadline actions
    fun addDeadline(deadline: DeadlineItem) {
        viewModelScope.launch {
            repository.insertAssignment(deadline)
        }
    }

    fun updateDeadline(deadline: DeadlineItem) {
        viewModelScope.launch {
            repository.updateAssignment(deadline)
        }
    }

    fun toggleDeadlineCompletion(id: Int) {
        viewModelScope.launch {
            val deadline = deadlines.value.find { it.id == id }
            if (deadline != null) {
                val updated = deadline.copy(isCompleted = !deadline.isCompleted)
                repository.updateAssignment(updated)
            }
        }
    }

    fun deleteDeadline(id: Int) {
        viewModelScope.launch {
            repository.deleteAssignment(id)
        }
    }

    // Exam actions
    fun addExam(exam: ExamItem) {
        viewModelScope.launch {
            repository.insertExam(exam)
        }
    }

    fun updateExam(exam: ExamItem) {
        viewModelScope.launch {
            repository.updateExam(exam)
        }
    }

    fun deleteExam(id: Int) {
        viewModelScope.launch {
            repository.deleteExam(id)
        }
    }

    // Study session actions
    fun addStudySession(session: StudySessionItem) {
        viewModelScope.launch {
            repository.insertStudySession(session)
        }
    }

    fun toggleStudySessionCompletion(id: Int) {
        viewModelScope.launch {
            val session = studySessions.value.find { it.id == id }
            if (session != null) {
                val nextCompleted = !session.isCompleted
                val updated = session.copy(
                    isCompleted = nextCompleted,
                    completedDate = if (nextCompleted) LocalDate.now() else null
                )
                repository.updateStudySession(updated)
            }
        }
    }

    fun deleteStudySession(id: Int) {
        viewModelScope.launch {
            repository.deleteStudySession(id)
        }
    }

    // Resource actions
    fun addResource(resource: ResourceItem) {
        viewModelScope.launch {
            repository.insertResource(resource)
        }
    }

    fun deleteResource(id: Int) {
        viewModelScope.launch {
            repository.deleteResource(id)
        }
    }

    // Focus session actions
    fun addFocusSession(session: FocusSession) {
        _focusSessions.value = listOf(session) + _focusSessions.value
    }
}
