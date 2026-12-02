package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.GameTermination
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.curriculum.CheckmatePatternEntry
import com.example.curriculum.TacticsAndCheckmatesData
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckmateAcademyScreen(
    initialPatternId: String? = null,
    boardTheme: ChessBoardTheme,
    onPatternCompleted: (CheckmatePatternEntry, Boolean) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val patterns = TacticsAndCheckmatesData.checkmatePatterns
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Classic Pattern", "Defend", "Mate in 3")
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") patterns else patterns.filter { it.category == selectedCategory }
    }
    var activePattern by remember(initialPatternId) {
        mutableStateOf(patterns.firstOrNull { it.id == initialPatternId } ?: patterns.first())
    }
    var demoMode by remember(activePattern.id) { mutableStateOf(false) }
    var boardState by remember(activePattern.id, demoMode) {
        mutableStateOf(
            ChessBoardState.fromFen(if (demoMode) activePattern.demoFen else activePattern.puzzleFen)
        )
    }
    var lastMove by remember(activePattern.id, demoMode) { mutableStateOf<ChessMove?>(null) }
    var pendingReplyUci by remember(activePattern.id, demoMode) { mutableStateOf<String?>(null) }
    var isPlayingDemo by remember(activePattern.id, demoMode) { mutableStateOf(false) }
    var showVisualHint by remember(activePattern.id, demoMode) { mutableStateOf(false) }
    var stepIdx by remember(activePattern.id, demoMode) { mutableIntStateOf(0) }
    var feedback by remember(activePattern.id) { mutableStateOf<String?>(null) }
    var solved by remember(activePattern.id) { mutableStateOf(false) }

    // Choreographed opponent forced reply animation
    LaunchedEffect(pendingReplyUci, activePattern.id, demoMode) {
        val replyUci = pendingReplyUci ?: return@LaunchedEffect
        delay(420L)
        val replyMove = ChessMoveGenerator.findMove(boardState, replyUci)
        if (replyMove != null) {
            boardState = boardState.applyMove(replyMove)
            lastMove = replyMove
            stepIdx += 1
        }
        pendingReplyUci = null
    }

    // Step-by-step animated Concept Demo playback
    LaunchedEffect(isPlayingDemo, activePattern.id, demoMode) {
        if (!isPlayingDemo || !demoMode) return@LaunchedEffect
        var cur = ChessBoardState.fromFen(activePattern.demoFen)
        boardState = cur
        lastMove = null
        delay(300L)
        for (uci in activePattern.demoMovesUci) {
            val mv = ChessMoveGenerator.findMove(cur, uci) ?: break
            cur = cur.applyMove(mv)
            boardState = cur
            lastMove = mv
            delay(650L)
        }
        isPlayingDemo = false
    }

    val expectedMoveUci = if (!demoMode && !solved && pendingReplyUci == null) {
        activePattern.solutionMovesUci.getOrNull(stepIdx)
    } else null

    val visualHintArrow: Pair<Square, Square>? = remember(showVisualHint, expectedMoveUci) {
        if (!showVisualHint || expectedMoveUci == null || expectedMoveUci.length < 4) null
        else {
            val f = Square.fromAlgebraic(expectedMoveUci.substring(0, 2))
            val t = Square.fromAlgebraic(expectedMoveUci.substring(2, 4))
            if (f != null && t != null) f to t else null
        }
    }
    val highlightedSquares: Set<Square> = remember(visualHintArrow) {
        visualHintArrow?.let { setOf(it.first, it.second) } ?: emptySet()
    }

    val onBoardMove: (ChessMove) -> Unit = { move ->
        if (pendingReplyUci == null && !isPlayingDemo) {
            val expectedUci = activePattern.solutionMovesUci.getOrNull(stepIdx)
            val afterMove = boardState.applyMove(move)
            val deliversFinalMate = stepIdx >= activePattern.solutionMovesUci.lastIndex &&
                ChessMoveGenerator.gameTermination(afterMove) is GameTermination.Checkmate
            if (move.toUci() == expectedUci || deliversFinalMate) {
                boardState = afterMove
                lastMove = move
                showVisualHint = false
                val nextIdx = stepIdx + 1
                stepIdx = nextIdx
                if (nextIdx >= activePattern.solutionMovesUci.size || deliversFinalMate) {
                    solved = true
                    feedback = "Checkmate Solved! ${activePattern.solutionExplanation}"
                    onPatternCompleted(activePattern, true)
                } else {
                    feedback = "Forcing check! Opponent is forced to reply..."
                    pendingReplyUci = activePattern.solutionMovesUci[nextIdx]
                }
            } else {
                val san = PgnCodec.toSan(boardState, move)
                feedback = "Not $san — check escape squares and forcing checks around the enemy king."
                onPatternCompleted(activePattern, false)
            }
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text("Checkmate Academy", color = IvoryText) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkmate_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("checkmate_screen")
        ) {
            val isTabletSplit = maxWidth >= 760.dp
            if (isTabletSplit) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.weight(0.85f).fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        val boardSize = minOf(
                            maxWidth * 0.92f,
                            (maxHeight - 72.dp),
                            boardSizePreset.tabletMaxDp.dp
                        ).coerceAtLeast(210.dp)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !demoMode && !solved && pendingReplyUci == null,
                                lastMove = lastMove,
                                suggestedArrow = visualHintArrow,
                                highlightedSquares = highlightedSquares,
                                onMoveSelected = onBoardMove,
                                modifier = Modifier.size(boardSize)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = when {
                                    demoMode -> if (isPlayingDemo) "Animating Concept Demo..." else "Concept Demo Mode"
                                    pendingReplyUci != null -> "Opponent forced reply..."
                                    else -> "${if (boardState.sideToMove == PieceColor.WHITE) "White" else "Black"} to mate"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1.15f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            CheckmateFilterSelectors(
                                categories = categories,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { selectedCategory = it },
                                filtered = filtered,
                                activePattern = activePattern,
                                onSelectPattern = { pat ->
                                    activePattern = pat
                                    demoMode = false
                                    stepIdx = 0
                                    feedback = null
                                    solved = false
                                    lastMove = null
                                    pendingReplyUci = null
                                    showVisualHint = false
                                }
                            )
                        }
                        item {
                            CheckmatePatternDetailCard(
                                activePattern = activePattern,
                                demoMode = demoMode,
                                isPlayingDemo = isPlayingDemo,
                                showVisualHint = showVisualHint,
                                solved = solved,
                                feedback = feedback,
                                onToggleDemo = {
                                    demoMode = !demoMode
                                    stepIdx = 0
                                    feedback = null
                                    lastMove = null
                                    pendingReplyUci = null
                                    showVisualHint = false
                                    isPlayingDemo = false
                                },
                                onPlayDemo = { isPlayingDemo = true },
                                onToggleHint = { showVisualHint = !showVisualHint },
                                onReset = {
                                    boardState = ChessBoardState.fromFen(activePattern.puzzleFen)
                                    stepIdx = 0
                                    solved = false
                                    feedback = null
                                    lastMove = null
                                    pendingReplyUci = null
                                    showVisualHint = false
                                }
                            )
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
                        CheckmateFilterSelectors(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            filtered = filtered,
                            activePattern = activePattern,
                            onSelectPattern = { pat ->
                                activePattern = pat
                                demoMode = false
                                stepIdx = 0
                                feedback = null
                                solved = false
                                lastMove = null
                                pendingReplyUci = null
                                showVisualHint = false
                            }
                        )
                    }
                    item {
                        val portraitSize = minOf(
                            maxWidth - 32.dp,
                            maxHeight * 0.43f,
                            boardSizePreset.portraitMaxDp.dp
                        ).coerceAtLeast(200.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            InteractiveChessboard(
                                boardState = boardState,
                                theme = boardTheme,
                                interactive = !demoMode && !solved && pendingReplyUci == null,
                                lastMove = lastMove,
                                suggestedArrow = visualHintArrow,
                                highlightedSquares = highlightedSquares,
                                onMoveSelected = onBoardMove,
                                modifier = Modifier.size(portraitSize)
                            )
                        }
                    }
                    item {
                        CheckmatePatternDetailCard(
                            activePattern = activePattern,
                            demoMode = demoMode,
                            isPlayingDemo = isPlayingDemo,
                            showVisualHint = showVisualHint,
                            solved = solved,
                            feedback = feedback,
                            onToggleDemo = {
                                demoMode = !demoMode
                                stepIdx = 0
                                feedback = null
                                lastMove = null
                                pendingReplyUci = null
                                showVisualHint = false
                                isPlayingDemo = false
                            },
                            onPlayDemo = { isPlayingDemo = true },
                            onToggleHint = { showVisualHint = !showVisualHint },
                            onReset = {
                                boardState = ChessBoardState.fromFen(activePattern.puzzleFen)
                                stepIdx = 0
                                solved = false
                                feedback = null
                                lastMove = null
                                pendingReplyUci = null
                                showVisualHint = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckmateFilterSelectors(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    filtered: List<CheckmatePatternEntry>,
    activePattern: CheckmatePatternEntry,
    onSelectPattern: (CheckmatePatternEntry) -> Unit
) {
    Column {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                FilterChip(selected = selectedCategory == cat, onClick = { onSelectCategory(cat) }, label = { Text(cat) })
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEach { pat ->
                FilterChip(
                    selected = activePattern.id == pat.id,
                    onClick = { onSelectPattern(pat) },
                    label = { Text(pat.name) }
                )
            }
        }
    }
}

@Composable
private fun CheckmatePatternDetailCard(
    activePattern: CheckmatePatternEntry,
    demoMode: Boolean,
    isPlayingDemo: Boolean,
    showVisualHint: Boolean,
    solved: Boolean,
    feedback: String?,
    onToggleDemo: () -> Unit,
    onPlayDemo: () -> Unit,
    onToggleHint: () -> Unit,
    onReset: () -> Unit
) {
    AcademyCard(accentBorder = true) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(activePattern.name, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            FilterChip(
                selected = demoMode,
                onClick = onToggleDemo,
                label = { Text(if (demoMode) "Puzzle Mode" else "Demo Concept") }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(if (demoMode) activePattern.ideaExplanation else activePattern.puzzlePrompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        if (demoMode) {
            Spacer(Modifier.height(8.dp))
            GoldPrimaryButton(
                text = if (isPlayingDemo) "Animating Pattern..." else "Animate Demo Pattern",
                onClick = onPlayDemo,
                enabled = !isPlayingDemo
            )
        }
        AnimatedVisibility(
            visible = solved,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.72f))
        ) {
            Surface(
                color = EvalBest.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EvalBest.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(
                    text = "Pattern Mastered",
                    style = MaterialTheme.typography.labelLarge,
                    color = EvalBest,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(feedback, style = MaterialTheme.typography.bodySmall, color = if (solved) EvalBest else EvalInaccuracy)
        }
        Spacer(Modifier.height(8.dp))
        Text("PIECE ROLES", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        activePattern.pieceRoles.forEach { role ->
            Text("• $role", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!demoMode && !solved) {
                FilterChip(
                    selected = showVisualHint,
                    onClick = onToggleHint,
                    leadingIcon = { Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (showVisualHint) "Hide Arrow" else "Visual Arrow") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepGoldContainer,
                        selectedLabelColor = ChampagneGold
                    )
                )
            }
            GoldOutlinedButton(
                text = "Reset Drill",
                onClick = onReset,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
