package com.example.curriculum

import com.example.chess.ChessBoardState

object EndgameAndCoachData {

    val endgameLessons: List<EndgameLessonEntry> = listOf(
        EndgameLessonEntry(
            id = "end_kp_opposition",
            title = "King & Pawn: Direct Opposition",
            category = "King & Pawn",
            fen = "4k3/8/4K3/4P3/8/8/8/8 w - - 0 1",
            conceptExplanation = "Direct opposition occurs when two kings face each other separated by a single square. The side NOT to move holds the opposition, forcing the other king to yield ground.",
            whyWinOrDraw = "White's king already stands in front of the pawn on the 6th rank. Stepping to d6 or f6 outflanks Black's king and escorts e6-e7-e8=Q cleanly.",
            exercisePrompt = "White to move. Keep your king in front of the pawn (step to d6) to outflank Black's king and guarantee promotion.",
            solutionMovesUci = listOf("e6d6", "e6f6"),
            hint = "Step diagonally forward with your king rather than pushing the pawn too early.",
            postMoveExplanation = "1. Kd6! (or Kf6!) threatens 2. e6 followed by 3. Kd7, escorting the pawn straight to promotion."
        ),
        EndgameLessonEntry(
            id = "end_kp_key_squares",
            title = "Key Squares & Pawn Breakthrough",
            category = "King & Pawn",
            fen = "8/8/4k3/8/4P3/4K3/8/8 w - - 0 1",
            conceptExplanation = "Every pawn on the 1st-4th rank has three 'key squares' two ranks ahead of it (d6, e6, f6 for an e4 pawn). Reaching any key square with your king guarantees a win.",
            whyWinOrDraw = "If White pushes 1. e5?? then 1...Kxe5 draws! Instead, White advances the king first toward f4/d4 to seize the opposition and reach the key squares.",
            exercisePrompt = "White to move. Advance your king ahead of the pawn toward the key squares (d6, e6, f6).",
            solutionMovesUci = listOf("e3f4", "e3d4"),
            hint = "Keep your king in front of the pawn—step to f4 (or d4) to seize the initiative.",
            postMoveExplanation = "1. Kf4! (or Kd4!) keeps the king ahead of the pawn and seizes the opposition toward the key squares."
        ),
        EndgameLessonEntry(
            id = "end_rule_of_square",
            title = "Rule of the Square & Passed Pawns",
            category = "Passed Pawns",
            fen = "8/8/8/8/P7/8/7k/4K3 w - - 0 1",
            conceptExplanation = "Draw an imaginary square from a passed pawn to its promotion rank (a4-a8-e8-e4). If the defending king can step inside that square on its turn, it catches the pawn; otherwise, the pawn promotes!",
            whyWinOrDraw = "Black's king on h2 is outside the a4-a8-e8-e4 square (even after a5, the square shrinks to a5-a8-d8-d5, and Black's king on h2 is 6 files away!).",
            exercisePrompt = "White to move. Shrink the square immediately so Black's king can never catch your passed pawn.",
            solutionMovesUci = listOf("a4a5"),
            hint = "Push the outside passed pawn right away!",
            postMoveExplanation = "1. a5! shrinks the square to a5-a8-d8-d5. Black's king on h2 can at best reach d6/e5 far too late, so the a-pawn queens."
        ),
        EndgameLessonEntry(
            id = "end_lucena",
            title = "Rook Endings: The Lucena Position (Building a Bridge)",
            category = "Rook Endings",
            fen = "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
            conceptExplanation = "The Lucena Position is the most essential winning rook endgame. Your pawn is on the 7th rank with your king in front of it, while the enemy rook threatens endless checks from behind.",
            whyWinOrDraw = "With Black's king forced away via 1. Rd1+ Ke7, White's king steps out to c7/b6 and uses the 4th-rank rook shield ('building a bridge') to stop checks and promote b7=Q.",
            exercisePrompt = "White to move in the Lucena Position. First drive the Black king away from the c-file with a rook check so your king can step out.",
            solutionMovesUci = listOf("c1d1"),
            hint = "Check the Black king on d8 to push it onto the e-file, clearing c7 for your king.",
            postMoveExplanation = "1. Rd1+! forces 1...Ke7. Next White steps 2. Kc7 and lifts the rook to the 4th rank (Rd4) to 'build a bridge' blocking all vertical checks!"
        ),
        EndgameLessonEntry(
            id = "end_philidor",
            title = "Rook Endings: The Philidor Defense (3rd Rank)",
            category = "Rook Endings",
            fen = "4k3/8/8/4P3/4K3/8/1r6/4R3 b - - 0 1",
            conceptExplanation = "When defending a rook endgame a pawn down (Philidor Position), place your rook on your 3rd rank (Black's 6th rank) to prevent the enemy king from ever crossing forward.",
            whyWinOrDraw = "Keeping the rook on the 6th rank freezes White's king. If White ever pushes e6 to break through, Black switches behind the king (1st rank) for a perpetual check draw.",
            exercisePrompt = "Black to move, defending a pawn down. Place your rook on the passive cutoff rank to stop White's king from advancing to d6 or f6.",
            solutionMovesUci = listOf("b2b6"),
            hint = "Move your rook to the 6th rank (your 3rd rank) so White's king cannot cross.",
            postMoveExplanation = "1...Rb6! establishes the Philidor 3rd-rank cutoff. Only when White pushes 2. e6 does Black switch to 2...Rb1! and check endlessly from behind."
        ),
        EndgameLessonEntry(
            id = "end_queen_vs_pawn",
            title = "Queen vs 7th-Rank Pawn",
            category = "Queen Endings",
            fen = "8/8/8/8/8/5K2/4p2Q/3k4 w - - 0 1",
            conceptExplanation = "In Queen vs 7th-rank Pawn endings, the winning technique is repeated checks that force the enemy king in front of its own pawn, giving your king a tempo to walk closer!",
            whyWinOrDraw = "Each time Black's king is forced onto e1 (blocking the e2 pawn), White gains one free step toward the pawn with Kf3-e3-d3 until the queen and king capture it.",
            exercisePrompt = "White to move. Deliver a forcing check that drives Black's king toward the pawn without allowing promotion.",
            solutionMovesUci = listOf("h2d6"),
            hint = "Check the Black king along the d-file (Qd6+) so stepping away loses the e2 pawn to Kxe2.",
            postMoveExplanation = "1. Qd6+ forces 1...Ke1 in front of the pawn (since Kc1/Kc2 drops the e2 pawn to Kxe2), letting White's king step closer."
        ),
        EndgameLessonEntry(
            id = "end_minor_piece",
            title = "Minor-Piece Ending: Good vs Bad Bishop",
            category = "Minor-Piece Endings",
            fen = "8/3b2k1/p3p1p1/3pP1P1/3P4/3B4/P4K2/8 w - - 0 1",
            conceptExplanation = "A 'bad' bishop is trapped behind its own pawns on the same color squares. A 'good' bishop attacks the opponent's fixed pawns on the opposite color.",
            whyWinOrDraw = "White's pawns sit on dark squares (d4, e5, g5), leaving White's light-squared bishop free to capture Black's fixed light-squared pawns (a6, d5, e6, g6) while Black's light-squared bishop on d7 is passive behind its own pawns.",
            exercisePrompt = "White to move. Exploit Black's bad bishop by capturing an undefended pawn on your bishop's diagonal!",
            solutionMovesUci = listOf("d3a6"),
            hint = "Your good light-squared bishop on d3 has a clear diagonal to Black's fixed a6 pawn.",
            postMoveExplanation = "1. Bxa6! wins a clean pawn and creates a decisive passed a-pawn because Black's bad light-squared bishop is blocked behind d5 and e6."
        ),
        EndgameLessonEntry(
            id = "end_limited_material",
            title = "Checkmating with Limited Material (K+Q vs K)",
            category = "Limited Material",
            fen = "8/8/8/3k4/8/4K3/8/7Q w - - 0 1",
            conceptExplanation = "With King + Queen vs lone King, use the 'knight's-distance cage' to shrink the box around the enemy king without accidentally causing stalemate.",
            whyWinOrDraw = "Always leave the lone king at least one legal square when it's on the edge—never stalemate on a2/b2/g7!",
            exercisePrompt = "White to move. Shrink Black's king box toward the upper/left edge while keeping the king safely away from stalemate.",
            solutionMovesUci = listOf("h1e4"),
            hint = "Place your queen a knight's jump away from the d5 king, or cut off the 4th rank with Qe4+ / Qh5+!",
            postMoveExplanation = "1. Qe4+! cuts off the 4th rank and pushes Black's king back toward the 6th-8th ranks."
        )
    )

    val thinkScenarios: List<ThinkScenario> = listOf(
        ThinkScenario(
            id = "think_beginner_01",
            title = "Spot the Hanging Defender & Counterattack",
            mode = ThinkTrainingMode.BEGINNER_GUIDED,
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            questionUnderstandKingSafety = "Step 1 — Understand the Position: How do both kings and development stand?",
            expectedUnderstandOption = "Both kings are in the center; White can castle immediately while f7 is sensitive",
            understandOptions = listOf(
                "Both kings are in the center; White can castle immediately while f7 is sensitive",
                "White's king is under immediate back-rank threat",
                "Black has already secured king safety on the kingside"
            ),
            threatQuestion = "Step 2 — Opponent's Threats: What did Black's last move (3...Nf6) threaten?",
            expectedThreatOption = "Black's knight on f6 attacks the undefended e4 pawn",
            threatOptions = listOf(
                "Black's knight on f6 attacks the undefended e4 pawn",
                "Black threatens ...Nb4 trapping the c4 bishop",
                "Black threatens immediate checkmate on f2"
            ),
            recommendedCandidatesUci = listOf("d2d3", "b1c3", "e1g1"),
            variationPrompt = "Calculate 4. d3 vs 4. O-O: If 4. d3 Bc5 5. O-O, e4 is solid and Bg5 becomes possible. If 4. O-O Nxe4 5. d4 or Re1 gives dynamic play.",
            expectedEvalSummary = "4. d3 keeps e4 rock-solid while opening the c1 bishop and preparing O-O cleanly.",
            evalOptions = listOf(
                "4. d3 keeps e4 rock-solid while opening the c1 bishop and preparing O-O cleanly.",
                "4. Bxf7+ Kxf7 is winning a piece for White.",
                "4. Qe2 traps Black's f6 knight."
            ),
            bestMoveUci = "d2d3",
            bestMoveSan = "d3",
            progressiveHints = listOf(
                "Check which of your central pawns has zero defenders right now.",
                "Defending e4 with a pawn also opens the diagonal for your c1 bishop.",
                "Play 4. d3 to solidify e4 and prepare O-O + Bg5."
            ),
            coachSummary = "Checking opponent threats (3...Nf6 hitting e4) before pushing forward prevents accidental blunders and prepares harmonious development."
        ),
        ThinkScenario(
            id = "think_pos_01",
            title = "Improve Your Worst Piece & Seize the Outpost",
            mode = ThinkTrainingMode.INTERMEDIATE_POSITIONAL,
            fen = "r1bq1rk1/pp2bppp/2n2n2/2pp4/3P4/2NBPN2/PP3PPP/R1BQ1RK1 w - - 0 9",
            questionUnderstandKingSafety = "Step 1 — Understand the Position: What is the key positional feature here?",
            expectedUnderstandOption = "White has an isolated/hanging c-d structure tension and an ideal e5 outpost square",
            understandOptions = listOf(
                "White has an isolated/hanging c-d structure tension and an ideal e5 outpost square",
                "Black's queen is trapped on d8",
                "Both sides have opposite-side castling attacks"
            ),
            threatQuestion = "Step 2 — Opponent's Threats: What is Black threatening on the next turn?",
            expectedThreatOption = "Black wants ...cxd4 exd4 or ...c4 locking out the d3 bishop",
            threatOptions = listOf(
                "Black wants ...cxd4 exd4 or ...c4 locking out the d3 bishop",
                "Black threatens ...Nxd4 winning a clean pawn immediately",
                "Black threatens ...Bxh2+ Greek Gift"
            ),
            recommendedCandidatesUci = listOf("f3e5", "d4c5", "b2b3"),
            variationPrompt = "Compare 1. Ne5 vs 1. dxc5 Bxc5: After 1. Ne5, if 1...Nxe5 2. dxe5 Nd7 3. f4 builds a ferocious kingside attack.",
            expectedEvalSummary = "1. Ne5 plants a dominant knight in the center and opens f4/Qh5 kingside plans.",
            evalOptions = listOf(
                "1. Ne5 plants a dominant knight in the center and opens f4/Qh5 kingside plans.",
                "1. Bb5 loses a tempo with no tactical gain.",
                "1. h3 wastes time when f4-e5 control matters most."
            ),
            bestMoveUci = "f3e5",
            bestMoveSan = "Ne5",
            progressiveHints = listOf(
                "Look for an advanced central square shielded from Black's c-pawn.",
                "Can you occupy e5 right away with a minor piece?",
                "Play Ne5 to seize the central outpost and invite f4."
            ),
            coachSummary = "Occupying a strong central outpost (e5) forces Black into an uncomfortable choice: allow the knight to dominate or trade it and open lines for f2-f4."
        ),
        ThinkScenario(
            id = "think_tactical_01",
            title = "Forcing Calculation: Deflection + Back Rank",
            mode = ThinkTrainingMode.ADVANCED_TACTICAL,
            fen = "2rr2k1/5ppp/8/8/8/1Q6/3R1PPP/3R2K1 w - - 0 1",
            questionUnderstandKingSafety = "Step 1 — Understand the Position: Where is Black's king vulnerable?",
            expectedUnderstandOption = "Black's king has zero luft on the 8th rank; only the d8 and c8 rooks defend it",
            understandOptions = listOf(
                "Black's king has zero luft on the 8th rank; only the d8 and c8 rooks defend it",
                "White's king is in immediate danger on g1",
                "Material is heavily unequal"
            ),
            threatQuestion = "Step 2 — Opponent's Threats: What happens if White plays a slow move like h3?",
            expectedThreatOption = "Black plays ...h6 or ...Rxd2 eliminating back-rank tactics completely",
            threatOptions = listOf(
                "Black plays ...h6 or ...Rxd2 eliminating back-rank tactics completely",
                "Black threatens ...Qc5+",
                "Black has no threats at all"
            ),
            recommendedCandidatesUci = listOf("b3b8", "d2d8", "b3f7"),
            variationPrompt = "Calculate 1. Qb8! Rxb8 2. Rxd8+ Rxd8 3. Rxd8# vs 1. Rxd8+ Rxd8 where White loses the back-rank battery.",
            expectedEvalSummary = "1. Qb8! creates an unstoppable deflection and overload on the back rank.",
            evalOptions = listOf(
                "1. Qb8! creates an unstoppable deflection and overload on the back rank.",
                "1. Qa4 is equally forcing.",
                "1. g3 is safest here."
            ),
            bestMoveUci = "b3b8",
            bestMoveSan = "Qb8",
            progressiveHints = listOf(
                "Notice both Black rooks are tied to defending the 8th rank.",
                "Can your queen attack d8 and c8 directly on the back rank?",
                "Play 1. Qb8! deflecting the rooks."
            ),
            coachSummary = "Calculating forcing candidate moves—especially deflections on an overloaded back rank—turns quiet positions into instant checkmates."
        ),
        ThinkScenario(
            id = "think_defensive_01",
            title = "Prophylaxis: Neutralize the Mate Threat",
            mode = ThinkTrainingMode.DEFENSIVE_THINKING,
            fen = "r4rk1/ppp2ppp/2n5/3q4/3P4/5N2/PPP2PPP/R2Q1RK1 w - - 0 12",
            questionUnderstandKingSafety = "Step 1 — Understand the Position: Assess both kings and open files.",
            expectedUnderstandOption = "White's king is safe on g1, Black's queen sits centrally on d5 eyeing a2 and f3",
            understandOptions = listOf(
                "White's king is safe on g1, Black's queen sits centrally on d5 eyeing a2 and f3",
                "Black's king is under immediate checkmate",
                "White is down a rook"
            ),
            threatQuestion = "Step 2 — Opponent's Threats: What is Black's immediate plan?",
            expectedThreatOption = "Black wants ...Rad8 and ...Rfe8 piling up on d4 and the e-file",
            threatOptions = listOf(
                "Black wants ...Rad8 and ...Rfe8 piling up on d4 and the e-file",
                "Black threatens ...Qxf3 immediately winning a piece",
                "Black threatens ...Qxa2# checkmate"
            ),
            recommendedCandidatesUci = listOf("c2c3", "c2c4", "f1e1"),
            variationPrompt = "Compare 1. c3 (solidifies d4 permanently) vs 1. c4 (attacks queen, gains space, though leaves d4 slightly isolated if ...Qxc4).",
            expectedEvalSummary = "1. c3 builds a rock-solid dark-square chain defending d4 and blunting Black's queen.",
            evalOptions = listOf(
                "1. c3 builds a rock-solid dark-square chain defending d4 and blunting Black's queen.",
                "1. Qe2 drops the d4 pawn immediately.",
                "1. Nh4 hangs the d4 pawn to ...Qxd4."
            ),
            bestMoveUci = "c2c3",
            bestMoveSan = "c3",
            progressiveHints = listOf(
                "Check how well your d4 pawn is defended against ...Rad8.",
                "One pawn move makes d4 completely unassailable and frees your queen.",
                "Play 1. c3 to anchor d4 solidly."
            ),
            coachSummary = "Prophylactic defense anticipates the opponent's ...Rad8 pressure on d4 before it arrives, keeping your pieces free for active play."
        ),
        ThinkScenario(
            id = "think_attack_01",
            title = "Kingside Attack Planning: Coordinate Before Striking",
            mode = ThinkTrainingMode.ATTACK_PLANNING,
            fen = "r1bq1rk1/pp1n1ppp/2pbpn2/3p4/2PP4/2NBPN2/PP3PPP/R1BQ1RK1 w - - 0 8",
            questionUnderstandKingSafety = "Step 1 — Understand the Position: Where should White direct the attack?",
            expectedUnderstandOption = "White has a strong bishop on d3 aimed at h7 and can prepare e4 to open lines toward Black's king",
            understandOptions = listOf(
                "White has a strong bishop on d3 aimed at h7 and can prepare e4 to open lines toward Black's king",
                "White should trade all pieces for an immediate pawn endgame",
                "Black has already destroyed White's kingside"
            ),
            threatQuestion = "Step 2 — Opponent's Threats: What happens if White plays haphazardly?",
            expectedThreatOption = "Black will play ...dxc4 and ...e5 breaking the center first",
            threatOptions = listOf(
                "Black will play ...dxc4 and ...e5 breaking the center first",
                "Black threatens immediate ...Bxh2+ winning the queen",
                "Black threatens ...Nb6 trapping White's king"
            ),
            recommendedCandidatesUci = listOf("e3e4", "d1c2", "f1e1"),
            variationPrompt = "Compare 1. e4! dxe4 2. Nxe4 Nxe4 3. Bxe4 (opening diagonals toward h7) vs 1. Qc2.",
            expectedEvalSummary = "1. e4! seizes central space, opens the c1 bishop, and prepares Bg5/e5 attacks.",
            evalOptions = listOf(
                "1. e4! seizes central space, opens the c1 bishop, and prepares Bg5/e5 attacks.",
                "1. c5? locks the center and helps Black play ...e5 unhindered.",
                "1. a3? is too slow and ignores the central tension."
            ),
            bestMoveUci = "e3e4",
            bestMoveSan = "e4",
            progressiveHints = listOf(
                "Before launching a flank attack, ask: can you strike in the center?",
                "Your c1 bishop and central rook/queen want the e-pawn to advance.",
                "Play 1. e4 to seize central initiative and unleash your bishops."
            ),
            coachSummary = "The strongest kingside attacks grow out of central control: pushing e4 activates the c1 bishop and threatens e4-e5 forks."
        )
    )

    val mindMapBranches: List<MindMapBranch> = listOf(
        MindMapBranch(
            id = "OPENING_MASTERY",
            code = "A",
            title = "OPENING MASTERY",
            subtitle = "Center control, development, and purposeful plans",
            topics = listOf(
                MindMapTopic("open_principles", "OPENING_MASTERY", "Opening principles", "Control the center, develop knights before bishops, castle early.", 1, "LIBRARY", "lib_opening_principles"),
                MindMapTopic("open_center", "OPENING_MASTERY", "Control the center", "Why e4/d4/e5/d5 dominate piece mobility.", 1, "LIBRARY", "lib_center_control"),
                MindMapTopic("open_minor", "OPENING_MASTERY", "Develop minor pieces", "Activating knights and bishops with tempo.", 1, "OPENING", "opening_italian"),
                MindMapTopic("open_king_safety", "OPENING_MASTERY", "King safety & Castling", "When to castle kingside vs queenside.", 1, "OPENING", "opening_london"),
                MindMapTopic("open_traps", "OPENING_MASTERY", "Opening traps and mistakes", "Recognizing tactical refutations in the first 10 moves.", 2, "OPENING", "opening_ruy_lopez"),
                MindMapTopic("open_white", "OPENING_MASTERY", "White openings", "Italian, Ruy Lopez, Scotch, QG, London, English, Vienna, KIA.", 2, "OPENING", "opening_italian"),
                MindMapTopic("open_black", "OPENING_MASTERY", "Black openings", "Sicilian, French, Caro-Kann, Scandinavian, KID, Nimzo, QGD, Slav.", 2, "OPENING", "opening_sicilian"),
                MindMapTopic("open_plans", "OPENING_MASTERY", "Understanding opening plans", "Linking pawn structures to middlegame plans.", 2, "OPENING", "opening_queens_gambit")
            )
        ),
        MindMapBranch(
            id = "MIDDLEGAME_STRATEGY",
            code = "B",
            title = "MIDDLEGAME STRATEGY",
            subtitle = "Coordinating pieces, breaks, and attack vs defense",
            topics = listOf(
                MindMapTopic("mid_plans", "MIDDLEGAME_STRATEGY", "Formulating middlegame plans", "Evaluating pawn breaks and improving your worst piece.", 4, "THINK", "think_pos_01"),
                MindMapTopic("mid_breaks", "MIDDLEGAME_STRATEGY", "Central pawn breaks", "Timing c4/e4/f4 or ...c5/...e5/...f5 strikes.", 4, "THINK", "think_attack_01"),
                MindMapTopic("mid_coordination", "MIDDLEGAME_STRATEGY", "Piece coordination", "Batteries, rooks on open files, and knight outposts.", 4, "LIBRARY", "lib_outposts")
            )
        ),
        MindMapBranch(
            id = "TACTICAL_CALCULATION",
            code = "C",
            title = "TACTICAL CALCULATION",
            subtitle = "Pattern vision and forcing move sequences",
            topics = listOf(
                MindMapTopic("tac_forks", "TACTICAL_CALCULATION", "Forks", "Double attacks using knights, pawns, or queens.", 3, "TACTICS", "tac_fork_01"),
                MindMapTopic("tac_pins", "TACTICAL_CALCULATION", "Pins & Skewers", "Exploiting line alignments along files, ranks, and diagonals.", 3, "TACTICS", "tac_pin_01"),
                MindMapTopic("tac_discovered", "TACTICAL_CALCULATION", "Discovered & Double attacks", "Unleashing masked batteries with tempo.", 3, "TACTICS", "tac_discovered_01"),
                MindMapTopic("tac_deflection", "TACTICAL_CALCULATION", "Deflection & Attraction", "Pulling defenders away or luring kings into forks.", 3, "TACTICS", "tac_deflection_01"),
                MindMapTopic("tac_remover", "TACTICAL_CALCULATION", "Removing the defender", "Eliminating key protectors before capturing.", 3, "TACTICS", "tac_removing_defender_01"),
                MindMapTopic("tac_zwischenzug", "TACTICAL_CALCULATION", "Zwischenzug & Sacrifices", "In-between checks and Greek Gift sacrifices.", 5, "TACTICS", "tac_zwischenzug_01")
            )
        ),
        MindMapBranch(
            id = "POSITIONAL_UNDERSTANDING",
            code = "D",
            title = "POSITIONAL UNDERSTANDING",
            subtitle = "Long-term structural and strategic edges",
            topics = listOf(
                MindMapTopic("pos_pawns", "POSITIONAL_UNDERSTANDING", "Pawn structure", "Isolated, doubled, backward pawns and chains.", 4, "LIBRARY", "lib_pawn_structure"),
                MindMapTopic("pos_weak", "POSITIONAL_UNDERSTANDING", "Weak squares & Outposts", "Planting knights where enemy pawns can never chase them.", 4, "LIBRARY", "lib_outposts"),
                MindMapTopic("pos_files", "POSITIONAL_UNDERSTANDING", "Open files & Piece activity", "Seizing open files and infiltrating the 7th rank.", 4, "LIBRARY", "lib_open_files"),
                MindMapTopic("pos_bishops", "POSITIONAL_UNDERSTANDING", "Good vs Bad bishops", "Keeping pawns off your bishop's square color.", 4, "ENDGAME", "end_minor_piece"),
                MindMapTopic("pos_prophylaxis", "POSITIONAL_UNDERSTANDING", "Prophylaxis & Space", "Stopping the opponent's best idea before advancing.", 4, "THINK", "think_defensive_01")
            )
        ),
        MindMapBranch(
            id = "CHECKMATE_TECHNIQUES",
            code = "E",
            title = "CHECKMATE TECHNIQUES",
            subtitle = "Classic mating nets and forced mates",
            topics = listOf(
                MindMapTopic("cm_back_rank", "CHECKMATE_TECHNIQUES", "Back-rank & Scholar's", "Punishing uncastled or suffocated kings.", 6, "CHECKMATE", "mate_back_rank"),
                MindMapTopic("cm_anastasia", "CHECKMATE_TECHNIQUES", "Anastasia & Arabian mates", "Knight + Rook edge-file mating nets.", 6, "CHECKMATE", "mate_anastasia"),
                MindMapTopic("cm_smothered", "CHECKMATE_TECHNIQUES", "Smothered, Boden & Epaulette", "Classic sacrifice-driven mating patterns.", 6, "CHECKMATE", "mate_smothered"),
                MindMapTopic("cm_basic", "CHECKMATE_TECHNIQUES", "Two-rook, Q+K, R+K, 2-Bishop", "Essential technical mating mechanics.", 6, "CHECKMATE", "mate_rook_king")
            )
        ),
        MindMapBranch(
            id = "ENDGAME_MASTERY",
            code = "F",
            title = "ENDGAME MASTERY",
            subtitle = "Converting advantages and holding theoretical draws",
            topics = listOf(
                MindMapTopic("end_kp", "ENDGAME_MASTERY", "King & pawn endings", "Opposition, key squares, and pawn promotion.", 7, "ENDGAME", "end_kp_opposition"),
                MindMapTopic("end_square", "ENDGAME_MASTERY", "Passed pawns & Rule of square", "Racing passed pawns and outside majorities.", 7, "ENDGAME", "end_rule_of_square"),
                MindMapTopic("end_rook", "ENDGAME_MASTERY", "Rook endings (Lucena & Philidor)", "Building the bridge and 3rd-rank defense.", 7, "ENDGAME", "end_lucena"),
                MindMapTopic("end_queen_minor", "ENDGAME_MASTERY", "Queen & Minor-piece endings", "King infiltration and perpetual-check defense.", 7, "ENDGAME", "end_queen_vs_pawn")
            )
        ),
        MindMapBranch(
            id = "CHESS_THINKING",
            code = "G",
            title = "CHESS THINKING",
            subtitle = "The 7-step decision process on every turn",
            topics = listOf(
                MindMapTopic("think_threats", "CHESS_THINKING", "Threat scanning & Blunder check", "Step 1 & 2: Assessing king safety and opponent threats.", 1, "THINK", "think_beginner_01"),
                MindMapTopic("think_candidates", "CHESS_THINKING", "Candidate moves & Calculation", "Step 3 & 4: Generating 2-3 candidates and checking replies.", 5, "THINK", "think_tactical_01"),
                MindMapTopic("think_eval", "CHESS_THINKING", "Positional evaluation & Choice", "Step 5-7: Comparing factors and learning from feedback.", 5, "THINK", "think_pos_01")
            )
        ),
        MindMapBranch(
            id = "GAME_ANALYSIS",
            code = "H",
            title = "GAME ANALYSIS",
            subtitle = "Turning completed games into lasting improvement",
            topics = listOf(
                MindMapTopic("ana_self", "GAME_ANALYSIS", "Post-game review & Turning points", "Reviewing blunders, missed opportunities, and alternatives.", 8, "ANALYSIS", ""),
                MindMapTopic("ana_ai_prep", "GAME_ANALYSIS", "Playing stronger AI & Independent prep", "Challenging higher AI tiers and importing PGNs.", 9, "ANALYSIS", "")
            )
        )
    )

    val roadmapPhases: List<RoadmapPhase> = listOf(
        RoadmapPhase(1, "Phase 1: Strengthen Fundamentals", "Center control, development, king safety, and threat scanning.", listOf("open_principles", "open_center", "think_threats")),
        RoadmapPhase(2, "Phase 2: Master Opening Principles & Repertoire", "Understand plans and pawn structures across White and Black openings.", listOf("open_traps", "open_white", "open_black", "open_plans")),
        RoadmapPhase(3, "Phase 3: Develop Tactical Vision", "Spot forks, pins, skewers, discovered attacks, and deflection instantly.", listOf("tac_forks", "tac_pins", "tac_discovered", "tac_deflection", "tac_remover")),
        RoadmapPhase(4, "Phase 4: Understand Positional Chess", "Master pawn structure, outposts, open files, good/bad bishops, and prophylaxis.", listOf("pos_pawns", "pos_weak", "pos_files", "pos_bishops", "pos_prophylaxis", "mid_plans")),
        RoadmapPhase(5, "Phase 5: Improve Calculation", "Generate candidate moves, calculate forcing lines, and use Zwischenzug.", listOf("tac_zwischenzug", "think_candidates", "think_eval")),
        RoadmapPhase(6, "Phase 6: Master Checkmate Patterns", "Execute Back-Rank, Anastasia, Arabian, Smothered, Boden, and technical mates.", listOf("cm_back_rank", "cm_anastasia", "cm_smothered", "cm_basic")),
        RoadmapPhase(7, "Phase 7: Learn Theoretical Endgames", "Convert K+P opposition, Lucena, Philidor, Queen, and minor-piece endgames.", listOf("end_kp", "end_square", "end_rook", "end_queen_minor")),
        RoadmapPhase(8, "Phase 8: Analyze Complete Games", "Audit your games ply-by-ply to eliminate recurring mistakes.", listOf("ana_self")),
        RoadmapPhase(9, "Phase 9: Play Stronger Opponents", "Test your thinking process against higher AI difficulty tiers and styles.", listOf("ana_ai_prep")),
        RoadmapPhase(10, "Phase 10: Advanced Preparation & Independent Analysis", "Synthesize deep calculation, opening prep, and self-coaching.", listOf("mid_breaks", "mid_coordination"))
    )

    val knowledgeConcepts: List<KnowledgeConcept> = listOf(
        KnowledgeConcept(
            id = "lib_opening_principles",
            title = "The Three Golden Opening Rules",
            category = "Strategic Principles",
            definition = "Occupy or control the center, develop knights and bishops toward active squares, and castle early to safeguard your king.",
            simpleExplanation = "Do not move the same piece twice in the opening or launch premature flank attacks before your army is mobilized.",
            exampleFen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            realisticExample = "In the Italian Game (1. e4 e5 2. Nf3 Nc6 3. Bc4), White develops two minor pieces toward the center and is one move away from castling.",
            commonMistakes = "Moving the queen out on move 2–3 (like 2. Qh5) or pushing edge pawns (a3/h3) instead of developing minor pieces.",
            exercisePrompt = "White is ready to complete king safety immediately. Play the move that tucks the king away and connects the rooks.",
            exerciseSolutionUci = "e1g1",
            exerciseExplanation = "4. O-O secures the king and activates the h1 rook toward the center."
        ),
        KnowledgeConcept(
            id = "lib_center_control",
            title = "Central Control (e4, d4, e5, d5)",
            category = "Strategic Principles",
            definition = "Controlling the four central squares—either by occupying them with pawns or aiming minor pieces at them.",
            simpleExplanation = "Pieces in the center reach twice as many squares and can pivot smoothly from the queenside to the kingside.",
            exampleFen = "rnbqkbnr/ppp2ppp/4p3/3p4/3PP3/8/PPP2PPP/RNBQKBNR w KQkq - 0 3",
            realisticExample = "A knight on e5 or d4 radiates across 8 central squares, whereas a knight on a4 or h3 covers only 4.",
            commonMistakes = "Surrendering the entire center without a clear counterattacking plan (like ...c5 or ...e5).",
            exercisePrompt = "Reinforce your central pawn chain against 2...d5 by developing a knight toward the center.",
            exerciseSolutionUci = "b1c3",
            exerciseExplanation = "3. Nc3 defends e4 while adding pressure onto d5."
        ),
        KnowledgeConcept(
            id = "lib_pawn_structure",
            title = "Pawn Structure & Pawn Chains",
            category = "Positional Concepts",
            definition = "The skeleton of pawns on the board, which dictates which files are open, where outposts exist, and which side should attack.",
            simpleExplanation = "Pawns cannot move backward, so every pawn push permanently shapes the game. Attack a pawn chain at its base, not its tip!",
            exampleFen = "rnbqkbnr/ppp2ppp/4p3/3pP3/3P4/8/PPP2PPP/RNBQKBNR b KQkq - 0 3",
            realisticExample = "Against White's d4-e5 chain in the French Defense, Black strikes the base (d4) with 3...c5 rather than pushing ...f6 prematurely.",
            commonMistakes = "Creating needless isolated or doubled pawns without active piece play in return.",
            exercisePrompt = "Black to move. Strike the base of White's d4-e5 pawn chain!",
            exerciseSolutionUci = "c7c5",
            exerciseExplanation = "3...c5 attacks d4—the root supporting e5."
        ),
        KnowledgeConcept(
            id = "lib_outposts",
            title = "Knight Outposts",
            category = "Positional Concepts",
            definition = "A square (typically on the 4th, 5th, or 6th rank) protected by a friendly pawn where no enemy pawn can ever attack an occupying piece.",
            simpleExplanation = "A knight parked on an outpost cannot be kicked away by pawns, becoming as strong as a rook.",
            exampleFen = "r2q1rk1/pp2bppp/2n2n2/2pp4/3P4/2NBPN2/PP3PPP/R2Q1RK1 w - - 0 1",
            realisticExample = "When the opponent advances c- and d-pawns, the e5 square becomes an unassailable outpost for White's knight once supported by f2-f4.",
            commonMistakes = "Trading off your opponent's passive knight and allowing them to recapture with a pawn, erasing the outpost hole!",
            exercisePrompt = "White to move. Jump your knight onto the central e5 outpost!",
            exerciseSolutionUci = "f3e5",
            exerciseExplanation = "Ne5 anchors White's knight in the heart of Black's camp, inviting f4 if Black avoids trading."
        ),
        KnowledgeConcept(
            id = "lib_open_files",
            title = "Open Files & The 7th Rank",
            category = "Positional Concepts",
            definition = "A file with no pawns on it is 'open'; a file with only enemy pawns is 'half-open'. Rooks belong on open files to invade the 7th rank.",
            simpleExplanation = "Rooks need highways (files without pawns) to enter the enemy camp. Doubling rooks on an open file creates decisive pressure.",
            exampleFen = "6k1/5ppp/8/8/8/8/3R1PPP/6K1 w - - 0 1",
            realisticExample = "Seizing the open d-file and landing on d7 puts immediate pressure on Black's unmoved base pawns and confines the king to the back rank.",
            commonMistakes = "Leaving rooks sitting passively on a1/h1 behind blocked pawns while the opponent seizes the only open file.",
            exercisePrompt = "White to move. Invade the 7th rank immediately along the open d-file!",
            exerciseSolutionUci = "d2d7",
            exerciseExplanation = "1. Rd7! dominates the 7th rank, paralyzing Black's pawns and king."
        ),
        KnowledgeConcept(
            id = "lib_prophylaxis",
            title = "Prophylaxis (Preventive Thinking)",
            category = "Advanced Ideas",
            definition = "Asking 'What is my opponent's best plan?' and neutralizing it before pursuing your own attack.",
            simpleExplanation = "Great players stop their opponent's counterplay first. When the opponent has no active moves left, your attack wins effortlessly.",
            exampleFen = "r1bq1rk1/pp3ppp/2n1pn2/2pp4/1b1P4/2NBPN2/PP3PPP/R1BQ1RK1 w - - 0 8",
            realisticExample = "Playing a3 or Bd2 before launching central breaks stops ...Bb4 pins and ...Nb4 jumps.",
            commonMistakes = "Rushing forward with tunnel vision while ignoring an opponent's hidden fork or back-rank threat.",
            exercisePrompt = "Black's bishop on b4 pins your c3 knight. Ask the bishop a question and break the pin!",
            exerciseSolutionUci = "a2a3",
            exerciseExplanation = "a3 forces the b4 bishop to declare its intentions (trade or retreat) on White's terms."
        ),
        KnowledgeConcept(
            id = "lib_notation_fen_pgn",
            title = "Algebraic Notation, FEN & PGN",
            category = "Terminology & Notation",
            definition = "Standard Algebraic Notation (SAN) records moves (e.g., Nf3, O-O, exd5+); FEN snapshots a single board state; PGN stores a full game with metadata.",
            simpleExplanation = "SAN tells you which piece moved to which square ('x' = capture, '+' = check, '#' = mate). FEN lets you share any puzzle instantly.",
            exampleFen = ChessBoardState.INITIAL_FEN,
            realisticExample = "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 — every move is unambiguous and readable anywhere in the world.",
            commonMistakes = "Confusing 'b' (bishop when lowercase? No: lowercase 'b' is the b-file pawn! Capital 'B' is Bishop!).",
            exercisePrompt = "Play the standard algebraic move 1. e4 on the board.",
            exerciseSolutionUci = "e2e4",
            exerciseExplanation = "Pawn moves omit the piece letter and simply state the destination square: e4."
        )
    )
}
