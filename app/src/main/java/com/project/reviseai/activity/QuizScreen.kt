package com.project.reviseai.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.project.reviseai.ui.theme.Card


@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    onExit: () -> Unit
){
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Column(Modifier.padding(24.dp)) {
            Text("No questions were generated.")
            OutlinedButton(onClick = onExit) {
                Text("Back")
            }
        }
        return
    }

    val question = questions[questionIndex]

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->

        Column(modifier = Modifier
                .fillMaxSize() .padding(padding)
            .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedButton(onClick = onExit) {
                Text("Exit quiz")
            }

            if (finished) {
                Text(
                    text = "Quiz complete!",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text("You got $score out of ${questions.size} correct.")
                Button(onClick = onExit) {
                    Text("Back to library")
                }
            }else{
                Text(
                    text = "Question ${questionIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.titleMedium
                )

                LinearProgressIndicator(
                    progress = { (questionIndex + 1f) / questions.size },
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        text = question.question,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                question.options.forEachIndexed { index, string ->
                    val answered = selectedAnswer >=0
                    val isCorrect = index == question.correctAnswerIndex
                    val label = when{
                        !answered -> string
                        isCorrect -> "✓ $string"
                        index == selectedAnswer -> "✗ $string"
                        else -> string
                    }

                    OutlinedButton(
                        onClick = {
                            if (!answered) {
                                selectedAnswer = index
                                if (isCorrect) score++
                            }
                        },
                        enabled = !answered,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(label)
                    }
                }

                if (selectedAnswer >= 0) {
                    val correct = selectedAnswer == question.correctAnswerIndex
                    Text(
                        text = if (correct) {
                            "Correct! ${question.explanation}"
                        } else {
                            "Not quite. ${question.explanation}"
                        },
                        color = if (correct) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (questionIndex < questions.lastIndex) {
                                questionIndex++
                                selectedAnswer = -1
                            } else {
                                finished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (questionIndex == questions.lastIndex) {
                                "See results"
                            } else {
                                "Next question"
                            }
                        )
                    }
                }
            }
        }

    }

}
