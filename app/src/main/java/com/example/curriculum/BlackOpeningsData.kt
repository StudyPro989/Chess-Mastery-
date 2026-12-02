package com.example.curriculum

import com.example.chess.PieceColor

object BlackOpeningsData {
    val openings: List<OpeningEntry> = listOf(
        OpeningEntry(
            id = "opening_sicilian",
            name = "Sicilian Defense",
            side = PieceColor.BLACK,
            eco = "B20",
            startingMovesSan = "1. e4 c5",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "White stakes a central claim."),
                OpeningMoveStep("c5", "c7c5", "Asymmetrically fights for d4, unbalances the game, and aims for a half-open c-file.")
            ),
            strategicIdeas = listOf(
                "Trade a flank c-pawn for White's central d-pawn (2...cxd4 after 3. d4).",
                "Generate queenside counterplay along the half-open c-file.",
                "Outperform White in the endgame due to a 2-to-1 central pawn majority."
            ),
            typicalPawnStructure = "Open Sicilian (Black pawns on d6/e6 vs White e4; half-open c-file for Black).",
            commonPlans = listOf(
                "Place rooks on c8 and play ...b5 / ...Nc6 / ...a6 queenside expansion.",
                "Strike in the center with ...d5 when White overextends.",
                "Sacrifice the exchange on c3 (...Rxc3) in Dragon/Najdorf structures to shatter White's queenside."
            ),
            commonMistakes = listOf(
                "Falling behind in development while grabbing edge pawns.",
                "Leaving the d5 square chronically weak without counterplay.",
                "Castling kingside blindly into an opposite-side pawn storm without creating c-file threats."
            ),
            tacticalPatterns = listOf(
                "Exchange sacrifice ...Rxc3 ruining White's pawn shield.",
                "...Nxd4 / ...Bxf3 tactics targeting overextended e4.",
                "Back-rank and c-file skewer motifs."
            ),
            variations = listOf(
                OpeningVariation("Najdorf", "2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6", "Combines flexibility with ...e5 or ...e6."),
                OpeningVariation("Dragon", "2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 g6", "Fianchettoes Bg7 down the long diagonal.")
            ),
            practiceFen = "rnbqkbnr/pp2pppp/3p4/2p5/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq - 0 3",
            practicePrompt = "White played 3. d4 in the Open Sicilian. Execute the thematic flank-for-center pawn trade.",
            practiceSolutionUci = "c5d4",
            practiceExplanation = "3...cxd4 trades Black's flank c-pawn for White's central d-pawn and opens the c-file for Black's rooks.",
            quiz = OpeningQuizQuestion(
                prompt = "White opens the center with 3. d4. What is Black's key strategic recapture?",
                fen = "rnbqkbnr/pp2pppp/3p4/2p5/3PP3/5N2/PPP2PPP/RNBQKB1R b KQkq - 0 3",
                correctMoveUci = "c5d4",
                correctMoveSan = "cxd4",
                whyCorrect = "cxd4 secures a long-term central pawn majority and opens the c-file for counterplay.",
                wrongMoveConsequences = mapOf(
                    "d6" to "3...d6 allows 4. dxc5! dxc5 5. Qxd8+ Kxd8 losing castling rights.",
                    "e6" to "3...e6 allows 4. d5 gaining crushing central space."
                )
            )
        ),
        OpeningEntry(
            id = "opening_french",
            name = "French Defense",
            side = PieceColor.BLACK,
            eco = "C00",
            startingMovesSan = "1. e4 e6 2. d4 d5",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "White opens the center."),
                OpeningMoveStep("e6", "e7e6", "Prepares to challenge e4 solidly with ...d5."),
                OpeningMoveStep("d4", "d2d4", "White builds the ideal two-pawn center."),
                OpeningMoveStep("d5", "d7d5", "Immediately attacks e4 and invites a fixed pawn chain.")
            ),
            strategicIdeas = listOf(
                "Counterattack the base of White's d4-e5 pawn chain with ...c5 and ...f6.",
                "Generate relentless queenside pressure against d4 using ...Nc6, ...Qb6, and ...cxd4.",
                "Trade off or activate the c8 'French bishop' via ...Bd7-a4 or ...b6/...Ba6."
            ),
            typicalPawnStructure = "French Pawn Chain (White d4-e5 vs Black d5-e6), leading to an attack-the-base battle.",
            commonPlans = listOf(
                "Play ...c5 immediately against 3. e5 (Advance Variation) to pressure d4.",
                "Add ...Nc6 and ...Qb6 to force White into passive defense of d4 and b2.",
                "Later play ...f6 to undermine the e5 spearhead."
            ),
            commonMistakes = listOf(
                "Forgetting to challenge d4 with ...c5, leaving Black completely cramped.",
                "Playing ...dxe4?? too early in Advance/Tarrasch lines without compensation.",
                "Leaving the light-squared c8 bishop trapped behind pawns forever."
            ),
            tacticalPatterns = listOf(
                "Milner-Barry Gambit traps on d4/b2.",
                "Greek Gift sacrifices (Bxh7+)—Black must always watch h7 after ...O-O.",
                "...cxd4 cxd4 ...Bb4+ checks."
            ),
            variations = listOf(
                OpeningVariation("Winawer", "3. Nc3 Bb4", "Sharp pin on c3, doubling White's c-pawns."),
                OpeningVariation("Advance", "3. e5 c5 4. c3 Nc6", "Direct battle over the d4 base.")
            ),
            practiceFen = "rnbqkbnr/ppp2ppp/4p3/3pP3/3P4/8/PPP2PPP/RNBQKBNR b KQkq - 0 3",
            practicePrompt = "White pushed 3. e5 (Advance Variation). Attack the base of White's pawn chain immediately.",
            practiceSolutionUci = "c7c5",
            practiceExplanation = "3...c5 targets d4—the foundation of White's e5 pawn—giving Black dynamic queenside counterplay.",
            quiz = OpeningQuizQuestion(
                prompt = "In the Advance French (3. e5), which pawn break immediately undermines White's center?",
                fen = "rnbqkbnr/ppp2ppp/4p3/3pP3/3P4/8/PPP2PPP/RNBQKBNR b KQkq - 0 3",
                correctMoveUci = "c7c5",
                correctMoveSan = "c5",
                whyCorrect = "Attacking the base (d4) of a pawn chain with ...c5 is the core strategic rule of the French Defense.",
                wrongMoveConsequences = mapOf(
                    "Nc6" to "3...Nc6 before ...c5 blocks your own c-pawn, ruining your primary break against d4!",
                    "b6" to "3...b6 is too slow and leaves White's d4-e5 chain unchallenged."
                )
            )
        ),
        OpeningEntry(
            id = "opening_caro_kann",
            name = "Caro-Kann Defense",
            side = PieceColor.BLACK,
            eco = "B10",
            startingMovesSan = "1. e4 c6 2. d4 d5",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "White claims the center."),
                OpeningMoveStep("c6", "c7c6", "Supports ...d5 while keeping the c8 bishop's diagonal open!"),
                OpeningMoveStep("d4", "d2d4", "White claims space."),
                OpeningMoveStep("d5", "d7d5", "Challenges White's e4 pawn cleanly.")
            ),
            strategicIdeas = listOf(
                "Achieve a solid French-like structure WITHOUT trapping the light-squared bishop.",
                "Develop ...Bf5 (or ...Bg4) outside the pawn chain before playing ...e6.",
                "Aim for rock-solid endgames with superior queenside pawn structure."
            ),
            typicalPawnStructure = "Caro-Kann e6-c6 fortress (after ...Bf5 and ...e6) or Tartakower/Classical e4 vs c6/e6.",
            commonPlans = listOf(
                "In the Advance (3. e5), immediately play 3...Bf5 before ...e6.",
                "Challenge the center later with ...c5 (or ...e5 in Tartakower).",
                "Trade dark-squared or light-squared bishops to ease space."
            ),
            commonMistakes = listOf(
                "Playing ...e6 before ...Bf5 in the Advance Variation, turning it into a worse French Defense.",
                "Playing ...c5 without protecting d5 or calculating ...Bb5+.",
                "Leaving the king in the center too long against Tal/Short attacks."
            ),
            tacticalPatterns = listOf(
                "Smothered mate trap in 4. Nc3 dxe4 5. Nxe4 Nd7 6. Qe2 Ngf6?? 7. Nd6#.",
                "Bf5-g6 retreats maintaining control of the b1-h7 diagonal.",
                "...Qa5+ pins in the Panov Attack."
            ),
            variations = listOf(
                OpeningVariation("Classical", "3. Nc3 dxe4 4. Nxe4 Bf5", "Solid development of the light-squared bishop."),
                OpeningVariation("Advance", "3. e5 Bf5 4. Nf3 e6", "Black develops Bf5 cleanly outside the chain.")
            ),
            practiceFen = "rnbqkbnr/pp2pppp/2p5/3pP3/3P4/8/PPP2PPP/RNBQKBNR b KQkq - 0 3",
            practicePrompt = "White played 3. e5. Take advantage of playing ...c6 instead of ...e6 by activating your light-squared bishop.",
            practiceSolutionUci = "c8f5",
            practiceExplanation = "3...Bf5 gets the bishop outside the pawn chain before ...e6 locks the diagonal.",
            quiz = OpeningQuizQuestion(
                prompt = "After 3. e5 in the Caro-Kann, why is 3...Bf5 the defining move?",
                fen = "rnbqkbnr/pp2pppp/2p5/3pP3/3P4/8/PPP2PPP/RNBQKBNR b KQkq - 0 3",
                correctMoveUci = "c8f5",
                correctMoveSan = "Bf5",
                whyCorrect = "Bf5 develops the problem bishop outside the e6-d5 pawn chain, solving the main drawback of the French.",
                wrongMoveConsequences = mapOf(
                    "e6" to "3...e6 locks in the c8 bishop and loses a tempo compared to the French Defense (since you'll still want ...c5 later).",
                    "c5" to "3...c5 immediately loses a tempo since the c-pawn moved twice in 3 moves."
                )
            )
        ),
        OpeningEntry(
            id = "opening_scandinavian",
            name = "Scandinavian Defense",
            side = PieceColor.BLACK,
            eco = "B01",
            startingMovesSan = "1. e4 d5",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "White controls the center."),
                OpeningMoveStep("d5", "d7d5", "Immediately challenges e4 on move 1, forcing clarity in the center.")
            ),
            strategicIdeas = listOf(
                "Create a rock-solid Caro-Kann-like ...c6 + ...e6 structure.",
                "Develop the c8 bishop outside the pawn chain (...Bf5 or ...Bg4) early.",
                "Keep the queen active on a5 or d6 without letting White gain free tempos."
            ),
            typicalPawnStructure = "Open d-file with Black pawns on c6-e6 (very few weaknesses).",
            commonPlans = listOf(
                "After 2. exd5 Qxd5 3. Nc3, retreat to Qa5 or Qd6 (avoiding ...Qd8).",
                "Develop ...Nf6, ...Bf5/...Bg4, ...c6, ...e6, and ...O-O-O or ...O-O.",
                "Pin the f3 knight with ...Bg4 to fight for d4."
            ),
            commonMistakes = listOf(
                "Moving the queen repeatedly while White develops knights and bishops with tempo.",
                "Getting the queen trapped on b6/c5 by Na4 or b4.",
                "Forgetting ...c6 to give the Qa5 queen a safe retreat to c7."
            ),
            tacticalPatterns = listOf(
                "...Qa5 pin on White's c3 knight after ...Bb4.",
                "Counterattacks on d4 with ...Nc6 and ...O-O-O.",
                "Avoid leaving f7 exposed to Bc4 + Ne5."
            ),
            variations = listOf(
                OpeningVariation("Mainline Qa5", "2. exd5 Qxd5 3. Nc3 Qa5", "Classic active queen placement with ...c6 retreat."),
                OpeningVariation("Modern Nf6", "2. exd5 Nf6 3. d4 Nxd5", "Avoids early queen exposure.")
            ),
            practiceFen = "rnb1kbnr/ppp1pppp/8/3q4/8/2N5/PPPP1PPP/R1BQKBNR b KQkq - 1 3",
            practicePrompt = "White attacked your queen with 3. Nc3. Retreat to the most active square that pins c3 when needed and allows ...c6-c7 shelter.",
            practiceSolutionUci = "d5a5",
            practiceExplanation = "3...Qa5 keeps the queen active along the a5-e1 diagonal while preparing ...c6 and ...Bf5.",
            quiz = OpeningQuizQuestion(
                prompt = "After 2. exd5 Qxd5 3. Nc3, which queen move keeps activity while staying safe?",
                fen = "rnb1kbnr/ppp1pppp/8/3q4/8/2N5/PPPP1PPP/R1BQKBNR b KQkq - 1 3",
                correctMoveUci = "d5a5",
                correctMoveSan = "Qa5",
                whyCorrect = "Qa5 maintains pressure toward White's queenside and avoids further immediate knight tempos.",
                wrongMoveConsequences = mapOf(
                    "Qe5+" to "3...Qe5+ allows 4. Be2 and 5. Nf3, handing White easy development with tempo.",
                    "Qc6" to "3...Qc6 blocks your own c6 pawn and invites 4. Bb5 pinning the queen to the king!"
                )
            )
        ),
        OpeningEntry(
            id = "opening_kid",
            name = "King's Indian Defense",
            side = PieceColor.BLACK,
            eco = "E60",
            startingMovesSan = "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "White stakes central territory."),
                OpeningMoveStep("Nf6", "g8f6", "Controls e4 and d5 flexibly."),
                OpeningMoveStep("c4", "c2c4", "Expands on the queenside."),
                OpeningMoveStep("g6", "g7g6", "Prepares the dark-squared fianchetto."),
                OpeningMoveStep("Nc3", "b1c3", "Supports e4."),
                OpeningMoveStep("Bg7", "f8g7", "Claims the a1-h8 diagonal and prepares quick castling.")
            ),
            strategicIdeas = listOf(
                "Allow White a big center temporarily, then strike at it with ...e5 or ...c5.",
                "When the center locks (d4-d5 / e4 vs e5), launch a fierce kingside attack with ...f5-f4 and ...g5-g4!",
                "Use the g7 bishop as a tactical battering ram."
            ),
            typicalPawnStructure = "Locked KID Mar del Plata center (White d5-e4 vs Black d6-e5) creating opposite-wing attacks.",
            commonPlans = listOf(
                "Castle early, play ...d6 and ...e5.",
                "Move the f6 knight to d7 or h5 to unleash ...f7-f5.",
                "Sacrifice on h3 (...Bxh3) once ...g5-g4 breaks open White's kingside."
            ),
            commonMistakes = listOf(
                "Opening the queenside while White is already crushing on c5-c6.",
                "Playing ...f5 before closing or stabilizing the center.",
                "Neglecting ...a5 to slow down White's b4-c5 advance."
            ),
            tacticalPatterns = listOf(
                "King-hunt pawn storms (...f5-f4-g5-g4-h5).",
                "...Nxe4 tricks using the g7 bishop's discovered diagonal.",
                "Exchange sacrifices on f3."
            ),
            variations = listOf(
                OpeningVariation("Classical Variation", "4. e4 d6 5. Nf3 O-O 6. Be2 e5", "Sharp race: White attacks queenside, Black attacks kingside."),
                OpeningVariation("Sämisch", "4. e4 d6 5. f3 O-O", "White reinforces e4 and prepares Be3-Qd2-O-O-O.")
            ),
            practiceFen = "rnbqk2r/ppp1ppbp/3p1np1/8/2PPP3/2N2N2/PP3PPP/R1BQKB1R b KQkq - 0 5",
            practicePrompt = "White built a massive center (c4-d4-e4). Complete kingside safety first before launching your ...e5 break.",
            practiceSolutionUci = "e8g8",
            practiceExplanation = "5...O-O tucks the king away safely and prepares 6...e5 or 6...c5 without tactical king vulnerability.",
            quiz = OpeningQuizQuestion(
                prompt = "In the King's Indian Defense, what is Black's hallmark kingside pawn break once the center locks with d5?",
                fen = "rnbq1rk1/ppp2pbp/3p1np1/3Pp3/2P1P3/2N2N2/PP2BPPP/R1BQK2R b KQ - 0 7",
                correctMoveUci = "f6h5",
                correctMoveSan = "Nh5",
                whyCorrect = "Moving the knight (7...Nh5 or 7...Nd7 or 7...Ne8) clears the f-pawn so Black can launch ...f5 and storm White's kingside.",
                wrongMoveConsequences = mapOf(
                    "c6" to "7...c6 attacks the queenside where White is already stronger; you must generate counterplay on the kingside with ...f5.",
                    "Re8" to "7...Re8 leaves the f6 knight blocking the critical ...f5 break."
                )
            )
        ),
        OpeningEntry(
            id = "opening_nimzo",
            name = "Nimzo-Indian Defense",
            side = PieceColor.BLACK,
            eco = "E20",
            startingMovesSan = "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "Claims d4."),
                OpeningMoveStep("Nf6", "g8f6", "Prevents immediate e4."),
                OpeningMoveStep("c4", "c2c4", "Expands."),
                OpeningMoveStep("e6", "e7e6", "Opens the f8 bishop to pin c3."),
                OpeningMoveStep("Nc3", "b1c3", "Threatens e4."),
                OpeningMoveStep("Bb4", "f8b4", "Pins the c3 knight to the king, fighting for e4 with pieces rather than pawns!")
            ),
            strategicIdeas = listOf(
                "Control the e4 square indirectly by pinning the c3 knight.",
                "Inflict doubled c-pawns if White plays a3 (...Bxc3+ bxc3).",
                "Target White's static c4 pawn with ...c5, ...Nc6, ...b6, and ...Ba6."
            ),
            typicalPawnStructure = "Doubled c3/c4 pawns for White vs Black's flexible ...c5/...d6 dark-square blockade.",
            commonPlans = listOf(
                "Castle rapidly and strike the center with ...c5 and ...d5 (or ...d6 + ...e5).",
                "Play ...b6, ...Ba6, ...Nc6, ...Na5 to pile onto the weak c4 pawn.",
                "Maintain dark-square control around e4."
            ),
            commonMistakes = listOf(
                "Trading ...Bxc3+ without provocation when White hasn't spent a tempo on a3.",
                "Allowing White to play f3 + e4 without fighting back with ...d5 or ...c5.",
                "Getting trapped without pawn breaks on the c4/d4 complex."
            ),
            tacticalPatterns = listOf(
                "Ne4 outposts leveraging the pin on c3.",
                "Attacks on the c4 pawn before White consolidates.",
                "...Qa5 adding pressure to c3 and e1."
            ),
            variations = listOf(
                OpeningVariation("Rubinstein", "4. e3 O-O 5. Bd3 d5", "Classical central tension."),
                OpeningVariation("Sämisch", "4. a3 Bxc3+ 5. bxc3 c5", "Black immediately attacks the weakened c4 pawn.")
            ),
            practiceFen = "rnbqk2r/pppp1ppp/4pn2/8/1bPP4/P1N5/1P2PPPP/R1BQKBNR b KQkq - 0 4",
            practicePrompt = "White forced the issue with 4. a3. Inflict doubled c-pawns to create long-term structural targets.",
            practiceSolutionUci = "b4c3",
            practiceExplanation = "4...Bxc3+ doubles White's c-pawns; Black will follow with ...c5, ...Nc6, ...b6, and ...Ba6 to besiege c4.",
            quiz = OpeningQuizQuestion(
                prompt = "After 4. a3 in the Nimzo-Indian, why does Black willingly trade bishop for knight with 4...Bxc3+?",
                fen = "rnbqk2r/pppp1ppp/4pn2/8/1bPP4/P1N5/1P2PPPP/R1BQKBNR b KQkq - 0 4",
                correctMoveUci = "b4c3",
                correctMoveSan = "Bxc3+",
                whyCorrect = "Doubling White's c-pawns creates a permanent target on c4 that Black attacks with ...c5, ...Nc6, and ...Ba6.",
                wrongMoveConsequences = mapOf(
                    "Ba5" to "4...Ba5 walks into 5. b4 Bb6 6. c5! trapping the bishop!",
                    "Be7" to "4...Be7 retreats passively after spending a move to pin c3."
                )
            )
        ),
        OpeningEntry(
            id = "opening_qgd",
            name = "Queen's Gambit Declined",
            side = PieceColor.BLACK,
            eco = "D30",
            startingMovesSan = "1. d4 d5 2. c4 e6",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "Claims d4."),
                OpeningMoveStep("d5", "d7d5", "Holds equal central space."),
                OpeningMoveStep("c4", "c2c4", "Challenges d5 from the flank."),
                OpeningMoveStep("e6", "e7e6", "Defends d5 with a pawn so ...exd5 keeps a central foothold if White captures.")
            ),
            strategicIdeas = listOf(
                "Maintain a rock-solid d5 stronghold and avoid early weaknesses.",
                "Liberate the c8 bishop later using ...c5 or ...e5 pawn breaks.",
                "Neutralize White's queenside minority attack."
            ),
            typicalPawnStructure = "Orthodox e6-d5 chain, or Carlsbad exchange structure where White has a minority attack.",
            commonPlans = listOf(
                "Play ...Nf6, ...Be7, ...O-O, ...Nbd7, and ...c6 (or ...c5).",
                "Play ...h6 to ask the g5 bishop a question, followed by ...Nh7 or ...Ne4.",
                "Free the c8 bishop via ...b6 + ...Bb7 or ...dxc4 + ...Nd5."
            ),
            commonMistakes = listOf(
                "Falling into the Cambridge Springs / Elephant Trap by playing ...Nxd5 prematurely.",
                "Leaving the c8 bishop passive without preparing ...c5 or ...b6.",
                "Capturing ...dxc4 before White moves the f1 bishop (loses a tempo)."
            ),
            tacticalPatterns = listOf(
                "Elephant Trap: 4. Bg5 Nbd7 5. cxd5 exd5 6. Nxd5?? Nxd5 7. Bxd8 Bb4+ winning a piece!",
                "Unpinning with ...Nbd7 and ...Be7.",
                "Equalizing central trades on c4/e5."
            ),
            variations = listOf(
                OpeningVariation("Orthodox", "3. Nc3 Nf6 4. Bg5 Be7 5. e3 O-O", "Classical positional fortress."),
                OpeningVariation("Tarrasch", "3. Nc3 c5", "Active piece play accepting an isolated d5 pawn.")
            ),
            practiceFen = "rnbqkb1r/ppp2ppp/4pn2/3p4/2PP4/2N5/PP2PPPP/R1BQKBNR b KQkq - 2 3",
            practicePrompt = "White played 3. Nc3, preparing 4. Bg5. What solid bishop move breaks any future f6 pin in advance?",
            practiceSolutionUci = "f8e7",
            practiceExplanation = "Playing ...Be7 unpins the f6 knight immediately, preparing safe kingside castling.",
            quiz = OpeningQuizQuestion(
                prompt = "Why is 2...e6 played in the Queen's Gambit Declined instead of immediately 2...Nf6?",
                fen = "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq - 0 2",
                correctMoveUci = "e7e6",
                correctMoveSan = "e6",
                whyCorrect = "2...e6 ensures that after cxd5, Black recaptures with a pawn (...exd5) to keep a central pawn presence.",
                wrongMoveConsequences = mapOf(
                    "Nf6" to "2...Nf6? allows 3. cxd5 Nxd5 4. e4! driving the knight away and giving White a huge center.",
                    "Nc6" to "2...Nc6 blocks the c-pawn, harming Black's queenside counterplay."
                )
            )
        ),
        OpeningEntry(
            id = "opening_slav",
            name = "Slav Defense",
            side = PieceColor.BLACK,
            eco = "D10",
            startingMovesSan = "1. d4 d5 2. c4 c6",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "Claims d4."),
                OpeningMoveStep("d5", "d7d5", "Stands firm in the center."),
                OpeningMoveStep("c4", "c2c4", "Attacks d5."),
                OpeningMoveStep("c6", "c7c6", "Defends d5 with a pawn while leaving the c8 bishop free to develop to f5 or g4!")
            ),
            strategicIdeas = listOf(
                "Support d5 cleanly without blocking the light-squared c8 bishop.",
                "Threaten ...dxc4 followed by ...b5 in certain lines, or develop ...Bf5 before ...e6.",
                "Break with ...e5 or ...c5 once pieces are coordinated."
            ),
            typicalPawnStructure = "Solid Slav pawn triangle (c6-d5-e6) with an active light-squared bishop.",
            commonPlans = listOf(
                "Develop ...Nf6, ...Bf5 (when safe), ...e6, ...Nbd7, ...Be7.",
                "In Semi-Slav lines, fight sharply with ...dxc4 and ...b5 (Meran).",
                "Challenge White's center with ...c5 or ...e5."
            ),
            commonMistakes = listOf(
                "Playing ...Bf5 too early before ...Nf6 when White can hit b7 with Qb3.",
                "Grabbing ...dxc4 and trying to cling onto it blindly against a4.",
                "Allowing White a free e4 push without central tension."
            ),
            tacticalPatterns = listOf(
                "Defending b7 with ...Qb6 when White plays Qb3.",
                "Diagonal traps on f5/b7.",
                "...dxc4 followed by ...b5-...a6-...Bb7 counterplay."
            ),
            variations = listOf(
                OpeningVariation("Mainline Slav", "3. Nf3 Nf6 4. Nc3 dxc4 5. a4 Bf5", "Black develops Bf5 actively before ...e6."),
                OpeningVariation("Semi-Slav", "3. Nf3 Nf6 4. Nc3 e6", "Rich tactical battle leading to the Meran or Botvinnik.")
            ),
            practiceFen = "rnbqkbnr/pp2pppp/2p5/3p4/2PP4/5N2/PP2PPPP/RNBQKB1R b KQkq - 1 3",
            practicePrompt = "Develop your kingside knight toward the center, controlling e4 and preparing ...Bf5 or ...dxc4.",
            practiceSolutionUci = "g8f6",
            practiceExplanation = "3...Nf6 develops naturally, guards e4, and avoids premature ...Bf5 before White's queen threat on b3 is handled.",
            quiz = OpeningQuizQuestion(
                prompt = "What is the primary advantage of 2...c6 (Slav) over 2...e6 (QGD)?",
                fen = "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq - 0 2",
                correctMoveUci = "c7c6",
                correctMoveSan = "c6",
                whyCorrect = "2...c6 supports d5 while keeping the c8-h3 diagonal open so the light-squared bishop can develop actively.",
                wrongMoveConsequences = mapOf(
                    "dxc4" to "2...dxc4 surrenders the central d5 anchor immediately.",
                    "Bf5" to "2...Bf5?! 3. cxd5 Qxd5 4. Nc3 wins time against Black's queen."
                )
            )
        )
    )
}
