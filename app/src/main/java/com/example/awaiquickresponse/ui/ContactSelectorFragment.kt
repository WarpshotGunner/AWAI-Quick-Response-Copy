package com.example.awaiquickresponse.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.awaiquickresponse.R
import com.example.awaiquickresponse.data.local.ContactDatabase
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.databinding.FragmentContactSelectorBinding
import com.example.awaiquickresponse.viewmodel.ContactViewModel
import com.example.awaiquickresponse.viewmodel.ContactViewModelFactory

class ContactSelectorFragment : Fragment() {

    // Create a view binding for stable and safe navigation flow
    private var _binding: FragmentContactSelectorBinding? = null
    private val binding get() = _binding!!

    // expose data from ViewModel
    private lateinit var contactsRepository: ContactsRepository
    private lateinit var contactsViewModel: ContactViewModel
    private lateinit var contactsAdapter: ContactsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentContactSelectorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Override back button to go back to home fragment
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigate(R.id.action_global_homeFragment)
                }
            }
        )

        setHasOptionsMenu(true)
        // Initialise repository + viewmodel
        val database = ContactDatabase.getDatabase(requireContext())
        contactsRepository = ContactsRepository(database.contactDao())
        contactsViewModel = ViewModelProvider(this, ContactViewModelFactory(contactsRepository))
            .get(ContactViewModel::class.java)

        // get args
        val args: ContactSelectorFragmentArgs by navArgs()

        // Setup RecyclerView + Adapter
        contactsAdapter = ContactsAdapter(
            onContactClicked = { contact ->
                val action = ContactSelectorFragmentDirections.actionContactSelectorFragmentToSendMessageFragment(contact, args.message)
                findNavController().navigate(action)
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
    }

    // Override to allow the back button to go back to the homefragment
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                findNavController().navigate(R.id.action_global_homeFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null // prevent memory leaks
    }

}