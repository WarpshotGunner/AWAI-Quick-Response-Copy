package com.example.awaiquickresponse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    // get profile
    @Query ("SELECT * FROM profile WHERE id = 1")
    suspend fun getProfile(): ProfileEntity

    @Insert
    suspend fun addProfile(profile: ProfileEntity)

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

}