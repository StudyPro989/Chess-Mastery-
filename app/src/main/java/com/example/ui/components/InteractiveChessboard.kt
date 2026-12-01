package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetallicGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

private data class PieceGlide(
    val fromSq: Square,
    val toSq: Square,
    val piece: Piece,
    val startNormTopLeftOverride: Offset? = null
)

private data class FadingCapture(
    val sq: Square,
    val piece: Piece
)

private data class ReturnGlide(
    val fromNormTopLeft: Offset,
    val toSq: Square,
    val piece: Piece
)

@Composable
fun InteractiveChessboard(
    boardState: ChessBoardState,
    theme: ChessBoardTheme,
    flipped: Boolean = false,
    interactive: Boolean = true,
    allowedSide: PieceColor? = null,
    lastMove: ChessMove? = null,
    suggestedArrow: Pair<Square, Square>? = null,
    highlightedSquares: Set<Square> = emptySet(),
    onMoveSelected: (ChessMove) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSquare by remember(boardState.zobristHash) { mutableStateOf<Square?>(null) }
    var draggingFrom by remember { mutableStateOf<Square?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var pendingPromotions by remember { mutableStateOf<List<ChessMove>?>(null) }

    // Smooth animation states
    var previousPieces by remember { mutableStateOf(boardState.pieces.copyOf()) }
    var previousHash by remember { mutableLongStateOf(boardState.zobristHash) }
    var activeGlides by remember { mutableStateOf<List<PieceGlide>>(emptyList()) }
    var fadingCaptures by remember { mutableStateOf<List<FadingCapture>>(emptyList()) }
    val glideProgress = remember { Animatable(1f) }
    val resetFadeProgress = remember { Animatable(1f) }

    var pendingDragDropFrom by remember { mutableStateOf<Square?>(null) }
    var pendingDragDropNorm by remember { mutableStateOf<Offset?>(null) }
    var pendingDragDropTimeMs by remember { mutableLongStateOf(0L) }

    var returnGlide by remember { mutableStateOf<ReturnGlide?>(null) }
    val returnProgress = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    val dragLift by animateFloatAsState(
        targetValue = if (draggingFrom != null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
        label = "piece_drag_lift"
    )

    val latestState by rememberUpdatedState(boardState)
    val legalMoves = remember(boardState.zobristHash) {
        ChessMoveGenerator.generateLegalMoves(boardState)
    }
    val inCheckKingSquare = remember(boardState.zobristHash) {
        if (ChessMoveGenerator.isInCheck(boardState, boardState.sideToMove)) {
            boardState.findKing(boardState.sideToMove)
        } else null
    }

    val latestLegal by rememberUpdatedState(legalMoves)
    val latestFlipped by rememberUpdatedState(flipped)
    val latestInteractive by rememberUpdatedState(interactive)
    val latestAllowedSide by rememberUpdatedState(allowedSide)
    val latestOnMove by rememberUpdatedState(onMoveSelected)
    val latestLastMove by rememberUpdatedState(lastMove)

    LaunchedEffect(boardState.zobristHash) {
        if (boardState.zobristHash == previousHash) return@LaunchedEffect
        val oldP = previousPieces
        val newP = boardState.pieces
        previousPieces = newP.copyOf()
        previousHash = boardState.zobristHash

        val gone = (0 until 64).filter { oldP[it] != null && oldP[it] != newP[it] }.toMutableList()
        val arrived = (0 until 64).filter { newP[it] != null && newP[it] != oldP[it] }

        if (gone.size in 1..2 && arrived.size in 1..2) {
            val glides = mutableListOf<PieceGlide>()
            val matchedGone = mutableSetOf<Int>()
            val matchedArrived = mutableSetOf<Int>()

            val recentDropFrom = pendingDragDropFrom
            val recentDropNorm = pendingDragDropNorm
            val useDragNorm = recentDropFrom != null &&
                recentDropNorm != null &&
                (System.currentTimeMillis() - pendingDragDropTimeMs) <= 450L
            pendingDragDropFrom = null
            pendingDragDropNorm = null

            // Prefer explicit lastMove correspondence if present
            val hintMove = latestLastMove
            if (hintMove != null) {
                val fIdx = hintMove.from.index
                val tIdx = hintMove.to.index
                if (fIdx in gone && tIdx in arrived && newP[tIdx] != null) {
                    matchedGone += fIdx
                    matchedArrived += tIdx
                    val overrideStart = if (useDragNorm && hintMove.from == recentDropFrom) recentDropNorm else null
                    glides += PieceGlide(
                        fromSq = hintMove.from,
                        toSq = hintMove.to,
                        piece = newP[tIdx]!!,
                        startNormTopLeftOverride = overrideStart
                    )
                }
            }

            // Match remaining arrived pieces by exact (color, type), then by color (promotion / unpromotion)
            for (toIdx in arrived) {
                if (toIdx in matchedArrived) continue
                val destPiece = newP[toIdx] ?: continue
                val exactIdx = gone.firstOrNull { gIdx -> gIdx !in matchedGone && oldP[gIdx] == destPiece }
                val fallbackIdx = exactIdx ?: gone.firstOrNull { gIdx ->
                    gIdx !in matchedGone && oldP[gIdx]?.color == destPiece.color
                }
                if (fallbackIdx != null) {
                    matchedGone += fallbackIdx
                    matchedArrived += toIdx
                    val fromSq = Square(fallbackIdx)
                    val overrideStart = if (useDragNorm && fromSq == recentDropFrom) recentDropNorm else null
                    glides += PieceGlide(
                        fromSq = fromSq,
                        toSq = Square(toIdx),
                        piece = destPiece,
                        startNormTopLeftOverride = overrideStart
                    )
                }
            }

            val captures = mutableListOf<FadingCapture>()
            for (toIdx in matchedArrived) {
                val displaced = oldP[toIdx]
                if (displaced != null && toIdx !in matchedGone) {
                    captures += FadingCapture(Square(toIdx), displaced)
                }
            }
            // En-passant capture: disappeared pawn that was not itself moved
            for (gIdx in gone) {
                if (gIdx !in matchedGone) {
                    oldP[gIdx]?.let { captures += FadingCapture(Square(gIdx), it) }
                }
            }

            activeGlides = glides
            fadingCaptures = captures
            glideProgress.snapTo(0f)
            glideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 230, easing = FastOutSlowInEasing)
            )
            activeGlides = emptyList()
            fadingCaptures = emptyList()
        } else {
            // Large board change (new game / FEN load / puzzle jump): soft opacity transition
            activeGlides = emptyList()
            fadingCaptures = emptyList()
            resetFadeProgress.snapTo(0.45f)
            resetFadeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
    }

    val textMeasurer = rememberTextMeasurer()

    fun pickMoveOrPromote(candidates: List<ChessMove>) {
        if (candidates.isEmpty()) return
        if (candidates.size == 1) {
            selectedSquare = null
            latestOnMove(candidates.first())
        } else if (candidates.any { it.promotion != null }) {
            pendingPromotions = candidates
        } else {
            selectedSquare = null
            latestOnMove(candidates.first())
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, theme.frameColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .background(theme.darkSquare)
            .testTag("interactive_chessboard")
    ) {
        val density = LocalDensity.current
        val boardPx = with(density) { maxWidth.toPx() }
        val sqPx = boardPx / 8f

        fun offsetToSquare(pos: Offset): Square? {
            if (pos.x < 0f || pos.y < 0f || pos.x >= boardPx || pos.y >= boardPx) return null
            val col = (pos.x / sqPx).toInt().coerceIn(0, 7)
            val row = (pos.y / sqPx).toInt().coerceIn(0, 7)
            val file = if (latestFlipped) 7 - col else col
            val rank = if (latestFlipped) row else 7 - row
            return Square.of(file, rank)
        }

        fun squareToNorm(sq: Square): Offset {
            val col = if (latestFlipped) 7 - sq.file else sq.file
            val row = if (latestFlipped) sq.rank else 7 - sq.rank
            return Offset(col.toFloat(), row.toFloat())
        }

        fun squareToTopLeft(sq: Square): Offset {
            val norm = squareToNorm(sq)
            return Offset(norm.x * sqPx, norm.y * sqPx)
        }

        val activeTargets = remember(selectedSquare, draggingFrom, legalMoves) {
            val origin = draggingFrom ?: selectedSquare
            if (origin == null) emptySet()
            else legalMoves.filter { it.from == origin }.map { it.to }.toSet()
        }
        val targetAlpha by animateFloatAsState(
            targetValue = if (activeTargets.isNotEmpty()) 1f else 0f,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
            label = "target_dots_alpha"
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(boardPx) {
                    detectTapGestures { tap ->
                        if (!latestInteractive) return@detectTapGestures
                        val sq = offsetToSquare(tap) ?: return@detectTapGestures
                        val sideAllowed = latestAllowedSide == null || latestState.sideToMove == latestAllowedSide
                        if (!sideAllowed) return@detectTapGestures

                        val currentOrigin = selectedSquare
                        if (currentOrigin != null) {
                            val matching = latestLegal.filter { it.from == currentOrigin && it.to == sq }
                            if (matching.isNotEmpty()) {
                                pickMoveOrPromote(matching)
                                return@detectTapGestures
                            }
                        }

                        val piece = latestState.pieceAt(sq)
                        if (piece != null && piece.color == latestState.sideToMove) {
                            selectedSquare = if (selectedSquare == sq) null else sq
                        } else {
                            selectedSquare = null
                        }
                    }
                }
                .pointerInput(boardPx) {
                    detectDragGestures(
                        onDragStart = { start ->
                            if (!latestInteractive) return@detectDragGestures
                            val sideAllowed = latestAllowedSide == null || latestState.sideToMove == latestAllowedSide
                            if (!sideAllowed) return@detectDragGestures
                            val sq = offsetToSquare(start) ?: return@detectDragGestures
                            val piece = latestState.pieceAt(sq)
                            if (piece != null && piece.color == latestState.sideToMove) {
                                returnGlide = null
                                draggingFrom = sq
                                selectedSquare = sq
                                dragOffset = start
                            }
                        },
                        onDrag = { change, _ ->
                            if (draggingFrom != null) {
                                change.consume()
                                dragOffset = change.position
                            }
                        },
                        onDragEnd = {
                            val origin = draggingFrom
                            val dropSq = offsetToSquare(dragOffset)
                            val scaleSize = sqPx * 1.16f
                            val releasedNormTopLeft = Offset(
                                (dragOffset.x - scaleSize / 2f) / sqPx,
                                (dragOffset.y - scaleSize * 0.58f) / sqPx
                            )
                            draggingFrom = null
                            if (origin != null && dropSq != null && origin != dropSq) {
                                val matching = latestLegal.filter { it.from == origin && it.to == dropSq }
                                if (matching.isNotEmpty()) {
                                    pendingDragDropFrom = origin
                                    pendingDragDropNorm = releasedNormTopLeft
                                    pendingDragDropTimeMs = System.currentTimeMillis()
                                    pickMoveOrPromote(matching)
                                    return@detectDragGestures
                                }
                            }
                            if (origin != null) {
                                val piece = latestState.pieceAt(origin)
                                if (piece != null) {
                                    returnGlide = ReturnGlide(releasedNormTopLeft, origin, piece)
                                    coroutineScope.launch {
                                        returnProgress.snapTo(0f)
                                        returnProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                                        )
                                        returnGlide = null
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            val origin = draggingFrom
                            val scaleSize = sqPx * 1.16f
                            val releasedNormTopLeft = Offset(
                                (dragOffset.x - scaleSize / 2f) / sqPx,
                                (dragOffset.y - scaleSize * 0.58f) / sqPx
                            )
                            draggingFrom = null
                            if (origin != null) {
                                val piece = latestState.pieceAt(origin)
                                if (piece != null) {
                                    returnGlide = ReturnGlide(releasedNormTopLeft, origin, piece)
                                    coroutineScope.launch {
                                        returnProgress.snapTo(0f)
                                        returnProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                                        )
                                        returnGlide = null
                                    }
                                }
                            }
                        }
                    )
                }
        ) {
            val cellSize = size.minDimension / 8f
            // 1. Draw squares + highlights
            for (rank in 0..7) {
                for (file in 0..7) {
                    val sq = Square.of(file, rank)
                    val isLight = ((file + rank) and 1) == 1
                    val topLeft = squareToTopLeft(sq)
                    val baseColor = if (isLight) theme.lightSquare else theme.darkSquare
                    drawRect(color = baseColor, topLeft = topLeft, size = Size(cellSize, cellSize))

                    if (lastMove != null && (lastMove.from == sq || lastMove.to == sq)) {
                        drawRect(
                            color = if (isLight) theme.lastMoveLight else theme.lastMoveDark,
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }
                    if (sq in highlightedSquares) {
                        drawRect(
                            color = EvalBest.copy(alpha = 0.28f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }
                    if (selectedSquare == sq || draggingFrom == sq) {
                        drawRect(
                            color = theme.selectedHighlight,
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }
                    if (inCheckKingSquare == sq) {
                        val center = Offset(topLeft.x + cellSize / 2f, topLeft.y + cellSize / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(theme.checkHighlight, Color.Transparent),
                                center = center,
                                radius = cellSize * 0.56f
                            ),
                            radius = cellSize * 0.56f,
                            center = center
                        )
                    }
                }
            }

            // 2. Coordinates along left & bottom edges
            val coordStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (cellSize * 0.20f / density.density).coerceIn(8f, 12f).sp,
                color = theme.coordinateColor.copy(alpha = 0.82f)
            )
            for (i in 0..7) {
                val rankVal = if (flipped) i + 1 else 8 - i
                val rankLayout = textMeasurer.measure("$rankVal", coordStyle)
                drawText(
                    textLayoutResult = rankLayout,
                    topLeft = Offset(cellSize * 0.08f, i * cellSize + cellSize * 0.06f)
                )

                val fileChar = if (flipped) ('h' - i) else ('a' + i)
                val fileLayout = textMeasurer.measure("$fileChar", coordStyle)
                drawText(
                    textLayoutResult = fileLayout,
                    topLeft = Offset(
                        i * cellSize + cellSize - fileLayout.size.width - cellSize * 0.08f,
                        7 * cellSize + cellSize - fileLayout.size.height - cellSize * 0.05f
                    )
                )
            }

            // 3. Soft fading captured pieces underneath arriving mover
            val gProg = glideProgress.value
            if (fadingCaptures.isNotEmpty() && gProg < 0.7f) {
                val capAlpha = ((0.7f - gProg) / 0.7f).coerceIn(0f, 1f) * 0.88f
                for (cap in fadingCaptures) {
                    drawChessPiece(
                        piece = cap.piece,
                        topLeft = squareToTopLeft(cap.sq),
                        squareSize = cellSize,
                        alpha = capAlpha
                    )
                }
            }

            // 4. Static pieces (excluding dragged, gliding, or spring-returning pieces)
            val glidingDestIndices = activeGlides.map { it.toSq.index }.toSet()
            val returnDestIdx = returnGlide?.toSq?.index
            val basePieceAlpha = resetFadeProgress.value
            for (idx in 0 until 64) {
                val sq = Square(idx)
                if (sq == draggingFrom) continue
                if (idx in glidingDestIndices) continue
                if (idx == returnDestIdx) continue
                val piece = boardState.pieces[idx] ?: continue
                drawChessPiece(
                    piece = piece,
                    topLeft = squareToTopLeft(sq),
                    squareSize = cellSize,
                    alpha = basePieceAlpha
                )
            }

            // 5. Smooth gliding pieces between squares
            for (glide in activeGlides) {
                val startNorm = glide.startNormTopLeftOverride ?: squareToNorm(glide.fromSq)
                val endNorm = squareToNorm(glide.toSq)
                val curX = (startNorm.x + (endNorm.x - startNorm.x) * gProg) * cellSize
                val curY = (startNorm.y + (endNorm.y - startNorm.y) * gProg) * cellSize
                drawChessPiece(
                    piece = glide.piece,
                    topLeft = Offset(curX, curY),
                    squareSize = cellSize
                )
            }

            // 6. Soft spring-back piece on cancelled or invalid drag release
            returnGlide?.let { ret ->
                val rp = returnProgress.value
                val endNorm = squareToNorm(ret.toSq)
                val curX = (ret.fromNormTopLeft.x + (endNorm.x - ret.fromNormTopLeft.x) * rp) * cellSize
                val curY = (ret.fromNormTopLeft.y + (endNorm.y - ret.fromNormTopLeft.y) * rp) * cellSize
                drawChessPiece(
                    piece = ret.piece,
                    topLeft = Offset(curX, curY),
                    squareSize = cellSize
                )
            }

            // 7. Legal target indicators
            if (targetAlpha > 0.01f) {
                for (targetSq in activeTargets) {
                    val tl = squareToTopLeft(targetSq)
                    val center = Offset(tl.x + cellSize / 2f, tl.y + cellSize / 2f)
                    val hasEnemy = boardState.pieceAt(targetSq) != null
                    if (hasEnemy) {
                        drawCircle(
                            color = MetallicGold.copy(alpha = 0.78f * targetAlpha),
                            radius = cellSize * 0.43f,
                            center = center,
                            style = Stroke(width = cellSize * 0.07f)
                        )
                    } else {
                        drawCircle(
                            color = MetallicGold.copy(alpha = 0.65f * targetAlpha),
                            radius = cellSize * 0.15f,
                            center = center
                        )
                    }
                }
            }

            // 8. Optional best-move / candidate arrow overlay
            if (suggestedArrow != null) {
                val (fromSq, toSq) = suggestedArrow
                val fromTl = squareToTopLeft(fromSq)
                val toTl = squareToTopLeft(toSq)
                val start = Offset(fromTl.x + cellSize / 2f, fromTl.y + cellSize / 2f)
                val end = Offset(toTl.x + cellSize / 2f, toTl.y + cellSize / 2f)
                val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                val shorten = cellSize * 0.18f
                val shaftEnd = Offset(
                    end.x - (shorten * cos(angle)).toFloat(),
                    end.y - (shorten * sin(angle)).toFloat()
                )
                val arrowColor = EvalBest.copy(alpha = 0.86f)
                drawLine(
                    color = arrowColor,
                    start = start,
                    end = shaftEnd,
                    strokeWidth = cellSize * 0.12f,
                    cap = StrokeCap.Round
                )
                val headLen = cellSize * 0.28f
                val headAngle = 0.55
                val p1 = Offset(
                    end.x - (headLen * cos(angle - headAngle)).toFloat(),
                    end.y - (headLen * sin(angle - headAngle)).toFloat()
                )
                val p2 = Offset(
                    end.x - (headLen * cos(angle + headAngle)).toFloat(),
                    end.y - (headLen * sin(angle + headAngle)).toFloat()
                )
                val headPath = Path().apply {
                    moveTo(end.x, end.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    close()
                }
                drawPath(headPath, color = arrowColor)
            }

            // 9. Floating dragged piece with soft lift scale & shadow
            draggingFrom?.let { origin ->
                val draggedPiece = boardState.pieceAt(origin)
                if (draggedPiece != null) {
                    val scaleSize = cellSize * (1f + 0.16f * dragLift)
                    val liftY = cellSize * 0.08f * dragLift
                    val centerShadow = Offset(dragOffset.x, dragOffset.y + cellSize * 0.08f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.30f * dragLift), Color.Transparent),
                            center = centerShadow,
                            radius = scaleSize * 0.56f
                        ),
                        radius = scaleSize * 0.56f,
                        center = centerShadow
                    )
                    drawChessPiece(
                        piece = draggedPiece,
                        topLeft = Offset(
                            dragOffset.x - scaleSize / 2f,
                            dragOffset.y - scaleSize * 0.54f - liftY
                        ),
                        squareSize = scaleSize,
                        alpha = 0.96f
                    )
                }
            }
        }
    }

    // Promotion choice dialog
    val promoChoices = pendingPromotions
    if (promoChoices != null) {
        val color = boardState.sideToMove
        AlertDialog(
            onDismissRequest = { pendingPromotions = null },
            containerColor = CharcoalSlate,
            title = {
                Text(
                    text = "Choose Promotion",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryText
                )
            },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val ordered = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
                    ordered.forEach { pt ->
                        val move = promoChoices.firstOrNull { it.promotion == pt }
                        if (move != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElevatedGraphite,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clickable {
                                        pendingPromotions = null
                                        selectedSquare = null
                                        onMoveSelected(move)
                                    }
                                    .testTag("promote_${pt.name.lowercase()}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    ChessPieceIcon(
                                        piece = Piece(color, pt),
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}
