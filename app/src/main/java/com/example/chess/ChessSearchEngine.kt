package com.example.chess

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object ChessSearchEngine {

    private const val INF = 1_000_000
    private const val MATE_SCORE = 900_000

    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, -20, -20, 10, 10, 5,
        5, -5, -10, 0, 0, -10, -5, 5,
        0, 0, 0, 22, 22, 0, 0, 0,
        5, 5, 12, 28, 28, 12, 5, 5,
        12, 14, 20, 32, 32, 20, 14, 12,
        50, 50, 50, 55, 55, 50, 50, 50,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -30, 5, 14, 18, 18, 14, 5, -30,
        -30, 0, 18, 24, 24, 18, 0, -30,
        -30, 5, 18, 24, 24, 18, 5, -30,
        -30, 0, 14, 18, 18, 14, 0, -30,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 8, 0, 0, 0, 0, 8, -10,
        -10, 10, 12, 14, 14, 12, 10, -10,
        -10, 0, 14, 16, 16, 14, 0, -10,
        -10, 6, 12, 16, 16, 12, 6, -10,
        -10, 5, 10, 10, 10, 10, 5, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val ROOK_PST = intArrayOf(
        0, 0, 5, 10, 10, 5, 0, 0,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        10, 16, 16, 16, 16, 16, 16, 10,
        0, 0, 0, 5, 5, 0, 0, 0
    )

    private val KING_MID_PST = intArrayOf(
        20, 30, 10, 0, 0, 10, 30, 20,
        20, 20, 0, 0, 0, 0, 20, 20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30
    )

    private val KING_END_PST = intArrayOf(
        -50, -30, -20, -15, -15, -20, -30, -50,
        -30, -15, 0, 5, 5, 0, -15, -30,
        -20, 0, 15, 22, 22, 15, 0, -20,
        -15, 5, 22, 32, 32, 22, 5, -15,
        -15, 5, 22, 32, 32, 22, 5, -15,
        -20, 0, 15, 22, 22, 15, 0, -20,
        -30, -15, 0, 5, 5, 0, -15, -30,
        -50, -30, -20, -15, -15, -20, -30, -50
    )

    private data class TTEntry(val depth: Int, val score: Int, val flag: Int, val bestMove: ChessMove?)

    fun chooseAiMove(
        state: ChessBoardState,
        difficulty: AiDifficulty,
        style: AiStyle,
        timeLimitMs: Long = 900L
    ): EngineEvaluation {
        val legal = ChessMoveGenerator.generateLegalMoves(state)
        if (legal.isEmpty()) {
            return EngineEvaluation(scoreCpWhite = evaluateStatic(state, AiStyle.POSITIONAL))
        }
        val tt = HashMap<Long, TTEntry>(2048)
        val deadline = System.currentTimeMillis() + timeLimitMs

        var bestEval = evaluateBestMoveAtDepth(state, 1, style, tt, Long.MAX_VALUE)
        for (d in 2..difficulty.depth) {
            if (System.currentTimeMillis() > deadline) break
            val candidate = evaluateBestMoveAtDepth(state, d, style, tt, deadline)
            if (candidate.bestMove != null) bestEval = candidate
        }

        if (difficulty.noiseCp > 0 && legal.size > 1 && bestEval.bestMove != null) {
            val scored = legal.map { move ->
                val next = state.applyMove(move)
                val nextEval = -negamax(next, max(0, difficulty.depth - 1), -INF, INF, style, tt, deadline)
                val jitter = Random.nextInt(-difficulty.noiseCp, difficulty.noiseCp + 1)
                move to (nextEval + jitter)
            }.sortedByDescending { it.second }
            val chosen = scored.first().first
            val san = PgnCodec.toSan(state, chosen)
            val whiteScore = if (state.sideToMove == PieceColor.WHITE) scored.first().second else -scored.first().second
            return EngineEvaluation(
                scoreCpWhite = whiteScore,
                mateInMoves = mateDistance(whiteScore),
                bestMove = chosen,
                bestMoveSan = san,
                pvSan = listOf(san)
            )
        }
        return bestEval
    }

    fun evaluatePosition(
        state: ChessBoardState,
        depth: Int = 3,
        timeLimitMs: Long = 450L
    ): EngineEvaluation {
        val tt = HashMap<Long, TTEntry>(1024)
        val deadline = System.currentTimeMillis() + timeLimitMs
        var eval = evaluateBestMoveAtDepth(state, 1, AiStyle.POSITIONAL, tt, Long.MAX_VALUE)
        for (d in 2..depth) {
            if (System.currentTimeMillis() > deadline) break
            val next = evaluateBestMoveAtDepth(state, d, AiStyle.POSITIONAL, tt, deadline)
            if (next.bestMove != null) eval = next
        }
        return eval
    }

    fun analyzeGameMoves(
        initialFen: String,
        moves: List<ChessMove>,
        depth: Int = 2,
        variant: ChessVariant = ChessVariant.STANDARD
    ): List<AnalyzedMove> {
        var state = ChessBoardState.fromFen(initialFen, variant = variant)
        val analyzed = ArrayList<AnalyzedMove>(moves.size)

        for ((ply, move) in moves.withIndex()) {
            val fenBefore = state.toFen()
            val san = PgnCodec.toSan(state, move)
            val mover = state.sideToMove
            val moveNumber = state.fullMoveNumber
            val phase = detectPhase(state, ply)

            val evalBefore = evaluatePosition(state, depth = depth, timeLimitMs = 280L)
            val nextState = state.applyMove(move)
            val fenAfter = nextState.toFen()
            val evalAfter = evaluatePosition(nextState, depth = depth, timeLimitMs = 240L)

            val cpBeforeSide = if (mover == PieceColor.WHITE) evalBefore.scoreCpWhite else -evalBefore.scoreCpWhite
            val cpAfterSide = if (mover == PieceColor.WHITE) evalAfter.scoreCpWhite else -evalAfter.scoreCpWhite
            val cpLoss = max(0, cpBeforeSide - cpAfterSide)

            val bestWasPlayed = evalBefore.bestMove?.toUci() == move.toUci()
            val missedWinningTactic = !bestWasPlayed && cpBeforeSide >= 220 && cpAfterSide < 80

            val classification = when {
                bestWasPlayed || cpLoss <= 10 -> MoveClassification.BEST
                cpLoss <= 30 -> MoveClassification.EXCELLENT
                cpLoss <= 65 -> MoveClassification.GOOD
                missedWinningTactic -> MoveClassification.MISSED_OPPORTUNITY
                cpLoss <= 130 -> MoveClassification.INACCURACY
                cpLoss <= 280 -> MoveClassification.MISTAKE
                else -> MoveClassification.BLUNDER
            }

            analyzed.add(
                AnalyzedMove(
                    plyIndex = ply,
                    moveNumber = moveNumber,
                    mover = mover,
                    san = san,
                    uci = move.toUci(),
                    fenBefore = fenBefore,
                    fenAfter = fenAfter,
                    evalBeforeCpWhite = evalBefore.scoreCpWhite,
                    evalAfterCpWhite = evalAfter.scoreCpWhite,
                    centipawnLoss = cpLoss,
                    bestAlternativeSan = evalBefore.bestMoveSan.ifBlank { san },
                    bestAlternativeUci = evalBefore.bestMove?.toUci() ?: move.toUci(),
                    classification = classification,
                    phase = phase
                )
            )
            state = nextState
        }
        return analyzed
    }

    private fun detectPhase(state: ChessBoardState, ply: Int): String {
        var nonPawnMaterial = 0
        for (i in 0 until 64) {
            val p = state.pieces[i] ?: continue
            if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
                nonPawnMaterial += p.type.centipawnValue
            }
        }
        return when {
            ply < 14 && nonPawnMaterial >= 4600 -> "Opening"
            nonPawnMaterial <= 2200 -> "Endgame"
            else -> "Middlegame"
        }
    }

    private fun evaluateBestMoveAtDepth(
        state: ChessBoardState,
        depth: Int,
        style: AiStyle,
        tt: MutableMap<Long, TTEntry>,
        deadline: Long
    ): EngineEvaluation {
        val legal = orderMoves(state, ChessMoveGenerator.generateLegalMoves(state), tt[state.zobristHash]?.bestMove)
        if (legal.isEmpty()) {
            val staticWhite = evaluateStatic(state, style)
            return EngineEvaluation(scoreCpWhite = staticWhite, mateInMoves = mateDistance(staticWhite))
        }

        var alpha = -INF
        val beta = INF
        var bestMove = legal.first()
        var bestScore = -INF

        for (move in legal) {
            val next = state.applyMove(move)
            val score = -negamax(next, depth - 1, -beta, -alpha, style, tt, deadline)
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
            if (score > alpha) alpha = score
            if (System.currentTimeMillis() > deadline) break
        }

        val whiteScore = if (state.sideToMove == PieceColor.WHITE) bestScore else -bestScore
        val san = PgnCodec.toSan(state, bestMove)
        return EngineEvaluation(
            scoreCpWhite = whiteScore,
            mateInMoves = mateDistance(whiteScore),
            bestMove = bestMove,
            bestMoveSan = san,
            pvSan = listOf(san)
        )
    }

    private fun mateDistance(scoreCp: Int): Int? {
        val absScore = abs(scoreCp)
        if (absScore < MATE_SCORE - 500) return null
        val plies = MATE_SCORE - absScore
        val moves = max(1, (plies + 1) / 2)
        return if (scoreCp > 0) moves else -moves
    }

    private fun negamax(
        state: ChessBoardState,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        style: AiStyle,
        tt: MutableMap<Long, TTEntry>,
        deadline: Long
    ): Int {
        if ((state.positionCounts[state.zobristHash] ?: 0) >= 3 || state.halfMoveClock >= 100) {
            return 0
        }

        variantTerminalScore(state, depth)?.let { return it }

        val ttEntry = tt[state.zobristHash]
        var alpha = alphaInit
        var beta = betaInit
        if (ttEntry != null && ttEntry.depth >= depth) {
            when (ttEntry.flag) {
                0 -> return ttEntry.score
                1 -> alpha = max(alpha, ttEntry.score)
                2 -> beta = min(beta, ttEntry.score)
            }
            if (alpha >= beta) return ttEntry.score
        }

        if (depth <= 0 || System.currentTimeMillis() > deadline) {
            return quiescence(state, alpha, beta, style, 0)
        }

        val legal = orderMoves(state, ChessMoveGenerator.generateLegalMoves(state), ttEntry?.bestMove)
        if (legal.isEmpty()) {
            return if (ChessMoveGenerator.isInCheck(state, state.sideToMove)) {
                -MATE_SCORE + (10 - min(9, depth))
            } else {
                0
            }
        }

        var bestMove: ChessMove? = null
        var bestScore = -INF
        val origAlpha = alpha

        for (move in legal) {
            val next = state.applyMove(move)
            val score = -negamax(next, depth - 1, -beta, -alpha, style, tt, deadline)
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }

        val flag = when {
            bestScore <= origAlpha -> 2
            bestScore >= beta -> 1
            else -> 0
        }
        if (tt.size < 16_000) {
            tt[state.zobristHash] = TTEntry(depth, bestScore, flag, bestMove)
        }
        return bestScore
    }

    private fun variantTerminalScore(state: ChessBoardState, depth: Int): Int? {
        val plyAdjust = 10 - min(9, depth)
        val winScore = MATE_SCORE - plyAdjust
        val lossScore = -MATE_SCORE + plyAdjust
        val winner = when (state.variant) {
            ChessVariant.THREE_CHECK -> when {
                state.whiteChecksDelivered >= 3 -> PieceColor.WHITE
                state.blackChecksDelivered >= 3 -> PieceColor.BLACK
                else -> null
            }
            ChessVariant.KING_OF_THE_HILL -> {
                val wk = state.findKing(PieceColor.WHITE)
                val bk = state.findKing(PieceColor.BLACK)
                when {
                    wk != null && wk.file in 3..4 && wk.rank in 3..4 -> PieceColor.WHITE
                    bk != null && bk.file in 3..4 && bk.rank in 3..4 -> PieceColor.BLACK
                    else -> null
                }
            }
            ChessVariant.HORDE -> {
                val whiteHasPiece = state.pieces.any { it?.color == PieceColor.WHITE }
                if (!whiteHasPiece) PieceColor.BLACK else null
            }
            else -> null
        } ?: return null
        return if (winner == state.sideToMove) winScore else lossScore
    }

    private fun quiescence(
        state: ChessBoardState,
        alphaInit: Int,
        beta: Int,
        style: AiStyle,
        qDepth: Int
    ): Int {
        variantTerminalScore(state, 0)?.let { return it }
        val standPat = evaluateSideToMove(state, style)
        if (standPat >= beta) return beta
        var alpha = max(alphaInit, standPat)
        if (qDepth >= 3) return alpha

        val captures = ChessMoveGenerator.generateLegalMoves(state)
            .filter { state.pieceAt(it.to) != null || it.isEnPassant || it.promotion != null }
            .sortedByDescending { moveScoreHint(state, it, null) }

        for (move in captures) {
            val next = state.applyMove(move)
            val score = -quiescence(next, -beta, -alpha, style, qDepth + 1)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(
        state: ChessBoardState,
        moves: List<ChessMove>,
        ttMove: ChessMove?
    ): List<ChessMove> = moves.sortedByDescending { moveScoreHint(state, it, ttMove) }

    private fun moveScoreHint(state: ChessBoardState, move: ChessMove, ttMove: ChessMove?): Int {
        if (ttMove != null && move.from == ttMove.from && move.to == ttMove.to && move.promotion == ttMove.promotion) {
            return 100_000
        }
        var score = 0
        val captured = state.pieceAt(move.to)
        val attacker = state.pieceAt(move.from)
        if (captured != null) {
            score += 10_000 + captured.type.centipawnValue * 10 - (attacker?.type?.centipawnValue ?: 0)
        } else if (move.isEnPassant) {
            score += 10_500
        }
        if (move.promotion != null) {
            score += 9_000 + move.promotion.centipawnValue
        }
        if (move.isCastleKingSide || move.isCastleQueenSide) score += 450
        if (move.to.file in 2..5 && move.to.rank in 2..5) score += 45
        return score
    }

    private fun evaluateSideToMove(state: ChessBoardState, style: AiStyle): Int {
        val whiteEval = evaluateStatic(state, style)
        return if (state.sideToMove == PieceColor.WHITE) whiteEval else -whiteEval
    }

    fun evaluateStatic(state: ChessBoardState, style: AiStyle = AiStyle.POSITIONAL): Int {
        var score = 0
        var nonPawnMaterial = 0
        var whiteBishops = 0
        var blackBishops = 0

        for (i in 0 until 64) {
            val p = state.pieces[i] ?: continue
            if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
                nonPawnMaterial += p.type.centipawnValue
            }
            if (p.type == PieceType.BISHOP) {
                if (p.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
            }
        }
        val isEndgame = nonPawnMaterial <= 2200

        for (idx in 0 until 64) {
            val p = state.pieces[idx] ?: continue
            val rank = idx ushr 3
            val file = idx and 7
            val pstIdx = if (p.color == PieceColor.WHITE) idx else ((7 - rank) shl 3) or file

            val pstBonus = when (p.type) {
                PieceType.PAWN -> PAWN_PST[pstIdx]
                PieceType.KNIGHT -> KNIGHT_PST[pstIdx]
                PieceType.BISHOP -> BISHOP_PST[pstIdx]
                PieceType.ROOK -> ROOK_PST[pstIdx]
                PieceType.QUEEN -> (BISHOP_PST[pstIdx] + ROOK_PST[pstIdx]) / 2
                PieceType.KING -> if (isEndgame) KING_END_PST[pstIdx] else KING_MID_PST[pstIdx]
            }

            var pieceTotal = p.type.centipawnValue + pstBonus

            // Style weights
            when (style) {
                AiStyle.AGGRESSIVE -> {
                    val forwardRank = if (p.color == PieceColor.WHITE) rank else 7 - rank
                    if (p.type != PieceType.KING && forwardRank >= 4) pieceTotal += 14
                }
                AiStyle.DEFENSIVE -> {
                    val homeZone = if (p.color == PieceColor.WHITE) rank <= 2 else rank >= 5
                    if (p.type == PieceType.PAWN && homeZone && (file in 0..2 || file in 5..7)) {
                        pieceTotal += 12
                    }
                }
                AiStyle.POSITIONAL -> {
                    if (file in 3..4 && rank in 3..4) pieceTotal += 18
                }
                AiStyle.TACTICAL -> {
                    if (p.type == PieceType.KNIGHT || p.type == PieceType.QUEEN) pieceTotal += 10
                }
            }

            score += if (p.color == PieceColor.WHITE) pieceTotal else -pieceTotal
        }

        if (whiteBishops >= 2) score += if (style == AiStyle.POSITIONAL) 38 else 25
        if (blackBishops >= 2) score -= if (style == AiStyle.POSITIONAL) 38 else 25

        when (state.variant) {
            ChessVariant.THREE_CHECK -> {
                score += state.whiteChecksDelivered * 165
                score -= state.blackChecksDelivered * 165
                if (state.whiteChecksDelivered == 2) score += 220
                if (state.blackChecksDelivered == 2) score -= 220
            }
            ChessVariant.KING_OF_THE_HILL -> {
                state.findKing(PieceColor.WHITE)?.let { wk ->
                    val dist = minOf(abs(wk.file - 3), abs(wk.file - 4)) + minOf(abs(wk.rank - 3), abs(wk.rank - 4))
                    score += (4 - dist.coerceAtMost(4)) * 55
                }
                state.findKing(PieceColor.BLACK)?.let { bk ->
                    val dist = minOf(abs(bk.file - 3), abs(bk.file - 4)) + minOf(abs(bk.rank - 3), abs(bk.rank - 4))
                    score -= (4 - dist.coerceAtMost(4)) * 55
                }
            }
            else -> Unit
        }

        return score
    }
}
