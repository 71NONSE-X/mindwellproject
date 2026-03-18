package com.example.mindwelllogin.data.model.doctor

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class DoctorProfile(
    @DocumentId val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val qualification: String = "",
    val specialization: String = "",
    val yearsOfPractice: Int = 0,
    val email: String = "",
    val registrationNo: String = "",
    val role: String = "doctor",
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var verified: Boolean = true,
    val phoneNumber: String = "+1 234 567 890",
    val availableTime: String = "9:00 AM - 5:00 PM"
)

data class VerifiedDoctor(
    val name: String = "",
    val qualification: String = "",
    val specialization: String = "",
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var verified: Boolean = false
)
