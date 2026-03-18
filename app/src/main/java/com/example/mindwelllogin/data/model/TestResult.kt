package com.example.mindwelllogin.data.model

import com.google.firebase.Timestamp

data class TestResult(
    val userId: String = "",
    val testName: String = "", // e.g., "PHQ-9", "GAD-7"
    val score: Int = 0,
    val severity: String = "", // e.g., "Minimal", "Mild", "Moderate", "Severe"
    val timestamp: Timestamp = Timestamp.now()
)
