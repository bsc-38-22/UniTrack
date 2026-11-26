package com.example.unitrack.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ==========================================
// SAMPLE DATA MODELS
// ==========================================
data class CourseItem(
    val id: Int,
    val code: String,
    val title: String,
    val professor: String,
    val credits: Int,
    val room: String,
    val colorHex: Long,
    val description: String,
    val officeHours: String,
)

// ==========================================
// COURSES SCREEN COMPOSABLE
// ==========================================
@Composable
fun CoursesScreen(
    courseList: List<CourseItem> = emptyList(),
    onAddCourse: (CourseItem) -> Unit = {},
    onUpdateCourse: (CourseItem) -> Unit = {},
    onDeleteCourse: (Int) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<CourseItem?>(null) }
    var courseToEdit by remember { mutableStateOf<CourseItem?>(null) }
    var courseToDelete by remember { mutableStateOf<CourseItem?>(null) }
    var showAddCourseDialog by remember { mutableStateOf(false) }

    val filteredCourses = courseList.filter {
        it.code.contains(searchQuery, ignoreCase = true) ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.professor.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddCourseDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Course") },
                text = { Text("Add Course") },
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
            // SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search course by code, name or professor...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // COURSE COUNT HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Enrolled Courses (${filteredCourses.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Fall Semester 2026",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // COURSE LIST WITH 88dp BOTTOM PADDING
            if (filteredCourses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No courses found matching your search.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredCourses, key = { it.id }) { course ->
                        CourseCard(
                            course = course,
                            onClick = { selectedCourse = course }
                        )
                    }
                }
            }
        }
    }

    // DETAIL DIALOG
    selectedCourse?.let { course ->
        CourseDetailDialog(
            course = course,
            onDismiss = { selectedCourse = null },
            onEdit = {
                courseToEdit = course
                selectedCourse = null
            },
            onDelete = {
                courseToDelete = course
                selectedCourse = null
            }
        )
    }

    // EDIT COURSE DIALOG
    courseToEdit?.let { course ->
        AddCourseDialog(
            initialCourse = course,
            onDismiss = { courseToEdit = null },
            onSaveCourse = { updatedCourse ->
                onUpdateCourse(updatedCourse)
                courseToEdit = null
            }
        )
    }

    // DELETE CONFIRMATION DIALOG
    courseToDelete?.let { course ->
        AlertDialog(
            onDismissRequest = { courseToDelete = null },
            title = { Text("Delete Course", fontWeight = FontWeight.Bold) },
            text = { Text("Delete this course?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCourse(course.id)
                        courseToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { courseToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ADD COURSE DIALOG
    if (showAddCourseDialog) {
        val nextId = (courseList.maxOfOrNull { it.id } ?: 0) + 1
        AddCourseDialog(
            nextId = nextId,
            onDismiss = { showAddCourseDialog = false },
            onSaveCourse = { newCourse ->
                onAddCourse(newCourse)
                showAddCourseDialog = false
            }
        )
    }
}

// ==========================================
// COURSE CARD ITEM
// ==========================================
@Composable
private fun CourseCard(
    course: CourseItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color(course.colorHex))
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(course.colorHex).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = course.code,
                            color = Color(course.colorHex),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "${course.credits} Credits",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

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
                            imageVector = Icons.Default.Person,
                            contentDescription = "Professor",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = course.professor,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Venue",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = course.room,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// COURSE DETAIL DIALOG
// ==========================================
@Composable
private fun CourseDetailDialog(
    course: CourseItem,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color(course.colorHex),
                    shape = CircleShape,
                    modifier = Modifier.size(12.dp)
                ) {}
                Text(text = "${course.code} Details", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                DetailInfoRow(icon = Icons.Default.Person, label = "Instructor", value = course.professor)
                DetailInfoRow(icon = Icons.Default.LocationOn, label = "Location", value = course.room)
                DetailInfoRow(icon = Icons.Default.DateRange, label = "Office Hours", value = course.officeHours)
                DetailInfoRow(icon = Icons.Default.Star, label = "Course Credits", value = "${course.credits} Units")
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
private fun DetailInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

// ==========================================
// ADD / EDIT COURSE DIALOG
// ==========================================
@Composable
private fun AddCourseDialog(
    initialCourse: CourseItem? = null,
    nextId: Int = 1,
    onDismiss: () -> Unit,
    onSaveCourse: (CourseItem) -> Unit
) {
    var code by remember { mutableStateOf(initialCourse?.code ?: "") }
    var title by remember { mutableStateOf(initialCourse?.title ?: "") }
    var professor by remember { mutableStateOf(initialCourse?.professor ?: "") }
    var credits by remember { mutableStateOf(initialCourse?.credits?.toString() ?: "3") }
    var room by remember { mutableStateOf(initialCourse?.room ?: "") }
    var description by remember { mutableStateOf(initialCourse?.description ?: "") }

    val isEditing = initialCourse != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Course" else "Add New Course", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code (e.g. CS101)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = professor,
                    onValueChange = { professor = it },
                    label = { Text("Professor / Instructor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = credits,
                        onValueChange = { credits = it },
                        label = { Text("Credits") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it },
                        label = { Text("Room / Venue") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Course Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = code.isNotBlank() && title.isNotBlank() && professor.isNotBlank(),
                onClick = {
                    val course = CourseItem(
                        id = initialCourse?.id ?: nextId,
                        code = code.trim(),
                        title = title.trim(),
                        professor = professor.trim(),
                        credits = credits.toIntOrNull() ?: 3,
                        room = if (room.isBlank()) "TBD" else room.trim(),
                        colorHex = initialCourse?.colorHex ?: 0xFF4F7CFF,
                        description = if (description.isBlank()) "No course description provided." else description.trim(),
                        officeHours = initialCourse?.officeHours ?: "By appointment"
                    )
                    onSaveCourse(course)
                }
            ) {
                Text(if (isEditing) "Save Changes" else "Add Course")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
