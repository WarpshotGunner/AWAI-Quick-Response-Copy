package com.example.awaiquickresponse.data.repository

import com.example.awaiquickresponse.data.local.ProfileDao
import com.example.awaiquickresponse.data.local.ProfileEntity
import com.example.awaiquickresponse.domain.Contact
import com.example.awaiquickresponse.domain.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepository(private val profileDao: ProfileDao) {

    /** get profile **/
    suspend fun getProfile(): Profile? {
        return profileDao.getProfile()?.toProfile()
    }

    /** add profile **/
    suspend fun addProfile(profile: Profile?) {
        profile?.let {
            profileDao.addProfile(it.toEntity())
        }
    }

    /** update profile **/
    suspend fun updateProfile(profile: Profile?) {
        profile?.let {
            profileDao.updateProfile(it.toEntity())
        }
    }

    // converts profileEntity to profile object
    private fun ProfileEntity.toProfile(): Profile = Profile (
        id = this.id,
        firstName = this.firstName,
        middleName = this.middleName,
        lastName = this.lastName,
        dateOfBirth = this.dateOfBirth,
        placeOfCare = this.placeOfCare,
        caregivers = this.caregivers
    )

    // converts profile object to profileEntity
    private fun Profile.toEntity(): ProfileEntity = ProfileEntity (
        id = this.id,
        firstName = this.firstName,
        middleName = this.middleName,
        lastName = this.lastName,
        dateOfBirth = this.dateOfBirth,
        placeOfCare = this.placeOfCare,
        caregivers = this.caregivers
    )
}