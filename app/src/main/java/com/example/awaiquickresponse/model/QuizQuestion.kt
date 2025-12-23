package com.example.quizappjson.model

/**
 * @property id Unique identifier for the question.
 * @property question The text content of the quiz question.
 * @property options List of answer choices available for the question.
 * @property correctAnswerIndex The index of the correct answer within the options list.
 */

data class QuizQuestion(
    val id: Int,                    // Question ID
    val question: String,           // Question String
    val options: List<String>,      // Possible Answers
    val correctAnswerIndex: Int     // Correct Answer Index
)
