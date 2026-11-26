package com.example.unitrack.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

// ==========================================
// SAMPLE DATA MODELS
// ==========================================
enum class PriorityLevel(val label: String, val colorHex: Long) {
    HIGH("High", 0xFFFF5C7A),     // Red
    MEDIUM("Medium", 0xFFFFB020), // Amber
    LOW("Low", 0xFF22D3A5)        // Teal
}

data class DeadlineItem(
    val id: Int,
    val title: String,
    val courseCode: String,
    val dueDate: String,
    val priority: PriorityLevel,
    val isCompleted: Boolean,
    val notes: String,
    val remindOneDayBefore: Boolean = true,
)

// ==========================================
// DEADLINES SCREEN COMPOSABLE
// ==========================================
@Composable
fun DeadlinesScreen(
    deadlineList: List<DeadlineItem> = emptyList(),
    onAddDeadline: (DeadlineItem) -> Unit = {},
    onUpdateDeadline: (DeadlineItem) -> Unit = {},
    onToggleComplete: (Int) -> Unit = {},
    onDeleteDeadline: (Int) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showAddDeadlineDialog by remember { mutableStateOf(false) }
    var deadlineToEdit by remember { mutableStateOf<DeadlineItem?>(null) }
    var deadlineToDelete by remember { mutableStateOf<DeadlineItem?>(null) }

    val filteredDeadlines = deadlineList.filter { item ->
        when (selectedFilter) {
            "Pending" -> !item.isCompleted
            "Completed" -> item.isCompleted
            "High Priority" -> item.priority == PriorityLevel.HIGH
            else -> true
        }
    }

    val completedCount = deadlineList.count { it.isCompleted }
    val totalCount = deadlineList.size
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDeadlineDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Deadline") },
                text = { Text("Add Assignment") },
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
            // PROGRESS OVERVIEW CARD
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Assignment Progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$completedCount of $totalCount Done",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                    )
                }
            }

            // FILTER TABS IN LAZYROW WITH spacedBy(8.dp) SO NONE ARE CUT OFF
            val filters = listOf("All", "Pending", "Completed", "High Priority")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            // DEADLINES LIST WITH 88dp BOTTOM PADDING
            if (filteredDeadlines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No deadlines found in this filter category.",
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
                    items(filteredDeadlines, key = { it.id }) { item ->
                        DeadlineCard(
                            deadline = item,
                            onToggleComplete = { onToggleComplete(item.id) },
                            onEdit = { deadlineToEdit = item },
                            onDelete = { deadlineToDelete = item }
                        )
                    }
                }
            }
        }
    }

    if (showAddDeadlineDialog) {
        AddDeadlineDialog(
            onDismiss = { showAddDeadlineDialog = false },
            onSaveDeadline = { newDeadline ->
                onAddDeadline(newDeadline)
                showAddDeadlineDialog = false
            }
        )
    }

    deadlineToEdit?.let { deadline ->
        AddDeadlineDialog(
            initialDeadline = deadline,
            onDismiss = { deadlineToEdit = null },
            onSaveDeadline = { updatedDeadline ->
                onUpdateDeadline(updatedDeadline)
                deadlineToEdit = null
            }
        )
    }

    deadlineToDelete?.let { deadline ->
        AlertDialog(
            onDismissRequest = { deadlineToDelete = null },
            title = { Text("Delete Assignment", fontWeight = FontWeight.Bold) },
            text = { Text("Delete this assignment?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDeadline(deadline.id)
                        deadlineToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deadlineToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DeadlineCard(
    deadline: DeadlineItem,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleComplete),
        colors = CardDefaults.cardColors(
            containerColor = if (deadline.isCompleted)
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
                checked = deadline.isCompleted,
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
                            text = deadline.courseCode,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        color = Color(deadline.priority.colorHex).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = deadline.priority.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(deadline.priority.colorHex),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = deadline.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (deadline.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (deadline.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                if (deadline.notes.isNotBlank()) {
                    Text(
                        text = deadline.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Due Date",
                        modifier = Modifier.size(14.dp),
                        tint = if (deadline.priority == PriorityLevel.HIGH && !deadline.isCompleted)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Due: ${deadline.dueDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (deadline.priority == PriorityLevel.HIGH && !deadline.isCompleted)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Assignment",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Assignment",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddDeadlineDialog(
    initialDeadline: DeadlineItem? = null,
    onDismiss: () -> Unit,
    onSaveDeadline: (DeadlineItem) -> Unit
) {
    var title by remember { mutableStateOf(initialDeadline?.title ?: "") }
    var courseCode by remember { mutableStateOf(initialDeadline?.courseCode ?: "") }
    var dueDate by remember { mutableStateOf(initialDeadline?.dueDate ?: "") }
    var notes by remember { mutableStateOf(initialDeadline?.notes ?: "") }
    var selectedPriority by remember { mutableStateOf(initialDeadline?.priority ?: PriorityLevel.MEDIUM) }
    var remindOneDayBefore by remember { mutableStateOf(initialDeadline?.remindOneDayBefore ?: true) }

    val isEditing = initialDeadline != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Assignment" else "Add New Assignment", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Assignment Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    label = { Text("Course Code (e.g. CS305)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date & Time (e.g. Oct 25, 11:59 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Priority Level", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriorityLevel.entries.forEach { priority ->
                        FilterChip(
                            selected = selectedPriority == priority,
                            onClick = { selectedPriority = priority },
                            label = { Text(priority.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Instructions") },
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
                enabled = title.isNotBlank() && courseCode.isNotBlank(),
                onClick = {
                    val deadline = DeadlineItem(
                        id = initialDeadline?.id ?: (System.currentTimeMillis() % 10000).toInt(),
                        title = title.trim(),
                        courseCode = courseCode.trim(),
                        dueDate = if (dueDate.isBlank()) "Tomorrow, 11:59 PM" else dueDate.trim(),
                        priority = selectedPriority,
                        isCompleted = initialDeadline?.isCompleted ?: false,
                        notes = notes.trim(),
                        remindOneDayBefore = remindOneDayBefore
                    )
                    onSaveDeadline(deadline)
                }
            ) {
                Text(if (isEditing) "Save Changes" else "Save Assignment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
