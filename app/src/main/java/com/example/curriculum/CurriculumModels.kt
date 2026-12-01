package com.example.curriculum

import com.example.chess.PieceColor

data class MindMapTopic(
    val id: String,
    val branchId: String,
    val title: String,
    val summary: String,
    val phaseNumber: Int,
    val targetModule: String, // "OPENING", "TACTICS", "CHECKMATE", "ENDGAME", "THINK", "LIBRARY", "ANALYSIS"
    val targetItemId: String = "",
    val prerequisiteIds: List<String> = emptyList()
)

data class MindMapBranch(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val topics: List<MindMapTopic>
)

data class OpeningMoveStep(
    val san: String,
    val uci: String,
    val explanation: String
)

data class OpeningVariation(
    val name: String,
    val lineSan: String,
    val idea: String
)

data class OpeningQuizQuestion(
    val prompt: String,
    val fen: String,
    val correctMoveUci: String,
    val correctMoveSan: String,
    val whyCorrect: String,
    val wrongMoveConsequences: Map<String, String> // SAN or fallback explanation
)

data class OpeningEntry(
    val id: String,
    val name: String,
    val side: PieceColor,
    val eco: String,
    val startingMovesSan: String,
    val moveSteps: List<OpeningMoveStep>,
    val strategicIdeas: List<String>,
    val typicalPawnStructure: String,
    val commonPlans: List<String>,
    val commonMistakes: List<String>,
    val tacticalPatterns: List<String>,
    val variations: List<OpeningVariation>,
    val practiceFen: String,
    val practicePrompt: String,
    val practiceSolutionUci: String,
    val practiceExplanation: String,
    val quiz: OpeningQuizQuestion
)

enum class ThinkTrainingMode(val title: String, val subtitle: String) {
    BEGINNER_GUIDED("Beginner Guided", "Step-by-step scaffolding for threats and hanging pieces"),
    INTERMEDIATE_POSITIONAL("Positional Thinking", "Pawn structure, outposts, and improving the worst piece"),
    ADVANCED_TACTICAL("Advanced Calculation", "Deep forcing lines, sacrifices, and zwischenzug"),
    DEFENSIVE_THINKING("Defensive Thinking", "Prophylaxis, neutralizing threats, and counterplay"),
    ATTACK_PLANNING("Attack Planning", "King safety evaluation, piece coordination, and breakthroughs")
}

data class ThinkScenario(
    val id: String,
    val title: String,
    val mode: ThinkTrainingMode,
    val fen: String,
    val questionUnderstandKingSafety: String,
    val expectedUnderstandOption: String,
    val understandOptions: List<String>,
    val threatQuestion: String,
    val expectedThreatOption: String,
    val threatOptions: List<String>,
    val recommendedCandidatesUci: List<String>,
    val variationPrompt: String,
    val expectedEvalSummary: String,
    val evalOptions: List<String>,
    val bestMoveUci: String,
    val bestMoveSan: String,
    val progressiveHints: List<String>,
    val coachSummary: String
)

data class CheckmatePatternEntry(
    val id: String,
    val name: String,
    val category: String, // "Classic Pattern", "Mate in 1", "Mate in 2", "Mate in 3", "Defend", "Threat"
    val demoFen: String,
    val demoMovesUci: List<String>,
    val ideaExplanation: String,
    val pieceRoles: List<String>,
    val puzzleFen: String,
    val puzzlePrompt: String,
    val solutionMovesUci: List<String>,
    val solutionExplanation: String,
    val difficulty: Int
)

data class TacticalPuzzleEntry(
    val id: String,
    val title: String,
    val theme: String,
    val difficulty: Int, // 1..5
    val ratingEstimate: Int,
    val fen: String,
    val prompt: String,
    val solutionMovesUci: List<String>,
    val hints: List<String>,
    val explanation: String
)

data class EndgameLessonEntry(
    val id: String,
    val title: String,
    val category: String,
    val fen: String,
    val conceptExplanation: String,
    val whyWinOrDraw: String,
    val exercisePrompt: String,
    val solutionMovesUci: List<String>,
    val hint: String,
    val postMoveExplanation: String
)

data class RoadmapPhase(
    val phaseNumber: Int,
    val title: String,
    val objective: String,
    val topicIds: List<String>
)

data class KnowledgeConcept(
    val id: String,
    val title: String,
    val category: String,
    val definition: String,
    val simpleExplanation: String,
    val exampleFen: String,
    val realisticExample: String,
    val commonMistakes: String,
    val exercisePrompt: String,
    val exerciseSolutionUci: String,
    val exerciseExplanation: String
)
