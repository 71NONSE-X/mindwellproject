package com.example.mindwelllogin.data.model.test

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class TestResult(
    @DocumentId val attemptId: String = "",
    val testId: String = "",
    val uid: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val totalScore: Int = 0,
    val maxScore: Int = 27, 
    val normalizedScore: Int = 0,
    val interpretation: String = "",
    val reviewed: Boolean = false, // Added field
    val doctorComments: String = "" // Added field
)
