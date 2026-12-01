package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.curriculum.EndgameAndCoachData
import com.example.curriculum.MindMapTopic
import com.example.data.LessonStatus
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGrey
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChessMindMapScreen(
    recommendedTopicId: String,
    topicStatusProvider: (MindMapTopic) -> LessonStatus,
    onOpenTopic: (MindMapTopic) -> Unit,
    onBack: () -> Unit
) {
    val branches = EndgameAndCoachData.mindMapBranches
    var expandedBranchIds by remember { mutableStateOf(setOf("OPENING_MASTERY", "TACTICAL_CALCULATION")) }
    var selectedBranchId by remember { mutableStateOf<String?>(null) }
    var selectedTopic by remember { mutableStateOf<MindMapTopic?>(null) }
    var showGraphMode by remember { mutableStateOf(true) }

    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var nodeOffsets by remember { mutableStateOf<Map<String, Offset>>(emptyMap()) }
    var activeDragKey by remember { mutableStateOf<String?>(null) }
    val latestZoom by rememberUpdatedState(zoom)

    fun moveNode(key: String, dragDeltaPx: Offset) {
        val scaled = dragDeltaPx / latestZoom.coerceAtLeast(0.5f)
        val cur = nodeOffsets[key] ?: Offset.Zero
        nodeOffsets = nodeOffsets + (key to (cur + scaled))
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CHESS MASTERY ROADMAP", style = MaterialTheme.typography.titleMedium, color = MetallicGold)
                        Text("Interactive Mind Map • 8 Core Branches", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mind_map_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                    }
                },
                actions = {
                    Surface(
                        onClick = { showGraphMode = !showGraphMode },
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedGraphite,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.padding(end = 10.dp).testTag("toggle_mind_map_view")
                    ) {
                        Text(
                            text = if (showGraphMode) "Outline" else "Canvas",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CharcoalSlate)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("chess_mind_map_screen")
        ) {
            // Legend strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSlate)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendBadge("Done", EvalBest)
                LegendBadge("Active", ChampagneGold)
                LegendBadge("Next", MetallicGold)
                LegendBadge("Locked", WarmGrey)
                Spacer(Modifier.weight(1f))
                TextButtonSmall(
                    label = if (expandedBranchIds.size == branches.size) "Collapse All" else "Expand All",
                    onClick = {
                        expandedBranchIds = if (expandedBranchIds.size == branches.size) {
                            emptySet()
                        } else {
                            branches.map { it.id }.toSet()
                        }
                    }
                )
            }

            if (showGraphMode) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .background(ObsidianBlack)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                zoom = (zoom * zoomChange).coerceIn(0.65f, 2.2f)
                                panOffset += pan
                            }
                        }
                ) {
                    val density = LocalDensity.current
                    val canvasWidthPx = with(density) { maxWidth.toPx() }
                    val canvasHeightPx = with(density) { maxHeight.toPx() }
                    val baseCenterPx = Offset(canvasWidthPx / 2f, canvasHeightPx / 2f)

                    val nodeMotionSpec = spring<Offset>(dampingRatio = 0.84f, stiffness = 420f)
                    val animatedZoom by animateFloatAsState(
                        targetValue = zoom,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
                        label = "mindmap_zoom"
                    )
                    val animatedPan by animateOffsetAsState(
                        targetValue = panOffset,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f),
                        label = "mindmap_pan"
                    )
                    val animatedHubDrag by animateOffsetAsState(
                        targetValue = nodeOffsets["CENTER"] ?: Offset.Zero,
                        animationSpec = nodeMotionSpec,
                        label = "drag_center"
                    )
                    val animatedBranchDrags = branches.associate { branch ->
                        val key = "BRANCH_${branch.id}"
                        key to animateOffsetAsState(
                            targetValue = nodeOffsets[key] ?: Offset.Zero,
                            animationSpec = nodeMotionSpec,
                            label = "drag_$key"
                        ).value
                    }
                    val animatedTopicDrags = branches.flatMap { it.topics }.associate { topic ->
                        val key = "TOPIC_${topic.id}"
                        key to animateOffsetAsState(
                            targetValue = nodeOffsets[key] ?: Offset.Zero,
                            animationSpec = nodeMotionSpec,
                            label = "drag_$key"
                        ).value
                    }
                    val branchExpandFactors = branches.associate { branch ->
                        branch.id to animateFloatAsState(
                            targetValue = if (branch.id in expandedBranchIds) 1f else 0f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f),
                            label = "expand_${branch.id}"
                        ).value
                    }

                    val hubCenter = baseCenterPx + animatedHubDrag
                    val radiusPx = minOf(canvasWidthPx, canvasHeightPx) * 0.34f

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = animatedZoom,
                                scaleY = animatedZoom,
                                translationX = animatedPan.x,
                                translationY = animatedPan.y
                            )
                    ) {
                        // Draw Gold Branch Connections following smoothly animated node positions
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            branches.forEachIndexed { idx, branch ->
                                val angle = (idx.toFloat() / branches.size.toFloat()) * 2f * PI.toFloat() - (PI.toFloat() / 2f)
                                val branchDrag = animatedBranchDrags["BRANCH_${branch.id}"] ?: Offset.Zero
                                val bx = baseCenterPx.x + radiusPx * cos(angle) + branchDrag.x
                                val by = baseCenterPx.y + radiusPx * sin(angle) + branchDrag.y
                                val isExpanded = branch.id in expandedBranchIds
                                val expandFactor = branchExpandFactors[branch.id] ?: 0f

                                val branchPath = Path().apply {
                                    moveTo(hubCenter.x, hubCenter.y)
                                    val cx = (hubCenter.x + bx) / 2f
                                    val cy = hubCenter.y
                                    quadraticTo(cx, cy, bx, by)
                                }
                                drawPath(
                                    path = branchPath,
                                    color = if (isExpanded) MetallicGold else MetallicGold.copy(alpha = 0.42f),
                                    style = Stroke(width = if (isExpanded) 4f else 2.5f, cap = StrokeCap.Round)
                                )

                                if (expandFactor > 0.02f) {
                                    val topicCount = branch.topics.size
                                    val subRadius = radiusPx * 0.44f
                                    branch.topics.forEachIndexed { tIdx, topic ->
                                        val spread = 0.85f
                                        val subAngle = angle + ((tIdx - (topicCount - 1) / 2f) * (spread / maxOf(1, topicCount - 1)))
                                        val topicDrag = animatedTopicDrags["TOPIC_${topic.id}"] ?: Offset.Zero
                                        val targetTx = bx + subRadius * cos(subAngle) + topicDrag.x
                                        val targetTy = by + subRadius * sin(subAngle) + topicDrag.y
                                        val curTx = bx + (targetTx - bx) * expandFactor
                                        val curTy = by + (targetTy - by) * expandFactor
                                        drawLine(
                                            color = ChampagneGold.copy(alpha = 0.45f * expandFactor),
                                            start = Offset(bx, by),
                                            end = Offset(curTx, curTy),
                                            strokeWidth = 2f
                                        )
                                    }
                                }
                            }
                        }

                        // Central CHESS MASTERY node (softly draggable & clickable)
                        val centralW = 124.dp
                        val centralH = 56.dp
                        val cwPx = with(density) { centralW.toPx() }
                        val chPx = with(density) { centralH.toPx() }
                        val centerScale by animateFloatAsState(
                            targetValue = if (activeDragKey == "CENTER") 1.07f else 1f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 450f),
                            label = "center_scale"
                        )
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = DeepGoldContainer,
                            border = BorderStroke(2.dp, MetallicGold),
                            modifier = Modifier
                                .size(centralW, centralH)
                                .offset {
                                    IntOffset((hubCenter.x - cwPx / 2f).roundToInt(), (hubCenter.y - chPx / 2f).roundToInt())
                                }
                                .graphicsLayer(scaleX = centerScale, scaleY = centerScale)
                                .pointerInput("CENTER") {
                                    detectDragGestures(
                                        onDragStart = { activeDragKey = "CENTER" },
                                        onDragEnd = { activeDragKey = null },
                                        onDragCancel = { activeDragKey = null },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            moveNode("CENTER", dragAmount)
                                        }
                                    )
                                }
                                .clickable {
                                    expandedBranchIds = if (expandedBranchIds.isEmpty()) branches.map { it.id }.toSet() else emptySet()
                                }
                                .testTag("mind_map_central_node")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "CHESS\nMASTERY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // 8 Draggable Branch Nodes + Smoothly Expanding Draggable Sub-Topic Nodes
                        val branchW = 112.dp
                        val branchH = 44.dp
                        val bwPx = with(density) { branchW.toPx() }
                        val bhPx = with(density) { branchH.toPx() }

                        branches.forEachIndexed { idx, branch ->
                            val angle = (idx.toFloat() / branches.size.toFloat()) * 2f * PI.toFloat() - (PI.toFloat() / 2f)
                            val branchKey = "BRANCH_${branch.id}"
                            val branchDrag = animatedBranchDrags[branchKey] ?: Offset.Zero
                            val bx = baseCenterPx.x + radiusPx * cos(angle) + branchDrag.x
                            val by = baseCenterPx.y + radiusPx * sin(angle) + branchDrag.y
                            val isExpanded = branch.id in expandedBranchIds
                            val expandFactor = branchExpandFactors[branch.id] ?: 0f
                            val completedCount = branch.topics.count { topicStatusProvider(it) == LessonStatus.COMPLETED }
                            val branchScale by animateFloatAsState(
                                targetValue = if (activeDragKey == branchKey) 1.07f else 1f,
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 450f),
                                label = "scale_$branchKey"
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isExpanded) ElevatedGraphite else CharcoalSlate,
                                border = BorderStroke(1.2.dp, if (isExpanded) MetallicGold else HairlineBorder),
                                modifier = Modifier
                                    .size(branchW, branchH)
                                    .offset { IntOffset((bx - bwPx / 2f).roundToInt(), (by - bhPx / 2f).roundToInt()) }
                                    .graphicsLayer(scaleX = branchScale, scaleY = branchScale)
                                    .pointerInput(branchKey) {
                                        detectDragGestures(
                                            onDragStart = { activeDragKey = branchKey },
                                            onDragEnd = { activeDragKey = null },
                                            onDragCancel = { activeDragKey = null },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                moveNode(branchKey, dragAmount)
                                            }
                                        )
                                    }
                                    .clickable {
                                        expandedBranchIds = if (isExpanded) expandedBranchIds - branch.id else expandedBranchIds + branch.id
                                        selectedBranchId = branch.id
                                    }
                                    .testTag("branch_node_${branch.code.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${branch.code}. ${branch.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isExpanded) ChampagneGold else IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$completedCount/${branch.topics.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmGrey
                                    )
                                }
                            }

                            if (expandFactor > 0.02f) {
                                val topicW = 96.dp
                                val topicH = 34.dp
                                val twPx = with(density) { topicW.toPx() }
                                val thPx = with(density) { topicH.toPx() }
                                val topicCount = branch.topics.size
                                val subRadius = radiusPx * 0.44f

                                branch.topics.forEachIndexed { tIdx, topic ->
                                    val spread = 0.85f
                                    val subAngle = angle + ((tIdx - (topicCount - 1) / 2f) * (spread / maxOf(1, topicCount - 1)))
                                    val topicKey = "TOPIC_${topic.id}"
                                    val topicDrag = animatedTopicDrags[topicKey] ?: Offset.Zero
                                    val targetTx = bx + subRadius * cos(subAngle) + topicDrag.x
                                    val targetTy = by + subRadius * sin(subAngle) + topicDrag.y
                                    val tx = bx + (targetTx - bx) * expandFactor
                                    val ty = by + (targetTy - by) * expandFactor
                                    val status = topicStatusProvider(topic)
                                    val isRec = topic.id == recommendedTopicId
                                    val borderCol = when {
                                        status == LessonStatus.COMPLETED -> EvalBest
                                        isRec -> MetallicGold
                                        status == LessonStatus.IN_PROGRESS -> ChampagneGold.copy(alpha = 0.6f)
                                        else -> HairlineBorder
                                    }
                                    val topicScale = (0.78f + 0.22f * expandFactor) *
                                        (if (activeDragKey == topicKey) 1.08f else 1f)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (status == LessonStatus.LOCKED) ObsidianBlack else CharcoalSlate,
                                        border = BorderStroke(1.dp, borderCol),
                                        modifier = Modifier
                                            .size(topicW, topicH)
                                            .offset { IntOffset((tx - twPx / 2f).roundToInt(), (ty - thPx / 2f).roundToInt()) }
                                            .graphicsLayer(
                                                alpha = expandFactor.coerceIn(0f, 1f),
                                                scaleX = topicScale,
                                                scaleY = topicScale
                                            )
                                            .pointerInput(topicKey) {
                                                detectDragGestures(
                                                    onDragStart = { activeDragKey = topicKey },
                                                    onDragEnd = { activeDragKey = null },
                                                    onDragCancel = { activeDragKey = null },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        moveNode(topicKey, dragAmount)
                                                    }
                                                )
                                            }
                                            .clickable { selectedTopic = topic }
                                            .testTag("topic_node_${topic.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text(
                                                text = topic.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (status == LessonStatus.LOCKED) WarmGrey else IvoryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Drag/zoom hint pill
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CharcoalSlate.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Drag any node to arrange • Tap a topic to open",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGrey,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Zoom / Reset Controls
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ZoomControlButton(Icons.Filled.Add, "Zoom in") { zoom = (zoom + 0.25f).coerceAtMost(2.2f) }
                        ZoomControlButton(Icons.Filled.Remove, "Zoom out") { zoom = (zoom - 0.25f).coerceAtLeast(0.65f) }
                        ZoomControlButton(Icons.Filled.CenterFocusStrong, "Reset view") {
                            zoom = 1f
                            panOffset = Offset.Zero
                            nodeOffsets = emptyMap()
                        }
                    }
                }
            } else {
                // Outline tree view for accessibility & fast browsing
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(branches, key = { it.id }) { branch ->
                        val isExpanded = branch.id in expandedBranchIds
                        AcademyCard(accentBorder = isExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedBranchIds = if (isExpanded) expandedBranchIds - branch.id else expandedBranchIds + branch.id
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${branch.code}. ${branch.title}", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                    Text(branch.subtitle, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                    tint = MetallicGold
                                )
                            }
                            if (isExpanded) {
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    branch.topics.forEach { topic ->
                                        val status = topicStatusProvider(topic)
                                        val isRec = topic.id == recommendedTopicId
                                        TopicChip(
                                            topic = topic,
                                            status = status,
                                            isRecommended = isRec,
                                            onClick = { selectedTopic = topic }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Selected Topic Launch Bar
            AnimatedVisibility(
                visible = selectedTopic != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val activeTopic = selectedTopic
                if (activeTopic != null) {
                    val status = topicStatusProvider(activeTopic)
                    val friendlyStatus = when (status) {
                        LessonStatus.COMPLETED -> "Completed"
                        LessonStatus.IN_PROGRESS -> "Ready to Learn"
                        LessonStatus.LOCKED -> "Up Next"
                    }
                    AcademyCard(
                        accentBorder = true,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "STEP ${activeTopic.phaseNumber} • $friendlyStatus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetallicGold
                                )
                                Text(activeTopic.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text(activeTopic.summary, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                            }
                            Spacer(Modifier.width(10.dp))
                            GoldPrimaryButton(
                                text = if (status == LessonStatus.LOCKED) "Preview" else "Open Lesson",
                                onClick = { onOpenTopic(activeTopic) },
                                testTag = "mind_map_open_topic_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendBadge(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
    }
}

@Composable
private fun TextButtonSmall(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = ElevatedGraphite,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ChampagneGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
private fun ZoomControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = CharcoalSlate.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f)),
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = ChampagneGold, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TopicChip(
    topic: MindMapTopic,
    status: LessonStatus,
    isRecommended: Boolean,
    onClick: () -> Unit
) {
    val icon = when {
        status == LessonStatus.COMPLETED -> Icons.Filled.CheckCircle
        isRecommended -> Icons.Filled.Star
        status == LessonStatus.LOCKED -> Icons.Filled.Lock
        else -> Icons.Filled.PlayArrow
    }
    val tint = when {
        status == LessonStatus.COMPLETED -> EvalBest
        isRecommended -> MetallicGold
        status == LessonStatus.LOCKED -> WarmGrey
        else -> ChampagneGold
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = ElevatedGraphite,
        border = BorderStroke(1.dp, if (isRecommended) MetallicGold else HairlineBorder)
    ) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(topic.title, style = MaterialTheme.typography.bodySmall, color = IvoryText)
        }
    }
}
