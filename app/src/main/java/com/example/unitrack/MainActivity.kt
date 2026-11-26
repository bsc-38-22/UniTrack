package com.example.unitrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unitrack.data.UserSettings
import com.example.unitrack.screens.*
import com.example.unitrack.ui.theme.UniTrackTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val preferencesViewModel: UserPreferencesViewModel by viewModels()
    private val appDataViewModel: AppDataViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels { HomeViewModelFactory(appDataViewModel) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by preferencesViewModel.userSettings.collectAsState()
            val isPreferencesLoaded by preferencesViewModel.isPreferencesLoaded.collectAsState()
            var isSplashTimerFinished by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                delay(1500)
                isSplashTimerFinished = true
            }

            val showSplash = !isSplashTimerFinished || !isPreferencesLoaded

            UniTrackTheme(darkTheme = settings.isDarkTheme) {
                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = {}
                    )
                } else if (!settings.hasCompletedOnboarding) {
                    OnboardingFlowScreen(
                        isDarkTheme = settings.isDarkTheme,
                        onToggleTheme = { preferencesViewModel.setDarkTheme(it) },
                        onFinishOnboarding = { isDark, name, course, year, dailyHours, bestTime ->
                            preferencesViewModel.completeOnboarding(
                                isDark = isDark,
                                name = name,
                                course = course,
                                year = year,
                                dailyHours = dailyHours,
                                bestTime = bestTime
                            )
                        }
                    )
                } else {
                    UniTrackApp(
                        userSettings = settings,
                        appDataViewModel = appDataViewModel,
                        preferencesViewModel = preferencesViewModel,
                        homeViewModel = homeViewModel,
                        onSaveSettings = { name, course, year, dailyHours, bestTime ->
                            preferencesViewModel.updateProfileAndHabits(name, course, year, dailyHours, bestTime)
                        },
                        isDark = settings.isDarkTheme,
                        onToggleTheme = { preferencesViewModel.setDarkTheme(it) }
                    )
                }
            }
        }
    }
}

// Navigation items definition - Exactly 4 main tabs
sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : NavItem("Home", "Home", Icons.Default.Home)
    object Classes : NavItem("Classes", "Classes", Icons.Default.School)
    object Study : NavItem("Study", "Study", Icons.Default.Edit)
    object Settings : NavItem("Settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniTrackApp(
    userSettings: UserSettings,
    appDataViewModel: AppDataViewModel,
    preferencesViewModel: UserPreferencesViewModel,
    homeViewModel: HomeViewModel,
    onSaveSettings: (name: String, course: String, year: String, dailyHours: Int, bestTime: String) -> Unit,
    isDark: Boolean = true,
    onToggleTheme: (Boolean) -> Unit = {},
) {
    var currentScreen by remember { mutableStateOf("Home") }

    val courses by appDataViewModel.courses.collectAsState()
    val timetableSlots by appDataViewModel.timetableSlots.collectAsState()
    val deadlines by appDataViewModel.deadlines.collectAsState()
    val exams by appDataViewModel.exams.collectAsState()
    val studySessions by appDataViewModel.studySessions.collectAsState()
    val focusSessions by appDataViewModel.focusSessions.collectAsState()
    val resources by appDataViewModel.resources.collectAsState()

    val todayClasses by homeViewModel.todayClasses.collectAsState()
    val upcomingDeadlines by homeViewModel.upcomingDeadlines.collectAsState()
    val upcomingExams by homeViewModel.upcomingExams.collectAsState()
    val activeCoursesCount by homeViewModel.activeCoursesCount.collectAsState()

    val bottomNavItems = listOf(
        NavItem.Home,
        NavItem.Classes,
        NavItem.Study,
        NavItem.Settings
    )

    if (currentScreen != "Home") {
        BackHandler {
            currentScreen = "Home"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentScreen) {
                            "Home" -> "UniTrack Dashboard"
                            "Classes" -> "Classes & Schedule"
                            "Study" -> "Study Planner & Stats"
                            "Settings" -> "Settings"
                            "Deadlines" -> "Deadlines & Assignments"
                            "Exams" -> "Exams & Tests"
                            "Resources" -> "Academic Resources"
                            else -> "UniTrack"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    if (currentScreen != "Home") {
                        IconButton(onClick = { currentScreen = "Home" }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Dashboard",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                bottomNavItems.forEach { item ->
                    val isSelected = currentScreen == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = item.route },
                        label = {
                            Text(
                                text = item.title,
                                maxLines = 1,
                                fontSize = 12.sp
                            )
                        },
                        icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "Home" -> HomeScreen(
                    profile = StudentProfile(
                        name = userSettings.userName,
                        course = userSettings.course,
                        year = userSettings.yearOfStudy
                    ),
                    todayClasses = todayClasses,
                    upcomingDeadlines = upcomingDeadlines,
                    upcomingExams = upcomingExams,
                    activeCoursesCount = activeCoursesCount,
                    onNavigateToScreen = { targetRoute ->
                        currentScreen = targetRoute
                    }
                )

                "Classes" -> ClassesContainerScreen(
                    courses = courses,
                    onAddCourse = { appDataViewModel.addCourse(it) },
                    onUpdateCourse = { appDataViewModel.updateCourse(it) },
                    onDeleteCourse = { appDataViewModel.deleteCourse(it) },
                    timetableSlots = timetableSlots,
                    onAddSlot = { appDataViewModel.addTimetableSlot(it) },
                    onUpdateSlot = { appDataViewModel.updateTimetableSlot(it) },
                    onDeleteSlot = { appDataViewModel.deleteTimetableSlot(it) }
                )

                "Study" -> StudyContainerScreen(
                    focusSessions = focusSessions,
                    studySessions = studySessions,
                    deadlines = deadlines,
                    courses = courses,
                    targetWeeklyHours = userSettings.targetWeeklyHours,
                    onAddSession = { appDataViewModel.addStudySession(it) },
                    onToggleCompleteSession = { appDataViewModel.toggleStudySessionCompletion(it) },
                    onAddFocusSession = { appDataViewModel.addFocusSession(it) },
                    onUpdateTargetWeeklyHours = { preferencesViewModel.setTargetWeeklyHours(it) }
                )

                "Settings" -> SettingsScreen(
                    userSettings = userSettings,
                    onSaveSettings = onSaveSettings,
                    isDark = isDark,
                    onToggleTheme = onToggleTheme,
                    onToggleReminders = { preferencesViewModel.setRemindersEnabled(it) }
                )

                "Deadlines" -> DeadlinesScreen(
                    deadlineList = deadlines,
                    onAddDeadline = { appDataViewModel.addDeadline(it) },
                    onUpdateDeadline = { appDataViewModel.updateDeadline(it) },
                    onToggleComplete = { appDataViewModel.toggleDeadlineCompletion(it) },
                    onDeleteDeadline = { appDataViewModel.deleteDeadline(it) }
                )

                "Exams" -> ExamsScreen(
                    examList = exams,
                    onAddExam = { appDataViewModel.addExam(it) },
                    onUpdateExam = { appDataViewModel.updateExam(it) },
                    onDeleteExam = { appDataViewModel.deleteExam(it) }
                )

                "Resources" -> ResourcesScreen(
                    resourceList = resources,
                    onAddResource = { appDataViewModel.addResource(it) },
                    onDeleteResource = { appDataViewModel.deleteResource(it) }
                )

                else -> HomeScreen(
                    profile = StudentProfile(
                        name = userSettings.userName,
                        course = userSettings.course,
                        year = userSettings.yearOfStudy
                    ),
                    todayClasses = todayClasses,
                    upcomingDeadlines = upcomingDeadlines,
                    upcomingExams = upcomingExams,
                    activeCoursesCount = activeCoursesCount,
                    onNavigateToScreen = { targetRoute ->
                        currentScreen = targetRoute
                    }
                )
            }
        }
    }
}
