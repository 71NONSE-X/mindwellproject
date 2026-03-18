package com.example.mindwelllogin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.AppNotification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class NotificationViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listenerRegistration: ListenerRegistration? = null

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount

    init {
        // Listen for Auth changes to restart the notification listener
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid != null) {
                listenForNotifications(uid)
            } else {
                stopListening()
                _notifications.value = emptyList()
                _unreadCount.value = 0
            }
        }
    }

    private fun listenForNotifications(uid: String) {
        stopListening() // Remove any existing listener
        
        listenerRegistration = db.collection("notifications")
            .whereEqualTo("userId", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.toObjects(AppNotification::class.java)
                    _notifications.value = list
                    _unreadCount.value = list.count { !it.read }
                }
            }
    }

    private fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    fun markAsRead(notificationId: String) {
        // Optimistic Update: Update local state immediately for instant visual feedback
        val currentList = _notifications.value
        val updatedList = currentList.map {
            if (it.id == notificationId) it.copy(read = true) else it
        }
        _notifications.value = updatedList
        _unreadCount.value = updatedList.count { !it.read }

        viewModelScope.launch {
            try {
                db.collection("notifications").document(notificationId).update("read", true).await()
            } catch (e: Exception) {
                // If failed, the snapshot listener will eventually revert the state to the server state
            }
        }
    }

    fun markNotificationsAsRead(type: String, relatedId: String) {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic Update
        val currentList = _notifications.value
        val updatedList = currentList.map {
            if (it.type == type && it.relatedId == relatedId) it.copy(read = true) else it
        }
        _notifications.value = updatedList
        _unreadCount.value = updatedList.count { !it.read }

        viewModelScope.launch {
            try {
                val snapshot = db.collection("notifications")
                    .whereEqualTo("userId", uid)
                    .whereEqualTo("type", type)
                    .whereEqualTo("relatedId", relatedId)
                    .whereEqualTo("read", false)
                    .get().await()
                
                if (!snapshot.isEmpty) {
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.update(doc.reference, "read", true)
                    }
                    batch.commit().await()
                }
            } catch (e: Exception) {
                // Snapshot listener will handle revert
            }
        }
    }

    fun markAllAsRead() {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic Update
        val updatedList = _notifications.value.map { it.copy(read = true) }
        _notifications.value = updatedList
        _unreadCount.value = 0

        viewModelScope.launch {
            try {
                val snapshot = db.collection("notifications")
                    .whereEqualTo("userId", uid)
                    .whereEqualTo("read", false)
                    .get().await()
                
                if (!snapshot.isEmpty) {
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.update(doc.reference, "read", true)
                    }
                    batch.commit().await()
                }
            } catch (e: Exception) {
                // Snapshot listener will handle revert
            }
        }
    }

    fun clearReadNotifications() {
        val uid = auth.currentUser?.uid ?: return
        
        // Optimistic Update: Remove read notifications locally for instant visual feedback
        val updatedList = _notifications.value.filter { !it.read }
        _notifications.value = updatedList
        // unreadCount doesn't change since we only removed read ones

        viewModelScope.launch {
            try {
                val snapshot = db.collection("notifications")
                    .whereEqualTo("userId", uid)
                    .whereEqualTo("read", true)
                    .get().await()
                
                if (!snapshot.isEmpty) {
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().await()
                }
            } catch (e: Exception) {
                // Snapshot listener will handle revert
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
}
