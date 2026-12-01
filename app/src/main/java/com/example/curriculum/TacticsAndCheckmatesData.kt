package com.example.curriculum

object TacticsAndCheckmatesData {

    val checkmatePatterns: List<CheckmatePatternEntry> = listOf(
        CheckmatePatternEntry(
            id = "mate_back_rank",
            name = "Back-Rank Mate",
            category = "Classic Pattern",
            demoFen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            demoMovesUci = listOf("d1d8"),
            ideaExplanation = "When a castled king is trapped behind its own unmoved f-, g-, and h-pawns, a rook or queen sliding onto the 8th rank delivers instant checkmate.",
            pieceRoles = listOf(
                "Rook / Queen: Delivers check along the entire 8th rank.",
                "Enemy Pawns (f7, g7, h7): Act as a wall trapping their own king."
            ),
            puzzleFen = "3r2k1/5ppp/8/8/8/8/1Q3PPP/3R2K1 w - - 0 1",
            puzzlePrompt = "Mate in 2: Black's d8 rook guards the back rank. Deflect the defender!",
            solutionMovesUci = listOf("b2b8", "d8b8", "d1d8"),
            solutionExplanation = "1. Qb8+! forces 1...Rxb8, overloading and deflecting the only back-rank defender so 2. Rd8# lands cleanly.",
            difficulty = 2
        ),
        CheckmatePatternEntry(
            id = "mate_scholars",
            name = "Scholar's Mate",
            category = "Classic Pattern",
            demoFen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            demoMovesUci = listOf("f3f7"),
            ideaExplanation = "Targets the f7 square—the weakest point in Black's starting camp because only the king defends it—using a Queen + Bishop battery.",
            pieceRoles = listOf(
                "Queen: Captures f7 with checkmate.",
                "Bishop on c4: Protects the queen on f7 so the king cannot capture."
            ),
            puzzleFen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            puzzlePrompt = "Mate in 1: Black developed 3...Nf6?? forgetting to guard f7.",
            solutionMovesUci = listOf("h5f7"),
            solutionExplanation = "4. Qxf7# delivers Scholar's Mate because the c4 bishop supports f7 and Black's king has zero escapes.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_anastasia",
            name = "Anastasia's Mate",
            category = "Classic Pattern",
            demoFen = "5r1k/4N1pp/8/8/8/7Q/5R2/6K1 w - - 0 1",
            demoMovesUci = listOf("h3h7", "h8h7", "f2h2"),
            ideaExplanation = "A knight on e7 seals the g8 and g6 escape squares while a queen sacrifice opens the h-file for the rook.",
            pieceRoles = listOf(
                "Knight on e7: Seals g8 and g6 escapes.",
                "Queen: Sacrifices on h7 to drag the king onto the open h-file.",
                "Rook: Swings to h2 to seal the h-file with checkmate."
            ),
            puzzleFen = "5r1k/4N1pp/8/8/8/7Q/5R2/6K1 w - - 0 1",
            puzzlePrompt = "Mate in 2: Execute Anastasia's classic queen sacrifice.",
            solutionMovesUci = listOf("h3h7", "h8h7", "f2h2"),
            solutionExplanation = "1. Qxh7+ Kxh7 2. Rh2#! Because Ne7 covers g8 and g6, the king is trapped on the h-file.",
            difficulty = 3
        ),
        CheckmatePatternEntry(
            id = "mate_arabian",
            name = "Arabian Mate",
            category = "Classic Pattern",
            demoFen = "2b4k/1R6/5N2/8/8/8/8/6K1 w - - 0 1",
            demoMovesUci = listOf("b7h7"),
            ideaExplanation = "One of the oldest recorded chess mates: a knight on f6 guards g8 and supports the rook as it mates on h7.",
            pieceRoles = listOf(
                "Knight on f6: Guards both the g8 escape square and the h7 mating square.",
                "Rook: Delivers checkmate on h7 next to the cornered king."
            ),
            puzzleFen = "2b4k/1R6/5N2/8/8/8/8/6K1 w - - 0 1",
            puzzlePrompt = "Mate in 1: Deliver the Arabian Mate in the corner.",
            solutionMovesUci = listOf("b7h7"),
            solutionExplanation = "1. Rh7# is checkmate! The knight on f6 defends h7 and covers g8, leaving the Black king completely boxed in.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_smothered",
            name = "Smothered Mate",
            category = "Classic Pattern",
            demoFen = "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1",
            demoMovesUci = listOf("e5f7"),
            ideaExplanation = "A knight delivers checkmate while the enemy king is completely suffocated ('smothered') by its own pieces.",
            pieceRoles = listOf(
                "Knight: Jumps to f7; cannot be captured or blocked.",
                "Enemy Rook & Pawns: Block every escape square around h8."
            ),
            puzzleFen = "5r1k/6pp/7N/8/8/1Q6/8/6K1 w - - 0 1",
            puzzlePrompt = "Mate in 2 (Philidor's Legacy): Force Black to smother their own king!",
            solutionMovesUci = listOf("b3g8", "f8g8", "h6f7"),
            solutionExplanation = "1. Qg8+! Rxg8 (king cannot take because Nh6 defends g8) 2. Nf7#! Classic Smothered Mate.",
            difficulty = 3
        ),
        CheckmatePatternEntry(
            id = "mate_boden",
            name = "Boden's Mate",
            category = "Classic Pattern",
            demoFen = "2kr4/pp1n1ppp/2p5/8/5B2/2Q5/PPP2PPP/4RBK1 w - - 0 1",
            demoMovesUci = listOf("c3c6", "b7c6", "f1a6"),
            ideaExplanation = "Two criss-crossing bishops slice diagonally across the queenside after a queen sacrifice clears the b7 pawn.",
            pieceRoles = listOf(
                "Queen: Sacrifices on c6 to remove the b7 pawn blocking a6.",
                "Bishop on f4: Cuts off b8 and c7.",
                "Bishop on f1: Delivers checkmate from a6."
            ),
            puzzleFen = "2kr4/pp1n1ppp/2p5/8/5B2/2Q5/PPP2PPP/4RBK1 w - - 0 1",
            puzzlePrompt = "Mate in 2: Clear the diagonal for Boden's criss-crossing bishops.",
            solutionMovesUci = listOf("c3c6", "b7c6", "f1a6"),
            solutionExplanation = "1. Qxc6+ bxc6 2. Ba6#! The two bishops lock down every square around c8.",
            difficulty = 4
        ),
        CheckmatePatternEntry(
            id = "mate_epaulette",
            name = "Epaulette Mate",
            category = "Classic Pattern",
            demoFen = "3rkr2/8/8/8/8/8/4Q3/6K1 w - - 0 1",
            demoMovesUci = listOf("e2e6"),
            ideaExplanation = "Two friendly rooks stand on either side of the king like military epaulettes, preventing horizontal flight while a queen mates centrally.",
            pieceRoles = listOf(
                "Queen: Checks on e6 while covering d7, e7, and f7.",
                "Enemy Rooks (d8, f8): Block the king's side squares."
            ),
            puzzleFen = "3rkr2/8/8/8/8/8/4Q3/6K1 w - - 0 1",
            puzzlePrompt = "Mate in 1: Exploit Black's rooks trapping their own king on e8.",
            solutionMovesUci = listOf("e2e6"),
            solutionExplanation = "1. Qe6#! The queen takes away d7, e7, and f7 while Black's rooks block d8 and f8.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_two_rooks",
            name = "Two-Rook (Ladder) Mate",
            category = "Classic Pattern",
            demoFen = "4k3/1R6/8/R7/8/8/8/6K1 w - - 0 1",
            demoMovesUci = listOf("a5a8"),
            ideaExplanation = "Two rooks alternate ranks like rungs of a ladder, pushing the lone king to the edge and delivering mate.",
            pieceRoles = listOf(
                "Cutoff Rook (b7): Seals the 7th rank.",
                "Mating Rook (a5): Delivers checkmate along the 8th rank."
            ),
            puzzleFen = "5k2/2R5/8/8/1R6/8/8/6K1 w - - 0 1",
            puzzlePrompt = "Mate in 1: Finish the ladder technique cleanly.",
            solutionMovesUci = listOf("b4b8"),
            solutionExplanation = "1. Rb8#! The c7 rook keeps the king from stepping to the 7th rank while Rb8 finishes the back rank.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_queen_king",
            name = "Queen and King Mate",
            category = "Classic Pattern",
            demoFen = "4k3/8/4K3/8/8/8/2Q5/8 w - - 0 1",
            demoMovesUci = listOf("c2c8"),
            ideaExplanation = "Drive the enemy king to the edge, place your king in opposition (one square away across rank/file), and mate with the queen.",
            pieceRoles = listOf(
                "King on e6: Covers d7, e7, and f7.",
                "Queen: Checks along the 8th rank to seal mate."
            ),
            puzzleFen = "4k3/8/4K3/8/8/8/2Q5/8 w - - 0 1",
            puzzlePrompt = "Mate in 1: Use your king's opposition to deliver Queen & King checkmate.",
            solutionMovesUci = listOf("c2c8"),
            solutionExplanation = "1. Qc8#! Note that Qc7 would allow Kd8, whereas Qc8 sweeps the whole 8th rank while Ke6 guards the 7th.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_rook_king",
            name = "Rook and King Mate",
            category = "Classic Pattern",
            demoFen = "4k3/8/4K3/8/8/8/R7/8 w - - 0 1",
            demoMovesUci = listOf("a2a8"),
            ideaExplanation = "With your king directly opposing the enemy king on the edge, the rook sweeps the back rank for checkmate.",
            pieceRoles = listOf(
                "King: Holds direct opposition to cover all three 7th-rank escape squares.",
                "Rook: Delivers checkmate on the 8th rank."
            ),
            puzzleFen = "6k1/8/6K1/8/8/8/3R4/8 w - - 0 1",
            puzzlePrompt = "Mate in 1: Direct opposition is set—deliver the Rook & King mate.",
            solutionMovesUci = listOf("d2d8"),
            solutionExplanation = "1. Rd8#! Because White's king on g6 guards f7, g7, and h7, Rd8 is immediate checkmate.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_two_bishops",
            name = "Two-Bishop Mate",
            category = "Classic Pattern",
            demoFen = "7k/8/6K1/8/2B5/B7/8/8 w - - 0 1",
            demoMovesUci = listOf("a3b2"),
            ideaExplanation = "Two bishops working on adjacent diagonals corner the king alongside your own king.",
            pieceRoles = listOf(
                "King on g6: Guards h7 and g7.",
                "Light-squared Bishop (c4): Seals g8.",
                "Dark-squared Bishop: Mates along the a1-h8 diagonal."
            ),
            puzzleFen = "7k/8/6K1/8/2B5/B7/8/8 w - - 0 1",
            puzzlePrompt = "Mate in 1: Coordinate both bishops to seal the corner.",
            solutionMovesUci = listOf("a3b2"),
            solutionExplanation = "1. Bb2#! White's king controls h7/g7, Bc4 controls g8, and Bb2 delivers mate on the long diagonal.",
            difficulty = 2
        ),
        CheckmatePatternEntry(
            id = "mate_promotion",
            name = "King & Pawn Promotion Mate",
            category = "Classic Pattern",
            demoFen = "7k/5P2/6K1/8/8/8/8/8 w - - 0 1",
            demoMovesUci = listOf("f7f8q"),
            ideaExplanation = "An advanced passed pawn supported by the king promotes directly into a queen with immediate checkmate.",
            pieceRoles = listOf(
                "King on g6: Controls g7, h7, and shields the f7 pawn.",
                "Pawn on f7: Promotes to a queen on f8 with checkmate."
            ),
            puzzleFen = "7k/5P2/6K1/8/8/8/8/8 w - - 0 1",
            puzzlePrompt = "Mate in 1: Promote the pawn with immediate checkmate!",
            solutionMovesUci = listOf("f7f8q"),
            solutionExplanation = "1. f8=Q#! Promotion to a Queen (or Rook) seals the 8th rank while Kg6 covers the 7th rank.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_defend_threat",
            name = "Defend Against Back-Rank & Mate Threat",
            category = "Defend",
            demoFen = "6k1/5ppp/8/8/8/5N2/5PPP/4r1K1 w - - 0 1",
            demoMovesUci = listOf("f3e1"),
            ideaExplanation = "Spotting mating threats before launching your own attack saves lost games. Always scan checks, captures, and back-rank defenders first!",
            pieceRoles = listOf(
                "Defender Piece (Knight on f3): Eliminates the invading rook before it delivers mate."
            ),
            puzzleFen = "6k1/5ppp/8/8/8/5N2/5PPP/4r1K1 w - - 0 1",
            puzzlePrompt = "Identify & Defend: Black just invaded with ...Re1+ against your back rank. Spot the defending piece and eliminate the mating threat!",
            solutionMovesUci = listOf("f3e1"),
            solutionExplanation = "1. Nxe1! Eliminating the checking rook stops the back-rank mate and wins a full rook.",
            difficulty = 1
        ),
        CheckmatePatternEntry(
            id = "mate_in_3_forced",
            name = "Forced Mate in 3 (Triple Battery)",
            category = "Mate in 3",
            demoFen = "2rr2k1/5ppp/8/8/8/4Q3/4RPPP/4R1K1 w - - 0 1",
            demoMovesUci = listOf("e3e8", "d8e8", "e2e8", "c8e8", "e1e8"),
            ideaExplanation = "Line up a Queen + two Rooks battery on an open file to overwhelm multiple back-rank defenders through sequential forcing checks.",
            pieceRoles = listOf(
                "Queen: Leads the battery and sacrifices on e8 to eliminate the first defender.",
                "First Rook (e2): Captures next with check to eliminate the second defender.",
                "Second Rook (e1): Delivers final checkmate."
            ),
            puzzleFen = "2rr2k1/5ppp/8/8/8/4Q3/4RPPP/4R1K1 w - - 0 1",
            puzzlePrompt = "Mate in 3: Break through Black's double back-rank defenders with forcing checks!",
            solutionMovesUci = listOf("e3e8", "d8e8", "e2e8", "c8e8", "e1e8"),
            solutionExplanation = "1. Qe8+! Rxe8 2. Rxe8+ Rxe8 3. Rxe8#! Every move is a forced check until the final back-rank mate.",
            difficulty = 2
        )
    )

    val tacticalPuzzles: List<TacticalPuzzleEntry> = listOf(
        TacticalPuzzleEntry(
            id = "tac_fork_01",
            title = "Royal Knight Fork",
            theme = "Fork",
            difficulty = 1,
            ratingEstimate = 1050,
            fen = "4k1q1/8/8/3N4/8/8/8/4K3 w - - 0 1",
            prompt = "Find the forcing knight jump that attacks Black's king and queen simultaneously.",
            solutionMovesUci = listOf("d5f6"),
            hints = listOf(
                "Look for a square that attacks both e8 (king) and g8 (queen).",
                "Jump to f6 with check!"
            ),
            explanation = "1. Nf6+! forks the Black king on e8 and the queen on g8, winning the queen cleanly."
        ),
        TacticalPuzzleEntry(
            id = "tac_fork_02",
            title = "Knight Family Fork on c7",
            theme = "Fork",
            difficulty = 2,
            ratingEstimate = 1220,
            fen = "r3k3/pp3ppp/8/3N4/8/8/PPP2PPP/4K3 w - - 0 1",
            prompt = "White's knight on d5 eyes a critical square that forks the king and rook.",
            solutionMovesUci = listOf("d5c7"),
            hints = listOf(
                "Check all squares within a knight's reach of e8 and a8.",
                "Jumping to c7 gives check to the king on e8 while attacking the a8 rook."
            ),
            explanation = "1. Nc7+! forks the king on e8 and the rook on a8, winning the exchange or full rook cleanly."
        ),
        TacticalPuzzleEntry(
            id = "tac_pin_01",
            title = "Absolute Pin Along the Diagonal",
            theme = "Pin",
            difficulty = 2,
            ratingEstimate = 1260,
            fen = "4k3/3q4/8/8/8/5B2/8/4K3 w - - 0 1",
            prompt = "Black's queen on d7 sits directly in front of the king on e8. Find the diagonal pin that wins the queen!",
            solutionMovesUci = listOf("f3c6"),
            hints = listOf(
                "Look at the diagonal alignment between d7 (Queen) and e8 (King).",
                "Move your light-squared bishop to c6 to pin the queen to the king."
            ),
            explanation = "1. Bc6! pins Black's queen to the king on e8. Since the bishop is worth 3 and the queen 9, White wins the queen!"
        ),
        TacticalPuzzleEntry(
            id = "tac_skewer_01",
            title = "Diagonal Skewer Through the King",
            theme = "Skewer",
            difficulty = 2,
            ratingEstimate = 1280,
            fen = "6q1/8/4k3/8/8/8/8/4KB2 w - - 0 1",
            prompt = "Black's king and queen are aligned on a light diagonal. Force the king to step aside!",
            solutionMovesUci = listOf("f1c4"),
            hints = listOf(
                "Look at the a2-g8 diagonal containing Black's king (e6) and queen (g8).",
                "Swing your light-squared bishop to c4 with check!"
            ),
            explanation = "1. Bc4+! skewers the king on e6 to the queen on g8. Once the king moves out of check, White captures the queen."
        ),
        TacticalPuzzleEntry(
            id = "tac_discovered_01",
            title = "Discovered Attack on the Queen",
            theme = "Discovered Attack",
            difficulty = 3,
            ratingEstimate = 1380,
            fen = "8/8/2k5/3q4/8/3N4/8/3RK3 w - - 0 1",
            prompt = "Your rook on d1 aims through your knight toward Black's queen on d5. Unleash a discovered attack with check!",
            solutionMovesUci = listOf("d3b4"),
            hints = listOf(
                "Moving the d3 knight uncovers the d1 rook onto Black's queen.",
                "Find the knight square that gives check to the king on c6!"
            ),
            explanation = "1. Nb4+! delivers check while the d1 rook attacks the Black queen on d5—winning the queen on the next move."
        ),
        TacticalPuzzleEntry(
            id = "tac_double_01",
            title = "Queen Double Attack",
            theme = "Double Attack",
            difficulty = 2,
            ratingEstimate = 1240,
            fen = "r3k3/1pp2ppp/8/8/8/8/PP3PPP/3QK2R w - - 0 1",
            prompt = "Black's king sits uncastled on e8 and the a8 rook is undefended. Strike both targets at once!",
            solutionMovesUci = listOf("d1a4"),
            hints = listOf(
                "Look for an open diagonal to e8 combined with an open a-file.",
                "Move your queen to a4 with check!"
            ),
            explanation = "1. Qa4+! attacks both the king on e8 and the undefended rook on a8 simultaneously."
        ),
        TacticalPuzzleEntry(
            id = "tac_deflection_01",
            title = "Deflect the Back-Rank Defender",
            theme = "Deflection",
            difficulty = 3,
            ratingEstimate = 1440,
            fen = "3r2k1/5ppp/8/8/8/1Q6/5PPP/3R2K1 w - - 0 1",
            prompt = "Black's rook on d8 is the sole defender of the 8th rank. Deflect it away from its duty!",
            solutionMovesUci = listOf("b3b8"),
            hints = listOf(
                "Black's rook on d8 is the sole defender of the d8 square.",
                "Place your queen directly on b8 to force the rook off the d-file!"
            ),
            explanation = "1. Qb8! forces 1...Rxb8, deflecting the rook from d8 so 2. Rxd8# finishes the game."
        ),
        TacticalPuzzleEntry(
            id = "tac_attraction_01",
            title = "Attraction Sacrifice to Fork",
            theme = "Attraction",
            difficulty = 4,
            ratingEstimate = 1520,
            fen = "3rkr2/3ppp2/7q/8/8/6N1/8/4R1K1 w - - 0 1",
            prompt = "Black's queen sits on h6 while the king rests on e8. Use an attraction sacrifice to lure the king onto a fork square!",
            solutionMovesUci = listOf("e1e7", "e8e7", "g3f5"),
            hints = listOf(
                "Look for a way to pull Black's king onto e7 where a knight fork awaits.",
                "Sacrifice the rook with 1. Rxe7+ to force 1...Kxe7, then fork king and queen!"
            ),
            explanation = "1. Rxe7+! attracts the king onto e7 (the only legal reply), walking straight into 2. Nf5+ forking the king and h6 queen."
        ),
        TacticalPuzzleEntry(
            id = "tac_removing_defender_01",
            title = "Remove the Defender",
            theme = "Removing the Defender",
            difficulty = 3,
            ratingEstimate = 1410,
            fen = "3r2k1/5npp/8/8/2B5/7P/5PP1/3R2K1 w - - 0 1",
            prompt = "You would love to capture Black's d8 rook, but the knight on f7 guards it. Eliminate the defender with tempo!",
            solutionMovesUci = listOf("c4f7"),
            hints = listOf(
                "Black's f7 knight defends d8.",
                "Eliminate the defender on f7 with check!"
            ),
            explanation = "1. Bxf7+! removes the f7 knight defending d8 with check, winning the rook on the next move."
        ),
        TacticalPuzzleEntry(
            id = "tac_zwischenzug_01",
            title = "Zwischenzug (In-Between Check)",
            theme = "Zwischenzug",
            difficulty = 4,
            ratingEstimate = 1560,
            fen = "3r2k1/5ppp/8/8/8/5B1P/4RPK1/3q4 w - - 0 1",
            prompt = "Black just captured on d1! Instead of recapturing automatically, insert a forcing in-between check first.",
            solutionMovesUci = listOf("e2e8", "d8e8", "f3d1"),
            hints = listOf(
                "Recapturing 1. Bxd1 immediately allows 1...Rxd1, leaving Black ahead.",
                "Insert a forcing in-between check (Zwischenzug) with your rook before taking the queen!"
            ),
            explanation = "1. Re8+! (Zwischenzug) forces 1...Rxe8, pulling Black's rook off the d-file so 2. Bxd1 wins the queen cleanly."
        ),
        TacticalPuzzleEntry(
            id = "tac_sacrifice_01",
            title = "Greek Gift Sacrifice (Bxh7+)",
            theme = "Sacrifices",
            difficulty = 3,
            ratingEstimate = 1460,
            fen = "r1bq1rk1/pppn1ppp/4p3/3p4/3P4/3BPN2/PPPN1PPP/R1BQ1RK1 w - - 0 8",
            prompt = "Black castled without a knight on f6 to guard h7. Launch the classic Greek Gift sacrifice!",
            solutionMovesUci = listOf("d3h7"),
            hints = listOf(
                "Black has no defender on f6 guarding the h7 pawn.",
                "Strike h7 with your light-squared bishop!"
            ),
            explanation = "1. Bxh7+! initiates the classic Greek Gift sacrifice, exposing Black's king to Ng5+ and Qh5+."
        )
    )
}
