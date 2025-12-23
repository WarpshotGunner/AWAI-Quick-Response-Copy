package com.example.awaiquickresponse.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Profile (
    val id: Long = 0L,
    var firstName: String,
    var middleName: String,
    var lastName: String,
    var dateOfBirth: Date,
    var placeOfCare: String,
    var caregivers: List<String> = emptyList()
) : Parcelable