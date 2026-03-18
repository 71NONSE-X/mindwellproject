package com.example.mindwelllogin.data.model.test

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class CustomTest(
    @DocumentId val id: String = "",
    val doctorId: String = "",
    val assignedPatientId: String = "",
    val title: String = "",
    val description: String = "",
    val questions: List<CustomQuestion> = emptyList(),
    val scoringThreshold: Int = 0, // Score above this is High Risk
    val createdAt: Timestamp = Timestamp.now(),
    val status: String = "PENDING" // PENDING, COMPLETED
)

data class CustomQuestion(
    val id: String = "",
    val text: String = "",
    val options: List<CustomOption> = emptyList()
)

data class CustomOption(
    val text: String = "",
    val score: Int? = null // Changed to nullable to allow empty default in UI
)

data class TestSubmission(
    @DocumentId val id: String = "",
    val testId: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val testTitle: String = "",
    val answers: Map<String, String> = emptyMap(), // questionId to optionText
    val totalScore: Int = 0,
    val riskLevel: String = "NORMAL",
    val reviewed: Boolean = false,
    val doctorComment: String = "",
    val submittedAt: Timestamp = Timestamp.now()
)
