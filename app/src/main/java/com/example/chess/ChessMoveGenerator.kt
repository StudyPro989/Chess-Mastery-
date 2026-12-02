package com.example.chess

object ChessMoveGenerator {
    private val KNIGHT_OFFSETS = arrayOf(
        intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
        intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
    )
    private val KING_OFFSETS = arrayOf(
        intArrayOf(-1, -1), intArrayOf(-1, 0), intArrayOf(-1, 1),
        intArrayOf(0, -1), intArrayOf(0, 1),
        intArrayOf(1, -1), intArrayOf(1, 0), intArrayOf(1, 1)
    )
    private val BISHOP_DIRS = arrayOf(
        intArrayOf(-1, -1), intArrayOf(-1, 1), intArrayOf(1, -1), intArrayOf(1, 1)
    )
    private val ROOK_DIRS = arrayOf(
        intArrayOf(-1, 0), intArrayOf(1, 0), intArrayOf(0, -1), intArrayOf(0, 1)
    )
    private val PROMOTION_TYPES = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

    fun isSquareAttacked(state: ChessBoardState, square: Square, byColor: PieceColor): Boolean {
        val f = square.file
        val r = square.rank

        // Pawn attacks
        val pawnSourceRank = if (byColor == PieceColor.WHITE) r - 1 else r + 1
        if (pawnSourceRank in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = f + df
                if (pf in 0..7) {
                    val p = state.pieces[(pawnSourceRank shl 3) or pf]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        for (off in KNIGHT_OFFSETS) {
            val nf = f + off[0]
            val nr = r + off[1]
            if (nf in 0..7 && nr in 0..7) {
                val p = state.pieces[(nr shl 3) or nf]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (off in KING_OFFSETS) {
            val kf = f + off[0]
            val kr = r + off[1]
            if (kf in 0..7 && kr in 0..7) {
                val p = state.pieces[(kr shl 3) or kf]
                if (p != null && p.color == byColor && p.type == PieceType.KING) return true
            }
        }

        // Diagonal sliders (Bishop / Queen)
        for (dir in BISHOP_DIRS) {
            var cf = f + dir[0]
            var cr = r + dir[1]
            while (cf in 0..7 && cr in 0..7) {
                val p = state.pieces[(cr shl 3) or cf]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                cf += dir[0]
                cr += dir[1]
            }
        }

        // Orthogonal sliders (Rook / Queen)
        for (dir in ROOK_DIRS) {
            var cf = f + dir[0]
            var cr = r + dir[1]
            while (cf in 0..7 && cr in 0..7) {
                val p = state.pieces[(cr shl 3) or cf]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                cf += dir[0]
                cr += dir[1]
            }
        }
        return false
    }

    fun isInCheck(state: ChessBoardState, color: PieceColor = state.sideToMove): Boolean {
        val kingSq = state.findKing(color) ?: return false
        return isSquareAttacked(state, kingSq, color.opposite())
    }

    fun generateLegalMoves(state: ChessBoardState): List<ChessMove> {
        val pseudo = generatePseudoLegalMoves(state)
        val us = state.sideToMove
        if (state.variant == ChessVariant.HORDE && us == PieceColor.WHITE) {
            return pseudo
        }
        val them = us.opposite()
        return pseudo.filter { move ->
            val next = state.applyMove(move)
            val kingSq = next.findKing(us) ?: return@filter false
            !isSquareAttacked(next, kingSq, them)
        }
    }

    fun legalMovesFrom(state: ChessBoardState, from: Square): List<ChessMove> =
        generateLegalMoves(state).filter { it.from == from }

    fun findMove(state: ChessBoardState, uci: String): ChessMove? {
        val clean = uci.trim().lowercase()
        return generateLegalMoves(state).firstOrNull { it.toUci() == clean }
    }

    private fun isKingOnHill(kingSq: Square?): Boolean =
        kingSq != null && kingSq.file in 3..4 && kingSq.rank in 3..4

    fun gameTermination(state: ChessBoardState, legalMoves: List<ChessMove> = generateLegalMoves(state)): GameTermination {
        if (state.variant == ChessVariant.KING_OF_THE_HILL) {
            if (isKingOnHill(state.findKing(PieceColor.WHITE))) {
                return GameTermination.KingOfTheHillWin(PieceColor.WHITE)
            }
            if (isKingOnHill(state.findKing(PieceColor.BLACK))) {
                return GameTermination.KingOfTheHillWin(PieceColor.BLACK)
            }
        }
        if (state.variant == ChessVariant.HORDE) {
            val whiteHasPieces = state.pieces.any { it?.color == PieceColor.WHITE }
            if (!whiteHasPieces) {
                return GameTermination.HordeCleared(PieceColor.BLACK)
            }
        }
        if (state.variant == ChessVariant.THREE_CHECK) {
            if (state.whiteChecksDelivered >= 3) {
                return if (legalMoves.isEmpty() && isInCheck(state, PieceColor.BLACK)) {
                    GameTermination.Checkmate(PieceColor.WHITE)
                } else {
                    GameTermination.ThreeCheckWin(PieceColor.WHITE)
                }
            }
            if (state.blackChecksDelivered >= 3) {
                return if (legalMoves.isEmpty() && isInCheck(state, PieceColor.WHITE)) {
                    GameTermination.Checkmate(PieceColor.BLACK)
                } else {
                    GameTermination.ThreeCheckWin(PieceColor.BLACK)
                }
            }
        }
        if (legalMoves.isEmpty()) {
            return if (isInCheck(state, state.sideToMove)) {
                GameTermination.Checkmate(state.sideToMove.opposite())
            } else {
                GameTermination.Stalemate
            }
        }
        if ((state.positionCounts[state.zobristHash] ?: 0) >= 3) {
            return GameTermination.ThreefoldRepetition
        }
        if (state.halfMoveClock >= 100) {
            return GameTermination.FiftyMoveRule
        }
        if (state.variant != ChessVariant.KING_OF_THE_HILL &&
            state.variant != ChessVariant.HORDE &&
            isInsufficientMaterial(state)
        ) {
            return GameTermination.InsufficientMaterial
        }
        return GameTermination.InProgress
    }

    private fun isInsufficientMaterial(state: ChessBoardState): Boolean {
        var minorCountWhite = 0
        var minorCountBlack = 0
        var bishopSquareColorWhite = -1
        var bishopSquareColorBlack = -1

        for (i in 0 until 64) {
            val p = state.pieces[i] ?: continue
            when (p.type) {
                PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                PieceType.KNIGHT -> {
                    if (p.color == PieceColor.WHITE) minorCountWhite++ else minorCountBlack++
                }
                PieceType.BISHOP -> {
                    val sqColor = ((i ushr 3) + (i and 7)) and 1
                    if (p.color == PieceColor.WHITE) {
                        minorCountWhite++
                        if (bishopSquareColorWhite == -1) bishopSquareColorWhite = sqColor
                        else if (bishopSquareColorWhite != sqColor) return false
                    } else {
                        minorCountBlack++
                        if (bishopSquareColorBlack == -1) bishopSquareColorBlack = sqColor
                        else if (bishopSquareColorBlack != sqColor) return false
                    }
                }
                PieceType.KING -> Unit
            }
        }
        if (minorCountWhite == 0 && minorCountBlack == 0) return true
        if (minorCountWhite <= 1 && minorCountBlack == 0) return true
        if (minorCountBlack <= 1 && minorCountWhite == 0) return true
        return false
    }

    private fun generatePseudoLegalMoves(state: ChessBoardState): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        val us = state.sideToMove
        val them = us.opposite()

        for (idx in 0 until 64) {
            val piece = state.pieces[idx] ?: continue
            if (piece.color != us) continue
            val from = Square(idx)
            val f = from.file
            val r = from.rank

            when (piece.type) {
                PieceType.PAWN -> {
                    val dir = if (us == PieceColor.WHITE) 1 else -1
                    val startRank = if (us == PieceColor.WHITE) 1 else 6
                    val promoRank = if (us == PieceColor.WHITE) 7 else 0
                    val nextRank = r + dir
                    if (nextRank in 0..7) {
                        val oneStepIdx = (nextRank shl 3) or f
                        if (state.pieces[oneStepIdx] == null) {
                            if (nextRank == promoRank) {
                                for (pt in PROMOTION_TYPES) {
                                    moves.add(ChessMove(from, Square(oneStepIdx), promotion = pt))
                                }
                            } else {
                                moves.add(ChessMove(from, Square(oneStepIdx)))
                                val canDoublePush = r == startRank ||
                                    (state.variant == ChessVariant.HORDE && us == PieceColor.WHITE && r == 0)
                                if (canDoublePush) {
                                    val twoStepRank = r + 2 * dir
                                    val twoStepIdx = (twoStepRank shl 3) or f
                                    if (state.pieces[twoStepIdx] == null) {
                                        moves.add(ChessMove(from, Square(twoStepIdx)))
                                    }
                                }
                            }
                        }
                        for (df in intArrayOf(-1, 1)) {
                            val cf = f + df
                            if (cf !in 0..7) continue
                            val capIdx = (nextRank shl 3) or cf
                            val target = state.pieces[capIdx]
                            if (target != null && target.color == them) {
                                if (nextRank == promoRank) {
                                    for (pt in PROMOTION_TYPES) {
                                        moves.add(ChessMove(from, Square(capIdx), promotion = pt))
                                    }
                                } else {
                                    moves.add(ChessMove(from, Square(capIdx)))
                                }
                            } else if (state.enPassantSquare?.index == capIdx) {
                                moves.add(ChessMove(from, Square(capIdx), isEnPassant = true))
                            }
                        }
                    }
                }
                PieceType.KNIGHT -> {
                    for (off in KNIGHT_OFFSETS) {
                        val nf = f + off[0]
                        val nr = r + off[1]
                        if (nf in 0..7 && nr in 0..7) {
                            val toIdx = (nr shl 3) or nf
                            val target = state.pieces[toIdx]
                            if (target == null || target.color == them) {
                                moves.add(ChessMove(from, Square(toIdx)))
                            }
                        }
                    }
                }
                PieceType.BISHOP -> addSlidingMoves(state, from, BISHOP_DIRS, them, moves)
                PieceType.ROOK -> addSlidingMoves(state, from, ROOK_DIRS, them, moves)
                PieceType.QUEEN -> {
                    addSlidingMoves(state, from, BISHOP_DIRS, them, moves)
                    addSlidingMoves(state, from, ROOK_DIRS, them, moves)
                }
                PieceType.KING -> {
                    for (off in KING_OFFSETS) {
                        val kf = f + off[0]
                        val kr = r + off[1]
                        if (kf in 0..7 && kr in 0..7) {
                            val toIdx = (kr shl 3) or kf
                            val target = state.pieces[toIdx]
                            if (target == null || target.color == them) {
                                moves.add(ChessMove(from, Square(toIdx)))
                            }
                        }
                    }
                    // Castling (Standard & Chess 360 / 960)
                    val homeRank = if (us == PieceColor.WHITE) 0 else 7
                    val kingStartAllowed = if (state.variant == ChessVariant.CHESS_360) {
                        r == homeRank
                    } else {
                        r == homeRank && f == 4
                    }
                    if (kingStartAllowed && !isSquareAttacked(state, from, them)) {
                        val canKingSide = if (us == PieceColor.WHITE) state.castlingRights.whiteKingSide else state.castlingRights.blackKingSide
                        val canQueenSide = if (us == PieceColor.WHITE) state.castlingRights.whiteQueenSide else state.castlingRights.blackQueenSide
                        val kingRookFile = if (us == PieceColor.WHITE) state.whiteCastleKingRookFile else state.blackCastleKingRookFile
                        val queenRookFile = if (us == PieceColor.WHITE) state.whiteCastleQueenRookFile else state.blackCastleQueenRookFile

                        if (canKingSide && canCastleVia(state, us, them, homeRank, f, kingRookFile, kingDestFile = 6, rookDestFile = 5)) {
                            val targetFile = if (f == 6) kingRookFile else 6
                            moves.add(ChessMove(from, Square.of(targetFile, homeRank), isCastleKingSide = true))
                        }
                        if (canQueenSide && canCastleVia(state, us, them, homeRank, f, queenRookFile, kingDestFile = 2, rookDestFile = 3)) {
                            val targetFile = if (f == 2) queenRookFile else 2
                            moves.add(ChessMove(from, Square.of(targetFile, homeRank), isCastleQueenSide = true))
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun canCastleVia(
        state: ChessBoardState,
        us: PieceColor,
        them: PieceColor,
        homeRank: Int,
        kingFile: Int,
        rookFile: Int,
        kingDestFile: Int,
        rookDestFile: Int
    ): Boolean {
        val rook = state.pieces[(homeRank shl 3) or rookFile]
        if (rook == null || rook.color != us || rook.type != PieceType.ROOK) return false

        val kMin = minOf(kingFile, kingDestFile)
        val kMax = maxOf(kingFile, kingDestFile)
        val rMin = minOf(rookFile, rookDestFile)
        val rMax = maxOf(rookFile, rookDestFile)
        val minClear = minOf(kMin, rMin)
        val maxClear = maxOf(kMax, rMax)

        for (file in minClear..maxClear) {
            if (file == kingFile || file == rookFile) continue
            if (state.pieces[(homeRank shl 3) or file] != null) return false
        }
        for (file in kMin..kMax) {
            if (isSquareAttacked(state, Square.of(file, homeRank), them)) return false
        }
        return true
    }

    private fun addSlidingMoves(
        state: ChessBoardState,
        from: Square,
        dirs: Array<IntArray>,
        them: PieceColor,
        out: MutableList<ChessMove>
    ) {
        for (dir in dirs) {
            var cf = from.file + dir[0]
            var cr = from.rank + dir[1]
            while (cf in 0..7 && cr in 0..7) {
                val toIdx = (cr shl 3) or cf
                val target = state.pieces[toIdx]
                if (target == null) {
                    out.add(ChessMove(from, Square(toIdx)))
                } else {
                    if (target.color == them) {
                        out.add(ChessMove(from, Square(toIdx)))
                    }
                    break
                }
                cf += dir[0]
                cr += dir[1]
            }
        }
    }
}
