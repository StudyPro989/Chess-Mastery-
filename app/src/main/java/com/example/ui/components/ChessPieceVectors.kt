package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

    fun px(nx: Float) = topLeft.x + nx * squareSize
    fun py(ny: Float) = topLeft.y + ny * squareSize

    val bodyBrush = if (isWhite) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFDFBF5).copy(alpha = alpha),
                Color(0xFFF0E6D2).copy(alpha = alpha),
                Color(0xFFD2C09C).copy(alpha = alpha)
            ),
            start = Offset(px(0.22f), py(0.14f)),
            end = Offset(px(0.80f), py(0.88f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF343844).copy(alpha = alpha),
                Color(0xFF1A1D24).copy(alpha = alpha),
                Color(0xFF0B0C10).copy(alpha = alpha)
            ),
            start = Offset(px(0.22f), py(0.14f)),
            end = Offset(px(0.80f), py(0.88f))
        )
    }

    val baseBrush = if (isWhite) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE7DABF).copy(alpha = alpha),
                Color(0xFFCBB68E).copy(alpha = alpha)
            ),
            startY = py(0.70f),
            endY = py(0.90f)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF232630).copy(alpha = alpha),
                Color(0xFF0D0E13).copy(alpha = alpha)
            ),
            startY = py(0.70f),
            endY = py(0.90f)
        )
    }

    val rim = (if (isWhite) Color(0xFF2D2317) else Color(0xFFD4AF37)).copy(alpha = alpha)
    val detail = (if (isWhite) Color(0xFF7A6340) else Color(0xFFEBD07A)).copy(alpha = alpha)
    val sheen = (if (isWhite) Color(0xFFFFFFFF) else Color(0xFF6B7285)).copy(alpha = alpha * 0.42f)

    val strokeWidth = (squareSize * 0.036f).coerceAtLeast(1.3f)
    val outlineStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val fineStroke = Stroke(width = (strokeWidth * 0.78f).coerceAtLeast(1.0f), cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Soft grounded shadow under piece pedestal
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x70000000).copy(alpha = alpha * 0.55f), Color.Transparent),
            center = Offset(px(0.50f), py(0.885f)),
            radius = squareSize * 0.34f
        ),
        topLeft = Offset(px(0.17f), py(0.825f)),
        size = Size(squareSize * 0.66f, squareSize * 0.12f)
    )

    fun drawPedestal(leftX: Float, rightX: Float, topY: Float = 0.72f, bottomY: Float = 0.875f) {
        val midY = (topY + bottomY) * 0.52f
        val inset = 0.04f
        val basePath = Path().apply {
            moveTo(px(leftX + inset), py(topY))
            lineTo(px(rightX - inset), py(topY))
            quadraticTo(px(rightX - 0.01f), py(midY), px(rightX), py(midY + 0.03f))
            lineTo(px(rightX), py(bottomY))
            lineTo(px(leftX), py(bottomY))
            lineTo(px(leftX), py(midY + 0.03f))
            quadraticTo(px(leftX + 0.01f), py(midY), px(leftX + inset), py(topY))
            close()
        }
        drawPath(basePath, baseBrush, style = Fill)
        drawPath(basePath, rim, style = outlineStroke)
        drawLine(
            color = detail,
            start = Offset(px(leftX + 0.04f), py(midY + 0.02f)),
            end = Offset(px(rightX - 0.04f), py(midY + 0.02f)),
            strokeWidth = fineStroke.width,
            cap = StrokeCap.Round
        )
    }

    when (piece.type) {
        PieceType.PAWN -> {
            // Sweeping stem + molded collar
            val stem = Path().apply {
                moveTo(px(0.32f), py(0.73f))
                quadraticTo(px(0.41f), py(0.60f), px(0.42f), py(0.44f))
                lineTo(px(0.35f), py(0.41f))
                quadraticTo(px(0.34f), py(0.37f), px(0.41f), py(0.36f))
                lineTo(px(0.59f), py(0.36f))
                quadraticTo(px(0.66f), py(0.37f), px(0.65f), py(0.41f))
                lineTo(px(0.58f), py(0.44f))
                quadraticTo(px(0.59f), py(0.60f), px(0.68f), py(0.73f))
                close()
            }
            drawPath(stem, bodyBrush, style = Fill)
            drawPath(stem, rim, style = outlineStroke)

            // Spherical Staunton head
            val headCenter = Offset(px(0.50f), py(0.265f))
            val headRadius = squareSize * 0.132f
            drawCircle(bodyBrush, radius = headRadius, center = headCenter)
            drawCircle(rim, radius = headRadius, center = headCenter, style = outlineStroke)
            drawCircle(sheen, radius = headRadius * 0.34f, center = Offset(px(0.455f), py(0.22f)))

            // Collar highlight
            drawLine(detail, Offset(px(0.40f), py(0.41f)), Offset(px(0.60f), py(0.41f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawPedestal(0.24f, 0.76f, topY = 0.72f, bottomY = 0.875f)
        }

        PieceType.ROOK -> {
            val body = Path().apply {
                moveTo(px(0.29f), py(0.73f))
                lineTo(px(0.35f), py(0.65f))
                lineTo(px(0.36f), py(0.36f))
                lineTo(px(0.27f), py(0.30f))
                lineTo(px(0.27f), py(0.16f))
                lineTo(px(0.37f), py(0.16f))
                lineTo(px(0.37f), py(0.23f))
                lineTo(px(0.45f), py(0.23f))
                lineTo(px(0.45f), py(0.16f))
                lineTo(px(0.55f), py(0.16f))
                lineTo(px(0.55f), py(0.23f))
                lineTo(px(0.63f), py(0.23f))
                lineTo(px(0.63f), py(0.16f))
                lineTo(px(0.73f), py(0.16f))
                lineTo(px(0.73f), py(0.30f))
                lineTo(px(0.64f), py(0.36f))
                lineTo(px(0.65f), py(0.65f))
                lineTo(px(0.71f), py(0.73f))
                close()
            }
            drawPath(body, bodyBrush, style = Fill)
            drawPath(body, rim, style = outlineStroke)
            drawLine(detail, Offset(px(0.32f), py(0.31f)), Offset(px(0.68f), py(0.31f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.36f), py(0.365f)), Offset(px(0.64f), py(0.365f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.35f), py(0.66f)), Offset(px(0.65f), py(0.66f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawPedestal(0.21f, 0.79f, topY = 0.72f, bottomY = 0.875f)
        }

        PieceType.KNIGHT -> {
            // Iconic Staunton stallion facing left with ears, crested mane, muzzle, jaw cut & shoulder
            val stallion = Path().apply {
                moveTo(px(0.27f), py(0.73f))
                quadraticTo(px(0.33f), py(0.61f), px(0.44f), py(0.49f))
                // Jaw & muzzle
                quadraticTo(px(0.34f), py(0.53f), px(0.25f), py(0.55f))
                quadraticTo(px(0.19f), py(0.54f), px(0.185f), py(0.48f))
                quadraticTo(px(0.19f), py(0.42f), px(0.28f), py(0.34f))
                quadraticTo(px(0.34f), py(0.27f), px(0.38f), py(0.22f))
                // Ears
                lineTo(px(0.41f), py(0.13f))
                lineTo(px(0.48f), py(0.19f))
                lineTo(px(0.55f), py(0.13f))
                lineTo(px(0.58f), py(0.21f))
                // Arched mane down back of neck
                cubicTo(
                    px(0.74f), py(0.28f),
                    px(0.78f), py(0.52f),
                    px(0.72f), py(0.73f)
                )
                close()
            }
            drawPath(stallion, bodyBrush, style = Fill)
            drawPath(stallion, rim, style = outlineStroke)

            // Carved mane arc & shoulder line
            val maneLine = Path().apply {
                moveTo(px(0.56f), py(0.24f))
                cubicTo(px(0.67f), py(0.33f), px(0.69f), py(0.52f), px(0.63f), py(0.68f))
            }
            drawPath(maneLine, detail, style = fineStroke)

            // Bridle / eye & nostril details
            drawCircle(detail, radius = squareSize * 0.027f, center = Offset(px(0.36f), py(0.335f)))
            drawCircle(detail, radius = squareSize * 0.017f, center = Offset(px(0.235f), py(0.485f)))
            drawLine(sheen, Offset(px(0.47f), py(0.26f)), Offset(px(0.43f), py(0.34f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)

            drawPedestal(0.21f, 0.79f, topY = 0.72f, bottomY = 0.875f)
        }

        PieceType.BISHOP -> {
            // Finial orb
            drawCircle(bodyBrush, radius = squareSize * 0.052f, center = Offset(px(0.50f), py(0.165f)))
            drawCircle(rim, radius = squareSize * 0.052f, center = Offset(px(0.50f), py(0.165f)), style = outlineStroke)

            val mitre = Path().apply {
                moveTo(px(0.30f), py(0.73f))
                quadraticTo(px(0.34f), py(0.62f), px(0.37f), py(0.56f))
                cubicTo(px(0.30f), py(0.43f), px(0.37f), py(0.28f), px(0.50f), py(0.215f))
                cubicTo(px(0.63f), py(0.28f), px(0.70f), py(0.43f), px(0.63f), py(0.56f))
                quadraticTo(px(0.66f), py(0.62f), px(0.70f), py(0.73f))
                close()
            }
            drawPath(mitre, bodyBrush, style = Fill)
            drawPath(mitre, rim, style = outlineStroke)

            // Collar ring & classic mitre cleft + cross
            drawLine(detail, Offset(px(0.37f), py(0.58f)), Offset(px(0.63f), py(0.58f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.44f), py(0.46f)), Offset(px(0.57f), py(0.33f)), strokeWidth = strokeWidth * 0.95f, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.45f), py(0.35f)), Offset(px(0.53f), py(0.43f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)

            drawPedestal(0.21f, 0.79f, topY = 0.72f, bottomY = 0.875f)
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(px(0.29f), py(0.73f))
                lineTo(px(0.32f), py(0.63f))
                lineTo(px(0.16f), py(0.30f))
                lineTo(px(0.31f), py(0.48f))
                lineTo(px(0.32f), py(0.21f))
                lineTo(px(0.43f), py(0.45f))
                lineTo(px(0.50f), py(0.18f))
                lineTo(px(0.57f), py(0.45f))
                lineTo(px(0.68f), py(0.21f))
                lineTo(px(0.69f), py(0.48f))
                lineTo(px(0.84f), py(0.30f))
                lineTo(px(0.68f), py(0.63f))
                lineTo(px(0.71f), py(0.73f))
                close()
            }
            drawPath(crown, bodyBrush, style = Fill)
            drawPath(crown, rim, style = outlineStroke)

            // 5 Crowned orbs
            val orbPoints = listOf(
                Offset(px(0.16f), py(0.275f)),
                Offset(px(0.32f), py(0.19f)),
                Offset(px(0.50f), py(0.16f)),
                Offset(px(0.68f), py(0.19f)),
                Offset(px(0.84f), py(0.275f))
            )
            orbPoints.forEach { pt ->
                drawCircle(bodyBrush, radius = squareSize * 0.036f, center = pt)
                drawCircle(rim, radius = squareSize * 0.036f, center = pt, style = fineStroke)
            }

            // Curved tiara band
            drawArc(
                color = detail,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(px(0.32f), py(0.57f)),
                size = Size(squareSize * 0.36f, squareSize * 0.14f),
                style = fineStroke
            )
            drawPedestal(0.20f, 0.80f, topY = 0.72f, bottomY = 0.875f)
        }

        PieceType.KING -> {
            // Bold cross finial
            drawLine(rim, Offset(px(0.50f), py(0.095f)), Offset(px(0.50f), py(0.27f)), strokeWidth = strokeWidth * 1.45f, cap = StrokeCap.Round)
            drawLine(rim, Offset(px(0.41f), py(0.165f)), Offset(px(0.59f), py(0.165f)), strokeWidth = strokeWidth * 1.45f, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.50f), py(0.105f)), Offset(px(0.50f), py(0.255f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawLine(detail, Offset(px(0.42f), py(0.165f)), Offset(px(0.58f), py(0.165f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)

            val body = Path().apply {
                moveTo(px(0.28f), py(0.73f))
                lineTo(px(0.31f), py(0.62f))
                cubicTo(px(0.16f), py(0.44f), px(0.22f), py(0.26f), px(0.38f), py(0.28f))
                quadraticTo(px(0.46f), py(0.29f), px(0.50f), py(0.36f))
                quadraticTo(px(0.54f), py(0.29f), px(0.62f), py(0.28f))
                cubicTo(px(0.78f), py(0.26f), px(0.84f), py(0.44f), px(0.69f), py(0.62f))
                lineTo(px(0.72f), py(0.73f))
                close()
            }
            drawPath(body, bodyBrush, style = Fill)
            drawPath(body, rim, style = outlineStroke)

            // Center rib + collar arc
            drawLine(detail, Offset(px(0.50f), py(0.36f)), Offset(px(0.50f), py(0.61f)), strokeWidth = fineStroke.width, cap = StrokeCap.Round)
            drawArc(
                color = detail,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(px(0.31f), py(0.56f)),
                size = Size(squareSize * 0.38f, squareSize * 0.14f),
                style = fineStroke
            )
            drawPedestal(0.19f, 0.81f, topY = 0.72f, bottomY = 0.875f)
        }
    }
}
