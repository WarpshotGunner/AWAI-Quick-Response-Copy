package com.example.awaiquickresponse.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.awaiquickresponse.data.local.ContactDatabase
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.databinding.FragmentHomeBinding
import com.example.awaiquickresponse.domain.Contact
import com.example.awaiquickresponse.viewmodel.ContactViewModel
import com.example.awaiquickresponse.viewmodel.ContactViewModelFactory
import com.example.quizappjson.viewmodel.QuizViewModel

class HomeFragment : Fragment() {

    // Crate a view binding for stable and safe navigation flow
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Quiz Model
    private val quizViewModel: QuizViewModel by viewModels()
    private var emergencyContact: Contact? = null

    // expose data from ViewModel
    private lateinit var contactsRepository: ContactsRepository
    private lateinit var contactsViewModel: ContactViewModel
    private lateinit var contactsAdapter: ContactsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialise repository + viewmodel
        val database = ContactDatabase.getDatabase(requireContext())
        contactsRepository = ContactsRepository(database.contactDao())
        contactsViewModel = ViewModelProvider(this, ContactViewModelFactory(contactsRepository))
            .get(ContactViewModel::class.java)

        contactsAdapter = ContactsAdapter(
            onContactClicked =  { contact ->
                AlertDialog.Builder(requireContext())
                    .setTitle("")
                    .setMessage("")
                    .setPositiveButton("Yes") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        )

        // Observe livedata from viewmodel
        contactsViewModel.eContacts.observe(viewLifecycleOwner) { contacts ->
            // submit and load items into recycler
            contactsAdapter.submitList(contacts)


            // Grab the first contact if the list is not empty
            val firstContact = contacts.firstOrNull()
            if (firstContact != null) {
                // Do something with firstContact
                emergencyContact = firstContact

            }

            // Load Questions
            quizViewModel.loadQuestions()

            // Create Message Button
            binding.btnCreateMessage.setOnClickListener {
                // Start Quiz
                val action = HomeFragmentDirections.actionHomeFragmentToQuizFragment()
                findNavController().navigate(action)
            }

            // Emergency Help Button
            binding.btnEmergencyHelp.setOnClickListener {
                if (emergencyContact != null) {
                    val action = HomeFragmentDirections.actionHomeFragmentToSendMessageFragment(emergencyContact, "I need help, I am in an Emergency")
                    findNavController().navigate(action)
                } else {
                    AlertDialog.Builder(requireContext())
                        .setTitle("No Emergency Contact")
                        .setMessage("There are no Emergency Contacts assigned, cannot send message")
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }
}