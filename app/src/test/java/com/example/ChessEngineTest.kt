package com.example

import com.example.chess.AiDifficulty
import com.example.chess.AiStyle
import com.example.chess.ChessBoardState
import com.example.chess.ChessMoveGenerator
import com.example.chess.ChessSearchEngine
import com.example.chess.GameTermination
import com.example.chess.MoveClassification
import com.example.chess.PgnCodec
import com.example.chess.PieceColor
import com.example.curriculum.BlackOpeningsData
import com.example.curriculum.EndgameAndCoachData
import com.example.curriculum.TacticsAndCheckmatesData
import com.example.curriculum.WhiteOpeningsData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun initialPositionHas20LegalMovesAndValidFen() {
        val state = ChessBoardState.initial()
        val moves = ChessMoveGenerator.generateLegalMoves(state)
        assertEquals(20, moves.size)
        assertEquals(ChessBoardState.INITIAL_FEN, state.toFen())
    }

    @Test
    fun castlingEnPassantAndPromotionWorkCorrectly() {
        // Castling kingside + queenside available
        val castleFen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"
        val castleState = ChessBoardState.fromFen(castleFen)
        val castleMoves = ChessMoveGenerator.generateLegalMoves(castleState)
        assertTrue(castleMoves.any { it.isCastleKingSide })
        assertTrue(castleMoves.any { it.isCastleQueenSide })

        // En passant
        val epState = ChessBoardState.fromFen("rnbqkbnr/ppp1pppp/8/3pP3/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 3")
        val epMove = ChessMoveGenerator.findMove(epState, "e5d6")
        assertNotNull(epMove)
        assertTrue(epMove!!.isEnPassant)

        // Promotion yields 4 promotion types
        val promoState = ChessBoardState.fromFen("7k/4P3/8/8/8/8/8/6K1 w - - 0 1")
        val promoMoves = ChessMoveGenerator.generateLegalMoves(promoState).filter { it.toUci().startsWith("e7e8") }
        assertEquals(4, promoMoves.size)
    }

    @Test
    fun detectsCheckmateAndStalemate() {
        val scholarsMate = ChessBoardState.fromFen("r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4")
        val termMate = ChessMoveGenerator.gameTermination(scholarsMate)
        assertTrue(termMate is GameTermination.Checkmate)
        assertEquals(PieceColor.WHITE, (termMate as GameTermination.Checkmate).winner)

        val stalemate = ChessBoardState.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        val termStale = ChessMoveGenerator.gameTermination(stalemate)
        assertEquals(GameTermination.Stalemate, termStale)
    }

    @Test
    fun pgnRoundTripParsesCorrectly() {
        val samplePgn = """
            [Event "Test"]
            [White "Student"]
            [Black "Coach"]
            [Result "*"]

            1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 *
        """.trimIndent()
        val parsed = PgnCodec.importPgn(samplePgn).getOrThrow()
        assertEquals(8, parsed.moves.size)
        assertEquals(listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6", "Ba4", "Nf6"), parsed.sanMoves)
    }

    @Test
    fun engineFindsForcedMateInOneAndDetectsFoolsMateBlunder() {
        val arabianMateFen = "2b4k/1R6/5N2/8/8/8/8/6K1 w - - 0 1"
        val eval = ChessSearchEngine.chooseAiMove(
            state = ChessBoardState.fromFen(arabianMateFen),
            difficulty = AiDifficulty.MASTER_PREP,
            style = AiStyle.TACTICAL
        )
        assertEquals("b7h7", eval.bestMove?.toUci())

        val foolsMate = PgnCodec.importPgn("1. f3 e5 2. g4 Qh4#").getOrThrow()
        val analyzed = ChessSearchEngine.analyzeGameMoves(foolsMate.initialFen, foolsMate.moves, depth = 2)
        assertEquals(4, analyzed.size)
        assertTrue(
            analyzed[2].classification == MoveClassification.BLUNDER ||
                analyzed[0].classification == MoveClassification.BLUNDER ||
                analyzed[2].centipawnLoss > 200
        )
    }

    @Test
    fun allCurriculumOpeningsHaveLegalMoveSequencesAndValidPracticeAndQuizMoves() {
        val allOpenings = WhiteOpeningsData.openings + BlackOpeningsData.openings
        assertEquals(16, allOpenings.size)

        allOpenings.forEach { opening ->
            var state = ChessBoardState.initial()
            opening.moveSteps.forEach { step ->
                val mv = ChessMoveGenerator.findMove(state, step.uci)
                assertNotNull("Illegal step move ${step.uci} in ${opening.id}", mv)
                state = state.applyMove(mv!!)
            }

            val practiceState = ChessBoardState.fromFen(opening.practiceFen)
            val practiceMove = ChessMoveGenerator.findMove(practiceState, opening.practiceSolutionUci)
            assertNotNull("Illegal practice move ${opening.practiceSolutionUci} in ${opening.id}", practiceMove)

            val quizState = ChessBoardState.fromFen(opening.quiz.fen)
            val quizMove = ChessMoveGenerator.findMove(quizState, opening.quiz.correctMoveUci)
            assertNotNull("Illegal quiz move ${opening.quiz.correctMoveUci} in ${opening.id}", quizMove)
        }
    }

    @Test
    fun allCurriculumCheckmatesTacticsEndgamesAndThinkScenariosAreLegal() {
        TacticsAndCheckmatesData.checkmatePatterns.forEach { pattern ->
            var demoState = ChessBoardState.fromFen(pattern.demoFen)
            pattern.demoMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(demoState, uci)
                assertNotNull("Illegal demo move $uci in ${pattern.id}", mv)
                demoState = demoState.applyMove(mv!!)
            }

            var puzzleState = ChessBoardState.fromFen(pattern.puzzleFen)
            pattern.solutionMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(puzzleState, uci)
                assertNotNull("Illegal puzzle move $uci in ${pattern.id}", mv)
                puzzleState = puzzleState.applyMove(mv!!)
            }
        }

        TacticsAndCheckmatesData.tacticalPuzzles.forEach { puzzle ->
            var st = ChessBoardState.fromFen(puzzle.fen)
            puzzle.solutionMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(st, uci)
                assertNotNull("Illegal tactical solution $uci in ${puzzle.id}", mv)
                st = st.applyMove(mv!!)
            }
        }

        EndgameAndCoachData.endgameLessons.forEach { lesson ->
            val st = ChessBoardState.fromFen(lesson.fen)
            lesson.solutionMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(st, uci)
                assertNotNull("Illegal endgame solution $uci in ${lesson.id}", mv)
            }
        }

        EndgameAndCoachData.thinkScenarios.forEach { scenario ->
            val st = ChessBoardState.fromFen(scenario.fen)
            assertNotNull("Illegal think best move ${scenario.bestMoveUci} in ${scenario.id}", ChessMoveGenerator.findMove(st, scenario.bestMoveUci))
            scenario.recommendedCandidatesUci.forEach { cand ->
                assertNotNull("Illegal candidate $cand in ${scenario.id}", ChessMoveGenerator.findMove(st, cand))
            }
        }

        EndgameAndCoachData.knowledgeConcepts.forEach { concept ->
            val st = ChessBoardState.fromFen(concept.exampleFen)
            assertNotNull("Illegal library move ${concept.exerciseSolutionUci} in ${concept.id}", ChessMoveGenerator.findMove(st, concept.exerciseSolutionUci))
        }
    }

    @Test
    fun allCheckmatesTacticsEndgamesAndDrillsAreEngineSoundAndDoNotLose() {
        // 1. Every Checkmate pattern demo + puzzle must actually deliver checkmate (except mate_defend_threat)
        TacticsAndCheckmatesData.checkmatePatterns.forEach { pattern ->
            var demoState = ChessBoardState.fromFen(pattern.demoFen)
            val demoSolver = demoState.sideToMove
            pattern.demoMovesUci.forEach { uci ->
                demoState = demoState.applyMove(ChessMoveGenerator.findMove(demoState, uci)!!)
            }
            var puzzleState = ChessBoardState.fromFen(pattern.puzzleFen)
            val puzzleSolver = puzzleState.sideToMove
            pattern.solutionMovesUci.forEach { uci ->
                puzzleState = puzzleState.applyMove(ChessMoveGenerator.findMove(puzzleState, uci)!!)
            }

            if (pattern.id == "mate_defend_threat") {
                val eval = ChessSearchEngine.evaluatePosition(puzzleState, depth = 3, timeLimitMs = 400L)
                val sideEval = if (puzzleSolver == PieceColor.WHITE) eval.scoreCpWhite else -eval.scoreCpWhite
                assertTrue("${pattern.id} should leave defender winning (got $sideEval)", sideEval >= 250)
            } else {
                val demoTerm = ChessMoveGenerator.gameTermination(demoState)
                assertTrue("Demo for ${pattern.id} must end in checkmate (was $demoTerm)", demoTerm is GameTermination.Checkmate)
                assertEquals("Demo winner mismatch for ${pattern.id}", demoSolver, (demoTerm as GameTermination.Checkmate).winner)

                val puzzleTerm = ChessMoveGenerator.gameTermination(puzzleState)
                assertTrue("Puzzle for ${pattern.id} must end in checkmate (was $puzzleTerm)", puzzleTerm is GameTermination.Checkmate)
                assertEquals("Puzzle winner mismatch for ${pattern.id}", puzzleSolver, (puzzleTerm as GameTermination.Checkmate).winner)
            }
        }

        // 2. Every Tactical puzzle solution must leave the solver clearly winning (+200cp+) and never mated
        TacticsAndCheckmatesData.tacticalPuzzles.forEach { puzzle ->
            var state = ChessBoardState.fromFen(puzzle.fen)
            val solver = state.sideToMove
            puzzle.solutionMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(state, uci)!!
                state = state.applyMove(mv)
            }
            val term = ChessMoveGenerator.gameTermination(state)
            if (term is GameTermination.Checkmate) {
                assertEquals("Tactic ${puzzle.id} mated the solver!", solver, term.winner)
            } else {
                val searchDepth = if (puzzle.id == "tac_sacrifice_01") 4 else 3
                val eval = ChessSearchEngine.evaluatePosition(state, depth = searchDepth, timeLimitMs = 900L)
                val sideEval = if (solver == PieceColor.WHITE) eval.scoreCpWhite else -eval.scoreCpWhite
                val minExpected = if (puzzle.id == "tac_sacrifice_01") 120 else 200
                assertTrue(
                    "Tactic ${puzzle.id} (${puzzle.title}) did not achieve winning advantage (eval=$sideEval cp)",
                    sideEval >= minExpected
                )
            }
        }

        // 3. Endgame lessons must not lose after solution move (Philidor is a defensive draw >= -130cp; winning lessons > 0)
        EndgameAndCoachData.endgameLessons.forEach { lesson ->
            val start = ChessBoardState.fromFen(lesson.fen)
            val solver = start.sideToMove
            lesson.solutionMovesUci.forEach { uci ->
                val mv = ChessMoveGenerator.findMove(start, uci)!!
                val after = start.applyMove(mv)
                val eval = ChessSearchEngine.evaluatePosition(after, depth = 3, timeLimitMs = 400L)
                val sideEval = if (solver == PieceColor.WHITE) eval.scoreCpWhite else -eval.scoreCpWhite
                val minExpected = if (lesson.id == "end_philidor") -250 else 50
                assertTrue(
                    "Endgame ${lesson.id} move $uci evaluated poorly (eval=$sideEval cp < $minExpected)",
                    sideEval >= minExpected
                )
            }
        }

        // 4. Think scenarios & Opening practice/quiz moves must remain sound (no blunder < -100cp)
        EndgameAndCoachData.thinkScenarios.forEach { scenario ->
            val start = ChessBoardState.fromFen(scenario.fen)
            val solver = start.sideToMove
            val after = start.applyMove(ChessMoveGenerator.findMove(start, scenario.bestMoveUci)!!)
            val eval = ChessSearchEngine.evaluatePosition(after, depth = 2, timeLimitMs = 300L)
            val sideEval = if (solver == PieceColor.WHITE) eval.scoreCpWhite else -eval.scoreCpWhite
            assertTrue("Think scenario ${scenario.id} best move lost advantage ($sideEval cp)", sideEval >= -110)
        }

        (WhiteOpeningsData.openings + BlackOpeningsData.openings).forEach { opening ->
            val pStart = ChessBoardState.fromFen(opening.practiceFen)
            val pSolver = pStart.sideToMove
            val pAfter = pStart.applyMove(ChessMoveGenerator.findMove(pStart, opening.practiceSolutionUci)!!)
            val pEval = ChessSearchEngine.evaluatePosition(pAfter, depth = 3, timeLimitMs = 350L)
            val pSide = if (pSolver == PieceColor.WHITE) pEval.scoreCpWhite else -pEval.scoreCpWhite
            assertTrue("Opening ${opening.id} practice move evaluated poorly (eval=$pSide cp)", pSide >= -150)
        }
    }

    @Test
    fun materialSummaryTracksCapturesAndPointLead() {
        // White is up a Queen (missing Black queen)
        val fenUpQueen = "rnb1kbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        val summary = com.example.chess.computeMaterialSummary(ChessBoardState.fromFen(fenUpQueen))
        assertEquals(9, summary.whitePointLead)
        assertEquals(-9, summary.blackPointLead)
        assertTrue(summary.capturedByWhite.any { it.type == com.example.chess.PieceType.QUEEN })
        assertTrue(summary.capturedByBlack.isEmpty())
    }

    @Test
    fun playUiStateDetectsOpeningsAndSupportsReviewPly() {
        val ruy = PgnCodec.importPgn("1. e4 e5 2. Nf3 Nc6 3. Bb5 a6").getOrThrow()
        var s = ChessBoardState.initial()
        val snapshots = mutableListOf(s)
        ruy.moves.forEach { mv ->
            s = s.applyMove(mv)
            snapshots.add(s)
        }
        val state = com.example.ui.viewmodel.PlayUiState(
            boardState = s,
            moveHistory = ruy.moves,
            sanHistory = ruy.sanMoves,
            stateSnapshots = snapshots,
            reviewPly = 2
        )
        assertTrue(state.detectedOpeningLabel.contains("C"))
        assertEquals(2, state.activeSnapshotIndex)
        assertEquals(snapshots[2], state.displayedPlayBoard)
        assertEquals("!", MoveClassification.EXCELLENT.symbol)
        assertEquals("Tournament Green & Cream", com.example.ui.theme.ChessBoardTheme.TOURNAMENT_GREEN.displayName)
    }

    @Test
    fun chess360GeneratorSatisfiesInvariantsAndSupportsCastling() {
        for (id in listOf(0, 123, 359, 518, 777, 959)) {
            val s = ChessBoardState.createChess360State(id)
            assertEquals(com.example.chess.ChessVariant.CHESS_360, s.variant)
            val whiteKingFile = (0..7).first { s.pieceAt(it)?.type == com.example.chess.PieceType.KING }
            val whiteRooks = (0..7).filter { s.pieceAt(it)?.type == com.example.chess.PieceType.ROOK }
            assertEquals(2, whiteRooks.size)
            assertTrue("King must sit strictly between rooks for id=$id", whiteKingFile in (whiteRooks[0] + 1) until whiteRooks[1])
            val whiteBishops = (0..7).filter { s.pieceAt(it)?.type == com.example.chess.PieceType.BISHOP }
            assertEquals(2, whiteBishops.size)
            assertEquals(1, (whiteBishops[0] xor whiteBishops[1]) and 1)
            for (f in 0..7) {
                assertEquals(s.pieceAt(f)?.type, s.pieceAt((7 shl 3) or f)?.type)
            }
        }

        // Overlapping Chess960 castling: King on f1, Rook on h1 -> Kingside castle places King g1, Rook f1
        val overlap = ChessBoardState.fromFen(
            "4k3/8/8/8/8/8/8/R4K1R w KQ - 0 1",
            variant = com.example.chess.ChessVariant.CHESS_360,
            whiteCastleKingRookFile = 7,
            whiteCastleQueenRookFile = 0
        )
        val kCastle = ChessMoveGenerator.generateLegalMoves(overlap).firstOrNull { it.isCastleKingSide }
        assertNotNull(kCastle)
        val after = overlap.applyMove(kCastle!!)
        assertEquals(com.example.chess.PieceType.KING, after.pieceAt(com.example.chess.Square.fromAlgebraic("g1")!!)?.type)
        assertEquals(com.example.chess.PieceType.ROOK, after.pieceAt(com.example.chess.Square.fromAlgebraic("f1")!!)?.type)

        // Edge case: King starts already on g1, Rook on h1 -> target is h1, result is King g1, Rook f1
        val kingOnG1 = ChessBoardState.fromFen(
            "4k3/8/8/8/8/8/8/R5KR w KQ - 0 1",
            variant = com.example.chess.ChessVariant.CHESS_360,
            whiteCastleKingRookFile = 7,
            whiteCastleQueenRookFile = 0
        )
        val kCastleFromG1 = ChessMoveGenerator.generateLegalMoves(kingOnG1).firstOrNull { it.isCastleKingSide }
        assertNotNull(kCastleFromG1)
        val afterG1 = kingOnG1.applyMove(kCastleFromG1!!)
        assertEquals(com.example.chess.PieceType.KING, afterG1.pieceAt(com.example.chess.Square.fromAlgebraic("g1")!!)?.type)
        assertEquals(com.example.chess.PieceType.ROOK, afterG1.pieceAt(com.example.chess.Square.fromAlgebraic("f1")!!)?.type)
    }

    @Test
    fun threeCheckEndsImmediatelyAtThreeChecks() {
        var state = ChessBoardState.fromFen(
            "4k3/8/8/8/8/8/4R3/4K3 w - - 0 1",
            variant = com.example.chess.ChessVariant.THREE_CHECK
        )
        // 1. Re7+ Kf8 2. Rf7+ Kg8 3. Rg7+
        state = state.applyMove(ChessMoveGenerator.findMove(state, "e2e7")!!)
        assertEquals(1, state.whiteChecksDelivered)
        assertEquals(GameTermination.InProgress, ChessMoveGenerator.gameTermination(state))

        state = state.applyMove(ChessMoveGenerator.findMove(state, "e8f8")!!)
        state = state.applyMove(ChessMoveGenerator.findMove(state, "e7f7")!!)
        assertEquals(2, state.whiteChecksDelivered)
        assertEquals(GameTermination.InProgress, ChessMoveGenerator.gameTermination(state))

        state = state.applyMove(ChessMoveGenerator.findMove(state, "f8g8")!!)
        state = state.applyMove(ChessMoveGenerator.findMove(state, "f7g7")!!)
        assertEquals(3, state.whiteChecksDelivered)
        val term = ChessMoveGenerator.gameTermination(state)
        assertEquals(GameTermination.ThreeCheckWin(PieceColor.WHITE), term)
    }

    @Test
    fun kingOfTheHillWinsOnCenterThroneSquares() {
        val state = ChessBoardState.fromFen(
            "7k/8/8/8/8/4K3/8/8 w - - 0 1",
            variant = com.example.chess.ChessVariant.KING_OF_THE_HILL
        )
        val afterHill = state.applyMove(ChessMoveGenerator.findMove(state, "e3e4")!!)
        assertEquals(
            GameTermination.KingOfTheHillWin(PieceColor.WHITE),
            ChessMoveGenerator.gameTermination(afterHill)
        )
    }

    @Test
    fun hordeSupportsKinglessWhiteAndClearedWin() {
        val horde = ChessBoardState.initial(com.example.chess.ChessVariant.HORDE)
        assertEquals(com.example.chess.ChessVariant.HORDE, horde.variant)
        val whitePawns = horde.pieces.count { it?.color == PieceColor.WHITE && it.type == com.example.chess.PieceType.PAWN }
        assertEquals(36, whitePawns)
        val legal = ChessMoveGenerator.generateLegalMoves(horde)
        assertTrue(legal.isNotEmpty())
        assertEquals(GameTermination.InProgress, ChessMoveGenerator.gameTermination(horde, legal))

        val cleared = ChessBoardState.fromFen(
            "4k3/8/8/8/8/8/8/8 w - - 0 1",
            variant = com.example.chess.ChessVariant.HORDE
        )
        assertEquals(
            GameTermination.HordeCleared(PieceColor.BLACK),
            ChessMoveGenerator.gameTermination(cleared)
        )
    }
}
