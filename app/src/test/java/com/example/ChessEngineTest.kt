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
}
