package com.example.unitrack

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import com.example.unitrack.screens.CourseItem
import com.example.unitrack.screens.CoursesScreen
import com.example.unitrack.ui.theme.UniTrackTheme
import org.junit.Rule
import org.junit.Test

class CoursesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleCourses = listOf(
        CourseItem(
            id = 1,
            code = "CS201",
            title = "Data Structures & Algorithms",
            professor = "Dr. Sarah Jenkins",
            credits = 4,
            room = "Lab 3B",
            colorHex = 0xFF4F7CFF,
            description = "Fundamental data structures.",
            officeHours = "Mon & Wed"
        )
    )

    @Test
    fun coursesScreen_displaysEnrolledCourses() {
        composeTestRule.setContent {
            UniTrackTheme {
                CoursesScreen(courseList = sampleCourses)
            }
        }

        composeTestRule
            .onNodeWithText("Data Structures & Algorithms")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("CS201")
            .assertIsDisplayed()
    }

}