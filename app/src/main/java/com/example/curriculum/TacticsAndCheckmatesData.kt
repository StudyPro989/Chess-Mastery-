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
            puzzleFen = "2rq2k1/5ppp/8/8/8/3Q3P/5PP1/3R2K1 w - - 0 1",
            puzzlePrompt = "Mate in 2: Black's queen and rook guard the back rank. Lead with your queen to break through!",
            solutionMovesUci = listOf("d3d8", "c8d8", "d1d8"),
            solutionExplanation = "1. Qxd8+! forces 1...Rxd8, eliminating the defenders so 2. Rxd8# delivers clean back-rank checkmate.",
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
            fen = "4k1q1/pp3p1p/8/3N4/8/8/PP3P1P/3RK3 w - - 0 1",
            prompt = "Find the forcing knight jump that attacks Black's king and queen simultaneously.",
            solutionMovesUci = listOf("d5f6"),
            hints = listOf(
                "Look for a square that attacks both e8 (king) and g8 (queen) with no pawns guarding it.",
                "Jump to f6 with check!"
            ),
            explanation = "1. Nf6+! forks the Black king on e8 and the queen on g8, winning the queen and leaving White up a full rook and knight."
        ),
        TacticalPuzzleEntry(
            id = "tac_fork_02",
            title = "Knight Family Fork on c7",
            theme = "Fork",
            difficulty = 2,
            ratingEstimate = 1220,
            fen = "r3k3/pp3ppp/8/3N4/8/8/PPP2PPP/4K2R w - - 0 1",
            prompt = "White's knight on d5 eyes a critical square that forks the king and rook.",
            solutionMovesUci = listOf("d5c7", "e8d7", "c7a8"),
            hints = listOf(
                "Check all squares within a knight's reach of e8 and a8.",
                "Jumping to c7 gives check to the king on e8 while attacking the a8 rook."
            ),
            explanation = "1. Nc7+! forks the king on e8 and the rook on a8; after 1...Kd7 2. Nxa8 White wins a full rook cleanly."
        ),
        TacticalPuzzleEntry(
            id = "tac_pin_01",
            title = "Absolute Pin Along the Diagonal",
            theme = "Pin",
            difficulty = 2,
            ratingEstimate = 1260,
            fen = "4k3/p2q1ppp/8/1P6/8/5B2/P4PPP/4K2R w - - 0 1",
            prompt = "Black's queen on d7 sits directly in front of the king on e8, and your b5 pawn guards c6. Pin the queen!",
            solutionMovesUci = listOf("f3c6"),
            hints = listOf(
                "Look at the diagonal alignment between d7 (Queen) and e8 (King).",
                "Move your light-squared bishop to c6, protected by the b5 pawn, to pin the queen to the king."
            ),
            explanation = "1. Bc6! is protected by b5 and pins Black's queen to the king on e8, winning the queen for a bishop."
        ),
        TacticalPuzzleEntry(
            id = "tac_skewer_01",
            title = "Diagonal Skewer Through the King",
            theme = "Skewer",
            difficulty = 2,
            ratingEstimate = 1280,
            fen = "6q1/pp5p/4k3/8/8/8/P5PP/4KB2 w - - 0 1",
            prompt = "Black's king and queen are aligned on a light diagonal. Force the king to step aside!",
            solutionMovesUci = listOf("f1c4"),
            hints = listOf(
                "Look at the a2-g8 diagonal containing Black's king (e6) and queen (g8).",
                "Swing your light-squared bishop to c4 with check!"
            ),
            explanation = "1. Bc4+! skewers the king on e6 to the queen on g8. Once the king moves out of check, White captures the queen and wins easily."
        ),
        TacticalPuzzleEntry(
            id = "tac_discovered_01",
            title = "Discovered Attack on the Queen",
            theme = "Discovered Attack",
            difficulty = 3,
            ratingEstimate = 1380,
            fen = "8/6pp/2k5/3q4/8/3N4/6PP/3RK3 w - - 0 1",
            prompt = "Your rook on d1 aims through your knight toward Black's queen on d5. Unleash a discovered attack with check!",
            solutionMovesUci = listOf("d3b4"),
            hints = listOf(
                "Moving the d3 knight uncovers the d1 rook onto Black's queen.",
                "Find the knight square that gives check to the king on c6!"
            ),
            explanation = "1. Nb4+! delivers check while the d1 rook attacks the Black queen on d5—leaving White a full rook ahead after capturing the queen."
        ),
        TacticalPuzzleEntry(
            id = "tac_double_01",
            title = "Queen Double Attack",
            theme = "Double Attack",
            difficulty = 2,
            ratingEstimate = 1240,
            fen = "r3k3/p1p1bppp/8/8/8/8/PPQ2PPP/4K3 w - - 0 1",
            prompt = "Black's king sits uncastled on e8 and the a8 rook is undefended. Strike both targets at once!",
            solutionMovesUci = listOf("c2c6"),
            hints = listOf(
                "Look along the c-file for a square that checks e8 diagonally while hitting a8.",
                "Move your queen to c6 with check!"
            ),
            explanation = "1. Qc6+! forks the king on e8 and the undefended rook on a8 simultaneously, winning a clean rook."
        ),
        TacticalPuzzleEntry(
            id = "tac_deflection_01",
            title = "Deflect the Back-Rank Defender",
            theme = "Deflection",
            difficulty = 3,
            ratingEstimate = 1440,
            fen = "3r2k1/p4ppp/3q4/8/4Q3/7P/P4PP1/3R2K1 w - - 0 1",
            prompt = "Black's d8 rook is overloaded—defending both the d6 queen and the e8 back-rank mate square. Strike d6!",
            solutionMovesUci = listOf("d1d6"),
            hints = listOf(
                "Black's rook on d8 cannot both recapture on d6 and guard e8.",
                "Play 1. Rxd6!—if 1...Rxd6, 2. Qe8# is checkmate!"
            ),
            explanation = "1. Rxd6! wins Black's queen by deflection: 1...Rxd6 allows immediate 2. Qe8# back-rank checkmate!"
        ),
        TacticalPuzzleEntry(
            id = "tac_attraction_01",
            title = "Attraction Sacrifice to Fork",
            theme = "Attraction",
            difficulty = 4,
            ratingEstimate = 1520,
            fen = "3rkn2/3ppp1p/7q/8/8/6N1/5PPP/3QR1K1 w - - 0 1",
            prompt = "Black's queen sits on h6 while the king rests on e8. Use an attraction sacrifice to lure the king onto a fork square!",
            solutionMovesUci = listOf("e1e7", "e8e7", "g3f5"),
            hints = listOf(
                "Look for a way to pull Black's king onto e7 where a knight fork awaits.",
                "Sacrifice the rook with 1. Rxe7+ to force 1...Kxe7, then fork king and queen!"
            ),
            explanation = "1. Rxe7+! attracts the king onto e7 (the only legal reply), walking straight into 2. Nf5+ winning the queen and leaving White up a queen for a rook."
        ),
        TacticalPuzzleEntry(
            id = "tac_removing_defender_01",
            title = "Remove the Defender",
            theme = "Removing the Defender",
            difficulty = 3,
            ratingEstimate = 1410,
            fen = "3r2k1/5npp/8/8/2B5/7P/5PP1/3R2K1 w - - 0 1",
            prompt = "You want to capture Black's d8 rook, but the knight on f7 guards it. Eliminate the defender with tempo and take the rook!",
            solutionMovesUci = listOf("c4f7", "g8f7", "d1d8"),
            hints = listOf(
                "Black's f7 knight defends d8.",
                "Eliminate the defender on f7 with check, then capture the d8 rook!"
            ),
            explanation = "1. Bxf7+! removes the f7 defender with check; after 1...Kxf7 2. Rxd8 White wins a full rook cleanly."
        ),
        TacticalPuzzleEntry(
            id = "tac_zwischenzug_01",
            title = "Zwischenzug (In-Between Check)",
            theme = "Zwischenzug",
            difficulty = 4,
            ratingEstimate = 1560,
            fen = "3r2k1/5ppp/8/8/8/1Q5P/4RPK1/3q4 w - - 0 1",
            prompt = "Capturing 1. Qxd1 immediately allows 1...Rxd1 and an equal endgame. Insert a forcing in-between check first!",
            solutionMovesUci = listOf("e2e8", "d8e8", "b3d1"),
            hints = listOf(
                "Recapturing 1. Qxd1 immediately allows 1...Rxd1 with equality.",
                "Insert a forcing in-between check (Zwischenzug) with your rook on e8 before taking the queen!"
            ),
            explanation = "1. Re8+! (Zwischenzug) forces 1...Rxe8, deflecting Black's rook off the d-file so 2. Qxd1 leaves White with a winning Queen vs Rook advantage."
        ),
        TacticalPuzzleEntry(
            id = "tac_sacrifice_01",
            title = "Greek Gift Sacrifice (Bxh7+)",
            theme = "Sacrifices",
            difficulty = 3,
            ratingEstimate = 1460,
            fen = "r1b2rk1/ppq2ppp/2nbp3/3p4/3P4/3BPN2/PPPN1PPP/R1BQ1RK1 w - - 0 8",
            prompt = "Black castled with no knight able to reach f6 or defend g5. Launch the classic Greek Gift sacrifice and follow up with Ng5+!",
            solutionMovesUci = listOf("d3h7", "g8h7", "f3g5"),
            hints = listOf(
                "Black has no defender guarding h7 or able to reach f6, and g5 is unguarded.",
                "Strike h7 with your light-squared bishop, then jump Nf3-g5+!"
            ),
            explanation = "1. Bxh7+! Kxh7 2. Ng5+! launches an unstoppable Greek Gift attack—without ...Nf6 available, Black cannot defend h7 against Qh5."
        ),
        TacticalPuzzleEntry(
            id = "tac_special_underpromo_01",
            title = "Knight Underpromotion Fork",
            theme = "Underpromotion",
            difficulty = 4,
            ratingEstimate = 1620,
            fen = "8/5Ppk/4q2p/8/8/8/6PP/7K w - - 0 1",
            prompt = "Special Tactic: Promoting to a Queen allows 1...Qe1#! Find the only promotion that stops mate and wins Black's queen.",
            solutionMovesUci = listOf("f7f8n"),
            hints = listOf(
                "Check all four promotion choices on f8—which piece checks h7 and forks e6 at the same time?",
                "Underpromote f7-f8=N+! A Knight checks the king on h7 and forks the queen on e6."
            ),
            explanation = "1. f8=N+! Promoting to a Queen or Rook walks into 1...Qe1#. Only a Knight underpromotion delivers check on h7 while forking the queen on e6!"
        ),
        TacticalPuzzleEntry(
            id = "tac_special_black_01",
            title = "Black Counter-Strike Fork",
            theme = "Counterattack",
            difficulty = 3,
            ratingEstimate = 1480,
            fen = "4r1k1/pp3ppp/8/8/3n4/8/PP2QPPP/2R3K1 b - - 0 1",
            prompt = "Black to Move: Capturing 1...Rxe2?? loses to 2. Rc8+ back-rank mate! Spot Black's lethal counter-fork.",
            solutionMovesUci = listOf("d4e2"),
            hints = listOf(
                "Avoid lifting your rook off the 8th rank while White's rook eyes c8.",
                "Capture White's queen with your knight (1...Nxe2+) to give check and fork the c1 rook!"
            ),
            explanation = "1...Nxe2+! wins the White queen with check while forking the rook on c1—keeping your e8 rook home to guard the back rank."
        ),
        TacticalPuzzleEntry(
            id = "tac_special_breakthrough_01",
            title = "Three-Pawn Breakthrough",
            theme = "Breakthrough",
            difficulty = 3,
            ratingEstimate = 1510,
            fen = "7k/ppp5/8/PPP5/8/8/8/7K w - - 0 1",
            prompt = "Special Endgame Tactic: Three pawns face three pawns with both kings far away. Break through all the way to the 6th rank!",
            solutionMovesUci = listOf("b5b6", "c7b6", "a5a6", "b7a6", "c5c6"),
            hints = listOf(
                "Pushing a6 or c6 first lets Black block with ...b6. Strike the center pawn first!",
                "Play 1. b6! cxb6 2. a6! bxa6 3. c6! so your c-pawn races straight to a Queen."
            ),
            explanation = "1. b6! cxb6 2. a6! bxa6 3. c6! breaks through completely—the c-pawn cannot be caught and promotes to a Queen."
        )
    )
}
