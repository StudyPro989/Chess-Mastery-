package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.chess.ChessMoveGenerator
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.curriculum.BlackOpeningsData
import com.example.curriculum.OpeningEntry
import com.example.curriculum.WhiteOpeningsData
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.components.PgnFenDialog
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OpeningsScreen(
    initialOpeningId: String? = null,
    boardTheme: ChessBoardTheme,
    onOpeningVerified: (OpeningEntry, Int) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val allOpenings = remember { WhiteOpeningsData.openings + BlackOpeningsData.openings }
    var searchQuery by remember { mutableStateOf("") }
    var sideFilter by remember { mutableStateOf<PieceColor?>(null) }
    var selectedOpening by remember(initialOpeningId) {
        mutableStateOf(allOpenings.firstOrNull { it.id == initialOpeningId })
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedOpening?.name ?: "Opening Explorer",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedOpening != null) selectedOpening = null else onBack()
                        },
                        modifier = Modifier.testTag("openings_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        val opening = selectedOpening
        if (opening == null) {
            val filtered = remember(searchQuery, sideFilter) {
                allOpenings.filter { entry ->
                    val sideMatch = sideFilter == null || entry.side == sideFilter
                    val q = searchQuery.trim().lowercase()
                    val textMatch = q.isEmpty() ||
                        entry.name.lowercase().contains(q) ||
                        entry.eco.lowercase().contains(q) ||
                        entry.startingMovesSan.lowercase().contains(q) ||
                        entry.strategicIdeas.any { it.lowercase().contains(q) }
                    sideMatch && textMatch
                }
            }
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("openings_list")
            ) {
                val twoColumns = maxWidth >= 720.dp
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Column(modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search openings", tint = MetallicGold) },
                                label = { Text("Search openings, ECO codes, or ideas") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MetallicGold,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("openings_search_field")
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = sideFilter == null, onClick = { sideFilter = null }, label = { Text("All (16)") })
                                FilterChip(selected = sideFilter == PieceColor.WHITE, onClick = { sideFilter = PieceColor.WHITE }, label = { Text("White (8)") })
                                FilterChip(selected = sideFilter == PieceColor.BLACK, onClick = { sideFilter = PieceColor.BLACK }, label = { Text("Black (8)") })
                            }
                        }
                    }

                    if (twoColumns) {
                        val rows = filtered.chunked(2)
                        items(rows) { rowItems ->
                            Row(
                                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { entry ->
                                    OpeningSummaryCard(
                                        entry = entry,
                                        onClick = { selectedOpening = entry },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { entry ->
                            OpeningSummaryCard(
                                entry = entry,
                                onClick = { selectedOpening = entry },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        } else {
            OpeningDetailView(
                opening = opening,
                boardTheme = boardTheme,
                boardSizePreset = boardSizePreset,
                onVerified = { acc -> onOpeningVerified(opening, acc) },
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            )
        }
    }
}

@Composable
private fun OpeningDetailView(
    opening: OpeningEntry,
    boardTheme: ChessBoardTheme,
    boardSizePreset: BoardSizePreset,
    onVerified: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember(opening.id) { mutableStateOf("EXPLORE") } // EXPLORE, PRACTICE, QUIZ
    var stepIndex by remember(opening.id) { mutableIntStateOf(opening.moveSteps.size) }
    var practiceState by remember(opening.id) { mutableStateOf(ChessBoardState.fromFen(opening.practiceFen)) }
    var practiceFeedback by remember(opening.id) { mutableStateOf<String?>(null) }
    var practiceSolved by remember(opening.id) { mutableStateOf(false) }

    var quizState by remember(opening.id) { mutableStateOf(ChessBoardState.fromFen(opening.quiz.fen)) }
    var quizFeedback by remember(opening.id) { mutableStateOf<String?>(null) }
    var quizCorrect by remember(opening.id) { mutableStateOf(false) }
    var showPgnDialog by remember(opening.id) { mutableStateOf(false) }

    val exploreState = remember(opening.id, stepIndex) {
        var st = ChessBoardState.initial()
        opening.moveSteps.take(stepIndex).forEach { step ->
            val mv = ChessMoveGenerator.findMove(st, step.uci)
            if (mv != null) st = st.applyMove(mv)
        }
        st
    }

    val activeBoard = when (mode) {
        "PRACTICE" -> practiceState
        "QUIZ" -> quizState
        else -> exploreState
    }

    if (showPgnDialog) {
        val pgn = PgnCodec.exportPgn(
            sanMoves = opening.moveSteps.map { it.san },
            headers = mapOf("Opening" to opening.name, "ECO" to opening.eco)
        )
        PgnFenDialog(
            currentFen = activeBoard.toFen(),
            currentPgn = pgn,
            onImportFen = {},
            onImportPgn = {},
            onDismiss = { showPgnDialog = false }
        )
    }

    val onBoardMove: (com.example.chess.ChessMove) -> Unit = { move ->
        val san = PgnCodec.toSan(activeBoard, move)
        val uci = move.toUci()
        if (mode == "PRACTICE") {
            if (uci == opening.practiceSolutionUci) {
                practiceState = activeBoard.applyMove(move)
                practiceSolved = true
                practiceFeedback = "Correct! ${opening.practiceExplanation}"
                onVerified(100)
            } else {
                practiceFeedback = "Inaccurate ($san): Look for the move that executes the core ${opening.name} plan instead of drifting."
            }
        } else if (mode == "QUIZ") {
            if (uci == opening.quiz.correctMoveUci) {
                quizState = activeBoard.applyMove(move)
                quizCorrect = true
                quizFeedback = "Correct! ${opening.quiz.whyCorrect}"
                onVerified(100)
            } else {
                val cleanSan = san.trimEnd('+', '#')
                val reason = opening.quiz.wrongMoveConsequences[cleanSan]
                    ?: "Playing $san misses the thematic plan here. Review the strategic ideas below and try again!"
                quizFeedback = "Why $san is inaccurate: $reason"
            }
        }
    }

    BoxWithConstraints(modifier = modifier.testTag("opening_detail_${opening.id}")) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.weight(0.85f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSize = minOf(
                        maxWidth * 0.92f,
                        (maxHeight - 110.dp),
                        boardSizePreset.tabletMaxDp.dp
                    ).coerceAtLeast(210.dp)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InteractiveChessboard(
                            boardState = activeBoard,
                            theme = boardTheme,
                            flipped = opening.side == PieceColor.BLACK,
                            interactive = mode != "EXPLORE",
                            onMoveSelected = onBoardMove,
                            modifier = Modifier.size(boardSize)
                        )
                        if (mode == "EXPLORE") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CharcoalSlate,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.width(boardSize)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { stepIndex = 0 }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Filled.Refresh, contentDescription = "Reset moves", tint = WarmGrey)
                                    }
                                    IconButton(onClick = { if (stepIndex > 0) stepIndex-- }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous move", tint = IvoryText)
                                    }
                                    Text("Move $stepIndex / ${opening.moveSteps.size}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                    IconButton(onClick = { if (stepIndex < opening.moveSteps.size) stepIndex++ }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next move", tint = MetallicGold)
                                    }
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1.15f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OpeningDetailHeader(
                            opening = opening,
                            mode = mode,
                            onSelectMode = { mode = it },
                            onOpenPgn = { showPgnDialog = true }
                        )
                    }
                    if (mode == "EXPLORE") {
                        item {
                            AcademyCard(accentBorder = true) {
                                val currentStep = opening.moveSteps.getOrNull(stepIndex - 1)
                                if (currentStep != null) {
                                    Text("Move ${stepIndex}: ${currentStep.san}", style = MaterialTheme.typography.titleMedium, color = MetallicGold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(currentStep.explanation, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                } else {
                                    Text("Tap Next below the board to step through each move and learn WHY it is played.", style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
                                }
                            }
                        }
                    } else if (mode == "PRACTICE") {
                        item {
                            AcademyCard(accentBorder = true) {
                                Text("PRACTICE POSITION", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                                Spacer(Modifier.height(4.dp))
                                Text(opening.practicePrompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                if (!practiceFeedback.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(practiceFeedback!!, style = MaterialTheme.typography.bodySmall, color = if (practiceSolved) EvalBest else EvalBlunder)
                                }
                                if (practiceSolved) {
                                    Spacer(Modifier.height(8.dp))
                                    GoldOutlinedButton(
                                        text = "Reset Practice",
                                        onClick = {
                                            practiceState = ChessBoardState.fromFen(opening.practiceFen)
                                            practiceSolved = false
                                            practiceFeedback = null
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            AcademyCard(accentBorder = true) {
                                Text("OPENING QUIZ", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                                Spacer(Modifier.height(4.dp))
                                Text(opening.quiz.prompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                Spacer(Modifier.height(4.dp))
                                Text("Play the right move directly on the board—wrong moves reveal their strategic flaw.", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                                if (!quizFeedback.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(quizFeedback!!, style = MaterialTheme.typography.bodySmall, color = if (quizCorrect) EvalBest else EvalBlunder)
                                }
                                if (quizCorrect) {
                                    Spacer(Modifier.height(8.dp))
                                    GoldOutlinedButton(
                                        text = "Reset Quiz",
                                        onClick = {
                                            quizState = ChessBoardState.fromFen(opening.quiz.fen)
                                            quizCorrect = false
                                            quizFeedback = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                    item { OpeningSectionCard("Main Strategic Ideas", opening.strategicIdeas) }
                    item {
                        AcademyCard {
                            Text("TYPICAL PAWN STRUCTURE", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                            Spacer(Modifier.height(4.dp))
                            Text(opening.typicalPawnStructure, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                        }
                    }
                    item { OpeningSectionCard("Common Plans", opening.commonPlans) }
                    item { OpeningSectionCard("Common Mistakes", opening.commonMistakes) }
                    item { OpeningSectionCard("Important Tactical Patterns", opening.tacticalPatterns) }
                    item {
                        AcademyCard {
                            Text("KEY VARIATIONS", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                            Spacer(Modifier.height(8.dp))
                            opening.variations.forEach { v ->
                                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                    Text("${v.name}: ${v.lineSan}", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.SemiBold)
                                    Text(v.idea, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                                }
                            }
                        }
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
                    OpeningDetailHeader(
                        opening = opening,
                        mode = mode,
                        onSelectMode = { mode = it },
                        onOpenPgn = { showPgnDialog = true }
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
                            boardState = activeBoard,
                            theme = boardTheme,
                            flipped = opening.side == PieceColor.BLACK,
                            interactive = mode != "EXPLORE",
                            onMoveSelected = onBoardMove,
                            modifier = Modifier.size(portraitSize)
                        )
                    }
                }

                if (mode == "EXPLORE") {
                    item {
                        AcademyCard(accentBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { stepIndex = 0 }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Reset moves", tint = WarmGrey)
                                }
                                IconButton(onClick = { if (stepIndex > 0) stepIndex-- }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous move", tint = IvoryText)
                                }
                                Text("Move $stepIndex / ${opening.moveSteps.size}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                IconButton(onClick = { if (stepIndex < opening.moveSteps.size) stepIndex++ }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next move", tint = MetallicGold)
                                }
                            }
                            val currentStep = opening.moveSteps.getOrNull(stepIndex - 1)
                            if (currentStep != null) {
                                Text("Move ${stepIndex}: ${currentStep.san}", style = MaterialTheme.typography.titleMedium, color = MetallicGold)
                                Spacer(Modifier.height(4.dp))
                                Text(currentStep.explanation, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                            } else {
                                Text("Tap Next to step through each move and learn WHY it is played.", style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
                            }
                        }
                    }
        } else if (mode == "PRACTICE") {
            item {
                AcademyCard(accentBorder = true) {
                    Text("PRACTICE POSITION", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Spacer(Modifier.height(4.dp))
                    Text(opening.practicePrompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                    if (!practiceFeedback.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = practiceFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (practiceSolved) EvalBest else EvalBlunder
                        )
                    }
                    if (practiceSolved) {
                        Spacer(Modifier.height(8.dp))
                        GoldOutlinedButton(
                            text = "Reset Practice",
                            onClick = {
                                practiceState = ChessBoardState.fromFen(opening.practiceFen)
                                practiceSolved = false
                                practiceFeedback = null
                            }
                        )
                    }
                }
            }
        } else {
            item {
                AcademyCard(accentBorder = true) {
                    Text("OPENING QUIZ", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Spacer(Modifier.height(4.dp))
                    Text(opening.quiz.prompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                    Spacer(Modifier.height(4.dp))
                    Text("Play the right move directly on the board—wrong moves reveal their strategic flaw.", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    if (!quizFeedback.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = quizFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (quizCorrect) EvalBest else EvalBlunder
                        )
                    }
                    if (quizCorrect) {
                        Spacer(Modifier.height(8.dp))
                        GoldOutlinedButton(
                            text = "Reset Quiz",
                            onClick = {
                                quizState = ChessBoardState.fromFen(opening.quiz.fen)
                                quizCorrect = false
                                quizFeedback = null
                            }
                        )
                    }
                }
            }
        }

        // Remaining structured knowledge sections (items 5-10)
        item {
            OpeningSectionCard("Main Strategic Ideas", opening.strategicIdeas)
        }
        item {
            AcademyCard {
                Text("TYPICAL PAWN STRUCTURE", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Spacer(Modifier.height(4.dp))
                Text(opening.typicalPawnStructure, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            }
        }
        item { OpeningSectionCard("Common Plans", opening.commonPlans) }
        item { OpeningSectionCard("Common Mistakes", opening.commonMistakes) }
        item { OpeningSectionCard("Important Tactical Patterns", opening.tacticalPatterns) }
                item {
                    AcademyCard {
                        Text("KEY VARIATIONS", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                        Spacer(Modifier.height(8.dp))
                        opening.variations.forEach { v ->
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text("${v.name}: ${v.lineSan}", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.SemiBold)
                                Text(v.idea, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpeningSummaryCard(
    entry: OpeningEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AcademyCard(
        onClick = onClick,
        modifier = modifier.testTag("opening_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${entry.side.name} • ECO ${entry.eco}", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
            Text("12-Point Lesson", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
        Spacer(Modifier.height(4.dp))
        Text(entry.name, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        Text(entry.startingMovesSan, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
        Spacer(Modifier.height(4.dp))
        Text(entry.strategicIdeas.firstOrNull().orEmpty(), style = MaterialTheme.typography.bodySmall, color = WarmGrey)
    }
}

@Composable
private fun OpeningDetailHeader(
    opening: OpeningEntry,
    mode: String,
    onSelectMode: (String) -> Unit,
    onOpenPgn: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("${opening.side.name} REPERTOIRE • ${opening.eco}", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
            Text(opening.startingMovesSan, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
        }
        IconButton(onClick = onOpenPgn, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Code, contentDescription = "View PGN and FEN", tint = MetallicGold)
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("EXPLORE" to "Learn Moves", "PRACTICE" to "Practice", "QUIZ" to "Quiz").forEach { (key, label) ->
            FilterChip(
                selected = mode == key,
                onClick = { onSelectMode(key) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun OpeningSectionCard(title: String, bullets: List<String>) {
    AcademyCard {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(6.dp))
        bullets.forEach { line ->
            Text("• $line", style = MaterialTheme.typography.bodyMedium, color = IvoryText, modifier = Modifier.padding(vertical = 2.dp))
        }
    }
}
