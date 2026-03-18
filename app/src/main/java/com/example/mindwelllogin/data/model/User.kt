package com.example.mindwelllogin.data.model

data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val age: Int? = null,
    val gender: String? = null,
    val bio: String? = null,
    val profession: String? = null, // New field
    val consentAccepted: Boolean = false, // New field
    val profileCompleted: Boolean = false
)
