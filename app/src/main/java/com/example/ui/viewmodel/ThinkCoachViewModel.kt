package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBoardState
import com.example.chess.ChessMove
import com.example.chess.ChessMoveGenerator
import com.example.chess.ChessSearchEngine
import com.example.chess.PgnCodec
import com.example.curriculum.EndgameAndCoachData
import com.example.curriculum.ThinkScenario
import com.example.curriculum.ThinkTrainingMode
import com.example.data.AiCoachProvider
import com.example.data.AiCoachService
import com.example.data.ThinkCoachAiFeedback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ThinkStep(val number: Int, val title: String) {
    STEP_1_UNDERSTAND(1, "Understand the Position"),
    STEP_2_THREATS(2, "Identify Opponent Threats"),
    STEP_3_CANDIDATES(3, "Generate 2-3 Candidate Moves"),
    STEP_4_VARIATIONS(4, "Calculate Variations"),
    STEP_5_EVALUATE(5, "Evaluate the Position"),
    STEP_6_SELECT_MOVE(6, "Select the Best Move"),
    STEP_7_FEEDBACK(7, "Coaching Feedback")
}

data class ThinkCoachUiState(
    val selectedMode: ThinkTrainingMode = ThinkTrainingMode.BEGINNER_GUIDED,
    val scenario: ThinkScenario = EndgameAndCoachData.thinkScenarios.first(),
    val boardState: ChessBoardState = ChessBoardState.fromFen(EndgameAndCoachData.thinkScenarios.first().fen),
    val currentStep: ThinkStep = ThinkStep.STEP_1_UNDERSTAND,
    val selectedUnderstandOption: String? = null,
    val selectedThreatOption: String? = null,
    val candidateMovesSan: List<String> = emptyList(),
    val calculationNotes: String = "",
    val selectedEvalOption: String? = null,
    val chosenMove: ChessMove? = null,
    val chosenMoveSan: String? = null,
    val revealedHintsCount: Int = 0,
    val engineEvalFormatted: String = "",
    val isLoadingAiFeedback: Boolean = false,
    val aiFeedback: ThinkCoachAiFeedback? = null,
    val aiFeedbackError: String? = null,
    val coachFollowupQuestion: String = "",
    val coachFollowupReply: String? = null,
    val isAskingCoach: Boolean = false
)

class ThinkCoachViewModel(
    private val aiCoachService: AiCoachService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ThinkCoachUiState())
    val uiState: StateFlow<ThinkCoachUiState> = _uiState.asStateFlow()

    fun selectMode(mode: ThinkTrainingMode) {
        val scenario = EndgameAndCoachData.thinkScenarios.firstOrNull { it.mode == mode }
            ?: EndgameAndCoachData.thinkScenarios.first()
        loadScenario(scenario, mode)
    }

    fun loadScenarioById(id: String) {
        val scenario = EndgameAndCoachData.thinkScenarios.firstOrNull { it.id == id } ?: return
        loadScenario(scenario, scenario.mode)
    }

    private fun loadScenario(scenario: ThinkScenario, mode: ThinkTrainingMode) {
        _uiState.value = ThinkCoachUiState(
            selectedMode = mode,
            scenario = scenario,
            boardState = ChessBoardState.fromFen(scenario.fen)
        )
    }

    fun selectUnderstandOption(option: String) {
        _uiState.update { it.copy(selectedUnderstandOption = option) }
    }

    fun selectThreatOption(option: String) {
        _uiState.update { it.copy(selectedThreatOption = option) }
    }

    fun selectEvalOption(option: String) {
        _uiState.update { it.copy(selectedEvalOption = option) }
    }

    fun updateCalculationNotes(notes: String) {
        _uiState.update { it.copy(calculationNotes = notes) }
    }

    fun revealNextHint() {
        _uiState.update { cur ->
            val maxHints = cur.scenario.progressiveHints.size
            cur.copy(revealedHintsCount = (cur.revealedHintsCount + 1).coerceAtMost(maxHints))
        }
    }

    fun goToStep(step: ThinkStep) {
        _uiState.update { it.copy(currentStep = step) }
    }

    fun advanceStep() {
        val cur = _uiState.value
        val next = ThinkStep.entries.getOrNull(cur.currentStep.ordinal + 1) ?: return
        _uiState.update { it.copy(currentStep = next) }
    }

    fun toggleCandidateMove(move: ChessMove) {
        val state = _uiState.value.boardState
        val san = PgnCodec.toSan(state, move)
        _uiState.update { cur ->
            val list = cur.candidateMovesSan.toMutableList()
            if (list.contains(san)) {
                list.remove(san)
            } else if (list.size < 4) {
                list.add(san)
            }
            cur.copy(candidateMovesSan = list)
        }
    }

    fun addRecommendedCandidate(uci: String) {
        val state = _uiState.value.boardState
        val move = ChessMoveGenerator.findMove(state, uci) ?: return
        val san = PgnCodec.toSan(state, move)
        _uiState.update { cur ->
            if (cur.candidateMovesSan.contains(san) || cur.candidateMovesSan.size >= 4) cur
            else cur.copy(candidateMovesSan = cur.candidateMovesSan + san)
        }
    }

    fun submitFinalMove(move: ChessMove, provider: AiCoachProvider, onCompleted: () -> Unit) {
        val cur = _uiState.value
        val san = PgnCodec.toSan(cur.boardState, move)
        val afterBoard = cur.boardState.applyMove(move)
        _uiState.update {
            it.copy(
                boardState = afterBoard,
                chosenMove = move,
                chosenMoveSan = san,
                currentStep = ThinkStep.STEP_7_FEEDBACK,
                isLoadingAiFeedback = true,
                aiFeedbackError = null
            )
        }

        viewModelScope.launch {
            val engineEval = withContext(Dispatchers.Default) {
                ChessSearchEngine.evaluatePosition(ChessBoardState.fromFen(cur.scenario.fen), depth = 3, timeLimitMs = 450L)
            }
            val formattedEval = engineEval.formatScore()
            _uiState.update { it.copy(engineEvalFormatted = formattedEval) }

            val reasoning = buildString {
                cur.selectedUnderstandOption?.let { append("Position: $it. ") }
                cur.selectedThreatOption?.let { append("Threat: $it. ") }
                if (cur.calculationNotes.isNotBlank()) append("Notes: ${cur.calculationNotes}. ")
                cur.selectedEvalOption?.let { append("Eval: $it") }
            }

            aiCoachService.generateThinkStepFeedback(
                provider = provider,
                fen = cur.scenario.fen,
                playerMoveSan = san,
                bestMoveSan = cur.scenario.bestMoveSan,
                engineEvalFormatted = formattedEval,
                playerReasoning = reasoning,
                candidateMoves = cur.candidateMovesSan,
                modeName = cur.selectedMode.title
            ).onSuccess { feedback ->
                _uiState.update {
                    it.copy(isLoadingAiFeedback = false, aiFeedback = feedback)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingAiFeedback = false,
                        aiFeedbackError = err.localizedMessage ?: "AI Coach unavailable."
                    )
                }
            }
            onCompleted()
        }
    }

    fun retryScenario() {
        loadScenario(_uiState.value.scenario, _uiState.value.selectedMode)
    }

    fun updateFollowupQuestion(q: String) {
        _uiState.update { it.copy(coachFollowupQuestion = q) }
    }

    fun askCoachFollowup(provider: AiCoachProvider) {
        val cur = _uiState.value
        val q = cur.coachFollowupQuestion.trim()
        if (q.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAskingCoach = true) }
            aiCoachService.askCoachQuestion(provider, cur.scenario.fen, q)
                .onSuccess { reply ->
                    _uiState.update {
                        it.copy(isAskingCoach = false, coachFollowupReply = reply, coachFollowupQuestion = "")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isAskingCoach = false, coachFollowupReply = "Coach error: ${err.localizedMessage}")
                    }
                }
        }
    }

    class Factory(private val aiCoachService: AiCoachService) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ThinkCoachViewModel(aiCoachService) as T
    }
}
