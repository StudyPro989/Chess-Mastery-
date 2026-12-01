package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.ChessMasteryTheme
import com.example.ui.viewmodel.AcademyUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appNameMatchesAcademyTitle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Chess Mastery", context.getString(R.string.app_name))
    }

    @Test
    fun authScreenShowsGoogleSignInButtonAndRespondsToClick() {
        var clicked = false
        composeRule.setContent {
            ChessMasteryTheme {
                AuthScreen(
                    isSigningIn = false,
                    errorMessage = null,
                    onGoogleSignIn = { clicked = true }
                )
            }
        }
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed().performClick()
        assertTrue(clicked)
    }

    @Test
    fun dashboardRendersContinueLearningAndQuickActions() {
        var continued = false
        composeRule.setContent {
            ChessMasteryTheme {
                DashboardScreen(
                    uiState = AcademyUiState(isLoading = false),
                    onContinueLearning = { continued = true },
                    onOpenMindMap = {},
                    onOpenThinkCoach = {},
                    onOpenPlayGame = {},
                    onOpenDailyPuzzle = {},
                    onAnalyzeSavedGame = {}
                )
            }
        }
        composeRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("continue_learning_button").assertIsDisplayed().performClick()
        assertTrue(continued)
    }
}
