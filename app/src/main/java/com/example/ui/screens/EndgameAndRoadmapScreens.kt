package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.curriculum.EndgameAndCoachData
import com.example.curriculum.EndgameLessonEntry
import com.example.curriculum.KnowledgeConcept
import com.example.curriculum.MindMapTopic
import com.example.data.LessonStatus
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.InteractiveChessboard
import com.example.ui.theme.BoardSizePreset
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndgameTrainerScreen(
    initialLessonId: String? = null,
    boardTheme: ChessBoardTheme,
    onEndgameCompleted: (EndgameLessonEntry) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val lessons = EndgameAndCoachData.endgameLessons
    val categories = remember { listOf("All") + lessons.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeLesson by remember(initialLessonId) {
        mutableStateOf(lessons.firstOrNull { it.id == initialLessonId } ?: lessons.first())
    }
    var boardState by remember(activeLesson.id) { mutableStateOf(ChessBoardState.fromFen(activeLesson.fen)) }
    var showHint by remember(activeLesson.id) { mutableStateOf(false) }
    var solved by remember(activeLesson.id) { mutableStateOf(false) }
    var feedback by remember(activeLesson.id) { mutableStateOf<String?>(null) }

    val onEndgameMove: (ChessMove) -> Unit = { move ->
        if (move.toUci() in activeLesson.solutionMovesUci) {
            boardState = boardState.applyMove(move)
            solved = true
            feedback = "Technique verified! ${activeLesson.postMoveExplanation}"
            onEndgameCompleted(activeLesson)
        } else {
            val san = PgnCodec.toSan(boardState, move)
            feedback = "$san lets the winning plan or fortress slip. Check king activity and cutoff ranks!"
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text("Endgame Mastery", color = IvoryText) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("endgame_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("endgame_screen")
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
                                interactive = !solved,
                                onMoveSelected = onEndgameMove,
                                modifier = Modifier.size(boardSize)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${if (boardState.sideToMove == PieceColor.WHITE) "White" else "Black"} to play technique",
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
                            EndgameSelectors(
                                categories = categories,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { cat ->
                                    selectedCategory = cat
                                    val match = if (cat == "All") lessons.first() else lessons.firstOrNull { it.category == cat }
                                    if (match != null) activeLesson = match
                                },
                                lessons = lessons,
                                activeLesson = activeLesson,
                                onSelectLesson = { activeLesson = it }
                            )
                        }
                        item {
                            EndgameLessonDetailCard(
                                activeLesson = activeLesson,
                                showHint = showHint,
                                solved = solved,
                                feedback = feedback,
                                onHint = { showHint = true },
                                onReset = {
                                    boardState = ChessBoardState.fromFen(activeLesson.fen)
                                    solved = false
                                    showHint = false
                                    feedback = null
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
                        EndgameSelectors(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { cat ->
                                selectedCategory = cat
                                val match = if (cat == "All") lessons.first() else lessons.firstOrNull { it.category == cat }
                                if (match != null) activeLesson = match
                            },
                            lessons = lessons,
                            activeLesson = activeLesson,
                            onSelectLesson = { activeLesson = it }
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
                                interactive = !solved,
                                onMoveSelected = onEndgameMove,
                                modifier = Modifier.size(portraitSize)
                            )
                        }
                    }
                    item {
                        EndgameLessonDetailCard(
                            activeLesson = activeLesson,
                            showHint = showHint,
                            solved = solved,
                            feedback = feedback,
                            onHint = { showHint = true },
                            onReset = {
                                boardState = ChessBoardState.fromFen(activeLesson.fen)
                                solved = false
                                showHint = false
                                feedback = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EndgameSelectors(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    lessons: List<EndgameLessonEntry>,
    activeLesson: EndgameLessonEntry,
    onSelectLesson: (EndgameLessonEntry) -> Unit
) {
    Column {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        val filtered = if (selectedCategory == "All") lessons else lessons.filter { it.category == selectedCategory }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            filtered.forEach { item ->
                FilterChip(
                    selected = activeLesson.id == item.id,
                    onClick = { onSelectLesson(item) },
                    label = { Text(item.title) }
                )
            }
        }
    }
}

@Composable
private fun EndgameLessonDetailCard(
    activeLesson: EndgameLessonEntry,
    showHint: Boolean,
    solved: Boolean,
    feedback: String?,
    onHint: () -> Unit,
    onReset: () -> Unit
) {
    AcademyCard(accentBorder = true) {
        Text(activeLesson.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Text(activeLesson.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        Spacer(Modifier.height(6.dp))
        Text(activeLesson.conceptExplanation, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Spacer(Modifier.height(8.dp))
        Text("WHY WIN OR DRAW", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        Text(activeLesson.whyWinOrDraw, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        Spacer(Modifier.height(8.dp))
        Text("DRILL: ${activeLesson.exercisePrompt}", style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)

        if (showHint) {
            Spacer(Modifier.height(6.dp))
            Text("Hint: ${activeLesson.hint}", style = MaterialTheme.typography.bodySmall, color = MetallicGold)
        }
        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(feedback, style = MaterialTheme.typography.bodySmall, color = if (solved) EvalBest else EvalBlunder)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoldOutlinedButton(
                text = "Hint",
                onClick = onHint,
                enabled = !showHint && !solved,
                modifier = Modifier.weight(1f)
            )
            GoldOutlinedButton(
                text = "Reset Drill",
                onClick = onReset,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningRoadmapScreen(
    allTopics: List<MindMapTopic>,
    topicStatusProvider: (MindMapTopic) -> LessonStatus,
    onOpenTopic: (MindMapTopic) -> Unit,
    onBack: () -> Unit
) {
    val phases = EndgameAndCoachData.roadmapPhases
    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text("10-Phase Mastery Roadmap", color = IvoryText) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("roadmap_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("roadmap_screen")
        ) {
            val twoColumns = maxWidth >= 720.dp
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        "Phases mark complete only after you verify understanding through interactive board drills, puzzles, or game analysis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmGrey,
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    )
                }
                if (twoColumns) {
                    val rows = phases.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { phase ->
                                val phaseTopics = phase.topicIds.mapNotNull { id -> allTopics.firstOrNull { it.id == id } }
                                val doneCount = phaseTopics.count { topicStatusProvider(it) == LessonStatus.COMPLETED }
                                val allDone = phaseTopics.isNotEmpty() && doneCount == phaseTopics.size
                                RoadmapPhaseCard(
                                    phaseTitle = phase.title,
                                    phaseObjective = phase.objective,
                                    phaseTopics = phaseTopics,
                                    doneCount = doneCount,
                                    allDone = allDone,
                                    topicStatusProvider = topicStatusProvider,
                                    onOpenTopic = onOpenTopic,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(phases, key = { it.phaseNumber }) { phase ->
                        val phaseTopics = phase.topicIds.mapNotNull { id -> allTopics.firstOrNull { it.id == id } }
                        val doneCount = phaseTopics.count { topicStatusProvider(it) == LessonStatus.COMPLETED }
                        val allDone = phaseTopics.isNotEmpty() && doneCount == phaseTopics.size
                        RoadmapPhaseCard(
                            phaseTitle = phase.title,
                            phaseObjective = phase.objective,
                            phaseTopics = phaseTopics,
                            doneCount = doneCount,
                            allDone = allDone,
                            topicStatusProvider = topicStatusProvider,
                            onOpenTopic = onOpenTopic,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadmapPhaseCard(
    phaseTitle: String,
    phaseObjective: String,
    phaseTopics: List<MindMapTopic>,
    doneCount: Int,
    allDone: Boolean,
    topicStatusProvider: (MindMapTopic) -> LessonStatus,
    onOpenTopic: (MindMapTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    AcademyCard(accentBorder = allDone, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(phaseTitle, style = MaterialTheme.typography.titleMedium, color = if (allDone) EvalBest else ChampagneGold, modifier = Modifier.weight(1f))
            Text("$doneCount/${phaseTopics.size}", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
        }
        Spacer(Modifier.height(4.dp))
        Text(phaseObjective, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            phaseTopics.forEach { topic ->
                val status = topicStatusProvider(topic)
                Surface(
                    onClick = { onOpenTopic(topic) },
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedGraphite,
                    border = BorderStroke(1.dp, if (status == LessonStatus.COMPLETED) EvalBest.copy(alpha = 0.6f) else HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        val icon = when (status) {
                            LessonStatus.COMPLETED -> Icons.Filled.CheckCircle
                            LessonStatus.IN_PROGRESS -> Icons.Filled.PlayArrow
                            LessonStatus.LOCKED -> Icons.Filled.Lock
                        }
                        val tint = when (status) {
                            LessonStatus.COMPLETED -> EvalBest
                            LessonStatus.IN_PROGRESS -> MetallicGold
                            LessonStatus.LOCKED -> WarmGrey
                        }
                        Icon(icon, contentDescription = status.name, tint = tint, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(topic.title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text(topic.summary, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeLibraryScreen(
    initialConceptId: String? = null,
    boardTheme: ChessBoardTheme,
    onConceptVerified: (KnowledgeConcept) -> Unit,
    onBack: () -> Unit,
    boardSizePreset: BoardSizePreset = BoardSizePreset.MEDIUM
) {
    val concepts = EndgameAndCoachData.knowledgeConcepts
    var query by remember { mutableStateOf("") }
    var activeConcept by remember(initialConceptId) {
        mutableStateOf(concepts.firstOrNull { it.id == initialConceptId })
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = { Text(activeConcept?.title ?: "Chess Knowledge Library", color = IvoryText) },
                navigationIcon = {
                    IconButton(
                        onClick = { if (activeConcept != null) activeConcept = null else onBack() },
                        modifier = Modifier.testTag("library_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        val concept = activeConcept
        if (concept == null) {
            val filtered = remember(query) {
                val q = query.trim().lowercase()
                if (q.isEmpty()) concepts
                else concepts.filter {
                    it.title.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        it.definition.lowercase().contains(q)
                }
            }
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("library_list")
            ) {
                val twoColumns = maxWidth >= 720.dp
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search concepts", tint = MetallicGold) },
                            label = { Text("Search chess rules, concepts, and terms") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MetallicGold,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            ),
                            modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                        )
                    }
                    if (twoColumns) {
                        val rows = filtered.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { item ->
                                    AcademyCard(onClick = { activeConcept = item }, modifier = Modifier.weight(1f)) {
                                        Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.definition, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            AcademyCard(onClick = { activeConcept = item }, modifier = Modifier.fillMaxWidth()) {
                                Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Spacer(Modifier.height(4.dp))
                                Text(item.definition, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                            }
                        }
                    }
                }
            }
        } else {
            var boardState by remember(concept.id) { mutableStateOf(ChessBoardState.fromFen(concept.exampleFen)) }
            var solved by remember(concept.id) { mutableStateOf(false) }
            var feedback by remember(concept.id) { mutableStateOf<String?>(null) }

            val onConceptMove: (ChessMove) -> Unit = { move ->
                if (move.toUci() == concept.exerciseSolutionUci) {
                    boardState = boardState.applyMove(move)
                    solved = true
                    feedback = "Verified! ${concept.exerciseExplanation}"
                    onConceptVerified(concept)
                } else {
                    val san = PgnCodec.toSan(boardState, move)
                    feedback = "Not $san — apply the principle described above!"
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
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
                                    interactive = !solved,
                                    onMoveSelected = onConceptMove,
                                    modifier = Modifier.size(boardSize)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${if (boardState.sideToMove == PieceColor.WHITE) "White" else "Black"} to demonstrate ${concept.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1.15f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item { ConceptExplanationCard(concept) }
                            item {
                                ConceptExerciseCard(
                                    concept = concept,
                                    solved = solved,
                                    feedback = feedback,
                                    onReset = {
                                        boardState = ChessBoardState.fromFen(concept.exampleFen)
                                        solved = false
                                        feedback = null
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
                        item { ConceptExplanationCard(concept) }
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
                                    interactive = !solved,
                                    onMoveSelected = onConceptMove,
                                    modifier = Modifier.size(portraitSize)
                                )
                            }
                        }
                        item {
                            ConceptExerciseCard(
                                concept = concept,
                                solved = solved,
                                feedback = feedback,
                                onReset = {
                                    boardState = ChessBoardState.fromFen(concept.exampleFen)
                                    solved = false
                                    feedback = null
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
private fun ConceptExplanationCard(concept: KnowledgeConcept) {
    AcademyCard(accentBorder = true) {
        Text(concept.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Spacer(Modifier.height(4.dp))
        Text("Definition", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
        Text(concept.definition, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Spacer(Modifier.height(8.dp))
        Text("Simple Explanation", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
        Text(concept.simpleExplanation, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
        Spacer(Modifier.height(8.dp))
        Text("Realistic Example", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
        Text(concept.realisticExample, style = MaterialTheme.typography.bodySmall, color = IvoryText)
        Spacer(Modifier.height(8.dp))
        Text("Common Mistakes", style = MaterialTheme.typography.titleSmall, color = EvalBlunder)
        Text(concept.commonMistakes, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
    }
}

@Composable
private fun ConceptExerciseCard(
    concept: KnowledgeConcept,
    solved: Boolean,
    feedback: String?,
    onReset: () -> Unit
) {
    AcademyCard {
        Text("PRACTICE EXERCISE", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
        Text(concept.exercisePrompt, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        if (!feedback.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(feedback, style = MaterialTheme.typography.bodySmall, color = if (solved) EvalBest else EvalBlunder)
        }
        if (solved) {
            Spacer(Modifier.height(8.dp))
            GoldOutlinedButton(
                text = "Reset Board",
                onClick = onReset
            )
        }
    }
}
