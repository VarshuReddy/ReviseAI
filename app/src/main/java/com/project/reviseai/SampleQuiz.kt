package com.project.reviseai

import com.project.reviseai.activity.QuizQuestion


val sampleQuiz = listOf(
    QuizQuestion(
        question = "Which Android component is commonly used to store structured data locally?",
        options = listOf("Room", "Retrofit", "WorkManager", "Coil"),
        correctAnswerIndex = 0,
        explanation = "Room is an abstraction layer over SQLite for local structured data."
    ),
    QuizQuestion(
        question = "What does a Kotlin suspend function support?",
        options = listOf(
            "Pausing without blocking the thread",
            "Running only on the main thread",
            "Saving data to a database",
            "Creating an Android Activity"
        ),
        correctAnswerIndex = 0,
        explanation = "A suspend function can pause and resume within a coroutine."
    )
)