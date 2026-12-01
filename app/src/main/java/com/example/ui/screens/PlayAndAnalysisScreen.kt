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
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.AiDifficulty
import com.example.chess.AiStyle
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.AiCoachProvider
import com.example.data.UserProfile
import com.example.ui.components.AcademyCard
import com.example.ui.components.AiProviderToggle
import com.example.ui.components.BoardThemePickerDialog
import com.example.ui.components.EvalBar
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.components.PgnFenDialog
import com.example.ui.components.classificationColor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.PlayUiState
import com.example.ui.viewmodel.PlayViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayAndAnalysisScreen(
    viewModel: PlayViewModel,
    boardTheme: ChessBoardTheme,
    aiProvider: AiCoachProvider,
    groqConfigured: Boolean,
    userProfile: UserProfile,
    onChangeBoardTheme: (ChessBoardTheme) -> Unit,
    onSelectAiProvider: (AiCoachProvider) -> Unit,
    onOpenRecommendedLesson: (String) -> Unit,
    modifier: Modifier = Modifier,
    geminiConfigured: Boolean = true,
    onOpenKeySettings: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPgnDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("PLAY") } // "PLAY" or "ANALYSIS"

    if (showThemeDialog) {
        BoardThemePickerDialog(
            currentTheme = boardTheme,
            onSelectTheme = onChangeBoardTheme,
            onDismiss = { showThemeDialog = false }
        )
    }
    if (showPgnDialog) {
        PgnFenDialog(
            currentFen = state.boardState.toFen(),
            currentPgn = state.exportCurrentPgn(),
            onImportFen = viewModel::importFen,
            onImportPgn = viewModel::importPgn,
            onDismiss = { showPgnDialog = false }
        )
    }

    val selectedAnalyzed = state.selectedAnalyzedMove
    val displayedBoard = if (activeTab == "ANALYSIS" && selectedAnalyzed != null) {
        com.example.chess.ChessBoardState.fromFen(selectedAnalyzed.fenBefore)
    } else {
        state.boardState
    }
    val suggestedArrow: Pair<Square, Square>? = if (activeTab == "ANALYSIS" && selectedAnalyzed != null && selectedAnalyzed.bestAlternativeUci.length >= 4) {
        val f = Square.fromAlgebraic(selectedAnalyzed.bestAlternativeUci.substring(0, 2))
        val t = Square.fromAlgebraic(selectedAnalyzed.bestAlternativeUci.substring(2, 4))
        if (f != null && t != null) f to t else null
    } else null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 780.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("play_and_analysis_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PLAY" to "Play & Train", "ANALYSIS" to "Game Analysis").forEach { (key, label) ->
                            val selected = activeTab == key
                            FilterChip(
                                selected = selected,
                                onClick = { activeTab = key },
                                modifier = Modifier.testTag("tab_${key.lowercase()}"),
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { showThemeDialog = true }, modifier = Modifier.testTag("open_board_theme_picker")) {
                            Icon(Icons.Filled.Palette, contentDescription = "Board themes", tint = MetallicGold)
                        }
                        IconButton(onClick = { showPgnDialog = true }, modifier = Modifier.testTag("open_pgn_fen_dialog")) {
                            Icon(Icons.Filled.Code, contentDescription = "Import or Export PGN and FEN", tint = ChampagneGold)
                        }
                    }
                }
            }

            item {
                if (isWide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            BoardPane(
                                state = state,
                                displayedBoard = displayedBoard,
                                boardTheme = boardTheme,
                                activeTab = activeTab,
                                suggestedArrow = suggestedArrow,
                                onMove = viewModel::onPlayerMove,
                                onUndo = viewModel::undoMove,
                                onFlip = viewModel::flipBoard,
                                onNewGame = { viewModel.newGame() }
                            )
                        }
                        Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (activeTab == "PLAY") {
                                PlayControlsPane(
                                    state = state,
                                    viewModel = viewModel,
                                    aiProvider = aiProvider,
                                    userProfile = userProfile,
                                    onAnalyzeClicked = {
                                        activeTab = "ANALYSIS"
                                        viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile)
                                    }
                                )
                            } else {
                                AnalysisPane(
                                    state = state,
                                    aiProvider = aiProvider,
                                    groqConfigured = groqConfigured,
                                    geminiConfigured = geminiConfigured,
                                    onSelectAiProvider = onSelectAiProvider,
                                    onOpenKeySettings = onOpenKeySettings,
                                    onRunAnalysis = { viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile) },
                                    onSelectPly = { ply -> viewModel.selectAnalysisPly(ply, aiProvider) },
                                    onRetryAi = { ply -> viewModel.fetchAiCoachExplanationForPly(ply, aiProvider) },
                                    onOpenRecommendedLesson = onOpenRecommendedLesson
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BoardPane(
                            state = state,
                            displayedBoard = displayedBoard,
                            boardTheme = boardTheme,
                            activeTab = activeTab,
                            suggestedArrow = suggestedArrow,
                            onMove = viewModel::onPlayerMove,
                            onUndo = viewModel::undoMove,
                            onFlip = viewModel::flipBoard,
                            onNewGame = { viewModel.newGame() }
                        )
                        if (activeTab == "PLAY") {
                            PlayControlsPane(
                                state = state,
                                viewModel = viewModel,
                                aiProvider = aiProvider,
                                userProfile = userProfile,
                                onAnalyzeClicked = {
                                    activeTab = "ANALYSIS"
                                    viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile)
                                }
                            )
                        } else {
                            AnalysisPane(
                                state = state,
                                aiProvider = aiProvider,
                                groqConfigured = groqConfigured,
                                geminiConfigured = geminiConfigured,
                                onSelectAiProvider = onSelectAiProvider,
                                onOpenKeySettings = onOpenKeySettings,
                                onRunAnalysis = { viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile) },
                                onSelectPly = { ply -> viewModel.selectAnalysisPly(ply, aiProvider) },
                                onRetryAi = { ply -> viewModel.fetchAiCoachExplanationForPly(ply, aiProvider) },
                                onOpenRecommendedLesson = onOpenRecommendedLesson
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardPane(
    state: PlayUiState,
    displayedBoard: com.example.chess.ChessBoardState,
    boardTheme: ChessBoardTheme,
    activeTab: String,
    suggestedArrow: Pair<Square, Square>?,
    onMove: (com.example.chess.ChessMove) -> Unit,
    onUndo: () -> Unit,
    onFlip: () -> Unit,
    onNewGame: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        val evalScore = if (activeTab == "ANALYSIS" && state.selectedAnalyzedMove != null) {
            state.selectedAnalyzedMove!!.evalAfterCpWhite
        } else state.evalScoreCpWhite
        EvalBar(scoreCpWhite = evalScore, mateInMoves = state.evalMateInMoves)
        Spacer(Modifier.height(8.dp))

        InteractiveChessboard(
            boardState = displayedBoard,
            theme = boardTheme,
            flipped = state.flipped,
            interactive = activeTab == "PLAY" && state.termination is GameTermination.InProgress && !state.isAiThinking,
            allowedSide = if (state.vsAiEnabled) state.playerColor else null,
            lastMove = state.lastMove,
            suggestedArrow = suggestedArrow,
            onMoveSelected = onMove,
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusText = when {
                state.isAiThinking -> "Coach AI is thinking..."
                state.termination !is GameTermination.InProgress -> state.termination.label()
                state.moveHistory.isEmpty() && activeTab == "PLAY" -> "Your move — tap or drag a piece"
                displayedBoard.sideToMove == PieceColor.WHITE -> "White to move"
                else -> "Black to move"
            }
            Text(statusText, style = MaterialTheme.typography.titleSmall, color = ChampagneGold, modifier = Modifier.weight(1f))
            Row {
                IconButton(onClick = onUndo, modifier = Modifier.size(48.dp).testTag("play_undo_button")) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo move", tint = IvoryText)
                }
                IconButton(onClick = onFlip, modifier = Modifier.size(48.dp).testTag("play_flip_button")) {
                    Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Flip board", tint = IvoryText)
                }
                IconButton(onClick = onNewGame, modifier = Modifier.size(48.dp).testTag("play_restart_button")) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Restart game", tint = MetallicGold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayControlsPane(
    state: PlayUiState,
    viewModel: PlayViewModel,
    aiProvider: AiCoachProvider,
    userProfile: UserProfile,
    onAnalyzeClicked: () -> Unit
) {
    if (!state.guidedWarning.isNullOrBlank()) {
        Surface(
            color = EvalInaccuracy.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, EvalInaccuracy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = "Guided warning", tint = EvalInaccuracy)
                Spacer(Modifier.width(8.dp))
                Text(state.guidedWarning, style = MaterialTheme.typography.bodySmall, color = IvoryText)
            }
        }
    }
    if (!state.pgnStatusMessage.isNullOrBlank()) {
        Text(state.pgnStatusMessage, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
    }

    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Text("MATCH & TRAINING SETUP", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Play vs Academy AI", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            Switch(
                checked = state.vsAiEnabled,
                onCheckedChange = { viewModel.updateSettings(vsAi = it) },
                colors = SwitchDefaults.colors(checkedThumbColor = MetallicGold, checkedTrackColor = DeepGoldContainer)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Guided Coaching Alerts", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            Switch(
                checked = state.guidedTrainingMode,
                onCheckedChange = { viewModel.updateSettings(guided = it) },
                colors = SwitchDefaults.colors(checkedThumbColor = MetallicGold, checkedTrackColor = DeepGoldContainer)
            )
        }

        if (state.vsAiEnabled) {
            Spacer(Modifier.height(6.dp))
            Text("Side:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PieceColor.entries.forEach { col ->
                    FilterChip(
                        selected = state.playerColor == col,
                        onClick = { viewModel.newGame(playerColor = col) },
                        label = { Text(col.name) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("AI Difficulty (${state.aiDifficulty.displayName} • ~${state.aiDifficulty.estimatedElo}):", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AiDifficulty.entries.forEach { tier ->
                    FilterChip(
                        selected = state.aiDifficulty == tier,
                        onClick = { viewModel.updateSettings(difficulty = tier) },
                        label = { Text("${tier.tier}. ${tier.estimatedElo}") }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("AI Style:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AiStyle.entries.forEach { st ->
                    FilterChip(
                        selected = state.aiStyle == st,
                        onClick = { viewModel.updateSettings(style = st) },
                        label = { Text(st.displayName) }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        GoldPrimaryButton(
            text = if (state.isAnalyzingGame) "Analyzing..." else "Analyze Game & Save",
            onClick = onAnalyzeClicked,
            enabled = state.moveHistory.isNotEmpty() && !state.isAnalyzingGame,
            modifier = Modifier.fillMaxWidth(),
            testTag = "analyze_game_button"
        )
    }

    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Text("MOVE HISTORY (${state.sanHistory.size} plies)", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(8.dp))
        if (state.sanHistory.isEmpty()) {
            Text("Make a move on the chessboard to start.", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.sanHistory.chunked(2).forEachIndexed { pairIdx, pair ->
                    val whiteSan = pair.getOrNull(0).orEmpty()
                    val blackSan = pair.getOrNull(1).orEmpty()
                    Text(
                        text = "${pairIdx + 1}. $whiteSan $blackSan",
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalysisPane(
    state: PlayUiState,
    aiProvider: AiCoachProvider,
    groqConfigured: Boolean,
    geminiConfigured: Boolean,
    onSelectAiProvider: (AiCoachProvider) -> Unit,
    onOpenKeySettings: (() -> Unit)?,
    onRunAnalysis: () -> Unit,
    onSelectPly: (Int) -> Unit,
    onRetryAi: (Int) -> Unit,
    onOpenRecommendedLesson: (String) -> Unit
) {
    AiProviderToggle(
        selected = aiProvider,
        groqConfigured = groqConfigured,
        geminiConfigured = geminiConfigured,
        onSelect = onSelectAiProvider,
        onOpenKeySettings = onOpenKeySettings
    )

    if (state.isAnalyzingGame) {
        AcademyCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MetallicGold, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Evaluating moves ply-by-ply...", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }
        return
    }

    if (state.analyzedMoves.isEmpty()) {
        AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Analytics, contentDescription = null, tint = MetallicGold)
            Spacer(Modifier.height(6.dp))
            Text("Post-Game Analysis & Coach", style = MaterialTheme.typography.titleMedium, color = IvoryText)
            Text(
                if (state.moveHistory.isEmpty()) {
                    "Play a few moves in Play & Train (or import a PGN with the </> icon above), then come back here for a full move-by-move coaching breakdown."
                } else {
                    "Check every move's accuracy, spot key turning points, and get clear Gemini or Groq coaching."
                },
                style = MaterialTheme.typography.bodySmall,
                color = WarmGrey
            )
            Spacer(Modifier.height(10.dp))
            GoldPrimaryButton(
                text = "Run Full Analysis",
                onClick = onRunAnalysis,
                enabled = state.moveHistory.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                testTag = "run_full_analysis_button"
            )
        }
        return
    }

    // Accuracy & Phase Overview
    AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("WHITE ACCURACY", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
                Text("${state.analysisAccuracyWhite}%", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("BLACK ACCURACY", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
                Text("${state.analysisAccuracyBlack}%", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
            }
        }
        Spacer(Modifier.height(10.dp))
        val phaseBreakdown = listOf("Opening", "Middlegame", "Endgame").mapNotNull { phase ->
            val phaseMoves = state.analyzedMoves.filter { it.phase == phase }
            if (phaseMoves.isEmpty()) null else {
                val avgLoss = phaseMoves.map { it.centipawnLoss }.average().toInt()
                "$phase: avg ${avgLoss}cp loss"
            }
        }
        if (phaseBreakdown.isNotEmpty()) {
            Text(phaseBreakdown.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
        }
        if (state.turningPoints.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text("Turning Points (${state.turningPoints.size}):", style = MaterialTheme.typography.labelSmall, color = EvalInaccuracy)
            Spacer(Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.turningPoints.forEach { tp ->
                    val col = classificationColor(tp.classification)
                    Surface(
                        onClick = { onSelectPly(tp.plyIndex) },
                        shape = RoundedCornerShape(8.dp),
                        color = col.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, col)
                    ) {
                        Text(
                            text = "${tp.moveNumber}. ${tp.san} (${tp.classification.label})",
                            style = MaterialTheme.typography.labelSmall,
                            color = col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    // Move Scrubber Pills
    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Text("TAP ANY MOVE TO INSPECT", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            state.analyzedMoves.forEach { move ->
                val selected = move.plyIndex == state.selectedAnalysisPly
                val col = classificationColor(move.classification)
                Surface(
                    onClick = { onSelectPly(move.plyIndex) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) DeepGoldContainer else ElevatedGraphite,
                    border = BorderStroke(1.dp, if (selected) MetallicGold else col.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${move.moveNumber}${if (move.mover == PieceColor.WHITE) "." else "..."} ${move.san}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) ChampagneGold else col,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }

    // Structured Coaching Card: YOUR MOVE / COACH / ALTERNATIVE / WHY IT MATTERS
    val focused = state.selectedAnalyzedMove
    if (focused != null) {
        val review = state.coachReviewsByPly[focused.plyIndex]
        val col = classificationColor(focused.classification)
        AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOUR MOVE: ${focused.san}",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = col.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, col),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${focused.classification.label} (-${focused.centipawnLoss}cp)",
                        style = MaterialTheme.typography.labelSmall,
                        color = col,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("ALTERNATIVE (Engine Best)", style = MaterialTheme.typography.labelSmall, color = EvalBest)
            Text(focused.bestAlternativeSan, style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Spacer(Modifier.height(8.dp))

            if (state.isFetchingAiReview) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MetallicGold)
                    Spacer(Modifier.width(8.dp))
                    Text("Generating ${aiProvider.displayName} coach review...", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                }
            } else if (review != null) {
                Text("COACH", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Text(review.yourMoveNote, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Text("ALTERNATIVE PLAN", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                Text(review.alternativeNote, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                Text("WHY IT MATTERS", style = MaterialTheme.typography.labelSmall, color = EvalBest)
                Text(review.whyItMatters, style = MaterialTheme.typography.bodySmall, color = IvoryText)
            } else if (state.aiReviewError != null) {
                Text(state.aiReviewError, style = MaterialTheme.typography.bodySmall, color = EvalBlunder)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlinedButton(text = "Retry AI Coach", onClick = { onRetryAi(focused.plyIndex) })
                    if (onOpenKeySettings != null) {
                        GoldOutlinedButton(text = "AI Keys", onClick = onOpenKeySettings)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            val suggestedCategory = when (focused.phase) {
                "Opening" -> "OPENINGS"
                "Endgame" -> "ENDGAME"
                else -> "TACTICS"
            }
            GoldOutlinedButton(
                text = "Study Recommended ${focused.phase} Lesson",
                onClick = { onOpenRecommendedLesson(suggestedCategory) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
