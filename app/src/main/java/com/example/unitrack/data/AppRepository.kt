package com.example.unitrack.data

import android.content.Context
import com.example.unitrack.screens.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val courseDao = database.courseDao()
    private val timetableDao = database.timetableDao()
    private val assignmentDao = database.assignmentDao()
    private val examDao = database.examDao()
    private val studySessionDao = database.studySessionDao()
    private val resourceDao = database.resourceDao()

    val courses: Flow<List<CourseItem>> = courseDao.getAllCourses().map { list ->
        list.map {
            CourseItem(
                id = it.code.hashCode(),
                code = it.code,
                title = it.title,
                professor = it.instructor,
                credits = it.credits,
                room = it.room,
                colorHex = it.colorHex,
                description = it.description,
                officeHours = it.officeHours
            )
        }
    }

    val timetableSlots: Flow<List<TimetableSlotItem>> = timetableDao.getAllSlots().map { list ->
        list.map {
            TimetableSlotItem(
                id = it.id,
                dayOfWeek = it.dayOfWeek,
                courseCode = it.courseCode,
                courseTitle = it.courseTitle,
                startTime = it.startTime,
                endTime = it.endTime,
                location = it.location,
                professor = it.professor,
                classType = it.classType,
                colorHex = it.colorHex
            )
        }
    }

    val assignments: Flow<List<DeadlineItem>> = assignmentDao.getAllAssignments().map { list ->
        list.map {
            DeadlineItem(
                id = it.id,
                title = it.title,
                courseCode = it.courseCode,
                dueDate = it.dueDate,
                priority = when (it.priority) {
                    "High" -> PriorityLevel.HIGH
                    "Low" -> PriorityLevel.LOW
                    else -> PriorityLevel.MEDIUM
                },
                isCompleted = it.isCompleted,
                notes = it.notes,
                remindOneDayBefore = it.remindOneDayBefore
            )
        }
    }

    val exams: Flow<List<ExamItem>> = examDao.getAllExams().map { list ->
        list.map { entity ->
            val topicsList = entity.topics.split(",").map { it.trim() }.filter { it.isNotBlank() }
            ExamItem(
                id = entity.id,
                courseCode = entity.courseCode,
                title = entity.title,
                examDate = entity.examDate,
                time = entity.time,
                location = entity.location,
                seatNumber = entity.seatNumber,
                weightPercentage = entity.weightPercentage,
                topics = if (topicsList.isEmpty()) listOf("General Review") else topicsList,
                remindOneDayBefore = entity.remindOneDayBefore
            )
        }
    }

    val studySessions: Flow<List<StudySessionItem>> = studySessionDao.getAllSessions().map { list ->
        list.map {
            StudySessionItem(
                id = it.id,
                courseCode = it.courseCode,
                topic = it.topic,
                plannedDurationMinutes = it.plannedDurationMinutes,
                isCompleted = it.isCompleted,
                sessionType = it.sessionType,
                completedDate = it.completedDate
            )
        }
    }

    val resources: Flow<List<ResourceItem>> = resourceDao.getAllResources().map { list ->
        list.map {
            ResourceItem(
                id = it.id,
                name = it.name,
                type = if (it.type == "Link") ResourceType.LINK else ResourceType.CONTACT,
                value = it.value
            )
        }
    }

    suspend fun insertCourse(item: CourseItem) {
        courseDao.insertCourse(
            CourseEntity(
                code = item.code,
                title = item.title,
                instructor = item.professor,
                credits = item.credits,
                room = item.room,
                colorHex = item.colorHex,
                description = item.description,
                officeHours = item.officeHours
            )
        )
    }

    suspend fun deleteCourse(id: Int, code: String) {
        courseDao.deleteCourseByCode(code)
    }

    suspend fun insertSlot(item: TimetableSlotItem) {
        timetableDao.insertSlot(
            TimetableSlotEntity(
                id = if (item.id > 0) item.id else 0,
                dayOfWeek = item.dayOfWeek,
                courseCode = item.courseCode,
                courseTitle = item.courseTitle,
                startTime = item.startTime,
                endTime = item.endTime,
                location = item.location,
                professor = item.professor,
                classType = item.classType,
                colorHex = item.colorHex
            )
        )
    }

    suspend fun updateSlot(item: TimetableSlotItem) {
        timetableDao.updateSlot(
            TimetableSlotEntity(
                id = item.id,
                dayOfWeek = item.dayOfWeek,
                courseCode = item.courseCode,
                courseTitle = item.courseTitle,
                startTime = item.startTime,
                endTime = item.endTime,
                location = item.location,
                professor = item.professor,
                classType = item.classType,
                colorHex = item.colorHex
            )
        )
    }

    suspend fun deleteSlot(id: Int) {
        timetableDao.deleteSlot(id)
    }

    suspend fun insertAssignment(item: DeadlineItem) {
        assignmentDao.insertAssignment(
            AssignmentEntity(
                id = if (item.id > 0) item.id else 0,
                title = item.title,
                courseCode = item.courseCode,
                dueDate = item.dueDate,
                priority = item.priority.label,
                isCompleted = item.isCompleted,
                notes = item.notes,
                remindOneDayBefore = item.remindOneDayBefore
            )
        )
    }

    suspend fun updateAssignment(item: DeadlineItem) {
        assignmentDao.updateAssignment(
            AssignmentEntity(
                id = item.id,
                title = item.title,
                courseCode = item.courseCode,
                dueDate = item.dueDate,
                priority = item.priority.label,
                isCompleted = item.isCompleted,
                notes = item.notes,
                remindOneDayBefore = item.remindOneDayBefore
            )
        )
    }

    suspend fun deleteAssignment(id: Int) {
        assignmentDao.deleteAssignment(id)
    }

    suspend fun insertExam(item: ExamItem) {
        examDao.insertExam(
            ExamEntity(
                id = if (item.id > 0) item.id else 0,
                courseCode = item.courseCode,
                title = item.title,
                examDate = item.examDate,
                time = item.time,
                location = item.location,
                seatNumber = item.seatNumber,
                weightPercentage = item.weightPercentage,
                topics = item.topics.joinToString(", "),
                remindOneDayBefore = item.remindOneDayBefore
            )
        )
    }

    suspend fun updateExam(item: ExamItem) {
        examDao.updateExam(
            ExamEntity(
                id = item.id,
                courseCode = item.courseCode,
                title = item.title,
                examDate = item.examDate,
                time = item.time,
                location = item.location,
                seatNumber = item.seatNumber,
                weightPercentage = item.weightPercentage,
                topics = item.topics.joinToString(", "),
                remindOneDayBefore = item.remindOneDayBefore
            )
        )
    }

    suspend fun deleteExam(id: Int) {
        examDao.deleteExam(id)
    }

    suspend fun insertStudySession(item: StudySessionItem) {
        studySessionDao.insertSession(
            StudySessionEntity(
                id = if (item.id > 0) item.id else 0,
                courseCode = item.courseCode,
                topic = item.topic,
                plannedDurationMinutes = item.plannedDurationMinutes,
                isCompleted = item.isCompleted,
                sessionType = item.sessionType,
                completedDate = item.completedDate
            )
        )
    }

    suspend fun updateStudySession(item: StudySessionItem) {
        studySessionDao.updateSession(
            StudySessionEntity(
                id = item.id,
                courseCode = item.courseCode,
                topic = item.topic,
                plannedDurationMinutes = item.plannedDurationMinutes,
                isCompleted = item.isCompleted,
                sessionType = item.sessionType,
                completedDate = item.completedDate
            )
        )
    }

    suspend fun deleteStudySession(id: Int) {
        studySessionDao.deleteSession(id)
    }

    suspend fun insertResource(item: ResourceItem) {
        resourceDao.insertResource(
            ResourceEntity(
                id = if (item.id > 0) item.id else 0,
                name = item.name,
                type = item.type.label,
                value = item.value
            )
        )
    }

    suspend fun deleteResource(id: Int) {
        resourceDao.deleteResource(id)
    }
}
