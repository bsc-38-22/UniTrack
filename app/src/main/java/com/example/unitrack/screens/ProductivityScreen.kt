package com.example.unitrack.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.FocusSession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ==========================================
// SAMPLE DATA MODELS
// ==========================================
data class DailyStudyData(
    val dayName: String,
    val hoursSpent: Float,
    val targetHours: Float = 4.0f,
)

data class CourseStudyBreakdown(
    val courseCode: String,
    val courseTitle: String,
    val hoursSpent: Float,
    val colorHex: Long,
)

// ==========================================
// PRODUCTIVITY SCREEN COMPOSABLE
// ==========================================
@Composable
fun ProductivityScreen(
    focusSessions: List<FocusSession> = emptyList(),
    studySessions: List<StudySessionItem> = emptyList(),
    deadlines: List<DeadlineItem> = emptyList(),
    courses: List<CourseItem> = emptyList(),
    targetWeeklyHours: Float = 25.0f,
    onUpdateTargetWeeklyHours: (Float) -> Unit = {}
) {
    val completedSessions = remember(studySessions) {
        studySessions.filter { it.isCompleted && it.completedDate != null }
    }

    val hasData = remember(completedSessions, focusSessions) {
        completedSessions.isNotEmpty() || focusSessions.isNotEmpty()
    }

    val completedAssignmentsCount = remember(deadlines) {
        deadlines.count { it.isCompleted }
    }

    val completedSessionsCount = remember(studySessions) {
        studySessions.count { it.isCompleted }
    }

    val weeklyData = remember(completedSessions, focusSessions) {
        val startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY)
        (0..6).map { dayOffset ->
            val date = startOfWeek.plusDays(dayOffset.toLong())
            val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

            val focusMins = focusSessions.filter { it.date == date }.sumOf { it.durationMinutes }
            val studyMins = completedSessions.filter { it.completedDate == date }.sumOf { it.plannedDurationMinutes }
            val hoursSpent = (focusMins + studyMins).toFloat() / 60.0f

            DailyStudyData(dayName, hoursSpent)
        }
    }

    val courseBreakdowns = remember(completedSessions, focusSessions, courses) {
        val minutesMap = mutableMapOf<String, Int>()
        for (fs in focusSessions) {
            minutesMap[fs.courseCode] = (minutesMap[fs.courseCode] ?: 0) + fs.durationMinutes
        }
        for (cs in completedSessions) {
            minutesMap[cs.courseCode] = (minutesMap[cs.courseCode] ?: 0) + cs.plannedDurationMinutes
        }

        minutesMap.map { (code, totalMins) ->
            val hoursSpent = totalMins.toFloat() / 60.0f
            val matchingCourse = courses.find { it.code.equals(code, ignoreCase = true) }
            val courseTitle = matchingCourse?.title ?: code
            val colorHex = matchingCourse?.colorHex ?: 0xFF4F7CFF
            CourseStudyBreakdown(code, courseTitle, hoursSpent, colorHex)
        }.sortedByDescending { it.hoursSpent }
    }

    val totalHoursSpent = remember(weeklyData) {
        weeklyData.sumOf { it.hoursSpent.toDouble() }.toFloat()
    }
    val weeklyProgressFraction = (totalHoursSpent / targetWeeklyHours).coerceIn(0.0f, 1.0f)
    val maxDailyHours = remember(weeklyData) {
        weeklyData.maxOfOrNull { it.hoursSpent } ?: 0f
    }

    val allStudyDates = remember(completedSessions, focusSessions) {
        val dates = mutableSetOf<LocalDate>()
        completedSessions.mapNotNullTo(dates) { it.completedDate }
        focusSessions.mapTo(dates) { it.date }
        dates
    }

    val currentStreak = remember(allStudyDates) {
        val today = LocalDate.now()
        var streak = 0
        var checkDate = if (today in allStudyDates) today else today.minusDays(1)
        while (checkDate in allStudyDates) {
            streak++
            checkDate = checkDate.minusDays(1)
        }
        streak
    }

    val maxStreak = remember(allStudyDates) {
        if (allStudyDates.isEmpty()) 0
        else {
            val sortedDates = allStudyDates.sorted()
            var maxS = 0
            var currentS = 0
            var lastDate: LocalDate? = null
            for (date in sortedDates) {
                if (lastDate == null || date == lastDate.plusDays(1)) {
                    currentS++
                } else if (date != lastDate) {
                    currentS = 1
                }
                if (currentS > maxS) {
                    maxS = currentS
                }
                lastDate = date
            }
            maxS
        }
    }

    val bestDayText = remember(weeklyData) {
        val bestDay = weeklyData.maxByOrNull { it.hoursSpent }
        if (bestDay != null && bestDay.hoursSpent > 0f) {
            "${bestDay.dayName} (${"%.1f".format(bestDay.hoursSpent)}h)"
        } else {
            "None"
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. STREAK & TOTAL STATS CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Weekly Overview",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${"%.1f".format(totalHoursSpent)} hrs Studied",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Streak",
                                tint = Color(0xFFFFB020),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$currentStreak Day Streak!",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Weekly Goal (${targetWeeklyHours.toInt()}h)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${(weeklyProgressFraction * 100).toInt()}% Met",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { weeklyProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                    )
                }
            }
        }

        // 2. STATS GRID SUMMARY
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSummaryBox(
                modifier = Modifier.weight(1f),
                title = "Daily Avg",
                value = "${"%.1f".format(totalHoursSpent / 7f)} hrs",
                icon = Icons.Default.DateRange,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
            StatSummaryBox(
                modifier = Modifier.weight(1f),
                title = "Best Day",
                value = bestDayText,
                icon = Icons.Default.Star,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.secondary
            )
            StatSummaryBox(
                modifier = Modifier.weight(1f),
                title = "Max Streak",
                value = "$maxStreak Days",
                icon = Icons.Default.CheckCircle,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.tertiary
            )
        }

        // 3. COMPLETED ITEMS CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Completed Items",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column {
                                Text(
                                    text = "$completedAssignmentsCount",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Assignments",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Column {
                                Text(
                                    text = "$completedSessionsCount",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Study Sessions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. WEEKLY HOURS VISUAL BAR CHART OR EMPTY STATE
        if (!hasData) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No study sessions completed yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Daily Hours Logged",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyData.forEach { data ->
                            val barHeightFraction = if (maxDailyHours > 0) data.hoursSpent / maxDailyHours else 0f

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text(
                                    text = "${"%.1f".format(data.hoursSpent)}h",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .fillMaxHeight(barHeightFraction.coerceAtLeast(0.08f))
                                        .background(
                                            color = if (data.hoursSpent >= 4.0f)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                        )
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = data.dayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. SUBJECT TIME BREAKDOWN
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Course Time Breakdown",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (courseBreakdowns.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No course study time logged yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                courseBreakdowns.forEach { breakdown ->
                    val courseFraction = if (totalHoursSpent > 0) breakdown.hoursSpent / totalHoursSpent else 0f

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = Color(breakdown.colorHex),
                                        shape = CircleShape,
                                        modifier = Modifier.size(10.dp)
                                    ) {}
                                    Text(
                                        text = "${breakdown.courseCode}: ${breakdown.courseTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }

                                Text(
                                    text = "${"%.1f".format(breakdown.hoursSpent)} hrs",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { courseFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = Color(breakdown.colorHex),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 6. ADJUST WEEKLY GOAL
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Adjust Target Weekly Goal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Target: ${targetWeeklyHours.toInt()} Hours / Week",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Slider(
                    value = targetWeeklyHours,
                    onValueChange = { onUpdateTargetWeeklyHours(it) },
                    valueRange = 10.0f..40.0f,
                    steps = 5
                )
            }
        }
    }
}

// ==========================================
// STAT SUMMARY BOX HELPER
// ==========================================
@Composable
private fun StatSummaryBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = modifier
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(18.dp),
                tint = contentColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
