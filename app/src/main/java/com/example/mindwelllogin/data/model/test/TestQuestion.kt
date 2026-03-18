package com.example.mindwelllogin.data.model.test

import com.google.firebase.firestore.DocumentId

data class TestQuestion(
    @DocumentId var id: String = "",
    var text: String = "",
    var options: List<String> = emptyList(),
    var scoremap: Map<String, Int> = emptyMap()
)
