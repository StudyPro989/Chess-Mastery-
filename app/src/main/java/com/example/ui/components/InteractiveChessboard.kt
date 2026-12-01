package com.example.ui.components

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

    val legalMoves = remember(boardState.zobristHash) {
        ChessMoveGenerator.generateLegalMoves(boardState)
    }
    val inCheckKingSquare = remember(boardState.zobristHash) {
        if (ChessMoveGenerator.isInCheck(boardState, boardState.sideToMove)) {
            boardState.findKing(boardState.sideToMove)
        } else null
    }

    val latestState by rememberUpdatedState(boardState)
    val latestLegal by rememberUpdatedState(legalMoves)
    val latestFlipped by rememberUpdatedState(flipped)
    val latestInteractive by rememberUpdatedState(interactive)
    val latestAllowedSide by rememberUpdatedState(allowedSide)
    val latestOnMove by rememberUpdatedState(onMoveSelected)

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

        fun squareToTopLeft(sq: Square): Offset {
            val col = if (latestFlipped) 7 - sq.file else sq.file
            val row = if (latestFlipped) sq.rank else 7 - sq.rank
            return Offset(col * sqPx, row * sqPx)
        }

        val activeTargets = remember(selectedSquare, draggingFrom, legalMoves) {
            val origin = draggingFrom ?: selectedSquare
            if (origin == null) emptySet()
            else legalMoves.filter { it.from == origin }.map { it.to }.toSet()
        }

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
                            draggingFrom = null
                            if (origin != null && dropSq != null && origin != dropSq) {
                                val matching = latestLegal.filter { it.from == origin && it.to == dropSq }
                                if (matching.isNotEmpty()) {
                                    pickMoveOrPromote(matching)
                                }
                            }
                        },
                        onDragCancel = {
                            draggingFrom = null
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

            // 3. Draw pieces (excluding dragged piece)
            for (idx in 0 until 64) {
                val sq = Square(idx)
                if (sq == draggingFrom) continue
                val piece = boardState.pieces[idx] ?: continue
                drawChessPiece(
                    piece = piece,
                    topLeft = squareToTopLeft(sq),
                    squareSize = cellSize
                )
            }

            // 4. Legal target indicators
            for (targetSq in activeTargets) {
                val tl = squareToTopLeft(targetSq)
                val center = Offset(tl.x + cellSize / 2f, tl.y + cellSize / 2f)
                val hasEnemy = boardState.pieceAt(targetSq) != null
                if (hasEnemy) {
                    drawCircle(
                        color = MetallicGold.copy(alpha = 0.78f),
                        radius = cellSize * 0.43f,
                        center = center,
                        style = Stroke(width = cellSize * 0.07f)
                    )
                } else {
                    drawCircle(
                        color = MetallicGold.copy(alpha = 0.65f),
                        radius = cellSize * 0.15f,
                        center = center
                    )
                }
            }

            // 5. Optional best-move / candidate arrow overlay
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

            // 6. Floating dragged piece
            draggingFrom?.let { origin ->
                val draggedPiece = boardState.pieceAt(origin)
                if (draggedPiece != null) {
                    val scaleSize = cellSize * 1.18f
                    drawChessPiece(
                        piece = draggedPiece,
                        topLeft = Offset(dragOffset.x - scaleSize / 2f, dragOffset.y - scaleSize * 0.62f),
                        squareSize = scaleSize,
                        alpha = 0.94f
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
