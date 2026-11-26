package com.example.unitrack.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ==========================================
// SPLASH SCREEN COMPOSABLE
// ==========================================
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1500)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF4F7CFF),
                modifier = Modifier.size(90.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "UniTrack Logo",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Text(
                text = "UniTrack",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "University Student Planner",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

// ==========================================
// ONBOARDING FLOW COMPOSABLE
// ==========================================
@Composable
fun OnboardingFlowScreen(
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onFinishOnboarding: (
        isDark: Boolean,
        name: String,
        course: String,
        year: String,
        dailyHours: Int,
        bestTime: String,
    ) -> Unit,
) {
    var step by remember { mutableIntStateOf(1) } // 1: Theme, 2: Profile, 3: Habits

    // Flow State Variables
    var selectedDarkTheme by remember { mutableStateOf(isDarkTheme) }
    var userName by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var yearOfStudy by remember { mutableStateOf("Year 2") }
    var dailyGoalHours by remember { mutableIntStateOf(3) }
    var bestStudyTime by remember { mutableStateOf("Evening") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "OnboardingStep"
            ) { currentStep ->
                when (currentStep) {
                    1 -> OnboardingThemeStep(
                        isDark = selectedDarkTheme,
                        onSelectTheme = { isDark ->
                            selectedDarkTheme = isDark
                            onToggleTheme(isDark)
                        },
                        onNext = { step = 2 }
                    )

                    2 -> OnboardingProfileStep(
                        name = userName,
                        onNameChange = { userName = it },
                        course = course,
                        onCourseChange = { course = it },
                        year = yearOfStudy,
                        onYearChange = { yearOfStudy = it },
                        onNext = { step = 3 }
                    )

                    3 -> OnboardingHabitsStep(
                        dailyHours = dailyGoalHours,
                        onDailyHoursChange = { dailyGoalHours = it },
                        bestTime = bestStudyTime,
                        onBestTimeChange = { bestStudyTime = it },
                        onComplete = {
                            onFinishOnboarding(
                                selectedDarkTheme,
                                userName.trim().ifBlank { "Student" },
                                course.trim().ifBlank { "B.Sc. Computer Science" },
                                yearOfStudy,
                                dailyGoalHours,
                                bestStudyTime
                            )
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// STEP 1: THEME SELECTION
// ==========================================
@Composable
private fun OnboardingThemeStep(
    isDark: Boolean,
    onSelectTheme: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Choose your theme",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Select how UniTrack looks for you. You can change this anytime in Settings.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Light Theme Card
                ThemeSelectionCard(
                    modifier = Modifier.weight(1f),
                    title = "Light",
                    isSelected = !isDark,
                    cardBg = Color(0xFFF5F7FB),
                    textBg = Color(0xFF0F172A),
                    onClick = { onSelectTheme(false) }
                )

                // Dark Theme Card
                ThemeSelectionCard(
                    modifier = Modifier.weight(1f),
                    title = "Dark",
                    isSelected = isDark,
                    cardBg = Color(0xFF1E293B),
                    textBg = Color(0xFFF1F5F9),
                    onClick = { onSelectTheme(true) }
                )
            }
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("Continue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ThemeSelectionCard(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    cardBg: Color,
    textBg: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .height(140.dp)
            .border(
                border = BorderStroke(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = textBg,
                    fontWeight = FontWeight.Bold
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = if (title == "Light") "Clean & Bright" else "Easy on the eyes",
                style = MaterialTheme.typography.bodySmall,
                color = textBg.copy(alpha = 0.7f)
            )
        }
    }
}

// ==========================================
// STEP 2: PROFILE INFORMATION
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnboardingProfileStep(
    name: String,
    onNameChange: (String) -> Unit,
    course: String,
    onCourseChange: (String) -> Unit,
    year: String,
    onYearChange: (String) -> Unit,
    onNext: () -> Unit,
) {
    var expandedYearDropdown by remember { mutableStateOf(false) }
    val yearOptions = listOf("Year 1", "Year 2", "Year 3", "Year 4", "Year 5")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "About you",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Personalize your UniTrack experience with your academic details.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Your name") },
                placeholder = { Text("e.g. Alex Johnson") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = course,
                onValueChange = onCourseChange,
                label = { Text("Course / Programme") },
                placeholder = { Text("e.g. B.Sc. Computer Science") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Year of Study Dropdown Selector
            ExposedDropdownMenuBox(
                expanded = expandedYearDropdown,
                onExpandedChange = { expandedYearDropdown = !expandedYearDropdown },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = year,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Year of study") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYearDropdown) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expandedYearDropdown,
                    onDismissRequest = { expandedYearDropdown = false }
                ) {
                    yearOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onYearChange(option)
                                expandedYearDropdown = false
                            }
                        )
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            enabled = name.isNotBlank() && course.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("Continue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// STEP 3: STUDY HABITS
// ==========================================
@Composable
private fun OnboardingHabitsStep(
    dailyHours: Int,
    onDailyHoursChange: (Int) -> Unit,
    bestTime: String,
    onBestTimeChange: (String) -> Unit,
    onComplete: () -> Unit,
) {
    val goalOptions = listOf(1 to "1 hr", 2 to "2 hrs", 3 to "3 hrs", 4 to "4+ hrs")
    val timeOptions = listOf("Morning", "Afternoon", "Evening", "Night")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your study habits",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Set your goals so UniTrack can tailor productivity insights to your routine.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // A. Daily Study Goal
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Daily study goal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    goalOptions.forEach { (hours, label) ->
                        FilterChip(
                            selected = dailyHours == hours,
                            onClick = { onDailyHoursChange(hours) },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // B. Best Time to Study
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Best time to study",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeOptions.forEach { time ->
                        FilterChip(
                            selected = bestTime == time,
                            onClick = { onBestTimeChange(time) },
                            label = { Text(time, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        Button(
            onClick = onComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("Get Started", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
