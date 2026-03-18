package com.example.mindwelllogin.data.model

data class TestQuestion(
    val id: Int,
    val text: String,
    val options: List<String>,
    // Scores typically are 0, 1, 2, 3 for these tests
    val scores: List<Int> = listOf(0, 1, 2, 3)
)
