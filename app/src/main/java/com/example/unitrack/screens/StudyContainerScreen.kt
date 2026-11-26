package com.example.unitrack.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.unitrack.FocusSession

// ==========================================
// STUDY CONTAINER WITH TOP TABROW
// ==========================================
@Composable
fun StudyContainerScreen(
    initialTab: Int = 0,
    focusSessions: List<FocusSession> = emptyList(),
    studySessions: List<StudySessionItem> = emptyList(),
    deadlines: List<DeadlineItem> = emptyList(),
    courses: List<CourseItem> = emptyList(),
    targetWeeklyHours: Float = 25.0f,
    onAddSession: (StudySessionItem) -> Unit = {},
    onToggleCompleteSession: (Int) -> Unit = {},
    onAddFocusSession: (FocusSession) -> Unit = {},
    onUpdateTargetWeeklyHours: (Float) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Planner", "Stats")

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
            0 -> StudyPlannerScreen(
                sessionList = studySessions,
                onAddSession = onAddSession,
                onToggleComplete = onToggleCompleteSession,
                onAddFocusSession = onAddFocusSession
            )
            1 -> ProductivityScreen(
                focusSessions = focusSessions,
                studySessions = studySessions,
                deadlines = deadlines,
                courses = courses,
                targetWeeklyHours = targetWeeklyHours,
                onUpdateTargetWeeklyHours = onUpdateTargetWeeklyHours
            )
        }
    }
}
