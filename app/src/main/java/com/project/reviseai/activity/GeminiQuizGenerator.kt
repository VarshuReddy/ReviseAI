package com.project.reviseai.activity

import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.type.GenerativeBackend
import com.google.gson.Gson

class GeminiQuizGenerator {

    private val model = FirebaseAI
        .getInstance(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-2.5-flash")

    suspend fun generateQuiz(sourceText: String): List<QuizQuestion>  {
        require(sourceText.isNotBlank()) {
            "Select a PDF with readable text first."
        }


        val prompt = """
            Create 10 multiple-choice study questions from the material below.
            Use only facts supported by the material.
           Return ONLY valid JSON in exactly this format:
        {
          "questions": [
            {
              "question": "Question text",
              "options": ["Option A", "Option B", "Option C", "Option D"],
              "correctAnswerIndex": 0,
              "explanation": "Brief explanation"
            }
          ]
        }
        Each question must have exactly 4 options.
        correctAnswerIndex must be 0, 1, 2, or 3.
        Do not use markdown fences.

        STUDY MATERIAL:
        ${sourceText.take(18000)}
        """.trimIndent()

        val response = model.generateContent(prompt)
        val responseText = response.text
            ?: error("Gemini returned an empty response.")

        val jsonText = responseText
            .substringAfter("{", missingDelimiterValue = "")
            .let { "{" + it.substringBeforeLast("}", missingDelimiterValue = "") + "}" }

        val parsed = Gson().fromJson(jsonText, QuizResponse::class.java)
            ?: error("Could not parse the quiz response.")

        require(parsed.questions.isNotEmpty()) {
            "Gemini did not return any questions."
        }

        require(parsed.questions.all {
            it.question.isNotBlank() &&
                    it.options.size == 4 &&
                    it.correctAnswerIndex in 0..3
        }) {
            "Gemini returned an invalid question format. Try again."
        }

        return parsed.questions
    }

}