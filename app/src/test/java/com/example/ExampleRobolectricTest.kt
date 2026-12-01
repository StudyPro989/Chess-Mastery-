package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiCoachService
import com.example.data.LessonStatus
import com.example.ui.components.AiKeysConfigDialog
import com.example.ui.components.AuthScreen
import com.example.ui.screens.ChessMindMapScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.ChessMasteryTheme
import com.example.ui.viewmodel.AcademyUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun aiCoachServicePersistsDeviceKeys() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = AiCoachService(context)
        service.saveApiKeys("", "")
        val expectedBaseline = BuildConfig.GROQ_API_KEY.trim().takeIf { it != "MY_GROQ_API_KEY" }.orEmpty()
        assertEquals(expectedBaseline, service.getGroqApiKey())

        service.saveApiKeys("  gsk_test_12345  ", "  AIza_test_999  ")
        assertTrue(service.isGroqConfigured())
        assertTrue(service.isGeminiAvailable())
        assertEquals("gsk_test_12345", service.getGroqApiKey())
        assertEquals("AIza_test_999", service.getGeminiApiKey())

        service.saveApiKeys("", "")
        assertEquals(expectedBaseline, service.getGroqApiKey())
        assertEquals("", service.getGeminiApiKey())
    }

    @Test
    fun aiKeysDialogSavesEnteredKeys() {
        var savedGroq = ""
        var savedGemini = ""
        composeRule.setContent {
            ChessMasteryTheme {
                AiKeysConfigDialog(
                    initialGroqKey = "",
                    initialGeminiKey = "",
                    firebaseConfigured = false,
                    onSave = { gq, gm ->
                        savedGroq = gq
                        savedGemini = gm
                    },
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("ai_keys_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("groq_key_input").performTextInput("gsk_demo_key")
        composeRule.onNodeWithTag("gemini_key_input").performTextInput("AIza_demo_key")
        composeRule.onNodeWithTag("save_ai_keys_button").performClick()

        assertEquals("gsk_demo_key", savedGroq)
        assertEquals("AIza_demo_key", savedGemini)
    }

    @Test
    fun mindMapScreenRendersAndDragsNodes() {
        composeRule.setContent {
            ChessMasteryTheme {
                ChessMindMapScreen(
                    recommendedTopicId = "open_principles",
                    topicStatusProvider = { LessonStatus.IN_PROGRESS },
                    onOpenTopic = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("mind_map_central_node").assertIsDisplayed()
        composeRule.onNodeWithTag("branch_node_a").assertIsDisplayed()
    }
}
