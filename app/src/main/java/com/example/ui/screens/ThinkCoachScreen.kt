package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.ChessMoveGenerator
import com.example.chess.PgnCodec
import com.example.curriculum.ThinkTrainingMode
import com.example.data.AiCoachProvider
import com.example.ui.components.AcademyCard
import com.example.ui.components.AiProviderToggle
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.ThinkCoachViewModel
import com.example.ui.viewmodel.ThinkStep

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThinkCoachScreen(
    viewModel: ThinkCoachViewModel,
    boardTheme: ChessBoardTheme,
    aiProvider: AiCoachProvider,
    groqConfigured: Boolean,
    onSelectAiProvider: (AiCoachProvider) -> Unit,
    onExerciseCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    geminiConfigured: Boolean = true,
    onOpenKeySettings: (() -> Unit)? = null,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scenario = state.scenario

    BoxWithConstraints(modifier = modifier.fillMaxSize().testTag("think_coach_screen")) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.weight(0.85f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSize = minOf(
                        maxWidth * 0.92f,
                        (maxHeight - 96.dp),
                        boardSizePreset.tabletMaxDp.dp
                    ).coerceAtLeast(210.dp)
                    ThinkBoardSection(
                        state = state,
                        boardTheme = boardTheme,
                        viewModel = viewModel,
                        aiProvider = aiProvider,
                        onExerciseCompleted = onExerciseCompleted,
                        boardModifier = Modifier.size(boardSize)
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1.15f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column {
                            Text("THINK BEFORE YOU MOVE", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
                            Text("7-Step Personal Chess Coach", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
                            Text(
                                text = "Follow 7 quick questions before you move to build calm, Grandmaster-style calculation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmGrey
                            )
                            Spacer(Modifier.height(8.dp))
                            AiProviderToggle(
                                selected = aiProvider,
                                groqConfigured = groqConfigured,
                                geminiConfigured = geminiConfigured,
                                onSelect = onSelectAiProvider,
                                onOpenKeySettings = onOpenKeySettings
                            )
                        }
                    }
                    item {
                        ThinkModeChips(state = state, viewModel = viewModel)
                    }
                    item {
                        ThinkStepperRow(state = state, viewModel = viewModel)
                    }
                    item {
                        ThinkStepCard(state, viewModel, aiProvider, onExerciseCompleted, onOpenKeySettings)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text("THINK BEFORE YOU MOVE", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
                        Text("7-Step Personal Chess Coach", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
                        Text(
                            text = "Follow 7 quick questions before you move to build calm, Grandmaster-style calculation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGrey
                        )
                        Spacer(Modifier.height(8.dp))
                        AiProviderToggle(
                            selected = aiProvider,
                            groqConfigured = groqConfigured,
                            geminiConfigured = geminiConfigured,
                            onSelect = onSelectAiProvider,
                            onOpenKeySettings = onOpenKeySettings
                        )
                    }
                }
                item { ThinkModeChips(state = state, viewModel = viewModel) }
                item { ThinkStepperRow(state = state, viewModel = viewModel) }
                item {
                    val portraitSize = minOf(
                        maxWidth - 32.dp,
                        maxHeight * 0.43f,
                        boardSizePreset.portraitMaxDp.dp
                    ).coerceAtLeast(200.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ThinkBoardSection(
                            state = state,
                            boardTheme = boardTheme,
                            viewModel = viewModel,
                            aiProvider = aiProvider,
                            onExerciseCompleted = onExerciseCompleted,
                            boardModifier = Modifier.size(portraitSize)
                        )
                        ThinkStepCard(state, viewModel, aiProvider, onExerciseCompleted, onOpenKeySettings)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThinkModeChips(
    state: com.example.ui.viewmodel.ThinkCoachUiState,
    viewModel: ThinkCoachViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThinkTrainingMode.entries.forEach { mode ->
            val selected = state.selectedMode == mode
            FilterChip(
                selected = selected,
                onClick = { viewModel.selectMode(mode) },
                modifier = Modifier.testTag("think_mode_${mode.name.lowercase()}"),
                label = { Text(mode.title) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepGoldContainer,
                    selectedLabelColor = ChampagneGold,
                    containerColor = ElevatedGraphite,
                    labelColor = WarmGrey
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = HairlineBorder,
                    selectedBorderColor = MetallicGold
                )
            )
        }
    }
}

@Composable
private fun ThinkStepperRow(
    state: com.example.ui.viewmodel.ThinkCoachUiState,
    viewModel: ThinkCoachViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ThinkStep.entries.forEach { step ->
            val active = state.currentStep == step
            val done = step.ordinal < state.currentStep.ordinal
            Surface(
                onClick = { viewModel.goToStep(step) },
                shape = RoundedCornerShape(10.dp),
                color = when {
                    active -> DeepGoldContainer
                    done -> ElevatedGraphite
                    else -> ElevatedGraphite.copy(alpha = 0.5f)
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        active -> MetallicGold
                        done -> EvalBest.copy(alpha = 0.6f)
                        else -> HairlineBorder
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${step.number}. ${step.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ChampagneGold else if (done) EvalBest else WarmGrey
                    )
                }
            }
        }
    }
}

@Composable
private fun ThinkBoardSection(
    state: com.example.ui.viewmodel.ThinkCoachUiState,
    boardTheme: ChessBoardTheme,
    viewModel: ThinkCoachViewModel,
    aiProvider: AiCoachProvider,
    onExerciseCompleted: () -> Unit,
    boardModifier: Modifier = Modifier.fillMaxWidth().widthIn(max = 340.dp)
) {
    val boardInteractive = state.currentStep == ThinkStep.STEP_3_CANDIDATES ||
        state.currentStep == ThinkStep.STEP_6_SELECT_MOVE
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        InteractiveChessboard(
            boardState = state.boardState,
            theme = boardTheme,
            interactive = boardInteractive,
            lastMove = state.chosenMove,
            onMoveSelected = { move ->
                when (state.currentStep) {
                    ThinkStep.STEP_3_CANDIDATES -> viewModel.toggleCandidateMove(move)
                    ThinkStep.STEP_6_SELECT_MOVE -> viewModel.submitFinalMove(move, aiProvider, onExerciseCompleted)
                    else -> Unit
                }
            },
            modifier = boardModifier
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = when (state.currentStep) {
                ThinkStep.STEP_3_CANDIDATES -> "Tap pieces on the board to log 2–3 candidate moves (board stays fixed)."
                ThinkStep.STEP_6_SELECT_MOVE -> "Play your final chosen move on the board now."
                ThinkStep.STEP_7_FEEDBACK -> "Scenario: ${state.scenario.title}"
                else -> "Inspect the position carefully before advancing."
            },
            style = MaterialTheme.typography.bodySmall,
            color = WarmGrey
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThinkStepCard(
    state: com.example.ui.viewmodel.ThinkCoachUiState,
    viewModel: ThinkCoachViewModel,
    aiProvider: AiCoachProvider,
    onExerciseCompleted: () -> Unit,
    onOpenKeySettings: (() -> Unit)? = null
) {
    val scenario = state.scenario
    AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STEP ${state.currentStep.number}: ${state.currentStep.title.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = MetallicGold
            )
            Surface(
                onClick = { viewModel.retryScenario() },
                shape = RoundedCornerShape(8.dp),
                color = ElevatedGraphite
            ) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset scenario", tint = ChampagneGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        when (state.currentStep) {
            ThinkStep.STEP_1_UNDERSTAND -> {
                Text(scenario.questionUnderstandKingSafety, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Scan: King safety • Piece activity • Pawn structure • Undefended pieces • Positional weaknesses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                OptionChecklist(
                    options = scenario.understandOptions,
                    selected = state.selectedUnderstandOption,
                    correct = scenario.expectedUnderstandOption,
                    onSelect = viewModel::selectUnderstandOption
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Next: Identify Threats",
                    onClick = viewModel::advanceStep,
                    enabled = state.selectedUnderstandOption != null,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "think_next_step_1"
                )
            }

            ThinkStep.STEP_2_THREATS -> {
                Text(scenario.threatQuestion, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(10.dp))
                OptionChecklist(
                    options = scenario.threatOptions,
                    selected = state.selectedThreatOption,
                    correct = scenario.expectedThreatOption,
                    onSelect = viewModel::selectThreatOption
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Next: Generate Candidate Moves",
                    onClick = viewModel::advanceStep,
                    enabled = state.selectedThreatOption != null,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "think_next_step_2"
                )
            }

            ThinkStep.STEP_3_CANDIDATES -> {
                Text("Select 2–3 Candidate Moves", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Text(
                    "Always include Checks, Captures, and Threats before settling on a quiet positional move.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                Text("Your Selected Candidates:", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Spacer(Modifier.height(6.dp))
                if (state.candidateMovesSan.isEmpty()) {
                    Text("Tap moves on the board or pick from candidate prompts below.", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.candidateMovesSan.forEach { san ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepGoldContainer,
                                border = BorderStroke(1.dp, MetallicGold)
                            ) {
                                Text(san, style = MaterialTheme.typography.labelMedium, color = ChampagneGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Quick Candidate Prompts:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    scenario.recommendedCandidatesUci.forEach { uci ->
                        val move = ChessMoveGenerator.findMove(state.boardState, uci)
                        if (move != null) {
                            val san = PgnCodec.toSan(state.boardState, move)
                            val isAdded = state.candidateMovesSan.contains(san)
                            FilterChip(
                                selected = isAdded,
                                onClick = { viewModel.addRecommendedCandidate(uci) },
                                label = { Text(san) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Next: Calculate Variations",
                    onClick = viewModel::advanceStep,
                    enabled = state.candidateMovesSan.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "think_next_step_3"
                )
            }

            ThinkStep.STEP_4_VARIATIONS -> {
                Text("Calculate Forcing Responses", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Text(scenario.variationPrompt, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.calculationNotes,
                    onValueChange = viewModel::updateCalculationNotes,
                    label = { Text("Your variation notes (optional)") },
                    placeholder = { Text("If I play ..., opponent responds ..., then I have ...") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Next: Evaluate Position",
                    onClick = viewModel::advanceStep,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "think_next_step_4"
                )
            }

            ThinkStep.STEP_5_EVALUATE -> {
                Text("Compare Your Candidate Evaluations", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Text(
                    "Weigh material, king safety, piece activity, pawn structure, and tactical safety.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                OptionChecklist(
                    options = scenario.evalOptions,
                    selected = state.selectedEvalOption,
                    correct = scenario.expectedEvalSummary,
                    onSelect = viewModel::selectEvalOption
                )
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Final Step: Play Your Move",
                    onClick = viewModel::advanceStep,
                    enabled = state.selectedEvalOption != null,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "think_next_step_5"
                )
            }

            ThinkStep.STEP_6_SELECT_MOVE -> {
                Text("Execute the Best Move on the Board", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Use your candidate list (${state.candidateMovesSan.joinToString(", ").ifBlank { "none" }}) and make your move directly on the chessboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                if (state.revealedHintsCount > 0) {
                    scenario.progressiveHints.take(state.revealedHintsCount).forEachIndexed { idx, hint ->
                        Surface(
                            color = DeepGoldContainer,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = "Hint ${idx + 1}: $hint",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                if (state.revealedHintsCount < scenario.progressiveHints.size) {
                    GoldOutlinedButton(
                        text = "Progressive Hint (${state.revealedHintsCount}/${scenario.progressiveHints.size})",
                        onClick = viewModel::revealNextHint,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "think_hint_button"
                    )
                }
            }

            ThinkStep.STEP_7_FEEDBACK -> {
                val playedBest = state.chosenMoveSan?.trimEnd('+', '#') == scenario.bestMoveSan.trimEnd('+', '#')
                Surface(
                    color = if (playedBest) EvalBest.copy(alpha = 0.14f) else DeepGoldContainer,
                    border = BorderStroke(1.dp, if (playedBest) EvalBest else MetallicGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (playedBest) "Great Decision: ${state.chosenMoveSan}" else "Good Try (${state.chosenMoveSan}) • Strongest Move: ${scenario.bestMoveSan}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (playedBest) EvalBest else ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.engineEvalFormatted.isNotBlank()) {
                            Text("Deterministic Engine Eval: ${state.engineEvalFormatted}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(scenario.coachSummary, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }

                Spacer(Modifier.height(10.dp))
                if (state.isLoadingAiFeedback) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MetallicGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Generating ${aiProvider.displayName} coaching breakdown...", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    }
                } else if (state.aiFeedback != null) {
                    val fb = state.aiFeedback
                    FeedbackSection("Why Move Works / Fails", fb.whyMoveGoodOrBad)
                    FeedbackSection("Best Alternative", fb.bestAlternativeExplanation)
                    FeedbackSection("Key Idea", fb.missedIdea)
                    FeedbackSection("Opponent Counterplay", fb.opponentCounterplay)
                    FeedbackSection("Pattern Habit", fb.patternRecognitionTip)
                } else if (state.aiFeedbackError != null) {
                    Text(state.aiFeedbackError, style = MaterialTheme.typography.bodySmall, color = EvalBlunder)
                    if (onOpenKeySettings != null) {
                        Spacer(Modifier.height(6.dp))
                        GoldOutlinedButton(
                            text = "Configure AI Keys",
                            onClick = onOpenKeySettings
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.coachFollowupQuestion,
                    onValueChange = viewModel::updateFollowupQuestion,
                    label = { Text("Ask Coach Why?") },
                    placeholder = { Text("Why wouldn't another move work here?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlinedButton(
                        text = if (state.isAskingCoach) "Asking..." else "Ask Coach",
                        onClick = { viewModel.askCoachFollowup(aiProvider) },
                        enabled = !state.isAskingCoach && state.coachFollowupQuestion.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    )
                    GoldPrimaryButton(
                        text = "Try Another",
                        onClick = {
                            val nextIdx = (ThinkTrainingMode.entries.indexOf(state.selectedMode) + 1) % ThinkTrainingMode.entries.size
                            viewModel.selectMode(ThinkTrainingMode.entries[nextIdx])
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!state.coachFollowupReply.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(color = ElevatedGraphite, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp)) {
                            Icon(Icons.Filled.Psychology, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(state.coachFollowupReply, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChecklist(
    options: List<String>,
    selected: String?,
    correct: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val isChosen = selected == option
            val showReveal = selected != null
            val isRight = option == correct
            val border = when {
                showReveal && isRight -> EvalBest
                showReveal && isChosen && !isRight -> EvalBlunder
                isChosen -> MetallicGold
                else -> HairlineBorder
            }
            Surface(
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(10.dp),
                color = if (isChosen) DeepGoldContainer else ElevatedGraphite,
                border = BorderStroke(1.dp, border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (showReveal && isRight) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = EvalBest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                    } else if (showReveal && isChosen) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = "Review", tint = EvalBlunder, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(option, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                }
            }
        }
    }
}

@Composable
private fun FeedbackSection(title: String, body: String) {
    if (body.isBlank()) return
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = IvoryText)
    }
}
