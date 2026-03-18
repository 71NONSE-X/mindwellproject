package com.example.mindwelllogin.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "", // chat, test, review, journal
    val relatedId: String = "", // patientId or testId or journalId
    val timestamp: Timestamp = Timestamp.now(),
    val read: Boolean = false
)
