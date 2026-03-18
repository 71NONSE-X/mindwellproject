package com.example.mindwelllogin.data.model

import com.google.firebase.Timestamp

data class ChatMessage(
    val senderId: String = "",
    val receiverId: String = "",
    val message: String = "",
    val timestamp: Timestamp? = null,
    val read: Boolean = false
)
