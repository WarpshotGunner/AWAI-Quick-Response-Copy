package com.example.awaiquickresponse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.awaiquickresponse.data.repository.ContactsRepository

class ContactViewModelFactory(private val repository: ContactsRepository) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T
    {
        if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ContactViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel Class")
    }
}