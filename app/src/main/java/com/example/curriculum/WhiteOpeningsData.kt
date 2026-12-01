package com.example.curriculum

import com.example.chess.PieceColor

object WhiteOpeningsData {
    val openings: List<OpeningEntry> = listOf(
        OpeningEntry(
            id = "opening_italian",
            name = "Italian Game",
            side = PieceColor.WHITE,
            eco = "C50",
            startingMovesSan = "1. e4 e5 2. Nf3 Nc6 3. Bc4",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "Claims central space and opens diagonals for the light-squared bishop and queen."),
                OpeningMoveStep("e5", "e7e5", "Black matches central territory and prevents White from effortlessly building an e4+d4 duo."),
                OpeningMoveStep("Nf3", "g1f3", "Develops the kingside knight toward the center while immediately attacking the undefended e5 pawn."),
                OpeningMoveStep("Nc6", "b8c6", "Develops naturally and defends e5 without blocking the dark-squared bishop."),
                OpeningMoveStep("Bc4", "f1c4", "Targets the vulnerable f7 square—defended only by the Black king—and prepares rapid kingside castling.")
            ),
            strategicIdeas = listOf(
                "Rapid piece development and early king safety via O-O.",
                "Pressure against the f7 pawn and the a2-g8 diagonal.",
                "Preparing a central c3 + d4 break in the Giuoco Piano."
            ),
            typicalPawnStructure = "Symmetrical e4/e5 center transforming into an open center after c3 and d4, or a quiet closed structure with d3 and Nbd2.",
            commonPlans = listOf(
                "Play c3 and d4 to seize the full center.",
                "Play d3, Nbd2-f1-g3 to maneuver the knight toward the kingside.",
                "Maintain the c4 bishop on b3 so it escapes tempo attacks from ...Na5."
            ),
            commonMistakes = listOf(
                "Playing early Ng5 without support when Black can counter with ...d5.",
                "Neglecting ...Bg4 pin on f3 by forgetting h3 or timely Be3.",
                "Allowing Black to play ...d5 cleanly without pressure on e5."
            ),
            tacticalPatterns = listOf(
                "Greek Gift or Bxf7+ sacrifices when the king lacks defenders.",
                "Fried Liver motifs on f7 against ...Nf6 and ...d5.",
                "Pinning the f6 knight with Bg5 after ...d6."
            ),
            variations = listOf(
                OpeningVariation("Giuoco Piano", "3...Bc5 4. c3 Nf6 5. d3", "Slow buildup with c3, d3, Nbd2-f1-g3 and central tension."),
                OpeningVariation("Two Knights Defense", "3...Nf6 4. d3", "Solid positional response avoiding sharp tactical gambits, or 4. Ng5 for immediate pressure on f7.")
            ),
            practiceFen = "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            practicePrompt = "In the Giuoco Piano (after 3...Bc5), prepare the classic central pawn duo while keeping your king flexible.",
            practiceSolutionUci = "c2c3",
            practiceExplanation = "4. c3 prepares 5. d4 with tempo against the c5 bishop and gives the c4 bishop a retreat square on c2/b3.",
            quiz = OpeningQuizQuestion(
                prompt = "Black just played 3...Bc5. Why is 4. c3 strong here?",
                fen = "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                correctMoveUci = "c2c3",
                correctMoveSan = "c3",
                whyCorrect = "c3 prepares an immediate d4 central strike while attacking the Bc5 and creating a safe b3/c2 shelter for your bishop.",
                wrongMoveConsequences = mapOf(
                    "Nc3" to "Nc3 blocks your c-pawn, preventing the classic c3-d4 central expansion.",
                    "d4" to "Playing d4 immediately without c3 loses a pawn after 4...exd4 5. Nxd4 Nxd4."
                )
            )
        ),
        OpeningEntry(
            id = "opening_ruy_lopez",
            name = "Ruy Lopez",
            side = PieceColor.WHITE,
            eco = "C60",
            startingMovesSan = "1. e4 e5 2. Nf3 Nc6 3. Bb5",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "Occupies the center and opens lines for development."),
                OpeningMoveStep("e5", "e7e5", "Claims equal central space."),
                OpeningMoveStep("Nf3", "g1f3", "Attacks e5 and prepares kingside castling."),
                OpeningMoveStep("Nc6", "b8c6", "Defends e5 and controls d4."),
                OpeningMoveStep("Bb5", "f1b5", "Applies indirect pressure to e5 by threatening the defender on c6.")
            ),
            strategicIdeas = listOf(
                "Long-term pressure on Black's e5 pawn and queenside structure.",
                "Building an unchallenged center with c3 and d4.",
                "Maneuvering Nbd2-f1-g3 (the Spanish Knight maneuver)."
            ),
            typicalPawnStructure = "Closed Spanish center (White pawns on c3-d4-e4 vs Black d6-e5) or Open/Exchange structures.",
            commonPlans = listOf(
                "Play O-O, Re1, c3, h3 (to prevent ...Bg4), and d4.",
                "Preserve the Spanish bishop via Ba4 and Bc2.",
                "Exploit dark-square holes after Black advances queenside pawns."
            ),
            commonMistakes = listOf(
                "Automatically taking Bxc6? too early without tactical gain (gives Black the bishop pair and easy ...dxc6 development).",
                "Forgetting ...b5! traps the bishop on b3 if a4/c3 haven't been prepared.",
                "Playing d4 before defending e4 with Re1."
            ),
            tacticalPatterns = listOf(
                "Noah's Ark Trap trapping White's light-squared bishop on b3 with ...a6, ...b5, ...c5, ...c4.",
                "Pinning ...Nf6 with Bg5 once Re1 supports e4.",
                "Central tactical discoveries along the e-file."
            ),
            variations = listOf(
                OpeningVariation("Morphy Defense", "3...a6 4. Ba4 Nf6 5. O-O", "Mainline battle for central control."),
                OpeningVariation("Berlin Defense", "3...Nf6 4. O-O Nxe4", "Endgame-oriented solid defense for Black.")
            ),
            practiceFen = "r1bqkbnr/1ppp1ppp/p1n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 0 4",
            practicePrompt = "Black played 3...a6 challenging your bishop. Maintain pressure on the a4-e8 diagonal without surrendering the bishop pair.",
            practiceSolutionUci = "b5a4",
            practiceExplanation = "4. Ba4 keeps the pin potential against c6 and avoids helping Black develop cleanly with ...dxc6.",
            quiz = OpeningQuizQuestion(
                prompt = "After 3...a6, which move maintains Spanish tension without helping Black's development?",
                fen = "r1bqkbnr/1ppp1ppp/p1n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 0 4",
                correctMoveUci = "b5a4",
                correctMoveSan = "Ba4",
                whyCorrect = "Ba4 keeps the bishop active on the a4-e8 diagonal and preserves the pin threat once Black's d-pawn moves.",
                wrongMoveConsequences = mapOf(
                    "Bxc6" to "4. Bxc6 dxc6 5. Nxe5? fails to 5...Qd4! forking knight and e4 pawn, and simply hands Black the bishop pair.",
                    "Bc4" to "4. Bc4 hands Black an extra tempo with ...a6 already played."
                )
            )
        ),
        OpeningEntry(
            id = "opening_scotch",
            name = "Scotch Game",
            side = PieceColor.WHITE,
            eco = "C45",
            startingMovesSan = "1. e4 e5 2. Nf3 Nc6 3. d4",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "Claims the e4 central square."),
                OpeningMoveStep("e5", "e7e5", "Challenges the center."),
                OpeningMoveStep("Nf3", "g1f3", "Attacks e5."),
                OpeningMoveStep("Nc6", "b8c6", "Defends e5."),
                OpeningMoveStep("d4", "d2d4", "Immediately blasts open the center, forcing Black to concede central tension.")
            ),
            strategicIdeas = listOf(
                "Immediate central space advantage with an unopposed e4 pawn after ...exd4 Nxd4.",
                "Open lines for rapid queen and bishop development.",
                "Avoiding dense Ruy Lopez theory while keeping sharp initiative."
            ),
            typicalPawnStructure = "Open central d-file with White retaining an e4 pawn vs Black's d6/d7 structure.",
            commonPlans = listOf(
                "Recapture Nxd4 and follow with Nxc6 bxc6 Bd3/e5.",
                "Castle queenside in the Mieses or Classical lines for a direct kingside pawn storm.",
                "Use the half-open d-file for rooks."
            ),
            commonMistakes = listOf(
                "Allowing ...Bc5 and ...Qf6 without protecting d4.",
                "Overextending e4-e5 before pieces are developed.",
                "Misplacing the queen prematurely on d4 where ...Nc6 gains tempo."
            ),
            tacticalPatterns = listOf(
                "Pins along the e-file and c4-f7 diagonal.",
                "Qxd4 Qxd4?? trades or central forks with Nxc6.",
                "e4-e5 central breaks hitting f6."
            ),
            variations = listOf(
                OpeningVariation("Classical Variation", "3...exd4 4. Nxd4 Bc5", "Pressuring d4 immediately; White replies 5. Be3 or 5. Nb3."),
                OpeningVariation("Schmidt Variation", "3...exd4 4. Nxd4 Nf6", "Counterattacking e4; White plays 5. Nxc6 bxc6 6. e5.")
            ),
            practiceFen = "r1bqkbnr/pppp1ppp/2n5/8/3pP3/5N2/PPP2PPP/RNBQKB1R w KQkq - 0 4",
            practicePrompt = "Black accepted the central exchange with 3...exd4. Reclaim the central square with piece activity.",
            practiceSolutionUci = "f3d4",
            practiceExplanation = "4. Nxd4 centralizes the knight with strong control and opens lines for both bishops.",
            quiz = OpeningQuizQuestion(
                prompt = "After 3...exd4, what is White's principled recapture?",
                fen = "r1bqkbnr/pppp1ppp/2n5/8/3pP3/5N2/PPP2PPP/RNBQKB1R w KQkq - 0 4",
                correctMoveUci = "f3d4",
                correctMoveSan = "Nxd4",
                whyCorrect = "Nxd4 wins back the pawn immediately while centralizing the knight and opening the d-file.",
                wrongMoveConsequences = mapOf(
                    "Qxd4" to "4. Qxd4 allows 4...Nxd4? Wait—4...Nxd4 isn't legal? No, Nc6 takes d4! Losing the queen immediately!",
                    "c3" to "4. c3 enters the Scotch Gambit, sacrificing a pawn—valid as a gambit, though Nxd4 is the principled mainline."
                )
            )
        ),
        OpeningEntry(
            id = "opening_queens_gambit",
            name = "Queen's Gambit",
            side = PieceColor.WHITE,
            eco = "D06",
            startingMovesSan = "1. d4 d5 2. c4",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "Establishes a well-protected central pawn and opens the dark-squared bishop."),
                OpeningMoveStep("d5", "d7d5", "Stakes equal claim in the center and stops e4."),
                OpeningMoveStep("c4", "c2c4", "Attacks Black's d5 pawn from the flank to deflect it from the center.")
            ),
            strategicIdeas = listOf(
                "Deflect Black's d5 pawn so White can occupy e4.",
                "Use the half-open c-file for queenside pressure (minority attack).",
                "Develop knights to c3 and f3 behind the c4/d4 pawns."
            ),
            typicalPawnStructure = "Carlsbad structure (White c-d pawns vs Black e-d pawns), Isolated Queen's Pawn (IQP), or Slav wall.",
            commonPlans = listOf(
                "Play Nc3, Nf3, Bg5 pinning f6, and e3.",
                "In Carlsbad structures, execute b4-b5 minority attack on the queenside.",
                "Target weak c6/d5 dark squares."
            ),
            commonMistakes = listOf(
                "Playing Nc3 before c4 in closed d4 openings (blocks the c-pawn!).",
                "Panicking if Black plays 2...dxc4—the pawn cannot be safely held after 3. e3 or 3. e4.",
                "Opening the center before castling."
            ),
            tacticalPatterns = listOf(
                "Elephant Trap: ...Nxd5?? allows Nxd5 Qxd5?? Bb5+ winning the queen.",
                "Qa4+ recovering the c4 pawn if Black tries 3...b5.",
                "Ne5 outposts supported by Bg5 pressure."
            ),
            variations = listOf(
                OpeningVariation("Queen's Gambit Declined", "2...e6 3. Nc3 Nf6 4. Bg5", "Classical battle over d5 and e4."),
                OpeningVariation("Queen's Gambit Accepted", "2...dxc4 3. Nf3 Nf6 4. e3", "Black concedes the center for quick piece play.")
            ),
            practiceFen = "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq - 0 2",
            practicePrompt = "See how Black's 2...dxc4 creates a tactical test: if White plays 3. e3 b5?, what move undermines Black's greedy queenside?",
            practiceSolutionUci = "d5c4",
            practiceExplanation = "Understanding both sides: 2...dxc4 accepts the gambit temporarily, allowing White to build a strong e4/e3 center.",
            quiz = OpeningQuizQuestion(
                prompt = "White plays 1. d4 d5. Why is 2. c4 played before 2. Nc3?",
                fen = "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq - 0 2",
                correctMoveUci = "c2c4",
                correctMoveSan = "c4",
                whyCorrect = "Advancing c4 first challenges d5 and keeps the c-pawn mobile ahead of the Nc3 knight.",
                wrongMoveConsequences = mapOf(
                    "Nc3" to "2. Nc3 blocks the c2 pawn, depriving White of the c4 lever against Black's center.",
                    "e4" to "2. e4?! dxe4 hands over a central pawn without compensation."
                )
            )
        ),
        OpeningEntry(
            id = "opening_london",
            name = "London System",
            side = PieceColor.WHITE,
            eco = "D02",
            startingMovesSan = "1. d4 d5 2. Bf4",
            moveSteps = listOf(
                OpeningMoveStep("d4", "d2d4", "Claims central control on dark squares."),
                OpeningMoveStep("d5", "d7d5", "Stabilizes Black's center."),
                OpeningMoveStep("Bf4", "c1f4", "Develops the dark-squared bishop outside the pawn chain BEFORE playing e3.")
            ),
            strategicIdeas = listOf(
                "Construct a rock-solid d4-e3-c3 pawn pyramid.",
                "Plant a knight on the e5 outpost supported by f4 and Nf3.",
                "Avoid memorizing sharp theoretical traps while retaining flexible kingside attacks."
            ),
            typicalPawnStructure = "Slav/London pyramid (c3-d4-e3) controlling e5 and supporting a kingside attack.",
            commonPlans = listOf(
                "Develop Nf3, e3, Bd3, Nbd2, c3, and O-O.",
                "Place the knight on e5 and launch h4-h5 or g4 if Black castles kingside.",
                "Meet ...c5 with c3 to maintain a rock-solid d4 anchor."
            ),
            commonMistakes = listOf(
                "Playing e3 BEFORE Bf4, trapping the dark-squared bishop inside the pawn chain.",
                "Ignoring ...Qb6 hitting b2 when Bf4 leaves c1.",
                "Playing on autopilot without reacting to ...c5 and ...Nc6 pressure on d4."
            ),
            tacticalPatterns = listOf(
                "Bxh7+ Greek Gift sacrifice once Bd3, Nf3, and Qd1 coordinate.",
                "Bh2 retreat preserving the key London bishop along the b8-h2 diagonal after ...Bd6.",
                "Ne5 forks and f4-f5 breakthroughs."
            ),
            variations = listOf(
                OpeningVariation("Mainline vs ...c5", "2...Nf6 3. e3 c5 4. c3", "Solid triangular defense of d4."),
                OpeningVariation("Jobava London", "2. Nc3 Nf6 3. Bf4", "Aggressive knight-first setup targeting Nb5 and e4.")
            ),
            practiceFen = "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq - 0 2",
            practicePrompt = "Develop your dark-squared bishop outside the pawn chain before locking it in with e3.",
            practiceSolutionUci = "c1f4",
            practiceExplanation = "2. Bf4 secures an active diagonal for the c1 bishop before 3. e3 builds the London pawn triangle.",
            quiz = OpeningQuizQuestion(
                prompt = "Why does the London System play 2. Bf4 before 3. e3?",
                fen = "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq - 0 2",
                correctMoveUci = "c1f4",
                correctMoveSan = "Bf4",
                whyCorrect = "Developing Bf4 first ensures the bishop isn't imprisoned behind the e3 pawn.",
                wrongMoveConsequences = mapOf(
                    "e3" to "2. e3 locks the c1 bishop behind your own pawns, turning it into a passive 'tall pawn'.",
                    "Bg5" to "2. Bg5 can be met by ...f6 or ...c6/...Qb6 without achieving the e5 control Bf4 provides."
                )
            )
        ),
        OpeningEntry(
            id = "opening_english",
            name = "English Opening",
            side = PieceColor.WHITE,
            eco = "A10",
            startingMovesSan = "1. c4",
            moveSteps = listOf(
                OpeningMoveStep("c4", "c2c4", "Controls d5 from the flank and opens options for reversed Sicilian structures.")
            ),
            strategicIdeas = listOf(
                "Control the d5 square asymmetrically without committing the d-pawn early.",
                "Fianchetto the light-squared bishop to g2 to dominate the h1-a8 long diagonal.",
                "Play a Sicilian Defense with an extra tempo against 1...e5."
            ),
            typicalPawnStructure = "Botvinnik triangle (c4-d3-e4) or Hedgehog/Symmetrical flank battle.",
            commonPlans = listOf(
                "Develop Nc3, g3, Bg2, Nf3, and O-O.",
                "Prepare b4 queenside minority expansion or d4 central break.",
                "Pile pressure onto d5 with Nc3 and Bg2."
            ),
            commonMistakes = listOf(
                "Allowing ...e5 and ...d5 uncontested in the center.",
                "Blocking the g2 bishop's diagonal with an ill-timed d4 without preparation.",
                "Neglecting king safety while pushing queenside pawns."
            ),
            tacticalPatterns = listOf(
                "Long-diagonal pins on c6/b7 by the g2 bishop.",
                "b4-b5 undermining the c6 knight defending e5/d4.",
                "Central breaks with d4 or f4."
            ),
            variations = listOf(
                OpeningVariation("Reversed Sicilian", "1. c4 e5 2. Nc3 Nf6 3. g3", "White plays Dragon/Closed Sicilian setups a tempo up."),
                OpeningVariation("Symmetrical English", "1. c4 c5 2. Nc3 Nc6 3. g3", "Positional fight for the d4/d5 squares.")
            ),
            practiceFen = "rnbqkbnr/pppp1ppp/8/4p3/2P5/8/PP1PPPPP/RNBQKBNR w KQkq - 0 2",
            practicePrompt = "After 1...e5, reinforce control over the d5 square with natural queenside development.",
            practiceSolutionUci = "b1c3",
            practiceExplanation = "2. Nc3 increases control over d5 and e4 while keeping d3/g3 plans completely flexible.",
            quiz = OpeningQuizQuestion(
                prompt = "After 1. c4 e5, which move best reinforces d5 control in the English?",
                fen = "rnbqkbnr/pppp1ppp/8/4p3/2P5/8/PP1PPPPP/RNBQKBNR w KQkq - 0 2",
                correctMoveUci = "b1c3",
                correctMoveSan = "Nc3",
                whyCorrect = "Nc3 adds a second piece controlling d5 and prepares g3-Bg2.",
                wrongMoveConsequences = mapOf(
                    "d4" to "2. d4?! exd4 3. Qxd4 Nc6 gives Black easy development with tempo against the queen.",
                    "a3" to "2. a3 is far too slow and surrenders central initiative."
                )
            )
        ),
        OpeningEntry(
            id = "opening_vienna",
            name = "Vienna Game",
            side = PieceColor.WHITE,
            eco = "C25",
            startingMovesSan = "1. e4 e5 2. Nc3",
            moveSteps = listOf(
                OpeningMoveStep("e4", "e2e4", "Occupies the center and opens lines."),
                OpeningMoveStep("e5", "e7e5", "Black mirrors the central stake."),
                OpeningMoveStep("Nc3", "b1c3", "Defends e4 flexibly, keeps the f-pawn free for an f4 attack, and guards d5.")
            ),
            strategicIdeas = listOf(
                "Prepare f2-f4 (a safer King's Gambit) once Nc3 prevents ...Qh4+ disasters.",
                "Use Bc4 + d3 + f4 to generate a fierce kingside assault.",
                "Side-step Petroff/Ruy Lopez theory while keeping dynamic play."
            ),
            typicalPawnStructure = "King's Gambit / Open e4-f4 attacking chain targeting f7 and the f-file.",
            commonPlans = listOf(
                "Play Bc4, d3, and f4 to open the f-file after O-O.",
                "In the Vienna Gambit (2...Nf6 3. f4), punish 3...exf4? with 4. e5.",
                "Develop Nge2 or Nf3 depending on whether f4 has been pushed."
            ),
            commonMistakes = listOf(
                "Playing f4 without checking ...d5 central counterstrikes.",
                "Allowing ...Nxe4! tactics when Bc4 is unprotected.",
                "Forgetting to castle before opening the f-file."
            ),
            tacticalPatterns = listOf(
                "e4-e5 chasing Black's f6 knight back to g8.",
                "f4xe5 opening the f-file for Rf1 attacking f7.",
                "Nd5 outposts when Black weakens c6/f6."
            ),
            variations = listOf(
                OpeningVariation("Vienna Gambit", "2...Nf6 3. f4 d5", "Sharp struggle for the center; White plays 4. fxe5 Nxe4 5. Nf3."),
                OpeningVariation("Stanley / Quiet Vienna", "2...Nc6 3. Bc4 Nf6 4. d3", "Solid kingside buildup preparing f4.")
            ),
            practiceFen = "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/2N5/PPPP1PPP/R1BQKBNR w KQkq - 2 3",
            practicePrompt = "Black played 2...Nf6 attacking e4. Launch the signature Vienna Gambit flank break.",
            practiceSolutionUci = "f2f4",
            practiceExplanation = "3. f4 immediately challenges Black's e5 stronghold; if 3...exf4, 4. e5 chases the knight.",
            quiz = OpeningQuizQuestion(
                prompt = "Why is 3. f4 stronger here than playing 2. f4 (King's Gambit) immediately?",
                fen = "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/2N5/PPPP1PPP/R1BQKBNR w KQkq - 2 3",
                correctMoveUci = "f2f4",
                correctMoveSan = "f4",
                whyCorrect = "Because Nc3 already guards e4 and Nf6 is committed, 3. f4 avoids ...Qh4+ checks and enables e4-e5.",
                wrongMoveConsequences = mapOf(
                    "d4" to "3. d4 allows 3...exd4 4. Qxd4 Nc6 chasing the queen with tempo.",
                    "a3" to "3. a3 wastes time while Black comfortably develops ...Bc5 and ...O-O."
                )
            )
        ),
        OpeningEntry(
            id = "opening_kia",
            name = "King's Indian Attack",
            side = PieceColor.WHITE,
            eco = "A07",
            startingMovesSan = "1. Nf3 d5 2. g3",
            moveSteps = listOf(
                OpeningMoveStep("Nf3", "g1f3", "Controls e5 and d4 flexibly without revealing pawn structure."),
                OpeningMoveStep("d5", "d7d5", "Claims space in the center."),
                OpeningMoveStep("g3", "g2g3", "Prepares Bg2 fianchetto to pressure the center from afar.")
            ),
            strategicIdeas = listOf(
                "Adopt a universal, rock-solid setup (Nf3, g3, Bg2, d3, O-O, Nbd2, e4).",
                "Build a kingside pawn storm with e4-e5, h4, Nh2-g4 against ...e6/...c5.",
                "Protect the king behind a fianchetto fortress before striking."
            ),
            typicalPawnStructure = "Reversed King's Indian (White pawns on d3-e4-g3 vs Black d5-c5-e6).",
            commonPlans = listOf(
                "Castle early, play d3, Nbd2, Re1, and e4.",
                "Advance e4-e5 to gain kingside space and drive away Black's f6 defender.",
                "Swing Nf1-h2-g4 or Qe2 to aim directly at Black's castled king."
            ),
            commonMistakes = listOf(
                "Playing e4 too early before d3 and Nbd2 defend it.",
                "Ignoring Black's queenside ...b5-b4 expansion.",
                "Trading off the precious g2 fianchetto bishop unnecessarily."
            ),
            tacticalPatterns = listOf(
                "e5-e6 pawn sacrifices cracking open the f7/g6 kingside.",
                "Ng5/Qh5 battery once the e4-e5 wedge clears f6.",
                "Long diagonal pins from Bg2."
            ),
            variations = listOf(
                OpeningVariation("Mainline vs French Setup", "1. Nf3 d5 2. g3 Nf6 3. Bg2 e6 4. O-O", "Classic Fischer-style kingside buildup."),
                OpeningVariation("Reversed Grünfeld", "2...c5 3. Bg2 Nc6 4. d4", "White breaks with d4 into a favorable reversed Grünfeld.")
            ),
            practiceFen = "rnbqkb1r/ppp1pppp/5n2/3p4/8/5NP1/PPPPPP1P/RNBQKB1R w KQkq - 1 3",
            practicePrompt = "Complete the kingside fianchetto to seize the h1-a8 diagonal and prepare castling.",
            practiceSolutionUci = "f1g2",
            practiceExplanation = "3. Bg2 anchors kingside safety and exerts quiet long-term pressure against d5 and b7.",
            quiz = OpeningQuizQuestion(
                prompt = "In the King's Indian Attack, which move completes the fianchetto before O-O and d3?",
                fen = "rnbqkb1r/ppp1pppp/5n2/3p4/8/5NP1/PPPPPP1P/RNBQKB1R w KQkq - 1 3",
                correctMoveUci = "f1g2",
                correctMoveSan = "Bg2",
                whyCorrect = "Bg2 places the bishop on the long diagonal and clears the path for O-O.",
                wrongMoveConsequences = mapOf(
                    "d4" to "3. d4 abandons the hypermodern King's Indian Attack setup and allows Black to challenge g3.",
                    "c4" to "3. c4 dxc4 gives Black central targets before White has castled."
                )
            )
        )
    )
}
