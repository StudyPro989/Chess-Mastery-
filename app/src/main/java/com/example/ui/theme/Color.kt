package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Executive Black & Gold Palette
val ObsidianBlack = Color(0xFF0B0C0E)
val CharcoalSlate = Color(0xFF14161A)
val ElevatedGraphite = Color(0xFF1C1F26)
val SoftGraphite = Color(0xFF252932)
val HairlineBorder = Color(0xFF2C303A)

val MetallicGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFE6C767)
val MutedGold = Color(0xFFB59B6D)
val DeepGoldContainer = Color(0xFF2D2512)

val IvoryText = Color(0xFFF4F1EA)
val WarmGrey = Color(0xFF9EA3AE)
val MutedSlateText = Color(0xFF6E7480)

// Chess Eval & Move Classification Tokens
val EvalBest = Color(0xFF38B2AC)
val EvalExcellent = Color(0xFF4FD1C5)
val EvalGood = Color(0xFF68D391)
val EvalInaccuracy = Color(0xFFECC94B)
val EvalMistake = Color(0xFFED8936)
val EvalBlunder = Color(0xFFE53E3E)
val EvalMissed = Color(0xFF9F7AEA)

enum class ChessBoardTheme(
    val displayName: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val selectedHighlight: Color,
    val lastMoveLight: Color,
    val lastMoveDark: Color,
    val checkHighlight: Color,
    val coordinateColor: Color,
    val frameColor: Color
) {
    OBSIDIAN_GOLD(
        displayName = "Obsidian & Brushed Gold",
        lightSquare = Color(0xFF3B404B),
        darkSquare = Color(0xFF181B22),
        selectedHighlight = Color(0x66D4AF37),
        lastMoveLight = Color(0x55D4AF37),
        lastMoveDark = Color(0x44C49E2A),
        checkHighlight = Color(0xAA9B1C1C),
        coordinateColor = Color(0xFFD4AF37),
        frameColor = Color(0xFFD4AF37)
    ),
    TOURNAMENT_GREEN(
        displayName = "Tournament Green & Cream",
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF769656),
        selectedHighlight = Color(0x88F6F669),
        lastMoveLight = Color(0x99F6F669),
        lastMoveDark = Color(0x88BACA44),
        checkHighlight = Color(0xAAE53E3E),
        coordinateColor = Color(0xFF4B6435),
        frameColor = Color(0xFF769656)
    ),
    WALNUT_IVORY(
        displayName = "Classic Walnut & Ivory",
        lightSquare = Color(0xFFE8DCC4),
        darkSquare = Color(0xFF6D4C3D),
        selectedHighlight = Color(0x77D4AF37),
        lastMoveLight = Color(0x66E6C767),
        lastMoveDark = Color(0x55D4AF37),
        checkHighlight = Color(0xAAE53E3E),
        coordinateColor = Color(0xFFB59B6D),
        frameColor = Color(0xFF8C6B53)
    ),
    TOURNAMENT_CHARCOAL(
        displayName = "Tournament Charcoal",
        lightSquare = Color(0xFFD5D1C8),
        darkSquare = Color(0xFF484E5A),
        selectedHighlight = Color(0x66D4AF37),
        lastMoveLight = Color(0x66ECC94B),
        lastMoveDark = Color(0x55D4AF37),
        checkHighlight = Color(0xAAE53E3E),
        coordinateColor = Color(0xFF9EA3AE),
        frameColor = Color(0xFF5A6170)
    ),
    MIDNIGHT_MARBLE(
        displayName = "Midnight Marble",
        lightSquare = Color(0xFF4A5568),
        darkSquare = Color(0xFF12161F),
        selectedHighlight = Color(0x664FD1C5),
        lastMoveLight = Color(0x5538B2AC),
        lastMoveDark = Color(0x4438B2AC),
        checkHighlight = Color(0xAAE53E3E),
        coordinateColor = Color(0xFFCBD5E0),
        frameColor = Color(0xFF4A5568)
    );

    companion object {
        fun fromStored(raw: String?): ChessBoardTheme =
            entries.firstOrNull { it.name == raw } ?: OBSIDIAN_GOLD
    }
}

enum class BoardSizePreset(
    val shortLabel: String,
    val displayName: String,
    val tabletMaxDp: Int,
    val portraitMaxDp: Int
) {
    COMPACT("S", "Compact", 300, 270),
    MEDIUM("M", "Balanced", 360, 310),
    LARGE("L", "Large", 420, 360);

    fun next(): BoardSizePreset = when (this) {
        COMPACT -> MEDIUM
        MEDIUM -> LARGE
        LARGE -> COMPACT
    }

    companion object {
        fun fromStored(raw: String?): BoardSizePreset =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}
