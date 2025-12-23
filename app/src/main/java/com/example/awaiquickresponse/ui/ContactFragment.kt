package com.example.awaiquickresponse.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.awaiquickresponse.MainActivity
import com.example.awaiquickresponse.data.local.ContactDatabase
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.databinding.FragmentContactBinding
import com.example.awaiquickresponse.domain.Contact
import com.example.awaiquickresponse.viewmodel.ContactViewModel
import com.example.awaiquickresponse.viewmodel.ContactViewModelFactory


class ContactFragment : Fragment() {

    // Create a view binding for stable and safe navigation flow
    private var _binding: FragmentContactBinding? = null
    private val binding get() = _binding!!

    private var currentContact: Contact? = null

    // expose data from ViewModel
    private lateinit var contactsRepository: ContactsRepository
    private lateinit var contactsViewModel: ContactViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Disable the drawer facility to enable back button only
        (requireActivity() as MainActivity).setDrawerEnabled(false)

        // Initialise repository + viewmodel
        val database = ContactDatabase.getDatabase(requireContext())
        contactsRepository = ContactsRepository(database.contactDao())
        contactsViewModel = ViewModelProvider(this, ContactViewModelFactory(contactsRepository))
            .get(ContactViewModel::class.java)

        // get contacts from arguments, or create new
        val args: ContactFragmentArgs by navArgs()
        currentContact = args.contact

        if (currentContact != null) {
            populateFields(currentContact!!)
        }else {
            // adding a new contact
            currentContact = Contact(
                id = 0,
                firstName = "",
                middleName = "",
                lastName = "",
                relationship = "",
                appointed = false,
                emergencyContact = false,
                numbers = emptyList()
            )
        }

        // save button: persist changes
        binding.btnSave.setOnClickListener{
            saveContact()
            findNavController().popBackStack() // return after saving
        }

        // delete button: prompt for deletion
        binding.btnDelete.setOnClickListener{
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to permanently delete this contact?")
                .setPositiveButton("Delete") { dialog, _ ->
                    deleteContact()
                    dialog.dismiss()
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        val numberContainer = binding.numberContainer
        val btnAddNumber = binding.btnAddNumber

        btnAddNumber.setOnClickListener {
            val newNumber = EditText(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                hint = "022 123 4567"
                textSize = 20f
                inputType = 3
                minHeight = 48
            }
            numberContainer.addView(newNumber)
        }
    }

    // populate fields from contact object
    private fun populateFields(contact: Contact) {
        binding.editFN.setText(contact.firstName)
        binding.editMN.setText(contact.middleName)
        binding.editLN.setText(contact.lastName)
        binding.editRelationship.setText(contact.relationship)
        binding.chkAppointed.isChecked = contact.appointed
        binding.chkEmergencyContact.isChecked = contact.emergencyContact
        if (contact.numbers.isNotEmpty())  {
            binding.editNumber.visibility = View.GONE
        }
        for (number in contact.numbers) {
            val newNumber = EditText(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setText(number)
                textSize = 20f
                inputType = 3
                minHeight = 48
            }
            binding.numberContainer.addView(newNumber)
        }
    }

    // save or update current contact
    private fun saveContact() {
        // update currentContact with latest values
        if (currentContact == null) return

        val newNumList = mutableListOf<String>()

        for (i in 0 until binding.numberContainer.childCount) {
            val view = binding.numberContainer.getChildAt(i)
            if (view is EditText) {
                val text = view.text.toString().trim()
                if (text.isNotEmpty()) {
                    newNumList.add(text)
                }
            }
        }

        val updatedContact = currentContact!!.copy(
            firstName = binding.editFN.text.toString(),
            middleName = binding.editMN.text.toString(),
            lastName = binding.editLN.text.toString(),
            relationship = binding.editRelationship.text.toString(),
            appointed = binding.chkAppointed.isChecked,
            emergencyContact = binding.chkEmergencyContact.isChecked,
            numbers = newNumList
        )

        // save to database
        if (updatedContact.id.toInt() == 0) {
            // new contact
            contactsViewModel.addContact(updatedContact)
        } else {
            // existing contact
            contactsViewModel.updateContact(updatedContact)
        }

        currentContact = updatedContact
    }

    // delete current contact
    private fun deleteContact() {
        if (currentContact != null) {
            if (currentContact!!.id > 0) {
                // delete contact
                val updatedContact = currentContact!!
                contactsViewModel.deleteContact(updatedContact)
            }
        }
        findNavController().popBackStack() // return after deletion
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }

}