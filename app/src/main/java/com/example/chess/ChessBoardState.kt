package com.example.chess

object Zobrist {
    private val pieceKeys = Array(12) { LongArray(64) }
    private val castlingKeys = LongArray(16)
    private val enPassantKeys = LongArray(8)
    val sideKey: Long

    init {
        var seed = 0x9E3779B97F4A7C15UL.toLong()
        fun nextRand(): Long {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 7)
            seed = seed xor (seed shl 17)
            return seed
        }
        for (p in 0 until 12) {
            for (sq in 0 until 64) {
                pieceKeys[p][sq] = nextRand()
            }
        }
        for (c in 0 until 16) castlingKeys[c] = nextRand()
        for (f in 0 until 8) enPassantKeys[f] = nextRand()
        sideKey = nextRand()
    }

    fun pieceIndex(piece: Piece): Int {
        val base = when (piece.type) {
            PieceType.PAWN -> 0
            PieceType.KNIGHT -> 1
            PieceType.BISHOP -> 2
            PieceType.ROOK -> 3
            PieceType.QUEEN -> 4
            PieceType.KING -> 5
        }
        return if (piece.color == PieceColor.WHITE) base else base + 6
    }

    fun hash(
        pieces: Array<Piece?>,
        sideToMove: PieceColor,
        castling: CastlingRights,
        enPassantSquare: Square?
    ): Long {
        var h = 0L
        for (sq in 0 until 64) {
            val p = pieces[sq] ?: continue
            h = h xor pieceKeys[pieceIndex(p)][sq]
        }
        if (sideToMove == PieceColor.BLACK) h = h xor sideKey
        val cIdx = (if (castling.whiteKingSide) 1 else 0) or
            (if (castling.whiteQueenSide) 2 else 0) or
            (if (castling.blackKingSide) 4 else 0) or
            (if (castling.blackQueenSide) 8 else 0)
        h = h xor castlingKeys[cIdx]
        if (enPassantSquare != null) h = h xor enPassantKeys[enPassantSquare.file]
        return h
    }
}

class ChessBoardState(
    val pieces: Array<Piece?>,
    val sideToMove: PieceColor,
    val castlingRights: CastlingRights,
    val enPassantSquare: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int,
    val positionCounts: Map<Long, Int>
) {
    val zobristHash: Long = Zobrist.hash(pieces, sideToMove, castlingRights, enPassantSquare)

    fun pieceAt(square: Square): Piece? = pieces[square.index]
    fun pieceAt(index: Int): Piece? = pieces[index]

    fun findKing(color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = pieces[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square(i)
            }
        }
        return null
    }

    fun toFen(): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val p = pieces[(rank shl 3) or file]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        sb.append(' ').append(if (sideToMove == PieceColor.WHITE) 'w' else 'b')
        sb.append(' ').append(castlingRights.toFen())
        sb.append(' ').append(enPassantSquare?.toAlgebraic() ?: "-")
        sb.append(' ').append(halfMoveClock)
        sb.append(' ').append(fullMoveNumber)
        return sb.toString()
    }

    fun applyMove(move: ChessMove): ChessBoardState {
        val nextPieces = pieces.copyOf()
        val moving = nextPieces[move.from.index]
            ?: throw IllegalStateException("No piece at ${move.from.toAlgebraic()}")
        val captured = nextPieces[move.to.index]

        nextPieces[move.from.index] = null
        val placedPiece = if (move.promotion != null) Piece(moving.color, move.promotion) else moving
        nextPieces[move.to.index] = placedPiece

        if (move.isEnPassant) {
            val captureRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
            nextPieces[(captureRank shl 3) or move.to.file] = null
        }

        if (move.isCastleKingSide) {
            val rank = move.from.rank
            nextPieces[(rank shl 3) or 5] = nextPieces[(rank shl 3) or 7]
            nextPieces[(rank shl 3) or 7] = null
        } else if (move.isCastleQueenSide) {
            val rank = move.from.rank
            nextPieces[(rank shl 3) or 3] = nextPieces[(rank shl 3) or 0]
            nextPieces[(rank shl 3) or 0] = null
        }

        var wks = castlingRights.whiteKingSide
        var wqs = castlingRights.whiteQueenSide
        var bks = castlingRights.blackKingSide
        var bqs = castlingRights.blackQueenSide

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wks = false; wqs = false
            } else {
                bks = false; bqs = false
            }
        }
        if (move.from.index == 0 || move.to.index == 0) wqs = false
        if (move.from.index == 7 || move.to.index == 7) wks = false
        if (move.from.index == 56 || move.to.index == 56) bqs = false
        if (move.from.index == 63 || move.to.index == 63) bks = false

        val nextEp = if (moving.type == PieceType.PAWN && kotlin.math.abs(move.to.rank - move.from.rank) == 2) {
            Square.of(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else {
            null
        }

        val isReset = moving.type == PieceType.PAWN || captured != null || move.isEnPassant
        val nextHalfMove = if (isReset) 0 else halfMoveClock + 1
        val nextFullMove = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber
        val nextSide = sideToMove.opposite()
        val nextCastling = CastlingRights(wks, wqs, bks, bqs)

        val nextHash = Zobrist.hash(nextPieces, nextSide, nextCastling, nextEp)
        val nextCounts = positionCounts.toMutableMap()
        nextCounts[nextHash] = (nextCounts[nextHash] ?: 0) + 1

        return ChessBoardState(
            pieces = nextPieces,
            sideToMove = nextSide,
            castlingRights = nextCastling,
            enPassantSquare = nextEp,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            positionCounts = nextCounts
        )
    }

    companion object {
        const val INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        fun initial(): ChessBoardState = fromFen(INITIAL_FEN)

        fun fromFen(fen: String): ChessBoardState {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.size >= 4) { "Invalid FEN: $fen" }
            val pieces = arrayOfNulls<Piece>(64)
            val ranks = parts[0].split('/')
            require(ranks.size == 8) { "Invalid FEN ranks: $fen" }

            for (fenRankIdx in 0..7) {
                val rank = 7 - fenRankIdx
                var file = 0
                for (ch in ranks[fenRankIdx]) {
                    if (ch.isDigit()) {
                        file += ch.digitToInt()
                    } else {
                        require(file in 0..7) { "FEN rank overflow: $fen" }
                        val piece = Piece.fromFenChar(ch) ?: error("Invalid FEN piece '$ch'")
                        pieces[(rank shl 3) or file] = piece
                        file++
                    }
                }
                require(file == 8) { "Incomplete FEN rank: $fen" }
            }

            val side = when (parts[1]) {
                "w" -> PieceColor.WHITE
                "b" -> PieceColor.BLACK
                else -> error("Invalid FEN side: ${parts[1]}")
            }
            val castling = CastlingRights.fromFen(parts[2])
            val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
            val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

            val initialHash = Zobrist.hash(pieces, side, castling, ep)
            return ChessBoardState(
                pieces = pieces,
                sideToMove = side,
                castlingRights = castling,
                enPassantSquare = ep,
                halfMoveClock = halfMove,
                fullMoveNumber = fullMove,
                positionCounts = mapOf(initialHash to 1)
            )
        }
    }
}
