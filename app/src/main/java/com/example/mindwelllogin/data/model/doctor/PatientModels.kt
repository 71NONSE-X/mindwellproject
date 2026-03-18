package com.example.mindwelllogin.data.model.doctor

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Patient(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val assignedDoctorId: String = "",
    val riskLevel: String = "Normal",
    val riskStatus: String = "NORMAL",
    val email: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class PatientJournal(
    @DocumentId val id: String = "",
    val patientId: String = "",
    val title: String = "",
    val content: String = "",
    val mood: String = "",
    val timestamp: Timestamp = Timestamp.now()
)

data class PatientTestResult(
    @DocumentId val id: String = "",
    val uid: String = "", // patientId in testResults collection
    val testId: String = "",
    val testName: String = "",
    val totalScore: Int = 0,
    val maxScore: Int = 0,
    val normalizedScore: Int = 0,
    val interpretation: String = "",
    val reviewed: Boolean = false,
    val timestamp: Timestamp = Timestamp.now(),
    val doctorComments: String = ""
)
