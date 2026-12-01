package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType

@Composable
fun ChessPieceIcon(
    piece: Piece,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawChessPiece(piece = piece, topLeft = Offset.Zero, squareSize = size.minDimension)
    }
}

fun DrawScope.drawChessPiece(
    piece: Piece,
    topLeft: Offset,
    squareSize: Float,
    alpha: Float = 1f
) {
    val isWhite = piece.color == PieceColor.WHITE
    val fill = (if (isWhite) Color(0xFFF3EDE0) else Color(0xFF171920)).copy(alpha = alpha)
    val rim = (if (isWhite) Color(0xFF3E3320) else Color(0xFFCFA946)).copy(alpha = alpha)
    val accent = (if (isWhite) Color(0xFFC59B27) else Color(0xFFE6C767)).copy(alpha = alpha)
    val shadow = Color(0x55000000).copy(alpha = alpha * 0.45f)

    val strokeWidth = (squareSize * 0.042f).coerceAtLeast(1.4f)
    val thinStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val accentStroke = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun px(nx: Float) = topLeft.x + nx * squareSize
    fun py(ny: Float) = topLeft.y + ny * squareSize

    // Subtle ground shadow
    drawOval(
        color = shadow,
        topLeft = Offset(px(0.20f), py(0.84f)),
        size = Size(squareSize * 0.60f, squareSize * 0.10f)
    )

    when (piece.type) {
        PieceType.PAWN -> {
            val body = Path().apply {
                moveTo(px(0.24f), py(0.86f))
                lineTo(px(0.76f), py(0.86f))
                lineTo(px(0.72f), py(0.76f))
                lineTo(px(0.60f), py(0.70f))
                quadraticTo(px(0.57f), py(0.53f), px(0.55f), py(0.45f))
                lineTo(px(0.62f), py(0.41f))
                lineTo(px(0.38f), py(0.41f))
                lineTo(px(0.45f), py(0.45f))
                quadraticTo(px(0.43f), py(0.53f), px(0.40f), py(0.70f))
                lineTo(px(0.28f), py(0.76f))
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, rim, style = thinStroke)
            drawCircle(fill, radius = squareSize * 0.145f, center = Offset(px(0.50f), py(0.28f)))
            drawCircle(rim, radius = squareSize * 0.145f, center = Offset(px(0.50f), py(0.28f)), style = thinStroke)
            drawLine(accent, Offset(px(0.32f), py(0.79f)), Offset(px(0.68f), py(0.79f)), strokeWidth = strokeWidth * 0.9f)
        }

        PieceType.ROOK -> {
            val path = Path().apply {
                moveTo(px(0.21f), py(0.86f))
                lineTo(px(0.79f), py(0.86f))
                lineTo(px(0.75f), py(0.75f))
                lineTo(px(0.66f), py(0.69f))
                lineTo(px(0.64f), py(0.37f))
                lineTo(px(0.73f), py(0.31f))
                lineTo(px(0.73f), py(0.17f))
                lineTo(px(0.62f), py(0.17f))
                lineTo(px(0.62f), py(0.24f))
                lineTo(px(0.55f), py(0.24f))
                lineTo(px(0.55f), py(0.17f))
                lineTo(px(0.45f), py(0.17f))
                lineTo(px(0.45f), py(0.24f))
                lineTo(px(0.38f), py(0.24f))
                lineTo(px(0.38f), py(0.17f))
                lineTo(px(0.27f), py(0.17f))
                lineTo(px(0.27f), py(0.31f))
                lineTo(px(0.36f), py(0.37f))
                lineTo(px(0.34f), py(0.69f))
                lineTo(px(0.25f), py(0.75f))
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, rim, style = thinStroke)
            drawLine(accent, Offset(px(0.37f), py(0.38f)), Offset(px(0.63f), py(0.38f)), strokeWidth = strokeWidth * 0.9f)
            drawLine(accent, Offset(px(0.30f), py(0.77f)), Offset(px(0.70f), py(0.77f)), strokeWidth = strokeWidth * 0.9f)
        }

        PieceType.KNIGHT -> {
            val path = Path().apply {
                moveTo(px(0.22f), py(0.86f))
                lineTo(px(0.78f), py(0.86f))
                lineTo(px(0.75f), py(0.76f))
                quadraticTo(px(0.76f), py(0.44f), px(0.64f), py(0.26f))
                lineTo(px(0.62f), py(0.14f))
                lineTo(px(0.50f), py(0.21f))
                lineTo(px(0.44f), py(0.15f))
                lineTo(px(0.40f), py(0.24f))
                quadraticTo(px(0.24f), py(0.33f), px(0.21f), py(0.47f))
                lineTo(px(0.27f), py(0.54f))
                quadraticTo(px(0.39f), py(0.51f), px(0.47f), py(0.46f))
                quadraticTo(px(0.45f), py(0.60f), px(0.31f), py(0.75f))
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, rim, style = thinStroke)
            drawCircle(accent, radius = squareSize * 0.032f, center = Offset(px(0.37f), py(0.35f)))
            drawLine(accent, Offset(px(0.28f), py(0.79f)), Offset(px(0.72f), py(0.79f)), strokeWidth = strokeWidth * 0.9f)
        }

        PieceType.BISHOP -> {
            val path = Path().apply {
                moveTo(px(0.21f), py(0.86f))
                lineTo(px(0.79f), py(0.86f))
                lineTo(px(0.73f), py(0.75f))
                lineTo(px(0.63f), py(0.68f))
                quadraticTo(px(0.71f), py(0.45f), px(0.50f), py(0.23f))
                quadraticTo(px(0.29f), py(0.45f), px(0.37f), py(0.68f))
                lineTo(px(0.27f), py(0.75f))
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, rim, style = thinStroke)
            drawCircle(fill, radius = squareSize * 0.055f, center = Offset(px(0.50f), py(0.17f)))
            drawCircle(rim, radius = squareSize * 0.055f, center = Offset(px(0.50f), py(0.17f)), style = thinStroke)
            // Classic mitre slash + cross
            drawLine(accent, Offset(px(0.44f), py(0.48f)), Offset(px(0.57f), py(0.37f)), strokeWidth = strokeWidth * 0.9f)
            drawLine(accent, Offset(px(0.32f), py(0.78f)), Offset(px(0.68f), py(0.78f)), strokeWidth = strokeWidth * 0.9f)
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(px(0.21f), py(0.86f))
                lineTo(px(0.79f), py(0.86f))
                lineTo(px(0.73f), py(0.75f))
                lineTo(px(0.68f), py(0.65f))
                lineTo(px(0.82f), py(0.29f))
                lineTo(px(0.65f), py(0.47f))
                lineTo(px(0.61f), py(0.22f))
                lineTo(px(0.50f), py(0.44f))
                lineTo(px(0.39f), py(0.22f))
                lineTo(px(0.35f), py(0.47f))
                lineTo(px(0.18f), py(0.29f))
                lineTo(px(0.32f), py(0.65f))
                lineTo(px(0.27f), py(0.75f))
                close()
            }
            drawPath(crown, fill, style = Fill)
            drawPath(crown, rim, style = thinStroke)
            val pearls = listOf(
                Offset(px(0.18f), py(0.26f)),
                Offset(px(0.39f), py(0.19f)),
                Offset(px(0.61f), py(0.19f)),
                Offset(px(0.82f), py(0.26f))
            )
            pearls.forEach { c ->
                drawCircle(accent, radius = squareSize * 0.042f, center = c)
            }
            drawLine(accent, Offset(px(0.32f), py(0.77f)), Offset(px(0.68f), py(0.77f)), strokeWidth = strokeWidth * 0.95f)
            drawLine(accent, Offset(px(0.34f), py(0.67f)), Offset(px(0.66f), py(0.67f)), strokeWidth = strokeWidth * 0.8f)
        }

        PieceType.KING -> {
            // Cross at top
            drawLine(accent, Offset(px(0.50f), py(0.10f)), Offset(px(0.50f), py(0.27f)), strokeWidth = strokeWidth * 1.25f)
            drawLine(accent, Offset(px(0.41f), py(0.17f)), Offset(px(0.59f), py(0.17f)), strokeWidth = strokeWidth * 1.25f)

            val path = Path().apply {
                moveTo(px(0.20f), py(0.86f))
                lineTo(px(0.80f), py(0.86f))
                lineTo(px(0.74f), py(0.75f))
                lineTo(px(0.68f), py(0.64f))
                quadraticTo(px(0.83f), py(0.36f), px(0.63f), py(0.30f))
                quadraticTo(px(0.54f), py(0.28f), px(0.50f), py(0.37f))
                quadraticTo(px(0.46f), py(0.28f), px(0.37f), py(0.30f))
                quadraticTo(px(0.17f), py(0.36f), px(0.32f), py(0.64f))
                lineTo(px(0.26f), py(0.75f))
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, rim, style = thinStroke)
            drawArc(
                color = accent,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(px(0.34f), py(0.40f)),
                size = Size(squareSize * 0.32f, squareSize * 0.22f),
                style = accentStroke
            )
            drawLine(accent, Offset(px(0.31f), py(0.77f)), Offset(px(0.69f), py(0.77f)), strokeWidth = strokeWidth * 0.95f)
        }
    }
}
