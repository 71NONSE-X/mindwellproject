package com.example.mindwelllogin.data.model.test

import com.google.firebase.firestore.DocumentId

/**
 * Represents the main document for a psychometric test.
 */
data class Test(
    @DocumentId var id: String = "",
    var name: String = "",
    var description: String = "",
    // Example: "maxRawScore" to 63
    var scoringRules: Map<String, Int> = emptyMap()
)
