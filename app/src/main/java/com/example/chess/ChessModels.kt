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

sealed interface GameTermination {
    data object InProgress : GameTermination
    data class Checkmate(val winner: PieceColor) : GameTermination
    data object Stalemate : GameTermination
    data object ThreefoldRepetition : GameTermination
    data object FiftyMoveRule : GameTermination
    data object InsufficientMaterial : GameTermination

    fun resultString(): String = when (this) {
        is Checkmate -> if (winner == PieceColor.WHITE) "1-0" else "0-1"
        InProgress -> "*"
        else -> "1/2-1/2"
    }

    fun label(): String = when (this) {
        is Checkmate -> "Checkmate (${if (winner == PieceColor.WHITE) "White" else "Black"} wins)"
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
    val startCounts = mapOf(
        PieceType.QUEEN to 1,
        PieceType.ROOK to 2,
        PieceType.BISHOP to 2,
        PieceType.KNIGHT to 2,
        PieceType.PAWN to 8
    )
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
            val missing = ((startCounts[type] ?: 0) - (presentBlack[type] ?: 0)).coerceAtLeast(0)
            repeat(missing) { add(Piece(PieceColor.BLACK, type)) }
        }
    }
    val capturedByBlack = buildList {
        for (type in order) {
            val missing = ((startCounts[type] ?: 0) - (presentWhite[type] ?: 0)).coerceAtLeast(0)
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
