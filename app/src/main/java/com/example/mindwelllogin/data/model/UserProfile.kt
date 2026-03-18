package com.example.mindwelllogin.data.model

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val age: Int = 0,
    val gender: String = "",
    val occupation: String = "",
    val role: String = "patient",
    val riskLevel: String = "Normal",
    val assignedDoctorId: String? = null,
    val fcmToken: String? = null
)
