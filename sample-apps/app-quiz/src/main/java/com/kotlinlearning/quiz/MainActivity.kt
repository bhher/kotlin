package com.kotlinlearning.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                QuizApp()
            }
        }
    }
}

@Composable
fun QuizApp(viewModel: QuizViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                state.isFinished -> ResultScreen(
                    score = state.score,
                    total = state.totalQuestions,
                    onRestart = viewModel::restart,
                )
                state.currentQuestion != null -> QuestionScreen(
                    index = state.currentIndex + 1,
                    total = state.totalQuestions,
                    question = state.currentQuestion!!,
                    feedback = state.lastAnswerCorrect,
                    onAnswer = viewModel::submitAnswer,
                    onNext = viewModel::nextQuestion,
                    canGoNext = state.lastAnswerCorrect != null,
                )
            }
        }
    }
}

@Composable
fun QuestionScreen(
    index: Int,
    total: Int,
    question: QuizQuestion,
    feedback: Boolean?,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    canGoNext: Boolean,
) {
    Text("문제 $index / $total", style = MaterialTheme.typography.labelLarge)
    Text(question.question, style = MaterialTheme.typography.titleLarge)

    question.choices.forEachIndexed { i, choice ->
        OutlinedButton(
            onClick = { onAnswer(i) },
            modifier = Modifier.fillMaxWidth(),
            enabled = feedback == null,
        ) {
            Text(choice)
        }
    }

    feedback?.let { correct ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (correct) "정답입니다!" else "오답입니다.",
                modifier = Modifier.padding(16.dp),
                color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        }
    }

    Button(
        onClick = onNext,
        enabled = canGoNext,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(if (index == total) "결과 보기" else "다음 문제")
    }
}

@Composable
fun ResultScreen(score: Int, total: Int, onRestart: () -> Unit) {
    Text("퀴즈 완료!", style = MaterialTheme.typography.headlineMedium)
    Text(
        "점수: $score / $total",
        style = MaterialTheme.typography.displaySmall,
        modifier = Modifier.padding(vertical = 24.dp),
    )
    Text(
        when {
            score == total -> "만점! Kotlin 기초를 잘 이해하고 있어요."
            score >= total / 2 -> "좋아요. 틀린 문제를 다시 복습해 보세요."
            else -> "가이드 문서를 보며 다시 도전해 보세요."
        },
    )
    Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) {
        Text("다시 풀기")
    }
}
