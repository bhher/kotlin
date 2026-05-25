package com.kotlinlearning.quiz

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QuizUiState(
    val currentIndex: Int = 0,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
) {
    val currentQuestion: QuizQuestion?
        get() = kotlinQuizQuestions.getOrNull(currentIndex)

    val totalQuestions: Int = kotlinQuizQuestions.size
}

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun submitAnswer(choiceIndex: Int) {
        val state = _uiState.value
        if (state.isFinished || state.lastAnswerCorrect != null) return
        val question = state.currentQuestion ?: return
        val correct = choiceIndex == question.correctIndex
        _uiState.update {
            it.copy(
                lastAnswerCorrect = correct,
                score = if (correct) it.score + 1 else it.score,
            )
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.currentIndex < kotlinQuizQuestions.lastIndex) {
                state.copy(
                    currentIndex = state.currentIndex + 1,
                    lastAnswerCorrect = null,
                )
            } else {
                state.copy(isFinished = true, lastAnswerCorrect = null)
            }
        }
    }

    fun restart() {
        _uiState.value = QuizUiState()
    }
}
