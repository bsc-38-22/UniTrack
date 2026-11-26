package com.example.unitrack.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// ==========================================
// SAMPLE DATA MODELS
// ==========================================
data class ExamItem(
    val id: Int,
    val courseCode: String,
    val title: String,
    val examDate: LocalDate,
    val time: String,
    val location: String,
    val seatNumber: String,
    val weightPercentage: Int,
    val topics: List<String>,
    val remindOneDayBefore: Boolean = true,
)

// ==========================================
// EXAMS SCREEN COMPOSABLE
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamsScreen(
    examList: List<ExamItem> = emptyList(),
    onAddExam: (ExamItem) -> Unit = {},
    onUpdateExam: (ExamItem) -> Unit = {},
    onDeleteExam: (Int) -> Unit = {}
) {
    var showAddExamDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddExamDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Exam") },
                text = { Text("Add Exam") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // URGENT EXAM COUNTDOWN BANNER (Gradient #FF5C7A to #E04867)
            val closestExam = examList.minByOrNull { ChronoUnit.DAYS.between(LocalDate.now(), it.examDate) }
            closestExam?.let { exam ->
                val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), exam.examDate).coerceAtLeast(0)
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
                                    colors = listOf(Color(0xFFFF5C7A), Color(0xFFE04867))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$daysLeft",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = "DAYS",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Next Priority Exam",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${exam.courseCode}: ${exam.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "${exam.examDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))} • ${exam.time}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Exams (${examList.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Midterm & Finals",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // EXAM CARDS LIST WITH 88dp BOTTOM PADDING
            if (examList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No exams scheduled at this time.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(examList, key = { it.id }) { exam ->
                        ExamCard(exam = exam)
                    }
                }
            }
        }
    }

    if (showAddExamDialog) {
        AddExamDialog(
            onDismiss = { showAddExamDialog = false },
            onAddExam = { newExam ->
                onAddExam(newExam)
                showAddExamDialog = false
            }
        )
    }
}

// ==========================================
// EXAM CARD ITEM WITH FLOWROW FOR TOPICS
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamCard(exam: ExamItem) {
    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), exam.examDate).coerceAtLeast(0)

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
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = exam.courseCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Weight: ${exam.weightPercentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    color = if (daysLeft <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (daysLeft == 0L) "Today!" else "In $daysLeft days",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (daysLeft <= 5) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = exam.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Date",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${exam.examDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))} (${exam.time})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = exam.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Seat",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = exam.seatNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // USE FLOWROW FOR TOPICS SO THEY WRAP
            if (exam.topics.isNotEmpty()) {
                Text(
                    text = "Key Topics Covered:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    exam.topics.forEach { topic ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(topic, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddExamDialog(
    onDismiss: () -> Unit,
    onAddExam: (ExamItem) -> Unit
) {
    var courseCode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var daysLeftText by remember { mutableStateOf("7") }
    var time by remember { mutableStateOf("10:00 AM - 12:00 PM") }
    var location by remember { mutableStateOf("") }
    var seatNumber by remember { mutableStateOf("") }
    var weightPercentage by remember { mutableStateOf("25") }
    var topicsText by remember { mutableStateOf("") }
    var remindOneDayBefore by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule New Exam", fontWeight = FontWeight.Bold) },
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
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Exam Name (e.g. Midterm Test)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysLeftText,
                        onValueChange = { daysLeftText = it },
                        label = { Text("Days from today") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightPercentage,
                        onValueChange = { weightPercentage = it },
                        label = { Text("Grade Weight %") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Room/Venue") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = seatNumber,
                        onValueChange = { seatNumber = it },
                        label = { Text("Seat No.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = topicsText,
                    onValueChange = { topicsText = it },
                    label = { Text("Topics (comma separated)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Remind me 1 day before", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = remindOneDayBefore,
                        onCheckedChange = { remindOneDayBefore = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = courseCode.isNotBlank() && title.isNotBlank(),
                onClick = {
                    val parsedTopics = topicsText
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }

                    val days = daysLeftText.toLongOrNull() ?: 7L

                    val newExam = ExamItem(
                        id = (System.currentTimeMillis() % 10000).toInt(),
                        courseCode = courseCode.trim(),
                        title = title.trim(),
                        examDate = LocalDate.now().plusDays(days),
                        time = time,
                        location = if (location.isBlank()) "Main Exam Hall" else location.trim(),
                        seatNumber = if (seatNumber.isBlank()) "Unassigned" else seatNumber.trim(),
                        weightPercentage = weightPercentage.toIntOrNull() ?: 25,
                        topics = if (parsedTopics.isEmpty()) listOf("General Review") else parsedTopics,
                        remindOneDayBefore = remindOneDayBefore
                    )
                    onAddExam(newExam)
                }
            ) {
                Text("Save Exam")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
