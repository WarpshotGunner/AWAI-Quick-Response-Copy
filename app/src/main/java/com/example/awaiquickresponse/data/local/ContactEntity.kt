package com.example.awaiquickresponse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "contacts")

data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val relationship: String,
    val appointed: Boolean,
    val emergencyContact: Boolean,
    val numbers: List<String> = emptyList()
)
