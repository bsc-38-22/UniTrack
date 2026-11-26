package com.example.unitrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }
}

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val code: String,
    val title: String,
    val instructor: String,
    val credits: Int,
    val room: String,
    val colorHex: Long,
    val description: String,
    val officeHours: String
)

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val dayOfWeek: String,
    val courseCode: String,
    val courseTitle: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val professor: String,
    val classType: String,
    val colorHex: Long
)

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val courseCode: String,
    val dueDate: String,
    val priority: String,
    val isCompleted: Boolean,
    val notes: String,
    val remindOneDayBefore: Boolean = true
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val courseCode: String,
    val title: String,
    val examDate: LocalDate,
    val time: String,
    val location: String,
    val seatNumber: String,
    val weightPercentage: Int,
    val topics: String,
    val remindOneDayBefore: Boolean = true
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val courseCode: String,
    val topic: String,
    val plannedDurationMinutes: Int,
    val isCompleted: Boolean,
    val sessionType: String,
    val completedDate: LocalDate? = null
)

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String,
    val value: String
)
