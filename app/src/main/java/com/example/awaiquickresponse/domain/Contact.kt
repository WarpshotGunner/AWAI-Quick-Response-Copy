package com.example.awaiquickresponse.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Contact (
    val id: Long = 0L,
    var firstName: String,
    var middleName: String,
    var lastName: String,
    var relationship: String,
    var appointed: Boolean,
    var emergencyContact: Boolean,
    var numbers: List<String> = emptyList()
) : Parcelable