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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.awaiquickresponse.R
import com.example.awaiquickresponse.data.local.ContactDatabase
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.data.repository.ProfileRepository
import com.example.awaiquickresponse.databinding.FragmentProfileBinding
import com.example.awaiquickresponse.domain.Profile
import com.example.awaiquickresponse.viewmodel.ContactViewModel
import com.example.awaiquickresponse.viewmodel.ContactViewModelFactory
import com.example.awaiquickresponse.viewmodel.ProfileViewModel
import com.example.awaiquickresponse.viewmodel.ProfileViewModelFactory
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.*


class ProfileFragment : Fragment() {

    // Create a view binding for stable and safe navigation flow
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private var placeHolderDate = dateFormat.parse("01/01/1000")!!

    // expose data from ViewModel
    private lateinit var contactsRepository: ContactsRepository
    private lateinit var contactsViewModel: ContactViewModel
    private lateinit var contactsAdapter: ContactsAdapter
    private lateinit var profileRepository: ProfileRepository
    private lateinit var profileViewModel: ProfileViewModel
    private lateinit var currentProfile: Profile

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialise repository + viewmodel
        val database = ContactDatabase.getDatabase(requireContext())
        contactsRepository = ContactsRepository(database.contactDao())
        contactsViewModel = ViewModelProvider(this, ContactViewModelFactory(contactsRepository))
            .get(ContactViewModel::class.java)
        profileRepository = ProfileRepository(database.profileDao())
        profileViewModel = ViewModelProvider(this, ProfileViewModelFactory(profileRepository))
            .get(ProfileViewModel::class.java)

        profileViewModel.profileLiveData.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                currentProfile = profile
                populateFields(currentProfile)
            }
            else {
                currentProfile = Profile (
                    id = 0,
                    firstName = "",
                    middleName = "",
                    lastName = "",
                    dateOfBirth = placeHolderDate,
                    placeOfCare = "",
                    caregivers = emptyList()
                )
            }
        }
        // Setup RecyclerView + Adapter
        contactsAdapter = ContactsAdapter(
            onContactClicked = { contact ->
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.contact_alert_header))
                    .setMessage(getString(R.string.contact_alert_main))
                    .setPositiveButton(getString(R.string.save_button)) { dialog, _ ->
                        saveProfile()
                        dialog.dismiss()
                        // open contact fragment
                        val action = ProfileFragmentDirections.actionProfileFragmentToContactFragment(contact)
                        findNavController().navigate(action)
                    }
                    .setNegativeButton(getString(R.string.dont_save_button)) { dialog, _ ->
                        dialog.dismiss()
                        // open contact fragment
                        val action = ProfileFragmentDirections.actionProfileFragmentToContactFragment(contact)
                        findNavController().navigate(action)
                    }
                    .show()
            }
        )

        binding.contactsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = contactsAdapter
        }

        // Observe livedata from viewmodel
        contactsViewModel.allContacts.observe(viewLifecycleOwner) { contacts ->
            // submit and load items into recycler
            contactsAdapter.submitList(contacts)
        }

        // FAB click: navigate to new contact screen
        binding.newContactCard.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.contact_alert_header))
                .setMessage(getString(R.string.contact_alert_main))
                .setPositiveButton(getString(R.string.save_button)) { dialog, _ ->
                    saveProfile()
                    dialog.dismiss()
                    val action = ProfileFragmentDirections.actionProfileFragmentToContactFragment(null)
                    findNavController().navigate(action)
                }
                .setNegativeButton(getString(R.string.dont_save_button)) { dialog, _ ->
                    dialog.dismiss()
                    val action = ProfileFragmentDirections.actionProfileFragmentToContactFragment(null)
                    findNavController().navigate(action)
                }
                .show()

        }

        val btnPickDate = binding.btnPickDate
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.date_picker_label))
            .build()

        btnPickDate.setOnClickListener {
            datePicker.show(parentFragmentManager, "DATE_PICKER")
        }

        datePicker.addOnPositiveButtonClickListener { selection ->
            val selectedDate = Date(selection)
            val formattedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate)
            btnPickDate.text = formattedDate
        }

        val caregiverContainer = binding.caregiverContainer
        val btnAddCaregiver = binding.btnAddCaregiver

        btnAddCaregiver.setOnClickListener {
            val newEditText = EditText(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                hint = getString(R.string.caregiver_hint)
                textSize = 20f
                inputType = 17
                minHeight = 48


                // Listener to remove the EditText if it's empty when losing focus
                onFocusChangeListener = View.OnFocusChangeListener { view, hasFocus ->
                    if (!hasFocus && text.isNullOrBlank()) {
                        (parent as? ViewGroup)?.removeView(this)
                    }
                }

            }
            caregiverContainer.addView(newEditText)
            newEditText.requestFocus()
        }

        binding.btnSave.setOnClickListener{
            saveProfile()
        }

        binding.btnCancel.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.contact_alert_header))
                .setMessage(getString(R.string.cancel_alert_main))
                .setPositiveButton(getString(R.string.exit_button)) { dialog, _ ->
                    dialog.dismiss()
                    findNavController().popBackStack()
                }
                .setNegativeButton(getString(R.string.stay_button)) { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    // populate fields from profile object
    private fun populateFields(profile: Profile){
        binding.editFN.setText(currentProfile.firstName)
        binding.editMN.setText(currentProfile.middleName)
        binding.editLN.setText(currentProfile.lastName)
        if (currentProfile.dateOfBirth != placeHolderDate) {
            binding.btnPickDate.text = dateFormat.format(currentProfile.dateOfBirth)
        }
        binding.editPlace.setText(currentProfile.placeOfCare)
        if (currentProfile.caregivers.isNotEmpty()) {
            binding.editCaregiver.visibility = View.GONE
        }
        for (caregiver in currentProfile.caregivers) {
            val newCaregiver = EditText(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setText(caregiver)
                textSize = 20f
                inputType = 17
                minHeight = 48
            }
            binding.caregiverContainer.addView(newCaregiver)
        }
    }

    // update profile
    private fun saveProfile() {
        // update profile in viewmodel
        val newCaregiverList = mutableListOf<String>()

        for (i in 0 until binding.caregiverContainer.childCount) {
            val view = binding.caregiverContainer.getChildAt(i)
            if (view is EditText) {
                val text = view.text.toString().trim()
                if (text.isNotEmpty()) {
                    newCaregiverList.add(text)
                }
            }
        }


        val dateText = binding.btnPickDate.text.toString()
        val dateOB: Date

        if (dateText != getString(R.string.dob_button)) {
            dateOB = dateFormat.parse(dateText)!!
        } else {
            dateOB = placeHolderDate
        }


        val updatedProfile = currentProfile.copy(
            firstName = binding.editFN.text.toString(),
            middleName = binding.editMN.text.toString(),
            lastName = binding.editLN.text.toString(),
            dateOfBirth = dateOB,
            placeOfCare = binding.editPlace.text.toString(),
            caregivers = newCaregiverList
        )

        // save to database
        if (updatedProfile.id.toInt() == 0) {
            // new profile
            profileViewModel.addProfile(updatedProfile)
        } else {
            // update contact
            profileViewModel.updateProfile(updatedProfile)
        }

        currentProfile = updatedProfile
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.changes_saved_header))
            .setMessage(getString(R.string.changes_saved_main))
            .setPositiveButton(getString(R.string.ok_button)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }

}