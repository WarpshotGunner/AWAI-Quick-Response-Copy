package com.example.awaiquickresponse.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.awaiquickresponse.data.repository.ContactsRepository
import com.example.awaiquickresponse.domain.Contact
import kotlinx.coroutines.launch

class ContactViewModel(private val repository: ContactsRepository) : ViewModel() {
    // All contacts observed by ui
    val allContacts: LiveData<List<Contact>> = repository.getAllContacts().asLiveData()

    // Emergency contacts
    val eContacts: LiveData<List<Contact>> = repository.getEmergencyContacts().asLiveData()

    // add new contact
    fun addContact(contact: Contact) {
        viewModelScope.launch {
            repository.addContact(contact)
        }
    }

    // update a contact
    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact)
        }
    }

    // delete a contact
    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }
}