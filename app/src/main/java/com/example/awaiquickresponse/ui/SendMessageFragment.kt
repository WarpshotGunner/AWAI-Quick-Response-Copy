package com.example.awaiquickresponse.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import com.example.awaiquickresponse.data.local.ContactDatabase
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.databinding.FragmentSendMessageBinding
import com.example.awaiquickresponse.domain.Contact
import com.example.awaiquickresponse.viewmodel.ContactViewModel
import com.example.awaiquickresponse.viewmodel.ContactViewModelFactory

class SendMessageFragment : Fragment() {

    // Crate a view binding for stable and safe navigation flow
    private var _binding: FragmentSendMessageBinding? = null
    private val binding get() = _binding!!

    private var currentContact: Contact? = null
    private var phoneNumber: String = ""
    private var sendMessage: String = ""

    // expose data from ViewModel
    private lateinit var contactsRepository: ContactsRepository
    private lateinit var contactsViewModel: ContactViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSendMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialise repository + viewmodel
        val database = ContactDatabase.getDatabase(requireContext())
        contactsRepository = ContactsRepository(database.contactDao())
        contactsViewModel = ViewModelProvider(this, ContactViewModelFactory(contactsRepository))
            .get(ContactViewModel::class.java)

        // get args
        val args: SendMessageFragmentArgs by navArgs()

        if (args.message != null){
            sendMessage = args.message!!
        }
        currentContact = args.contact
        if (currentContact != null){
            populateFields(currentContact!!, sendMessage)
        }

        binding.btnSendMessage.setOnClickListener {
            val txtMsg = binding.MessageBox.text.toString()
            sendWithSmsApp(phoneNumber, txtMsg)
        }
    }

    // populate fields from contact object
    private fun populateFields(contact: Contact, message: String) {
        val name = currentContact!!.firstName + " " + currentContact!!.lastName
        binding.ContactLabel.text = name
        phoneNumber = currentContact!!.numbers.get(0)
        binding.MessageBox.setText(message)
    }

    // func to send message
    private fun sendWithSmsApp(phone: String, message: String) {
        val uri = Uri.parse("smsto:$phone")   // or "sms:"
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", message)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }
}