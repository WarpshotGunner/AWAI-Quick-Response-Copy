package com.example.awaiquickresponse.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.awaiquickresponse.databinding.FragmentQuizBinding
import com.example.quizappjson.model.QuizQuestion
import com.example.quizappjson.viewmodel.QuizViewModel
import kotlin.collections.set

class QuizFragment : Fragment() {

    // Crate a view binding
    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private val quizViewModel: QuizViewModel by activityViewModels()    // quiz view model binding
    private var currentQuestionIndex = 0    // set quiz index to 0

    private var emergencyContact = false;
    private var nonEmergencyContact = false;

    var smsMessage = StringBuilder()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

         smsMessage = StringBuilder()

        // Obs the quiz question livedata from viewmodel
        quizViewModel.questions.observe(viewLifecycleOwner) { questions ->
            if (questions.isNotEmpty()) {
                displayQuestion(questions[currentQuestionIndex])
            }
        }

        // Next Button
        binding.buttonNext.setOnClickListener {
            // Make sure a Yes/No is selected
            val answered = quizViewModel.userAnswers[currentQuestionIndex] != null
            if (!answered) {
                Toast.makeText(requireContext(), "Please pick Yes or No.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Quiz Logic
            if (currentQuestionIndex == 0 && quizViewModel.userAnswers[currentQuestionIndex] == 0) {
                emergencyContact = true;
                smsMessage.append("I am Hurt\n")
            } else if (currentQuestionIndex == 1 && quizViewModel.userAnswers[currentQuestionIndex] == 1) {
                emergencyContact = true;
                smsMessage.append("I do not feel safe.\n")
            } else if (currentQuestionIndex == 2 && quizViewModel.userAnswers[currentQuestionIndex] == 0) {
                emergencyContact = true;
                smsMessage.append("I need help right now.\n")
            } else if (currentQuestionIndex == 3 && quizViewModel.userAnswers[currentQuestionIndex] == 1) {
                nonEmergencyContact = true;
                smsMessage.append("I am not with anyone I trust\n")
            } else if (currentQuestionIndex == 4 && quizViewModel.userAnswers[currentQuestionIndex] == 0) {
                nonEmergencyContact = true;
                smsMessage.append("I want someone to come get me\n")
            } else if (currentQuestionIndex == 5 && quizViewModel.userAnswers[currentQuestionIndex] == 0) {
                nonEmergencyContact = true;
                smsMessage.append("I would like to message someone\n")
            }

            // Debug
            Log.d("QUIZ_DEBUG", "non-Emergency $nonEmergencyContact, emergency $emergencyContact, String Builder $smsMessage")

            // Next Question
            currentQuestionIndex++
            quizViewModel.questions.value?.let { question ->
                if (currentQuestionIndex < question.size) {
                    displayQuestion(question[currentQuestionIndex])
                } else {
                    val passMessage = smsMessage.toString()
                    val action = QuizFragmentDirections.actionQuizFragmentToContactSelectorFragment(passMessage)
                    findNavController().navigate(action)
                }
            }
        }
    }

    // Display Question
    private fun displayQuestion(question: QuizQuestion) {
        binding.textQuestion.text = question.question   // Current Question
        highlightSelection(null)    // reset highlight

        // Yes Button
        binding.btnYes.setOnClickListener {
            quizViewModel.userAnswers[currentQuestionIndex] = 0
            highlightSelection(0)
        }
        // No Button
        binding.btnNo.setOnClickListener {
            quizViewModel.userAnswers[currentQuestionIndex] = 1
            highlightSelection(1)
        }
    }

    // Method to highlight selected
    private fun highlightSelection(selected: Int?) {
        fun Button.setPicked(picked: Boolean) {
            isSelected = picked
            alpha = if (picked) 1f else 0.6f
        }
        binding.btnYes.setPicked(selected == 0)
        binding.btnNo.setPicked(selected == 1)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }
}