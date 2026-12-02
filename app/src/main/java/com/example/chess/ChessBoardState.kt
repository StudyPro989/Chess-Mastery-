package com.example.chess

object Zobrist {
    private val pieceKeys = Array(12) { LongArray(64) }
    private val castlingKeys = LongArray(16)
    private val enPassantKeys = LongArray(8)
    private val variantKeys = LongArray(16)
    private val whiteCheckKeys = LongArray(8)
    private val blackCheckKeys = LongArray(8)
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
        for (v in 0 until 16) variantKeys[v] = nextRand()
        for (w in 0 until 8) whiteCheckKeys[w] = nextRand()
        for (b in 0 until 8) blackCheckKeys[b] = nextRand()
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
        enPassantSquare: Square?,
        variant: ChessVariant = ChessVariant.STANDARD,
        whiteChecksDelivered: Int = 0,
        blackChecksDelivered: Int = 0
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
        h = h xor variantKeys[variant.ordinal and 15]
        if (variant == ChessVariant.THREE_CHECK) {
            h = h xor whiteCheckKeys[whiteChecksDelivered.coerceIn(0, 7)]
            h = h xor blackCheckKeys[blackChecksDelivered.coerceIn(0, 7)]
        }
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
    val positionCounts: Map<Long, Int>,
    val variant: ChessVariant = ChessVariant.STANDARD,
    val whiteChecksDelivered: Int = 0,
    val blackChecksDelivered: Int = 0,
    val whiteCastleKingRookFile: Int = 7,
    val whiteCastleQueenRookFile: Int = 0,
    val blackCastleKingRookFile: Int = 7,
    val blackCastleQueenRookFile: Int = 0
) {
    val zobristHash: Long = Zobrist.hash(
        pieces = pieces,
        sideToMove = sideToMove,
        castling = castlingRights,
        enPassantSquare = enPassantSquare,
        variant = variant,
        whiteChecksDelivered = whiteChecksDelivered,
        blackChecksDelivered = blackChecksDelivered
    )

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

        if (move.isCastleKingSide) {
            val rank = move.from.rank
            val kingRookFile = if (moving.color == PieceColor.WHITE) whiteCastleKingRookFile else blackCastleKingRookFile
            val rookIdx = (rank shl 3) or kingRookFile
            val rookPiece = nextPieces[rookIdx] ?: Piece(moving.color, PieceType.ROOK)
            nextPieces[move.from.index] = null
            nextPieces[rookIdx] = null
            nextPieces[(rank shl 3) or 6] = moving
            nextPieces[(rank shl 3) or 5] = rookPiece
        } else if (move.isCastleQueenSide) {
            val rank = move.from.rank
            val queenRookFile = if (moving.color == PieceColor.WHITE) whiteCastleQueenRookFile else blackCastleQueenRookFile
            val rookIdx = (rank shl 3) or queenRookFile
            val rookPiece = nextPieces[rookIdx] ?: Piece(moving.color, PieceType.ROOK)
            nextPieces[move.from.index] = null
            nextPieces[rookIdx] = null
            nextPieces[(rank shl 3) or 2] = moving
            nextPieces[(rank shl 3) or 3] = rookPiece
        } else {
            nextPieces[move.from.index] = null
            val placedPiece = if (move.promotion != null) Piece(moving.color, move.promotion) else moving
            nextPieces[move.to.index] = placedPiece

            if (move.isEnPassant) {
                val captureRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
                nextPieces[(captureRank shl 3) or move.to.file] = null
            }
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
        val wqIdx = whiteCastleQueenRookFile
        val wkIdx = whiteCastleKingRookFile
        val bqIdx = (7 shl 3) or blackCastleQueenRookFile
        val bkIdx = (7 shl 3) or blackCastleKingRookFile
        if (move.from.index == wqIdx || move.to.index == wqIdx) wqs = false
        if (move.from.index == wkIdx || move.to.index == wkIdx) wks = false
        if (move.from.index == bqIdx || move.to.index == bqIdx) bqs = false
        if (move.from.index == bkIdx || move.to.index == bkIdx) bks = false

        val nextEp = if (moving.type == PieceType.PAWN && kotlin.math.abs(move.to.rank - move.from.rank) == 2) {
            Square.of(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else {
            null
        }

        val isReset = moving.type == PieceType.PAWN || (captured != null && !move.isCastleKingSide && !move.isCastleQueenSide) || move.isEnPassant
        val nextHalfMove = if (isReset) 0 else halfMoveClock + 1
        val nextFullMove = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber
        val nextSide = sideToMove.opposite()
        val nextCastling = CastlingRights(wks, wqs, bks, bqs)

        val tempState = ChessBoardState(
            pieces = nextPieces,
            sideToMove = nextSide,
            castlingRights = nextCastling,
            enPassantSquare = nextEp,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            positionCounts = emptyMap(),
            variant = variant,
            whiteChecksDelivered = whiteChecksDelivered,
            blackChecksDelivered = blackChecksDelivered,
            whiteCastleKingRookFile = whiteCastleKingRookFile,
            whiteCastleQueenRookFile = whiteCastleQueenRookFile,
            blackCastleKingRookFile = blackCastleKingRookFile,
            blackCastleQueenRookFile = blackCastleQueenRookFile
        )
        val deliveredCheck = ChessMoveGenerator.isInCheck(tempState, nextSide)
        val nextWhiteChecks = if (deliveredCheck && sideToMove == PieceColor.WHITE) whiteChecksDelivered + 1 else whiteChecksDelivered
        val nextBlackChecks = if (deliveredCheck && sideToMove == PieceColor.BLACK) blackChecksDelivered + 1 else blackChecksDelivered

        val nextHash = Zobrist.hash(
            pieces = nextPieces,
            sideToMove = nextSide,
            castling = nextCastling,
            enPassantSquare = nextEp,
            variant = variant,
            whiteChecksDelivered = nextWhiteChecks,
            blackChecksDelivered = nextBlackChecks
        )
        val nextCounts = positionCounts.toMutableMap()
        nextCounts[nextHash] = (nextCounts[nextHash] ?: 0) + 1

        return ChessBoardState(
            pieces = nextPieces,
            sideToMove = nextSide,
            castlingRights = nextCastling,
            enPassantSquare = nextEp,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            positionCounts = nextCounts,
            variant = variant,
            whiteChecksDelivered = nextWhiteChecks,
            blackChecksDelivered = nextBlackChecks,
            whiteCastleKingRookFile = whiteCastleKingRookFile,
            whiteCastleQueenRookFile = whiteCastleQueenRookFile,
            blackCastleKingRookFile = blackCastleKingRookFile,
            blackCastleQueenRookFile = blackCastleQueenRookFile
        )
    }

    companion object {
        const val INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        const val HORDE_FEN = "rnbqkbnr/pppppppp/8/1PP2PP1/PPPPPPPP/PPPPPPPP/PPPPPPPP/PPPPPPPP w kq - 0 1"
        const val ROOK_ODDS_FEN = "1nbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQk - 0 1"

        fun initial(variant: ChessVariant = ChessVariant.STANDARD): ChessBoardState = when (variant) {
            ChessVariant.HORDE -> fromFen(HORDE_FEN, variant = ChessVariant.HORDE)
            ChessVariant.PIECE_ODDS -> fromFen(ROOK_ODDS_FEN, variant = ChessVariant.PIECE_ODDS)
            ChessVariant.CHESS_360 -> createChess360State()
            else -> fromFen(INITIAL_FEN, variant = variant)
        }

        fun createChess360State(positionId: Int = kotlin.random.Random.nextInt(960)): ChessBoardState {
            val n = ((positionId % 960) + 960) % 960
            val rankPieces = arrayOfNulls<PieceType>(8)

            // Scharnagl Chess960 bijection
            val n2 = n / 4
            val b1 = n % 4
            rankPieces[b1 * 2 + 1] = PieceType.BISHOP // light square on rank 1 (files 1,3,5,7)

            val n3 = n2 / 4
            val b2 = n2 % 4
            rankPieces[b2 * 2] = PieceType.BISHOP // dark square on rank 1 (files 0,2,4,6)

            val n4 = n3 / 6
            val qIdx = n3 % 6
            var freeCount = 0
            for (f in 0..7) {
                if (rankPieces[f] == null) {
                    if (freeCount == qIdx) {
                        rankPieces[f] = PieceType.QUEEN
                        break
                    }
                    freeCount++
                }
            }

            // Two knights in remaining 5 empty slots (10 combinations)
            val knightPairs = arrayOf(
                0 to 1, 0 to 2, 0 to 3, 0 to 4,
                1 to 2, 1 to 3, 1 to 4,
                2 to 3, 2 to 4, 3 to 4
            )
            val pair = knightPairs[n4 % 10]
            var knightSlot = 0
            for (f in 0..7) {
                if (rankPieces[f] == null) {
                    if (knightSlot == pair.first || knightSlot == pair.second) {
                        rankPieces[f] = PieceType.KNIGHT
                    }
                    knightSlot++
                }
            }

            // Remaining 3 empty slots must be Rook - King - Rook in order!
            var remSlot = 0
            var queenRookFile = 0
            var kingRookFile = 7
            for (f in 0..7) {
                if (rankPieces[f] == null) {
                    when (remSlot) {
                        0 -> {
                            rankPieces[f] = PieceType.ROOK
                            queenRookFile = f
                        }
                        1 -> rankPieces[f] = PieceType.KING
                        else -> {
                            rankPieces[f] = PieceType.ROOK
                            kingRookFile = f
                        }
                    }
                    remSlot++
                }
            }

            val blackRank = rankPieces.map { Piece(PieceColor.BLACK, it!!).toFenChar() }.joinToString("")
            val whiteRank = rankPieces.map { Piece(PieceColor.WHITE, it!!).toFenChar() }.joinToString("")
            val fen = "$blackRank/pppppppp/8/8/8/8/PPPPPPPP/$whiteRank w KQkq - 0 1"
            return fromFen(
                fen = fen,
                variant = ChessVariant.CHESS_360,
                whiteCastleKingRookFile = kingRookFile,
                whiteCastleQueenRookFile = queenRookFile,
                blackCastleKingRookFile = kingRookFile,
                blackCastleQueenRookFile = queenRookFile
            )
        }

        fun fromFen(
            fen: String,
            variant: ChessVariant = ChessVariant.STANDARD,
            whiteCastleKingRookFile: Int? = null,
            whiteCastleQueenRookFile: Int? = null,
            blackCastleKingRookFile: Int? = null,
            blackCastleQueenRookFile: Int? = null
        ): ChessBoardState {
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

            fun inferRookFiles(color: PieceColor, homeRank: Int): Pair<Int, Int> {
                val kingSq = (0..7).firstOrNull { f ->
                    val p = pieces[(homeRank shl 3) or f]
                    p != null && p.color == color && p.type == PieceType.KING
                } ?: 4
                val qRook = (0 until kingSq).firstOrNull { f ->
                    val p = pieces[(homeRank shl 3) or f]
                    p != null && p.color == color && p.type == PieceType.ROOK
                } ?: 0
                val kRook = ((kingSq + 1)..7).lastOrNull { f ->
                    val p = pieces[(homeRank shl 3) or f]
                    p != null && p.color == color && p.type == PieceType.ROOK
                } ?: 7
                return qRook to kRook
            }

            val (inferredWQ, inferredWK) = inferRookFiles(PieceColor.WHITE, 0)
            val (inferredBQ, inferredBK) = inferRookFiles(PieceColor.BLACK, 7)

            val wq = whiteCastleQueenRookFile ?: if (variant == ChessVariant.CHESS_360) inferredWQ else 0
            val wk = whiteCastleKingRookFile ?: if (variant == ChessVariant.CHESS_360) inferredWK else 7
            val bq = blackCastleQueenRookFile ?: if (variant == ChessVariant.CHESS_360) inferredBQ else 0
            val bk = blackCastleKingRookFile ?: if (variant == ChessVariant.CHESS_360) inferredBK else 7

            val initialHash = Zobrist.hash(pieces, side, castling, ep, variant, 0, 0)
            return ChessBoardState(
                pieces = pieces,
                sideToMove = side,
                castlingRights = castling,
                enPassantSquare = ep,
                halfMoveClock = halfMove,
                fullMoveNumber = fullMove,
                positionCounts = mapOf(initialHash to 1),
                variant = variant,
                whiteChecksDelivered = 0,
                blackChecksDelivered = 0,
                whiteCastleKingRookFile = wk,
                whiteCastleQueenRookFile = wq,
                blackCastleKingRookFile = bk,
                blackCastleQueenRookFile = bq
            )
        }
    }
}
