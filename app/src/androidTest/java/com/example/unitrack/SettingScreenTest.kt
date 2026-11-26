package com.example.unitrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.unitrack.data.UserSettings
import com.example.unitrack.screens.SettingsScreen
import com.example.unitrack.ui.theme.UniTrackTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeSettings = UserSettings(
        hasCompletedOnboarding = true,
        isDarkTheme = true,
        userName = "Harriet Benjamin",
        course = "B.Sc. Computer Science",
        yearOfStudy = "Year 4",
        dailyGoalHours = 3,
        bestStudyTime = "Evening"
    )

    @Before
    fun setup() {
        composeTestRule.setContent {
            UniTrackTheme {
                SettingsScreen(
                    userSettings = fakeSettings,
                    onSaveSettings = { _, _, _, _, _ -> },
                    isDark = true,
                    onToggleTheme = {}
                )
            }
        }
    }


    @Test
    fun profileSection_isDisplayed() {
        composeTestRule
            .onNodeWithText("Profile & Account")
            .assertIsDisplayed()
    }

    @Test
    fun editButton_isDisplayed() {

        composeTestRule
            .onNodeWithText("Edit Profile & Study Preferences")
            .assertIsDisplayed()
    }


    @Test
    fun appearanceSection_isDisplayed() {

        composeTestRule
            .onNodeWithText("Appearance")
            .assertIsDisplayed()
    }


    @Test
    fun darkMode_isDisplayed() {

        composeTestRule
            .onNodeWithText("Dark Mode")
            .assertIsDisplayed()
    }


    @Test
    fun exitButton_isDisplayed() {

        composeTestRule
            .onAllNodesWithText("Exit App")[0]
            .performScrollTo()

        composeTestRule
            .onNodeWithText("Exit App")
            .assertIsDisplayed()
    }


    @Test
    fun clickingEditButton_opensDialog() {

        composeTestRule
            .onNodeWithText("Edit Profile & Study Preferences")
            .performClick()

        composeTestRule
            .onNodeWithText("Edit Settings & Habits")
            .assertIsDisplayed()
    }


    @Test
    fun dialogContainsSaveAndCancelButtons() {

        composeTestRule
            .onNodeWithText("Edit Profile & Study Preferences")
            .performClick()

        composeTestRule
            .onNodeWithText("Save")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Cancel")
            .assertIsDisplayed()
    }
}