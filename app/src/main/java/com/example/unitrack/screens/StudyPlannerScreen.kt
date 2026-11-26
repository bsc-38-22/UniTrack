package com.example.unitrack.screens

import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.FocusSession
import java.time.LocalDate
import java.util.Locale

// ==========================================
// SAMPLE DATA MODELS
// ==========================================
data class StudySessionItem(
    val id: Int,
    val courseCode: String,
    val topic: String,
    val plannedDurationMinutes: Int,
    val isCompleted: Boolean,
    val sessionType: String,
    val completedDate: LocalDate? = null,
)

// ==========================================
// STUDY PLANNER SCREEN COMPOSABLE
// ==========================================
@Composable
fun StudyPlannerScreen(
    sessionList: List<StudySessionItem> = emptyList(),
    onAddSession: (StudySessionItem) -> Unit = {},
    onToggleComplete: (Int) -> Unit = {},
    onAddFocusSession: (FocusSession) -> Unit = {}
) {
    var isTimerRunning by remember { mutableStateOf(false) }
    var timerSecondsRemaining by remember { mutableIntStateOf(25 * 60) }
    var selectedTimerMode by remember { mutableStateOf("Focus Mode") }
    var showAddSessionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && timerSecondsRemaining > 0) {
            delay(1000)
            timerSecondsRemaining--
        }
        if (timerSecondsRemaining == 0) {
            isTimerRunning = false
            val sessionMinutes = when (selectedTimerMode) {
                "Short Break" -> 5
                "Long Break" -> 15
                else -> 25
            }
            onAddFocusSession(
                FocusSession(
                    id = (System.currentTimeMillis() % 10000).toInt(),
                    courseCode = "CS201",
                    durationMinutes = sessionMinutes,
                    date = LocalDate.now()
                )
            )
        }
    }

    val minutes = timerSecondsRemaining / 60
    val seconds = timerSecondsRemaining % 60
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    val completedMinutes = sessionList.filter { it.isCompleted }.sumOf { it.plannedDurationMinutes }
    val totalMinutes = sessionList.sumOf { it.plannedDurationMinutes }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSessionDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Session") },
                text = { Text("Log Session") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. INTERACTIVE TIMER CARD WITH GRADIENT (#4F7CFF to #7C5CFF)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4F7CFF), Color(0xFF7C5CFF))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Focus Mode", "Short Break", "Long Break").forEach { mode ->
                                    FilterChip(
                                        selected = selectedTimerMode == mode,
                                        onClick = {
                                            selectedTimerMode = mode
                                            isTimerRunning = false
                                            timerSecondsRemaining = when (mode) {
                                                "Short Break" -> 5 * 60
                                                "Long Break" -> 15 * 60
                                                else -> 25 * 60
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = mode,
                                                maxLines = 1,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color.White,
                                            selectedLabelColor = Color(0xFF4F7CFF),
                                            containerColor = Color.White.copy(alpha = 0.2f),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Text(
                                text = timeFormatted,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 56.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { isTimerRunning = !isTimerRunning },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTimerRunning) Color(0xFFFF5C7A) else Color.White,
                                        contentColor = if (isTimerRunning) Color.White else Color(0xFF4F7CFF)
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isTimerRunning) Icons.Default.Close else Icons.Default.PlayArrow,
                                        contentDescription = if (isTimerRunning) "Pause" else "Start"
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isTimerRunning) "Pause Timer" else "Start Focus",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        isTimerRunning = false
                                        timerSecondsRemaining = 25 * 60
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset Timer",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. DAILY PROGRESS CARD
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Study Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "$completedMinutes of $totalMinutes mins completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${(completedMinutes * 100 / if (totalMinutes == 0) 1 else totalMinutes)}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 3. STUDY SESSIONS CHECKLIST HEADER
            item {
                Text(
                    text = "Planned Study Sessions (${sessionList.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 4. STUDY SESSIONS ITEMS
            if (sessionList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No study sessions planned for today.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(sessionList, key = { it.id }) { session ->
                    StudySessionCard(
                        session = session,
                        onToggleComplete = { onToggleComplete(session.id) }
                    )
                }
            }
        }
    }

    if (showAddSessionDialog) {
        val nextId = (sessionList.maxOfOrNull { it.id } ?: 0) + 1
        AddSessionDialog(
            nextId = nextId,
            onDismiss = { showAddSessionDialog = false },
            onAddSession = { newSession ->
                onAddSession(newSession)
                showAddSessionDialog = false
            }
        )
    }
}

@Composable
private fun StudySessionCard(
    session: StudySessionItem,
    onToggleComplete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleComplete),
        colors = CardDefaults.cardColors(
            containerColor = if (session.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = session.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = session.courseCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = session.sessionType,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = session.topic,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (session.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (session.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Target Duration",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Target: ${session.plannedDurationMinutes} mins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AddSessionDialog(
    nextId: Int = 1,
    onDismiss: () -> Unit,
    onAddSession: (StudySessionItem) -> Unit
) {
    var courseCode by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableStateOf("30") }
    var sessionType by remember { mutableStateOf("Pomodoro") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log New Study Session", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    label = { Text("Course Code (e.g. CS201)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Study Topic / Task") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        label = { Text("Duration (Mins)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sessionType,
                        onValueChange = { sessionType = it },
                        label = { Text("Type (Pomodoro/Review)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = courseCode.isNotBlank() && topic.isNotBlank(),
                onClick = {
                    val newSession = StudySessionItem(
                        id = nextId,
                        courseCode = courseCode.trim(),
                        topic = topic.trim(),
                        plannedDurationMinutes = durationMinutes.toIntOrNull() ?: 30,
                        isCompleted = false,
                        sessionType = if (sessionType.isBlank()) "Pomodoro" else sessionType.trim(),
                        completedDate = null
                    )
                    onAddSession(newSession)
                }
            ) {
                Text("Save Session")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
