package com.example.unitrack.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

// ==========================================
// CLASSES CONTAINER WITH TOP TABROW
// ==========================================
@Composable
fun ClassesContainerScreen(
    initialTab: Int = 0,
    courses: List<CourseItem> = emptyList(),
    onAddCourse: (CourseItem) -> Unit = {},
    onUpdateCourse: (CourseItem) -> Unit = {},
    onDeleteCourse: (Int) -> Unit = {},
    timetableSlots: List<TimetableSlotItem> = emptyList(),
    onAddSlot: (TimetableSlotItem) -> Unit = {},
    onUpdateSlot: (TimetableSlotItem) -> Unit = {},
    onDeleteSlot: (Int) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Courses", "Timetable")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> CoursesScreen(
                courseList = courses,
                onAddCourse = onAddCourse,
                onUpdateCourse = onUpdateCourse,
                onDeleteCourse = onDeleteCourse
            )
            1 -> TimetableScreen(
                slotList = timetableSlots,
                onAddSlot = onAddSlot,
                onUpdateSlot = onUpdateSlot,
                onDeleteSlot = onDeleteSlot
            )
        }
    }
}
