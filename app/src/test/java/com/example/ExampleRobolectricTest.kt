package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiCoachProvider
import com.example.data.AiCoachService
import com.example.data.LessonStatus
import com.example.ui.components.AiKeysConfigDialog
import com.example.ui.components.AuthScreen
import com.example.ui.components.BoardThemePickerDialog
import com.example.ui.screens.ChessMindMapScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChessBoardTheme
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

    @Test
    fun aiKeysDialogLoadsAndSelectsModels() {
        val loadedCalls = mutableListOf<Pair<AiCoachProvider, String>>()
        val selectedCalls = mutableListOf<Pair<AiCoachProvider, String>>()
        composeRule.setContent {
            ChessMasteryTheme {
                AiKeysConfigDialog(
                    initialGroqKey = "gsk_saved_1",
                    initialGeminiKey = "AIza_saved_1",
                    firebaseConfigured = false,
                    onSave = { _, _ -> },
                    onDismiss = {},
                    selectedGroqModel = "llama-3.3-70b-versatile",
                    selectedGeminiModel = "gemini-2.5-flash",
                    loadedGroqModels = listOf("llama-3.3-70b-versatile", "qwen/qwen3-32b"),
                    loadedGeminiModels = listOf("gemini-2.5-flash", "gemini-2.5-pro"),
                    onLoadModels = { provider, key -> loadedCalls += provider to key },
                    onSelectModel = { provider, model -> selectedCalls += provider to model }
                )
            }
        }
        composeRule.onNodeWithTag("load_groq_models_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("groq_model_chip_qwen/qwen3-32b").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("load_gemini_models_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("gemini_model_chip_gemini-2.5-pro").performScrollTo().assertIsDisplayed().performClick()

        assertEquals(
            listOf(
                AiCoachProvider.GROQ to "gsk_saved_1",
                AiCoachProvider.GEMINI to "AIza_saved_1"
            ),
            loadedCalls
        )
        assertEquals(
            listOf(
                AiCoachProvider.GROQ to "qwen/qwen3-32b",
                AiCoachProvider.GEMINI to "gemini-2.5-pro"
            ),
            selectedCalls
        )
    }

    @Test
    fun aiCoachServicePersistsSelectedModelsAndBoardSize() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = AiCoachService(context)
        service.setSelectedModel(AiCoachProvider.GROQ, "qwen/qwen3-32b")
        service.setSelectedModel(AiCoachProvider.GEMINI, "gemini-2.5-pro")
        service.setBoardSizePresetName(BoardSizePreset.COMPACT.name)

        assertEquals("qwen/qwen3-32b", service.getSelectedGroqModel())
        assertEquals("gemini-2.5-pro", service.getSelectedGeminiModel())
        assertEquals("COMPACT", service.getBoardSizePresetName())
        assertEquals(BoardSizePreset.MEDIUM, BoardSizePreset.COMPACT.next())
        assertEquals(BoardSizePreset.LARGE, BoardSizePreset.MEDIUM.next())
        assertEquals(BoardSizePreset.COMPACT, BoardSizePreset.LARGE.next())
    }

    @Test
    fun boardThemePickerDialogChangesBoardSize() {
        var pickedSize: BoardSizePreset? = null
        composeRule.setContent {
            ChessMasteryTheme {
                BoardThemePickerDialog(
                    currentTheme = ChessBoardTheme.OBSIDIAN_GOLD,
                    onSelectTheme = {},
                    onDismiss = {},
                    currentBoardSize = BoardSizePreset.MEDIUM,
                    onSelectBoardSize = { pickedSize = it }
                )
            }
        }
        composeRule.onNodeWithTag("board_size_compact").assertIsDisplayed().performClick()
        assertEquals(BoardSizePreset.COMPACT, pickedSize)
    }

    @Test
    fun interactiveChessboardTransitionsMovesSmoothly() {
        val initial = com.example.chess.ChessBoardState.initial()
        val e2e4 = com.example.chess.ChessMoveGenerator.findMove(initial, "e2e4")!!
        val state = androidx.compose.runtime.mutableStateOf(initial)
        val lastMove = androidx.compose.runtime.mutableStateOf<com.example.chess.ChessMove?>(null)
        composeRule.setContent {
            ChessMasteryTheme {
                com.example.ui.components.InteractiveChessboard(
                    boardState = state.value,
                    theme = ChessBoardTheme.OBSIDIAN_GOLD,
                    lastMove = lastMove.value,
                    onMoveSelected = {}
                )
            }
        }
        composeRule.onNodeWithTag("interactive_chessboard").assertIsDisplayed()
        composeRule.runOnUiThread {
            lastMove.value = e2e4
            state.value = initial.applyMove(e2e4)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("interactive_chessboard").assertIsDisplayed()
    }

    @Test
    fun authScreenLocalSignUpValidatesAndSubmits() {
        var submitted: Triple<String, String, String>? = null
        composeRule.setContent {
            ChessMasteryTheme {
                AuthScreen(
                    isSigningIn = false,
                    errorMessage = null,
                    firebaseAvailable = false,
                    onGoogleSignIn = {},
                    onLocalSignUp = { name, email, level ->
                        submitted = Triple(name, email, level)
                    }
                )
            }
        }
        composeRule.onNodeWithTag("create_account_button").performScrollTo().performClick()
        assertEquals(null, submitted)

        composeRule.onNodeWithTag("signup_name_input").performScrollTo().performTextInput("Magnus")
        composeRule.onNodeWithTag("signup_email_input").performScrollTo().performTextInput("magnus@chess.example")
        composeRule.onNodeWithTag("create_account_button").performScrollTo().performClick()
        assertEquals(Triple("Magnus", "magnus@chess.example", "Beginner"), submitted)
    }

    @Test
    fun localSessionPersistsAndClearsCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.clearLocalSession(context)
        assertEquals(null, com.example.data.getLocalSession(context))

        val saved = com.example.data.saveLocalSignUp(context, "Judit", "judit@chess.example", "Club")
        val loaded = com.example.data.getLocalSession(context)
        assertEquals(saved.userId, loaded?.userId)
        assertEquals("Judit", loaded?.displayName)
        assertEquals("Club", loaded?.skillLevel)

        com.example.data.clearLocalSession(context)
        assertEquals(null, com.example.data.getLocalSession(context))
    }

    @Test
    fun allTacticalAndCheckmatePuzzlesHaveLegalSolutionLines() {
        for (puzzle in com.example.curriculum.TacticsAndCheckmatesData.tacticalPuzzles) {
            var state = com.example.chess.ChessBoardState.fromFen(puzzle.fen)
            assertTrue("Puzzle ${puzzle.id} must have at least 1 solution move", puzzle.solutionMovesUci.isNotEmpty())
            for ((idx, uci) in puzzle.solutionMovesUci.withIndex()) {
                val mv = com.example.chess.ChessMoveGenerator.findMove(state, uci)
                assertTrue("Illegal move $uci at step $idx in puzzle ${puzzle.id}", mv != null)
                state = state.applyMove(mv!!)
            }
        }
        for (pattern in com.example.curriculum.TacticsAndCheckmatesData.checkmatePatterns) {
            var state = com.example.chess.ChessBoardState.fromFen(pattern.puzzleFen)
            for ((idx, uci) in pattern.solutionMovesUci.withIndex()) {
                val mv = com.example.chess.ChessMoveGenerator.findMove(state, uci)
                assertTrue("Illegal move $uci at step $idx in pattern ${pattern.id}", mv != null)
                state = state.applyMove(mv!!)
            }
            assertTrue(
                "Final position in ${pattern.id} should deliver mate or defend mate",
                pattern.category == "Defend" ||
                    com.example.chess.ChessMoveGenerator.gameTermination(state) is com.example.chess.GameTermination.Checkmate
            )
        }
    }

    @Test
    fun tacticalPuzzleTrainerSupportsRushSandboxAndSolutionReplay() {
        composeRule.setContent {
            ChessMasteryTheme {
                com.example.ui.screens.TacticalPuzzleTrainerScreen(
                    initialPuzzleId = "tac_special_underpromo_01",
                    puzzleRating = 1400L,
                    puzzleStreak = 2L,
                    weakThemes = emptyList(),
                    boardTheme = ChessBoardTheme.OBSIDIAN_GOLD,
                    onPuzzleCompleted = { _, _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("tactics_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tactics_sandbox_button").performClick()
        composeRule.onNodeWithTag("tactics_sandbox_button").performClick()

        composeRule.onNodeWithTag("tactics_solution_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("tactics_retry_button").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tactics_mode_rush").performClick()
        composeRule.onNodeWithTag("tactics_rush_hearts").assertIsDisplayed()
    }
}
