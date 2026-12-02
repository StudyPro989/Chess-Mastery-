package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.curriculum.MindMapTopic
import com.example.data.AcademyRepository
import com.example.data.AiCoachService
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.clearLocalSession
import com.example.data.configureAppCheck
import com.example.data.getLocalSession
import com.example.data.isFirebaseAvailable
import com.example.data.onGoogleSignInClicked
import com.example.data.saveLocalSignUp
import com.example.data.signOut
import com.example.ui.components.AiKeysConfigDialog
import com.example.ui.components.AuthScreen
import com.example.ui.screens.AcademyHubScreen
import com.example.ui.screens.AcademySubModule
import com.example.ui.screens.CheckmateAcademyScreen
import com.example.ui.screens.ChessMindMapScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EndgameTrainerScreen
import com.example.ui.screens.KnowledgeLibraryScreen
import com.example.ui.screens.LearningRoadmapScreen
import com.example.ui.screens.OpeningsScreen
import com.example.ui.screens.PlayAndAnalysisScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TacticalPuzzleTrainerScreen
import com.example.ui.screens.ThinkCoachScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessMasteryTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PlayViewModel
import com.example.ui.viewmodel.ThinkCoachViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class MainHub(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    COACH("Coach", Icons.Filled.Psychology),
    PLAY("Play", Icons.Filled.SportsEsports),
    ACADEMY("Academy", Icons.Filled.School),
    PROGRESS("Progress", Icons.AutoMirrored.Filled.TrendingUp)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            ChessMasteryTheme {
                val context = LocalContext.current
                val firebaseAvailable = remember { isFirebaseAvailable(context) }

                if (!firebaseAvailable) {
                    var localSession by remember { mutableStateOf(getLocalSession(context)) }
                    val activeSession = localSession
                    if (activeSession == null) {
                        AuthScreen(
                            isSigningIn = false,
                            errorMessage = null,
                            firebaseAvailable = false,
                            onGoogleSignIn = {},
                            onLocalSignUp = { name, email, level ->
                                localSession = saveLocalSignUp(context, name, email, level)
                            }
                        )
                    } else {
                        key(activeSession.userId) {
                            ChessMasteryApp(
                                userId = activeSession.userId,
                                displayName = activeSession.displayName,
                                onSignOut = {
                                    clearLocalSession(context)
                                    localSession = null
                                }
                            )
                        }
                    }
                } else {
                    val scope = rememberCoroutineScope()
                    val credentialManager = remember {
                        runCatching { CredentialManager.create(context) }.getOrNull()
                    }
                    val currentUser by remember { Firebase.auth.authStateFlow() }
                        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                    var isSigningIn by remember { mutableStateOf(false) }
                    var authError by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(Unit) {
                        if (credentialManager != null && Firebase.auth.currentUser == null) {
                            attemptAutoSignIn(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { authError = null },
                                onUnauthenticated = {},
                                scope = scope
                            )
                        }
                    }

                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            isSigningIn = isSigningIn,
                            errorMessage = authError,
                            onGoogleSignIn = {
                                val cm = credentialManager
                                if (cm == null) {
                                    authError = "Google Credential Manager is unavailable on this device."
                                    return@AuthScreen
                                }
                                isSigningIn = true
                                authError = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = cm,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        authError = null
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSigningIn = false
                                        authError = "Sign-in was cancelled. Please select a Google account to continue."
                                    }
                                )
                            }
                        )
                    } else {
                        key(user.uid) {
                            ChessMasteryApp(
                                userId = user.uid,
                                displayName = user.displayName,
                                onSignOut = {
                                    credentialManager?.let { cm ->
                                        signOut(
                                            credentialManager = cm,
                                            scope = scope
                                        )
                                    } ?: runCatching { Firebase.auth.signOut() }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChessMasteryApp(
    userId: String,
    displayName: String?,
    onSignOut: (() -> Unit)?
) {
    val context = LocalContext.current
    val repository = remember(userId) { AcademyRepository(context) }
    val aiCoachService = remember(context) { AiCoachService(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$userId",
        factory = MainViewModel.Factory(userId, displayName, repository, aiCoachService)
    )
    val playViewModel: PlayViewModel = viewModel(
        key = "play_$userId",
        factory = PlayViewModel.Factory(userId, repository, aiCoachService)
    )
    val thinkCoachViewModel: ThinkCoachViewModel = viewModel(
        key = "think_$userId",
        factory = ThinkCoachViewModel.Factory(aiCoachService)
    )

    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeHub by rememberSaveable { mutableStateOf(MainHub.HOME) }
    var academySubModule by rememberSaveable { mutableStateOf(AcademySubModule.HUB) }
    var selectedTopicTargetId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiKeysDialog by remember { mutableStateOf(false) }

    if (showAiKeysDialog) {
        AiKeysConfigDialog(
            initialGroqKey = mainViewModel.currentGroqKey(),
            initialGeminiKey = mainViewModel.currentGeminiKey(),
            firebaseConfigured = isFirebaseAvailable(context),
            onSave = mainViewModel::saveAiKeys,
            onDismiss = {
                mainViewModel.clearModelLoadMessage()
                showAiKeysDialog = false
            },
            selectedGroqModel = uiState.selectedGroqModel,
            selectedGeminiModel = uiState.selectedGeminiModel,
            loadedGroqModels = uiState.loadedGroqModels,
            loadedGeminiModels = uiState.loadedGeminiModels,
            isLoadingGroqModels = uiState.isLoadingGroqModels,
            isLoadingGeminiModels = uiState.isLoadingGeminiModels,
            modelLoadMessage = uiState.modelLoadMessage,
            onLoadModels = mainViewModel::loadModelsForProvider,
            onSelectModel = mainViewModel::selectAiModel
        )
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusBanner()
        }
    }

    fun openTopic(topic: MindMapTopic) {
        selectedTopicTargetId = topic.targetItemId.ifBlank { null }
        when (topic.targetModule) {
            "OPENING" -> {
                activeHub = MainHub.ACADEMY
                academySubModule = AcademySubModule.OPENINGS
            }
            "TACTICS" -> {
                activeHub = MainHub.ACADEMY
                academySubModule = AcademySubModule.TACTICS
            }
            "CHECKMATE" -> {
                activeHub = MainHub.ACADEMY
                academySubModule = AcademySubModule.CHECKMATE
            }
            "ENDGAME" -> {
                activeHub = MainHub.ACADEMY
                academySubModule = AcademySubModule.ENDGAME
            }
            "THINK" -> {
                if (topic.targetItemId.isNotBlank()) {
                    thinkCoachViewModel.loadScenarioById(topic.targetItemId)
                }
                activeHub = MainHub.COACH
            }
            "ANALYSIS" -> {
                activeHub = MainHub.PLAY
            }
            else -> {
                activeHub = MainHub.ACADEMY
                academySubModule = AcademySubModule.LIBRARY
            }
        }
    }

    if (activeHub == MainHub.ACADEMY && academySubModule != AcademySubModule.HUB) {
        BackHandler {
            academySubModule = AcademySubModule.HUB
            selectedTopicTargetId = null
        }
    } else if (activeHub != MainHub.HOME) {
        BackHandler {
            activeHub = MainHub.HOME
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && !(activeHub == MainHub.ACADEMY && academySubModule != AcademySubModule.HUB)) {
                    NavigationBar(containerColor = CharcoalSlate) {
                        MainHub.entries.forEach { hub ->
                            val selected = activeHub == hub
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activeHub = hub
                                    if (hub == MainHub.ACADEMY) {
                                        academySubModule = AcademySubModule.HUB
                                    }
                                },
                                icon = { Icon(hub.icon, contentDescription = hub.label) },
                                label = { Text(hub.label) },
                                modifier = Modifier.testTag("nav_${hub.name.lowercase()}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MetallicGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = WarmGrey,
                                    unselectedTextColor = WarmGrey
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CharcoalSlate,
                        header = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_chess_emblem),
                                contentDescription = "Chess Mastery Academy",
                                modifier = Modifier.padding(top = 10.dp).size(40.dp)
                            )
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        MainHub.entries.forEach { hub ->
                            val selected = activeHub == hub
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activeHub = hub
                                    if (hub == MainHub.ACADEMY) {
                                        academySubModule = AcademySubModule.HUB
                                    }
                                },
                                icon = { Icon(hub.icon, contentDescription = hub.label) },
                                label = { Text(hub.label) },
                                modifier = Modifier.testTag("rail_${hub.name.lowercase()}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MetallicGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = WarmGrey,
                                    unselectedTextColor = WarmGrey
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeHub) {
                        MainHub.HOME -> DashboardScreen(
                            uiState = uiState,
                            onContinueLearning = ::openTopic,
                            onOpenMindMap = {
                                activeHub = MainHub.ACADEMY
                                academySubModule = AcademySubModule.MIND_MAP
                            },
                            onOpenThinkCoach = { activeHub = MainHub.COACH },
                            onOpenPlayGame = { activeHub = MainHub.PLAY },
                            onOpenDailyPuzzle = {
                                selectedTopicTargetId = mainViewModel.adaptiveRecommendedPuzzle().id
                                activeHub = MainHub.ACADEMY
                                academySubModule = AcademySubModule.TACTICS
                            },
                            onAnalyzeSavedGame = { saved ->
                                playViewModel.loadSavedGameForAnalysis(saved, uiState.aiProvider)
                                activeHub = MainHub.PLAY
                            },
                            onRetrySync = mainViewModel::retryCloudSync
                        )

                        MainHub.COACH -> ThinkCoachScreen(
                            viewModel = thinkCoachViewModel,
                            boardTheme = uiState.boardTheme,
                            aiProvider = uiState.aiProvider,
                            groqConfigured = uiState.groqConfigured,
                            geminiConfigured = uiState.geminiConfigured,
                            onSelectAiProvider = mainViewModel::setAiProvider,
                            onOpenKeySettings = { showAiKeysDialog = true },
                            boardSizePreset = uiState.boardSizePreset,
                            onExerciseCompleted = {
                                val topicId = if (thinkCoachViewModel.uiState.value.scenario.id == "think_beginner_01") {
                                    "think_threats"
                                } else {
                                    "think_candidates"
                                }
                                mainViewModel.recordCalculationCompleted(topicId)
                            }
                        )

                        MainHub.PLAY -> PlayAndAnalysisScreen(
                            viewModel = playViewModel,
                            boardTheme = uiState.boardTheme,
                            aiProvider = uiState.aiProvider,
                            groqConfigured = uiState.groqConfigured,
                            geminiConfigured = uiState.geminiConfigured,
                            userProfile = uiState.profile,
                            onChangeBoardTheme = mainViewModel::setBoardTheme,
                            onSelectAiProvider = mainViewModel::setAiProvider,
                            onOpenKeySettings = { showAiKeysDialog = true },
                            boardSizePreset = uiState.boardSizePreset,
                            onChangeBoardSizePreset = mainViewModel::setBoardSizePreset,
                            onOpenRecommendedLesson = { category ->
                                activeHub = MainHub.ACADEMY
                                academySubModule = when (category) {
                                    "OPENINGS" -> AcademySubModule.OPENINGS
                                    "ENDGAME" -> AcademySubModule.ENDGAME
                                    else -> AcademySubModule.TACTICS
                                }
                            }
                        )

                        MainHub.ACADEMY -> when (academySubModule) {
                            AcademySubModule.HUB -> AcademyHubScreen(
                                uiState = uiState,
                                onSelectModule = { mod ->
                                    selectedTopicTargetId = null
                                    academySubModule = mod
                                }
                            )
                            AcademySubModule.MIND_MAP -> ChessMindMapScreen(
                                recommendedTopicId = uiState.recommendedNextTopic.id,
                                topicStatusProvider = mainViewModel::topicStatus,
                                onOpenTopic = ::openTopic,
                                onBack = { academySubModule = AcademySubModule.HUB }
                            )
                            AcademySubModule.OPENINGS -> OpeningsScreen(
                                initialOpeningId = selectedTopicTargetId,
                                boardTheme = uiState.boardTheme,
                                onOpeningVerified = { entry, acc -> mainViewModel.recordOpeningMastered(entry, acc) },
                                onBack = { academySubModule = AcademySubModule.HUB },
                                boardSizePreset = uiState.boardSizePreset
                            )
                            AcademySubModule.CHECKMATE -> CheckmateAcademyScreen(
                                initialPatternId = selectedTopicTargetId,
                                boardTheme = uiState.boardTheme,
                                onPatternCompleted = { pat, ok -> mainViewModel.recordCheckmateResult(pat, ok) },
                                onBack = { academySubModule = AcademySubModule.HUB },
                                boardSizePreset = uiState.boardSizePreset
                            )
                            AcademySubModule.TACTICS -> TacticalPuzzleTrainerScreen(
                                initialPuzzleId = selectedTopicTargetId,
                                puzzleRating = uiState.profile.puzzleRating,
                                puzzleStreak = uiState.profile.puzzleStreak,
                                weakThemes = uiState.profile.weakTacticalThemes,
                                boardTheme = uiState.boardTheme,
                                onPuzzleCompleted = { puz, solved, ms, hints ->
                                    mainViewModel.recordTacticalPuzzleResult(puz, solved, ms, hints)
                                },
                                onBack = { academySubModule = AcademySubModule.HUB },
                                boardSizePreset = uiState.boardSizePreset
                            )
                            AcademySubModule.ENDGAME -> EndgameTrainerScreen(
                                initialLessonId = selectedTopicTargetId,
                                boardTheme = uiState.boardTheme,
                                onEndgameCompleted = { lesson -> mainViewModel.recordEndgameCompleted(lesson) },
                                onBack = { academySubModule = AcademySubModule.HUB },
                                boardSizePreset = uiState.boardSizePreset
                            )
                            AcademySubModule.ROADMAP -> LearningRoadmapScreen(
                                allTopics = uiState.allTopics,
                                topicStatusProvider = mainViewModel::topicStatus,
                                onOpenTopic = ::openTopic,
                                onBack = { academySubModule = AcademySubModule.HUB }
                            )
                            AcademySubModule.LIBRARY -> KnowledgeLibraryScreen(
                                initialConceptId = selectedTopicTargetId,
                                boardTheme = uiState.boardTheme,
                                onConceptVerified = { concept -> mainViewModel.recordKnowledgeExerciseCompleted(concept) },
                                onBack = { academySubModule = AcademySubModule.HUB },
                                boardSizePreset = uiState.boardSizePreset
                            )
                        }

                        MainHub.PROGRESS -> ProgressScreen(
                            uiState = uiState,
                            onSelectBoardTheme = mainViewModel::setBoardTheme,
                            onSelectAiProvider = mainViewModel::setAiProvider,
                            onSelectDailyTarget = mainViewModel::setDailyTargetMinutes,
                            onStartRecommended = ::openTopic,
                            onSignOut = onSignOut,
                            onOpenKeySettings = { showAiKeysDialog = true },
                            onSelectBoardSizePreset = mainViewModel::setBoardSizePreset
                        )
                    }
                }
            }
        }
    }
}
