package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.mindwelllogin.data.model.ChatMessage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChatViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    fun sendMessage(senderId: String, senderName: String, receiverId: String, text: String) {
        if (text.isBlank() || receiverId.isBlank()) return
        
        val message = ChatMessage(
            senderId = senderId,
            receiverId = receiverId,
            message = text,
            timestamp = Timestamp.now()
        )
        
        // Optimistic Update: Add to local list immediately for better UX
        _messages.value = _messages.value + message
        
        db.collection("chats").add(message)
            .addOnSuccessListener {
                // Create In-App Notification document for the receiver
                val notification = hashMapOf(
                    "userId" to receiverId,
                    "title" to "New Message from $senderName",
                    "message" to text,
                    "type" to "chat",
                    "relatedId" to senderId,
                    "timestamp" to Timestamp.now(),
                    "read" to false
                )
                db.collection("notifications").add(notification)
            }
            .addOnFailureListener { e ->
                Log.e("ChatViewModel", "Send failed", e)
            }
    }

    fun listenForMessages(currentUserId: String, otherUserId: String) {
        if (currentUserId.isEmpty() || otherUserId.isEmpty()) {
            _messages.value = emptyList()
            return
        }

        db.collection("chats")
            .whereIn("senderId", listOf(currentUserId, otherUserId))
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatViewModel", "Listen failed: ${error.message}")
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val allMessages = snapshot.toObjects(ChatMessage::class.java)
                    val conversationMessages = allMessages.filter { 
                        (it.senderId == currentUserId && it.receiverId == otherUserId) ||
                        (it.senderId == otherUserId && it.receiverId == currentUserId)
                    }
                    _messages.value = conversationMessages
                }
            }
    }

    fun clearChatHistory(currentUserId: String, otherUserId: String) {
        if (currentUserId.isEmpty() || otherUserId.isEmpty()) return

        db.collection("chats")
            .whereIn("senderId", listOf(currentUserId, otherUserId))
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()
                var count = 0
                snapshot.documents.forEach { doc ->
                    val msg = doc.toObject(ChatMessage::class.java)
                    if (msg != null && ((msg.senderId == currentUserId && msg.receiverId == otherUserId) ||
                        (msg.senderId == otherUserId && msg.receiverId == currentUserId))) {
                        batch.delete(doc.reference)
                        count++
                    }
                }
                if (count > 0) {
                    batch.commit().addOnSuccessListener {
                        Log.d("ChatViewModel", "Deleted $count messages")
                        _messages.value = emptyList()
                    }.addOnFailureListener { e ->
                        Log.e("ChatViewModel", "Failed to clear chat", e)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("ChatViewModel", "Failed to fetch messages for deletion", e)
            }
    }
}
