package com.example.awaiquickresponse.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    /**
     * Return emergency contacts
     */
    @Query("SELECT * FROM contacts WHERE emergencyContact = true")
    fun getEmergencyContacts(): Flow<List<ContactEntity>>

    /**
     * return all contacts, emergency first
     */
    @Query("SELECT * FROM contacts ORDER BY emergencyContact DESC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Update
    suspend fun updateContact(contact: ContactEntity)

    @Delete
    suspend fun deleteContact(contact: ContactEntity)
}