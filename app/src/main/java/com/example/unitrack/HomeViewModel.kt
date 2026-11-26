package com.example.unitrack

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.unitrack.screens.*
import kotlinx.coroutines.flow.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoUnit
import java.util.Locale

class HomeViewModel(appDataViewModel: AppDataViewModel) : ViewModel() {
    private val todayDayString = when (LocalDate.now().dayOfWeek) {
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
    }

    val todayClasses: StateFlow<List<TodayClassItem>> = appDataViewModel.timetableSlots
        .map { slots ->
            slots
                .filter { it.dayOfWeek.equals(todayDayString, ignoreCase = true) }
                .sortedBy { parseStartTimeToMinutes(it.startTime) }
                .map { slot ->
                    TodayClassItem(
                        id = slot.id,
                        title = slot.courseTitle,
                        code = slot.courseCode,
                        time = "${slot.startTime} - ${slot.endTime}",
                        location = slot.location,
                        type = slot.classType
                    )
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val upcomingDeadlines: StateFlow<List<HomeDeadlineItem>> = appDataViewModel.deadlines
        .map { list ->
            list
                .filter { !it.isCompleted }
                .sortedBy { parseDueDate(it.dueDate) }
                .map { deadline ->
                    val dueDateObj = parseDueDate(deadline.dueDate)
                    val daysBetween = ChronoUnit.DAYS.between(LocalDate.now(), dueDateObj)
                    val isUrgent = daysBetween in 0..2
                    HomeDeadlineItem(
                        id = deadline.id,
                        title = deadline.title,
                        courseCode = deadline.courseCode,
                        dueDate = deadline.dueDate,
                        isUrgent = isUrgent
                    )
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val upcomingExams: StateFlow<List<HomeExamItem>> = appDataViewModel.exams
        .map { list ->
            list
                .filter { !it.examDate.isBefore(LocalDate.now()) }
                .sortedBy { it.examDate }
                .map { exam ->
                    HomeExamItem(
                        id = exam.id,
                        courseCode = exam.courseCode,
                        title = exam.title,
                        examDate = exam.examDate
                    )
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeCoursesCount: StateFlow<Int> = appDataViewModel.courses
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private fun parseStartTimeToMinutes(startTimeStr: String): Int {
        return try {
            val formatter = DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .append(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
                .toFormatter()
            val time = LocalTime.parse(startTimeStr.trim(), formatter)
            time.hour * 60 + time.minute
        } catch (_: Exception) {
            0
        }
    }

    private fun parseDueDate(dueDateStr: String): LocalDate {
        val trimmed = dueDateStr.trim()
        val today = LocalDate.now()
        if (trimmed.startsWith("Today", ignoreCase = true)) return today
        if (trimmed.startsWith("Tomorrow", ignoreCase = true)) return today.plusDays(1)

        return try {
            val datePart = trimmed.split(",")[0].trim()
            val formatter = DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .append(DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH))
                .toFormatter()
            val monthDay = MonthDay.parse(datePart, formatter)
            val year = today.year
            var date = monthDay.atYear(year)
            if (date.isBefore(today.minusDays(7))) {
                date = monthDay.atYear(year + 1)
            }
            date
        } catch (_: Exception) {
            today
        }
    }
}

class HomeViewModelFactory(private val appDataViewModel: AppDataViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(appDataViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
