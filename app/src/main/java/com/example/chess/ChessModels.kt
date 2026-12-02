package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: Char, val sanLetter: String, val centipawnValue: Int) {
    PAWN('p', "", 100),
    KNIGHT('n', "N", 320),
    BISHOP('b', "B", 330),
    ROOK('r', "R", 500),
    QUEEN('q', "Q", 900),
    KING('k', "K", 20000);

    companion object {
        fun fromChar(c: Char): PieceType? = when (c.lowercaseChar()) {
            'p' -> PAWN
            'n' -> KNIGHT
            'b' -> BISHOP
            'r' -> ROOK
            'q' -> QUEEN
            'k' -> KING
            else -> null
        }
    }
}

data class Piece(
    val color: PieceColor,
    val type: PieceType
) {
    fun toFenChar(): Char = if (color == PieceColor.WHITE) type.symbol.uppercaseChar() else type.symbol

    companion object {
        fun fromFenChar(c: Char): Piece? {
            val type = PieceType.fromChar(c) ?: return null
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            return Piece(color, type)
        }
    }
}

@JvmInline
value class Square(val index: Int) {
    val file: Int get() = index and 7 // 0..7 (a..h)
    val rank: Int get() = index ushr 3 // 0..7 (1..8)

    fun toAlgebraic(): String = "${('a' + file)}${rank + 1}"

    companion object {
        fun of(file: Int, rank: Int): Square = Square((rank shl 3) or file)

        fun fromAlgebraic(coord: String): Square? {
            if (coord.length != 2) return null
            val f = coord[0] - 'a'
            val r = coord[1] - '1'
            if (f !in 0..7 || r !in 0..7) return null
            return of(f, r)
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        fun fromFen(token: String): CastlingRights {
            if (token == "-") return CastlingRights(false, false, false, false)
            return CastlingRights(
                whiteKingSide = 'K' in token,
                whiteQueenSide = 'Q' in token,
                blackKingSide = 'k' in token,
                blackQueenSide = 'q' in token
            )
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false
) {
    fun toUci(): String = buildString {
        append(from.toAlgebraic())
        append(to.toAlgebraic())
        if (promotion != null) append(promotion.symbol)
    }
}

enum class ChessVariant(
    val displayName: String,
    val shortBadge: String,
    val tagline: String,
    val rulesSummary: String
) {
    STANDARD(
        displayName = "Classic Chess",
        shortBadge = "Classic",
        tagline = "Traditional FIDE chess with full coach tools",
        rulesSummary = "Standard starting setup and classic checkmate rules."
    ),
    CHESS_360(
        displayName = "Chess 360 (960)",
        shortBadge = "360 / 960",
        tagline = "Fischer Random shuffled back rank every match",
        rulesSummary = "Back-rank pieces are randomized symmetrically with opposite-color bishops and king between rooks. Castling lands King on g/c and Rook on f/d."
    ),
    RAPID_FIRE(
        displayName = "Rapid Fire",
        shortBadge = "Rapid Fire",
        tagline = "Fast countdown blitz & bullet clock challenge",
        rulesSummary = "Live speed-chess clocks tick down every move. Beat your opponent or flag their clock before time runs out!"
    ),
    THREE_CHECK(
        displayName = "3-Check",
        shortBadge = "3-Check",
        tagline = "Deliver 3 checks to claim instant victory",
        rulesSummary = "Standard setup, but checking the enemy King 3 times wins immediately—even without checkmate."
    ),
    KING_OF_THE_HILL(
        displayName = "King of the Hill",
        shortBadge = "KOTH",
        tagline = "Crown the center (d4, e4, d5, e5) with your King",
        rulesSummary = "March your King safely onto any of the 4 glowing center squares (d4, e4, d5, e5) or deliver checkmate to win."
    ),
    HORDE(
        displayName = "Horde Chess",
        shortBadge = "Horde",
        tagline = "36-pawn White wave vs Black's royal army",
        rulesSummary = "White fields 36 pawns with no King and wins by checkmating Black. Black wins by capturing every White piece."
    ),
    PIECE_ODDS(
        displayName = "Rook Odds",
        shortBadge = "Odds",
        tagline = "Asymmetric handicap duel (Black plays a Rook down)",
        rulesSummary = "Balanced handicap table game where one side starts without the a8 Rook for fast attacking fireworks."
    );

    companion object {
        fun fromName(raw: String?): ChessVariant = entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class TimeControlPreset(
    val displayName: String,
    val shortLabel: String,
    val initialTimeMs: Long,
    val incrementMs: Long
) {
    UNLIMITED("Untimed", "Untimed", 0L, 0L),
    BULLET_1_0("Bullet 1+0", "1+0", 60_000L, 0L),
    RAPID_FIRE_3_0("Rapid Fire 3+0", "3+0", 180_000L, 0L),
    BLITZ_3_2("Blitz 3+2", "3+2", 180_000L, 2_000L),
    RAPID_5_3("Rapid 5+3", "5+3", 300_000L, 3_000L),
    CLASSICAL_10_0("Rapid 10+0", "10+0", 600_000L, 0L);

    val isTimed: Boolean get() = initialTimeMs > 0L
}

sealed interface GameTermination {
    data object InProgress : GameTermination
    data class Checkmate(val winner: PieceColor) : GameTermination
    data class ThreeCheckWin(val winner: PieceColor) : GameTermination
    data class KingOfTheHillWin(val winner: PieceColor) : GameTermination
    data class Timeout(val winner: PieceColor) : GameTermination
    data class HordeCleared(val winner: PieceColor) : GameTermination
    data object Stalemate : GameTermination
    data object ThreefoldRepetition : GameTermination
    data object FiftyMoveRule : GameTermination
    data object InsufficientMaterial : GameTermination

    fun winnerOrNull(): PieceColor? = when (this) {
        is Checkmate -> winner
        is ThreeCheckWin -> winner
        is KingOfTheHillWin -> winner
        is Timeout -> winner
        is HordeCleared -> winner
        else -> null
    }

    fun resultString(): String = when (val w = winnerOrNull()) {
        PieceColor.WHITE -> "1-0"
        PieceColor.BLACK -> "0-1"
        null -> if (this is InProgress) "*" else "1/2-1/2"
    }

    fun label(): String = when (this) {
        is Checkmate -> "Checkmate (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
        is ThreeCheckWin -> "3-Check Victory! (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
        is KingOfTheHillWin -> "King of the Hill! (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
        is Timeout -> "Time Out (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
        is HordeCleared -> "Horde Cleared! (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
        Stalemate -> "Draw by Stalemate"
        ThreefoldRepetition -> "Draw by Threefold Repetition"
        FiftyMoveRule -> "Draw by 50-Move Rule"
        InsufficientMaterial -> "Draw by Insufficient Material"
        InProgress -> "In Progress"
    }
}

enum class AiStyle(val displayName: String, val subtitle: String) {
    AGGRESSIVE("Aggressive", "Seeks king attacks, open lines, and initiative"),
    DEFENSIVE("Defensive", "Prioritizes king shelter, solidity, and prophylaxis"),
    POSITIONAL("Positional", "Targets center control, bishop pair, and pawn structure"),
    TACTICAL("Tactical", "Hunts forks, pins, hanging pieces, and sharp calculations");

    companion object {
        fun fromStored(raw: String?): AiStyle = entries.firstOrNull { it.name == raw } ?: POSITIONAL
    }
}

enum class AiDifficulty(val tier: Int, val displayName: String, val estimatedElo: Int, val depth: Int, val noiseCp: Int) {
    NOVICE(1, "Initiate", 800, 1, 140),
    CASUAL(2, "Club Apprentice", 1050, 2, 75),
    INTERMEDIATE(3, "Tactical Student", 1300, 2, 25),
    ADVANCED(4, "Club Contender", 1550, 3, 12),
    MASTER_PREP(5, "Candidate Master", 1800, 3, 0),
    GRAND_ACADEMY(6, "Academy Engine", 2050, 4, 0);

    companion object {
        fun fromTier(tier: Int): AiDifficulty = entries.firstOrNull { it.tier == tier } ?: INTERMEDIATE
    }
}

enum class MoveClassification(val label: String, val symbol: String) {
    BEST("Best", "★"),
    EXCELLENT("Excellent", "!"),
    GOOD("Good", "✓"),
    INACCURACY("Inaccuracy", "?!"),
    MISTAKE("Mistake", "?"),
    BLUNDER("Blunder", "??"),
    MISSED_OPPORTUNITY("Missed Win", "⚡")
}

data class BoardMaterialSummary(
    val capturedByWhite: List<Piece>,
    val capturedByBlack: List<Piece>,
    val whitePointLead: Int
) {
    val blackPointLead: Int get() = -whitePointLead
}

fun computeMaterialSummary(board: ChessBoardState): BoardMaterialSummary {
    val startWhiteCounts = if (board.variant == ChessVariant.HORDE) {
        mapOf(PieceType.PAWN to 36)
    } else {
        mapOf(
            PieceType.QUEEN to 1,
            PieceType.ROOK to 2,
            PieceType.BISHOP to 2,
            PieceType.KNIGHT to 2,
            PieceType.PAWN to 8
        )
    }
    val startBlackCounts = if (board.variant == ChessVariant.PIECE_ODDS) {
        mapOf(
            PieceType.QUEEN to 1,
            PieceType.ROOK to 1,
            PieceType.BISHOP to 2,
            PieceType.KNIGHT to 2,
            PieceType.PAWN to 8
        )
    } else {
        mapOf(
            PieceType.QUEEN to 1,
            PieceType.ROOK to 2,
            PieceType.BISHOP to 2,
            PieceType.KNIGHT to 2,
            PieceType.PAWN to 8
        )
    }
    val pointValues = mapOf(
        PieceType.QUEEN to 9,
        PieceType.ROOK to 5,
        PieceType.BISHOP to 3,
        PieceType.KNIGHT to 3,
        PieceType.PAWN to 1
    )
    val presentWhite = mutableMapOf<PieceType, Int>()
    val presentBlack = mutableMapOf<PieceType, Int>()
    var whitePts = 0
    var blackPts = 0

    for (p in board.pieces) {
        if (p == null || p.type == PieceType.KING) continue
        val pts = pointValues[p.type] ?: 0
        if (p.color == PieceColor.WHITE) {
            presentWhite[p.type] = (presentWhite[p.type] ?: 0) + 1
            whitePts += pts
        } else {
            presentBlack[p.type] = (presentBlack[p.type] ?: 0) + 1
            blackPts += pts
        }
    }

    val order = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN)
    val capturedByWhite = buildList {
        for (type in order) {
            val missing = ((startBlackCounts[type] ?: 0) - (presentBlack[type] ?: 0)).coerceAtLeast(0)
            repeat(missing) { add(Piece(PieceColor.BLACK, type)) }
        }
    }
    val capturedByBlack = buildList {
        for (type in order) {
            val missing = ((startWhiteCounts[type] ?: 0) - (presentWhite[type] ?: 0)).coerceAtLeast(0)
            repeat(missing) { add(Piece(PieceColor.WHITE, type)) }
        }
    }
    return BoardMaterialSummary(
        capturedByWhite = capturedByWhite,
        capturedByBlack = capturedByBlack,
        whitePointLead = whitePts - blackPts
    )
}

data class EngineEvaluation(
    val scoreCpWhite: Int,
    val mateInMoves: Int? = null,
    val bestMove: ChessMove? = null,
    val bestMoveSan: String = "",
    val pvSan: List<String> = emptyList()
) {
    fun formatScore(): String {
        if (mateInMoves != null) {
            return if (mateInMoves > 0) "+M$mateInMoves" else "-M${-mateInMoves}"
        }
        val pawns = scoreCpWhite / 100.0
        return if (pawns >= 0) "+%.2f".format(pawns) else "%.2f".format(pawns)
    }
}

data class AnalyzedMove(
    val plyIndex: Int,
    val moveNumber: Int,
    val mover: PieceColor,
    val san: String,
    val uci: String,
    val fenBefore: String,
    val fenAfter: String,
    val evalBeforeCpWhite: Int,
    val evalAfterCpWhite: Int,
    val centipawnLoss: Int,
    val bestAlternativeSan: String,
    val bestAlternativeUci: String,
    val classification: MoveClassification,
    val phase: String // "Opening", "Middlegame", "Endgame"
)
