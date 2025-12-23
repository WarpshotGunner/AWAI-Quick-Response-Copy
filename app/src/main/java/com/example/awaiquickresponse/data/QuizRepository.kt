package com.example.quizappjson.data

import android.content.Context
import com.example.quizappjson.model.QuizQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Repository class is responsible for loading quiz questions from a JSON file
 * stored in the app’s assets folder.
 *
 * This uses the Moshi JSON parsing library to deserialize the JSON content into Kotlin
 * and for our app.
 * We use a loadQuestions function for access, which safely reads the file and returns
 * a list of questions
 */

class QuizRepository(private val context: Context) {

    fun loadQuestions() : List<QuizQuestion> {

        // Read the JSON file as a string and the InputStream is closed
        val jsonString = context.assets.open("questions.json")
            .bufferedReader()
            .use { it.readText() } // Ensure the file stream is closed automatically

        // Initialize Moshi with Kotlin adapter for data class support
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory()) // Allows Moshi to handle Kotlin class/data class
            .build()

        // Define the type for "List<QuizQuestion>"
        val type = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)

        // Create a JSON adapter for List<QuizQuestion>
        val adapter = moshi.adapter<List<QuizQuestion>>(type)

        // Parse the JSON string into a List<QuizQuestion>
        // If parsing fails or returns null, return an empty list instead
        return adapter.fromJson(jsonString) ?: emptyList()
    }
}