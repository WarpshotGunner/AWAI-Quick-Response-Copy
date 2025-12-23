package com.example.awaiquickresponse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "profile")

data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val dateOfBirth: Date,
    val placeOfCare: String,
    val caregivers: List<String> = emptyList()
)
