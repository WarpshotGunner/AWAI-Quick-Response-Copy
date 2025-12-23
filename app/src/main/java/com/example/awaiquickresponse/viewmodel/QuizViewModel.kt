package com.example.quizappjson.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.quizappjson.data.QuizRepository
import com.example.quizappjson.model.QuizQuestion

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    // Repository instance to load quiz questions
    private val repository = QuizRepository(application.applicationContext)

    // Backing property for quiz questions, mutable internally
    private val _questions = MutableLiveData<List<QuizQuestion>>()

    // Public immutable LiveData for UI observers to get quiz questions
    val questions: LiveData<List<QuizQuestion>> = _questions

    // Map to store user's answers, key = question index, value = selected answer index
    val userAnswers = mutableMapOf<Int, Int>()

    init {
        // Load questions when ViewModel is initialized
        loadQuestions()
    }

    fun loadQuestions() {
        val loadQuestions = repository.loadQuestions()
        _questions.value = loadQuestions
    }
}
