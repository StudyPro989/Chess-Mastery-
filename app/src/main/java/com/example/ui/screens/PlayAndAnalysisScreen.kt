package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.AiDifficulty
import com.example.chess.AiStyle
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessVariant
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.chess.TimeControlPreset
import com.example.chess.computeMaterialSummary
import com.example.data.AiCoachProvider
import com.example.data.UserProfile
import com.example.ui.components.AcademyCard
import com.example.ui.components.AiProviderToggle
import com.example.ui.components.BoardThemePickerDialog
import com.example.ui.components.BoardTransportControls
import com.example.ui.components.EvalBar
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.components.PgnFenDialog
import com.example.ui.components.PlayerBoardStrip
import com.example.ui.components.VerticalEvalBar
import com.example.ui.components.classificationColor
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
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
    onOpenKeySettings: (() -> Unit)? = null,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM,
    onChangeBoardSizePreset: ((BoardSizePreset) -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPgnDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("PLAY") } // "PLAY" or "ANALYSIS"

    LaunchedEffect(state.termination, state.moveHistory.size, state.gameSaved) {
        if (state.termination !is GameTermination.InProgress && !state.gameSaved && state.moveHistory.isNotEmpty()) {
            viewModel.saveFinishedGameIfNeeded(userProfile)
        }
    }

    if (showThemeDialog) {
        BoardThemePickerDialog(
            currentTheme = boardTheme,
            onSelectTheme = onChangeBoardTheme,
            onDismiss = { showThemeDialog = false },
            currentBoardSize = boardSizePreset,
            onSelectBoardSize = onChangeBoardSizePreset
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
        ChessBoardState.fromFen(selectedAnalyzed.fenBefore)
    } else {
        state.displayedPlayBoard
    }
    val displayedLastMove: ChessMove? = if (activeTab == "ANALYSIS" && selectedAnalyzed != null) {
        val prevIdx = (selectedAnalyzed.plyIndex - 1).coerceAtLeast(-1)
        if (prevIdx in state.moveHistory.indices) state.moveHistory[prevIdx] else null
    } else {
        state.displayedLastMove
    }
    val suggestedArrow: Pair<Square, Square>? =
        if (activeTab == "ANALYSIS" && selectedAnalyzed != null && selectedAnalyzed.bestAlternativeUci.length >= 4) {
            val f = Square.fromAlgebraic(selectedAnalyzed.bestAlternativeUci.substring(0, 2))
            val t = Square.fromAlgebraic(selectedAnalyzed.bestAlternativeUci.substring(2, 4))
            if (f != null && t != null) f to t else null
        } else null

    val evalScore = if (activeTab == "ANALYSIS" && selectedAnalyzed != null) {
        selectedAnalyzed.evalAfterCpWhite
    } else state.evalScoreCpWhite

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("play_and_analysis_screen")
    ) {
        val isWideTablet = maxWidth >= 760.dp

        if (isWideTablet) {
            // Chess.com-style comfortable side-by-side tablet workspace: pinned board + vertical eval bar on left, scrollable tools/moves on right
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    // Reserve vertical budget for Top Player Strip (~44dp), Bottom Player Strip (~44dp),
                    // Transport Controls (~52dp), Status line (~24dp), and vertical spacing (~30dp).
                    val boardSize = minOf(
                        (maxWidth - 36.dp),
                        (maxHeight - 196.dp),
                        boardSizePreset.tabletMaxDp.dp
                    ).coerceAtLeast(210.dp)
                    TabletBoardWorkspace(
                        state = state,
                        displayedBoard = displayedBoard,
                        displayedLastMove = displayedLastMove,
                        evalScore = evalScore,
                        boardTheme = boardTheme,
                        activeTab = activeTab,
                        suggestedArrow = suggestedArrow,
                        boardSize = boardSize,
                        userProfile = userProfile,
                        viewModel = viewModel
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                ) {
                    PlayHeaderBar(
                        activeTab = activeTab,
                        boardSizePreset = boardSizePreset,
                        onSelectTab = { activeTab = it },
                        onCycleBoardSize = { onChangeBoardSizePreset?.invoke(boardSizePreset.next()) },
                        onOpenThemes = { showThemeDialog = true },
                        onOpenPgn = { showPgnDialog = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OpeningRecognitionBanner(openingLabel = state.detectedOpeningLabel)
                        }
                        when (activeTab) {
                            "PLAY" -> item {
                                PlayControlsPane(
                                    state = state,
                                    viewModel = viewModel,
                                    userProfile = userProfile,
                                    onOpenTableGames = { activeTab = "TABLE_GAMES" },
                                    onAnalyzeClicked = {
                                        activeTab = "ANALYSIS"
                                        viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile)
                                    }
                                )
                            }
                            "TABLE_GAMES" -> item {
                                TableGamesPane(
                                    state = state,
                                    onStartTableGame = { variant, tc, color, vsAi ->
                                        viewModel.startTableGame(
                                            variant = variant,
                                            timeControl = tc,
                                            playerColor = color,
                                            vsAi = vsAi
                                        )
                                        activeTab = "PLAY"
                                    }
                                )
                            }
                            else -> item {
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
        } else {
            // Mobile / Portrait vertical scroll layout with comfortable bounded board size
            val portraitBoardSize = minOf(
                maxWidth - 32.dp,
                maxHeight * 0.45f,
                boardSizePreset.portraitMaxDp.dp
            ).coerceAtLeast(200.dp)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PlayHeaderBar(
                        activeTab = activeTab,
                        boardSizePreset = boardSizePreset,
                        onSelectTab = { activeTab = it },
                        onCycleBoardSize = { onChangeBoardSizePreset?.invoke(boardSizePreset.next()) },
                        onOpenThemes = { showThemeDialog = true },
                        onOpenPgn = { showPgnDialog = true }
                    )
                }
                item {
                    EvalBar(scoreCpWhite = evalScore, mateInMoves = state.evalMateInMoves)
                    Spacer(Modifier.height(8.dp))
                    MobileBoardPane(
                        state = state,
                        displayedBoard = displayedBoard,
                        displayedLastMove = displayedLastMove,
                        boardTheme = boardTheme,
                        activeTab = activeTab,
                        suggestedArrow = suggestedArrow,
                        boardSize = portraitBoardSize,
                        userProfile = userProfile,
                        viewModel = viewModel
                    )
                }
                item {
                    OpeningRecognitionBanner(openingLabel = state.detectedOpeningLabel)
                }
                item {
                    when (activeTab) {
                        "PLAY" -> PlayControlsPane(
                            state = state,
                            viewModel = viewModel,
                            userProfile = userProfile,
                            onOpenTableGames = { activeTab = "TABLE_GAMES" },
                            onAnalyzeClicked = {
                                activeTab = "ANALYSIS"
                                viewModel.runFullGameAnalysis(aiProvider, saveResultToCloud = true, profile = userProfile)
                            }
                        )
                        "TABLE_GAMES" -> TableGamesPane(
                            state = state,
                            onStartTableGame = { variant, tc, color, vsAi ->
                                viewModel.startTableGame(
                                    variant = variant,
                                    timeControl = tc,
                                    playerColor = color,
                                    vsAi = vsAi
                                )
                                activeTab = "PLAY"
                            }
                        )
                        else -> AnalysisPane(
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

@Composable
private fun PlayHeaderBar(
    activeTab: String,
    boardSizePreset: BoardSizePreset,
    onSelectTab: (String) -> Unit,
    onCycleBoardSize: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenPgn: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
        ) {
            listOf(
                "PLAY" to "Play",
                "TABLE_GAMES" to "Table Games",
                "ANALYSIS" to "Game Review"
            ).forEach { (key, label) ->
                val selected = activeTab == key
                FilterChip(
                    selected = selected,
                    onClick = { onSelectTab(key) },
                    modifier = Modifier.testTag("tab_${key.lowercase()}"),
                    label = { Text(label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepGoldContainer,
                        selectedLabelColor = ChampagneGold
                    )
                )
            }
            FilterChip(
                selected = false,
                onClick = onCycleBoardSize,
                modifier = Modifier.testTag("play_board_size_chip"),
                label = { Text("Size: ${boardSizePreset.shortLabel}", maxLines = 1, color = ChampagneGold) },
                colors = FilterChipDefaults.filterChipColors(containerColor = ElevatedGraphite)
            )
        }
        Row {
            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier.size(48.dp).testTag("open_board_theme_picker")
            ) {
                Icon(Icons.Filled.Palette, contentDescription = "Board themes & size", tint = MetallicGold)
            }
            IconButton(
                onClick = onOpenPgn,
                modifier = Modifier.size(48.dp).testTag("open_pgn_fen_dialog")
            ) {
                Icon(Icons.Filled.Code, contentDescription = "Import or Export PGN and FEN", tint = ChampagneGold)
            }
        }
    }
}

@Composable
private fun OpeningRecognitionBanner(openingLabel: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ElevatedGraphite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = openingLabel,
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TabletBoardWorkspace(
    state: PlayUiState,
    displayedBoard: ChessBoardState,
    displayedLastMove: ChessMove?,
    evalScore: Int,
    boardTheme: ChessBoardTheme,
    activeTab: String,
    suggestedArrow: Pair<Square, Square>?,
    boardSize: Dp,
    userProfile: UserProfile,
    viewModel: PlayViewModel
) {
    val material = remember(displayedBoard.zobristHash) { computeMaterialSummary(displayedBoard) }
    val topColor = if (state.flipped) PieceColor.WHITE else PieceColor.BLACK
    val bottomColor = topColor.opposite()
    val totalPlies = state.sanHistory.size
    val activeIdx = if (activeTab == "ANALYSIS" && state.selectedAnalysisPly != null) {
        state.selectedAnalysisPly
    } else state.activeSnapshotIndex

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.width(boardSize + 32.dp)
    ) {
        PlayerStripForSide(
            side = topColor,
            state = state,
            displayedBoard = displayedBoard,
            material = material,
            studentName = userProfile.displayName
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VerticalEvalBar(
                scoreCpWhite = evalScore,
                mateInMoves = state.evalMateInMoves,
                flipped = state.flipped,
                modifier = Modifier.height(boardSize)
            )
            InteractiveChessboard(
                boardState = displayedBoard,
                theme = boardTheme,
                flipped = state.flipped,
                interactive = activeTab == "PLAY" &&
                    !state.isReviewingHistory &&
                    state.termination is GameTermination.InProgress &&
                    !state.isAiThinking,
                allowedSide = if (state.vsAiEnabled) state.playerColor else null,
                lastMove = displayedLastMove,
                suggestedArrow = suggestedArrow,
                highlightedSquares = if (activeTab != "ANALYSIS") state.variantBoardHighlights else emptySet(),
                onMoveSelected = viewModel::onPlayerMove,
                modifier = Modifier.size(boardSize)
            )
        }

        PlayerStripForSide(
            side = bottomColor,
            state = state,
            displayedBoard = displayedBoard,
            material = material,
            studentName = userProfile.displayName
        )

        BoardTransportControls(
            canStepBack = totalPlies > 0 && activeIdx > 0,
            canStepForward = totalPlies > 0 && activeIdx < totalPlies,
            canUndo = state.moveHistory.isNotEmpty() && !state.isAiThinking,
            onFirst = { viewModel.jumpToReviewPly(0) },
            onPrev = { viewModel.stepReviewPly(-1) },
            onNext = { viewModel.stepReviewPly(1) },
            onLast = { viewModel.jumpToReviewPly(null) },
            onUndo = viewModel::undoMove,
            onFlip = viewModel::flipBoard,
            onNewGame = { viewModel.newGame() }
        )

        BoardStatusBanner(state = state, displayedBoard = displayedBoard, activeTab = activeTab)
    }
}

@Composable
private fun MobileBoardPane(
    state: PlayUiState,
    displayedBoard: ChessBoardState,
    displayedLastMove: ChessMove?,
    boardTheme: ChessBoardTheme,
    activeTab: String,
    suggestedArrow: Pair<Square, Square>?,
    boardSize: Dp,
    userProfile: UserProfile,
    viewModel: PlayViewModel
) {
    val material = remember(displayedBoard.zobristHash) { computeMaterialSummary(displayedBoard) }
    val topColor = if (state.flipped) PieceColor.WHITE else PieceColor.BLACK
    val bottomColor = topColor.opposite()
    val totalPlies = state.sanHistory.size
    val activeIdx = state.activeSnapshotIndex

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        PlayerStripForSide(
            side = topColor,
            state = state,
            displayedBoard = displayedBoard,
            material = material,
            studentName = userProfile.displayName
        )
        InteractiveChessboard(
            boardState = displayedBoard,
            theme = boardTheme,
            flipped = state.flipped,
            interactive = activeTab == "PLAY" &&
                !state.isReviewingHistory &&
                state.termination is GameTermination.InProgress &&
                !state.isAiThinking,
            allowedSide = if (state.vsAiEnabled) state.playerColor else null,
            lastMove = displayedLastMove,
            suggestedArrow = suggestedArrow,
            highlightedSquares = if (activeTab != "ANALYSIS") state.variantBoardHighlights else emptySet(),
            onMoveSelected = viewModel::onPlayerMove,
            modifier = Modifier.size(boardSize)
        )
        PlayerStripForSide(
            side = bottomColor,
            state = state,
            displayedBoard = displayedBoard,
            material = material,
            studentName = userProfile.displayName
        )
        BoardTransportControls(
            canStepBack = totalPlies > 0 && activeIdx > 0,
            canStepForward = totalPlies > 0 && activeIdx < totalPlies,
            canUndo = state.moveHistory.isNotEmpty() && !state.isAiThinking,
            onFirst = { viewModel.jumpToReviewPly(0) },
            onPrev = { viewModel.stepReviewPly(-1) },
            onNext = { viewModel.stepReviewPly(1) },
            onLast = { viewModel.jumpToReviewPly(null) },
            onUndo = viewModel::undoMove,
            onFlip = viewModel::flipBoard,
            onNewGame = { viewModel.newGame() }
        )
        BoardStatusBanner(state = state, displayedBoard = displayedBoard, activeTab = activeTab)
    }
}

private fun formatClockMs(ms: Long): String {
    val totalTenths = (ms.coerceAtLeast(0L) + 99L) / 100L
    val totalSec = totalTenths / 10L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return if (ms in 1L..19_999L) {
        val tenths = totalTenths % 10L
        "%d:%02d.%d".format(mins, secs, tenths)
    } else {
        "%d:%02d".format(mins, secs)
    }
}

@Composable
private fun PlayerStripForSide(
    side: PieceColor,
    state: PlayUiState,
    displayedBoard: ChessBoardState,
    material: com.example.chess.BoardMaterialSummary,
    studentName: String
) {
    val isBot = state.vsAiEnabled && side != state.playerColor
    val name = if (isBot) "Coach Bot (${state.aiStyle.displayName})" else studentName
    val subtitle = if (isBot) "${state.aiDifficulty.estimatedElo}" else ""
    val captured = if (side == PieceColor.WHITE) material.capturedByWhite else material.capturedByBlack
    val lead = if (side == PieceColor.WHITE) material.whitePointLead else material.blackPointLead
    val active = state.termination is GameTermination.InProgress && displayedBoard.sideToMove == side

    val checkBadge = if (displayedBoard.variant == ChessVariant.THREE_CHECK) {
        val delivered = if (side == PieceColor.WHITE) displayedBoard.whiteChecksDelivered else displayedBoard.blackChecksDelivered
        "Checks: $delivered/3"
    } else null

    val timeMs = if (state.timeControl.isTimed) {
        if (side == PieceColor.WHITE) state.whiteTimeMs else state.blackTimeMs
    } else null

    PlayerBoardStrip(
        name = name,
        subtitle = subtitle,
        pieceColor = side,
        isBot = isBot,
        isActiveTurn = active,
        capturedPieces = captured,
        materialLead = lead,
        statusBadge = checkBadge,
        clockText = timeMs?.let { formatClockMs(it) },
        isLowTime = timeMs != null && timeMs < 15_000L
    )
}

@Composable
private fun BoardStatusBanner(
    state: PlayUiState,
    displayedBoard: ChessBoardState,
    activeTab: String
) {
    val statusText = when {
        state.isAiThinking -> "Coach Bot is calculating..."
        state.isReviewingHistory && activeTab == "PLAY" -> "Viewing move ${state.activeSnapshotIndex}/${state.sanHistory.size} — tap >| to resume play"
        state.termination !is GameTermination.InProgress -> state.termination.label()
        state.moveHistory.isEmpty() && activeTab == "PLAY" -> when (state.variant) {
            ChessVariant.CHESS_360 -> "Chess 360 #${state.chess360Id ?: 518} — Tap or drag a piece"
            ChessVariant.THREE_CHECK -> "3-Check — Deliver 3 checks to win!"
            ChessVariant.KING_OF_THE_HILL -> "King of the Hill — Reach d4, e4, d5, or e5 to win!"
            ChessVariant.HORDE -> "Horde — 36 White Pawns vs Black's Army"
            ChessVariant.RAPID_FIRE -> "Rapid Fire (${state.timeControl.shortLabel}) — Move to start clock!"
            ChessVariant.PIECE_ODDS -> "Rook Odds — White starts up an extra Rook"
            ChessVariant.STANDARD -> "Your move — tap or drag a piece"
        }
        displayedBoard.sideToMove == PieceColor.WHITE -> "White to move"
        else -> "Black to move"
    }
    Text(
        text = statusText,
        style = MaterialTheme.typography.labelLarge,
        color = if (state.isReviewingHistory) MetallicGold else ChampagneGold
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TableGamesPane(
    state: PlayUiState,
    onStartTableGame: (ChessVariant, TimeControlPreset, PieceColor, Boolean) -> Unit
) {
    var selectedVsAi by remember(state.vsAiEnabled) { mutableStateOf(state.vsAiEnabled) }
    var selectedColor by remember(state.playerColor) { mutableStateOf(state.playerColor) }
    var selectedSpeed by remember(state.timeControl) {
        mutableStateOf(
            if (state.timeControl.isTimed) state.timeControl else TimeControlPreset.RAPID_FIRE_3_0
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("table_games_pane")
    ) {
        AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
            Text("TABLE GAMES & VARIANTS", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Pick a chess variant or speed arena below. Play vs Coach Bot or Pass & Play side-by-side on the same screen.",
                style = MaterialTheme.typography.bodySmall,
                color = WarmGrey
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedVsAi,
                    onClick = { selectedVsAi = true },
                    modifier = Modifier.weight(1f).testTag("table_mode_bot"),
                    label = { Text("vs Coach Bot", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepGoldContainer,
                        selectedLabelColor = ChampagneGold
                    )
                )
                FilterChip(
                    selected = !selectedVsAi,
                    onClick = { selectedVsAi = false },
                    modifier = Modifier.weight(1f).testTag("table_mode_pass_play"),
                    label = { Text("2P Pass & Play", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepGoldContainer,
                        selectedLabelColor = ChampagneGold
                    )
                )
            }
            if (selectedVsAi) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PieceColor.entries.forEach { col ->
                        FilterChip(
                            selected = selectedColor == col,
                            onClick = { selectedColor = col },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (col == PieceColor.WHITE) "Play White" else "Play Black", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("CLOCK SPEED (OPTIONAL FOR VARIANTS, ACTIVE IN RAPID FIRE)", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TimeControlPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = selectedSpeed == preset,
                        onClick = { selectedSpeed = preset },
                        modifier = Modifier.testTag("speed_chip_${preset.name.lowercase()}"),
                        label = { Text(preset.displayName, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        val orderedVariants = remember {
            listOf(
                ChessVariant.CHESS_360,
                ChessVariant.RAPID_FIRE,
                ChessVariant.THREE_CHECK,
                ChessVariant.KING_OF_THE_HILL,
                ChessVariant.HORDE,
                ChessVariant.PIECE_ODDS,
                ChessVariant.STANDARD
            )
        }

        orderedVariants.forEach { variant ->
            val isActive = state.variant == variant
            val launchTimeControl = when {
                variant == ChessVariant.RAPID_FIRE && !selectedSpeed.isTimed -> TimeControlPreset.RAPID_FIRE_3_0
                variant == ChessVariant.RAPID_FIRE -> selectedSpeed
                selectedSpeed.isTimed && variant == state.variant -> selectedSpeed
                else -> selectedSpeed
            }
            val icon: ImageVector = when (variant) {
                ChessVariant.CHESS_360 -> Icons.Filled.Casino
                ChessVariant.RAPID_FIRE -> Icons.Filled.Bolt
                ChessVariant.THREE_CHECK -> Icons.Filled.Shield
                ChessVariant.KING_OF_THE_HILL -> Icons.Filled.EmojiEvents
                ChessVariant.HORDE -> Icons.Filled.Groups
                ChessVariant.PIECE_ODDS -> Icons.Filled.Timer
                ChessVariant.STANDARD -> Icons.Filled.SportsEsports
            }

            AcademyCard(
                accentBorder = isActive,
                modifier = Modifier.fillMaxWidth().testTag("variant_card_${variant.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DeepGoldContainer,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = variant.displayName,
                                tint = MetallicGold,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = variant.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = variant.tagline,
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                    }
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EvalBest.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, EvalBest.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = EvalBest,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = variant.rulesSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                GoldPrimaryButton(
                    text = when {
                        variant == ChessVariant.CHESS_360 -> "Play Chess 360 (Randomize)"
                        variant == ChessVariant.RAPID_FIRE -> "Launch ${launchTimeControl.displayName}"
                        else -> "Play ${variant.shortBadge}"
                    },
                    onClick = { onStartTableGame(variant, launchTimeControl, selectedColor, selectedVsAi) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_variant_${variant.name.lowercase()}"
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayControlsPane(
    state: PlayUiState,
    viewModel: PlayViewModel,
    userProfile: UserProfile,
    onOpenTableGames: () -> Unit,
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
        Spacer(Modifier.height(10.dp))
    }
    if (!state.pgnStatusMessage.isNullOrBlank()) {
        Text(state.pgnStatusMessage, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
        Spacer(Modifier.height(8.dp))
    }

    // Active Table Game & Quick Switcher
    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("TABLE GAME MODE", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Text(
                    text = buildString {
                        append(state.variant.displayName)
                        if (state.variant == ChessVariant.CHESS_360 && state.chess360Id != null) {
                            append(" #${state.chess360Id}")
                        }
                        if (state.timeControl.isTimed) {
                            append(" • ${state.timeControl.shortLabel}")
                        }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryText,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (state.variant == ChessVariant.CHESS_360) {
                    GoldOutlinedButton(
                        text = "Shuffle",
                        onClick = { viewModel.newGame(variant = ChessVariant.CHESS_360) },
                        testTag = "shuffle_chess_360_button"
                    )
                }
                GoldOutlinedButton(
                    text = "More Games",
                    onClick = onOpenTableGames,
                    testTag = "open_table_games_button"
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    // Chess.com-style 2-column Move Table (clickable for instant board scrubbing)
    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MOVE LIST", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
            Text(
                text = if (state.sanHistory.isEmpty()) "Ready" else "${(state.sanHistory.size + 1) / 2} moves",
                style = MaterialTheme.typography.labelSmall,
                color = WarmGrey
            )
        }
        Spacer(Modifier.height(8.dp))
        if (state.sanHistory.isEmpty()) {
            Text(
                "Make your first move on the board to begin recording moves.",
                style = MaterialTheme.typography.bodySmall,
                color = WarmGrey
            )
        } else {
            val pairs = state.sanHistory.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                pairs.forEachIndexed { pairIdx, pair ->
                    val whitePly = pairIdx * 2 + 1
                    val blackPly = pairIdx * 2 + 2
                    val whiteSan = pair.getOrNull(0).orEmpty()
                    val blackSan = pair.getOrNull(1).orEmpty()
                    val bg = if (pairIdx % 2 == 0) ElevatedGraphite.copy(alpha = 0.55f) else CharcoalSlate

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(bg)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pairIdx + 1}.",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGrey,
                            modifier = Modifier.width(34.dp)
                        )
                        MoveCell(
                            san = whiteSan,
                            isSelected = state.activeSnapshotIndex == whitePly,
                            onClick = { viewModel.jumpToReviewPly(whitePly) },
                            modifier = Modifier.weight(1f)
                        )
                        if (blackSan.isNotBlank()) {
                            MoveCell(
                                san = blackSan,
                                isSelected = state.activeSnapshotIndex == blackPly,
                                onClick = { viewModel.jumpToReviewPly(blackPly) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    AcademyCard(modifier = Modifier.fillMaxWidth()) {
        Text("MATCH & BOT SETTINGS", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Play vs Coach Bot", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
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
            Text("Blunder Alerts (Guided)", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            Switch(
                checked = state.guidedTrainingMode,
                onCheckedChange = { viewModel.updateSettings(guided = it) },
                colors = SwitchDefaults.colors(checkedThumbColor = MetallicGold, checkedTrackColor = DeepGoldContainer)
            )
        }

        Spacer(Modifier.height(6.dp))
        Text("Time Control:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TimeControlPreset.entries.forEach { tc ->
                FilterChip(
                    selected = state.timeControl == tc,
                    onClick = { viewModel.updateSettings(timeControl = tc) },
                    label = { Text(tc.shortLabel) }
                )
            }
        }

        if (state.vsAiEnabled) {
            Spacer(Modifier.height(6.dp))
            Text("Play As:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PieceColor.entries.forEach { col ->
                    FilterChip(
                        selected = state.playerColor == col,
                        onClick = { viewModel.newGame(playerColor = col) },
                        label = { Text(if (col == PieceColor.WHITE) "White" else "Black") }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Bot Rating (${state.aiDifficulty.displayName} • ~${state.aiDifficulty.estimatedElo}):", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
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
            Text("Bot Personality:", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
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
            text = if (state.isAnalyzingGame) "Reviewing Game..." else "Game Review & Save",
            onClick = onAnalyzeClicked,
            enabled = state.moveHistory.isNotEmpty() && !state.isAnalyzingGame,
            modifier = Modifier.fillMaxWidth(),
            testTag = "analyze_game_button"
        )
    }
}

@Composable
private fun MoveCell(
    san: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) DeepGoldContainer else androidx.compose.ui.graphics.Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, MetallicGold) else null,
        modifier = modifier
    ) {
        Text(
            text = san,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) ChampagneGold else IvoryText,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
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
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Text("Running Chess.com-style Game Review...", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                }
            }
            return
        }

        if (state.analyzedMoves.isEmpty()) {
            AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Analytics, contentDescription = null, tint = MetallicGold)
                Spacer(Modifier.height(6.dp))
                Text("Game Review & Coach", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                Text(
                    if (state.moveHistory.isEmpty()) {
                        "Play a few moves in Play & Train (or import a PGN with the </> icon above), then tap Run Game Review to check accuracy and spot turning points."
                    } else {
                        "Evaluate every move for accuracy, best alternatives, mistakes, and personalized Gemini or Groq coaching."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Spacer(Modifier.height(10.dp))
                GoldPrimaryButton(
                    text = "Run Game Review",
                    onClick = onRunAnalysis,
                    enabled = state.moveHistory.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "run_full_analysis_button"
                )
            }
            return
        }

        // Chess.com-style Accuracy + Classification Report Card
        AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IvoryText.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("WHITE ACCURACY", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
                        Text("${state.analysisAccuracyWhite}%", style = MaterialTheme.typography.headlineSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedGraphite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BLACK ACCURACY", style = MaterialTheme.typography.labelSmall, color = WarmGrey)
                        Text("${state.analysisAccuracyBlack}%", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            val counts = remember(state.analyzedMoves) {
                MoveClassification.entries.mapNotNull { cls ->
                    val n = state.analyzedMoves.count { it.classification == cls }
                    if (n > 0) cls to n else null
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                counts.forEach { (cls, count) ->
                    val col = classificationColor(cls)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = col.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, col.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "${cls.symbol} $count ${cls.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (state.turningPoints.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                val nextMistake = state.turningPoints.firstOrNull { it.plyIndex > (state.selectedAnalysisPly ?: -1) }
                    ?: state.turningPoints.first()
                GoldOutlinedButton(
                    text = "Jump to Key Moment (${nextMistake.moveNumber}. ${nextMistake.san} ${nextMistake.classification.symbol})",
                    onClick = { onSelectPly(nextMistake.plyIndex) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Move Classification Scrubber Grid
        AcademyCard(modifier = Modifier.fillMaxWidth()) {
            Text("TAP ANY MOVE TO REVIEW", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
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
                            text = "${move.moveNumber}${if (move.mover == PieceColor.WHITE) "." else "..."} ${move.san} ${move.classification.symbol}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) ChampagneGold else col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Structured Coaching Card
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
                        text = "${focused.san} is ${focused.classification.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = col.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, col),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${focused.classification.symbol} -${focused.centipawnLoss}cp",
                            style = MaterialTheme.typography.labelSmall,
                            color = col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("BEST MOVE ON BOARD (GREEN ARROW)", style = MaterialTheme.typography.labelSmall, color = EvalBest)
                Text(focused.bestAlternativeSan, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Spacer(Modifier.height(8.dp))

                if (state.isFetchingAiReview) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MetallicGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Generating ${aiProvider.displayName} coach review...", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    }
                } else if (review != null) {
                    Text("COACH BREAKDOWN", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Text(review.yourMoveNote, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    Spacer(Modifier.height(6.dp))
                    Text("STRONGER PLAN", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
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
                    text = "Train ${focused.phase} Skills",
                    onClick = { onOpenRecommendedLesson(suggestedCategory) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
