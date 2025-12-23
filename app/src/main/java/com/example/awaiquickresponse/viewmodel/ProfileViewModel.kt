package com.example.awaiquickresponse.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.awaiquickresponse.data.repository.ProfileRepository
import com.example.awaiquickresponse.domain.Profile
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _profileLiveData = MutableLiveData<Profile?>()
    val profileLiveData: LiveData<Profile?> get() = _profileLiveData


    init {
        viewModelScope.launch {
            val profile = repository.getProfile()
            _profileLiveData.postValue(profile)
        }
    }
    // add profile
    fun addProfile(profile: Profile) {
        viewModelScope.launch {
            repository.addProfile(profile)
        }
    }

    // update profile
    fun updateProfile(profile: Profile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

}