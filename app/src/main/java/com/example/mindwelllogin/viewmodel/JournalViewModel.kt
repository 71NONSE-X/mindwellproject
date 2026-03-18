package com.example.mindwelllogin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.UserProfile
import com.example.mindwelllogin.data.utils.AIInsight
import com.example.mindwelllogin.data.utils.JournalAIHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

data class JournalEntry(
    val id: String = "",
    val patientId: String = "",
    val title: String = "",
    val content: String = "",
    val timestamp: Date = Date(),
    val mood: String = "",
    val aiSummary: String = "",
    val aiSuggestion: String = ""
)

data class EnergyPoint(val date: Date, val score: Float)

sealed class JournalState {
    object Loading : JournalState()
    data class Success(val entries: List<JournalEntry>, val energyTrend: List<EnergyPoint>) : JournalState()
    data class Error(val message: String) : JournalState()
}

sealed class AddEntryState {
    object Idle : AddEntryState()
    object Loading : AddEntryState()
    data class Success(val insight: AIInsight) : AddEntryState()
    data class Error(val message: String) : AddEntryState()
}

class JournalViewModel : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _journalState = MutableStateFlow<JournalState>(JournalState.Loading)
    val journalState: StateFlow<JournalState> = _journalState

    private val _addEntryState = MutableStateFlow<AddEntryState>(AddEntryState.Idle)
    val addEntryState: StateFlow<AddEntryState> = _addEntryState

    fun fetchJournalEntries() {
        viewModelScope.launch {
            _journalState.value = JournalState.Loading
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    val snapshot = db.collection("journals")
                        .whereEqualTo("patientId", userId)
                        .get().await()
                    
                    val entries = snapshot.documents
                        .mapNotNull { it.toObject<JournalEntry>()?.copy(id = it.id) }
                        .sortedByDescending { it.timestamp }
                    
                    val trend = entries.take(14).reversed().map { 
                        EnergyPoint(it.timestamp, getEnergyScore(it.mood))
                    }
                        
                    _journalState.value = JournalState.Success(entries, trend)
                } else {
                    _journalState.value = JournalState.Error("User not logged in.")
                }
            } catch (e: Exception) {
                _journalState.value = JournalState.Error(e.message ?: "Failed to fetch journal entries.")
            }
        }
    }

    private fun getEnergyScore(mood: String): Float {
        return when (mood.uppercase()) {
            "HAPPY", "SERENE" -> 90f
            "EXCITED" -> 85f
            "CALM", "REFLECTIVE" -> 70f
            "NEUTRAL" -> 60f
            "TIRED", "STAGNANT" -> 40f
            "SAD" -> 30f
            "STRESSED", "TURBULENT" -> 25f
            "ANGRY" -> 20f
            else -> 50f
        }
    }

    fun addJournalEntry(content: String, mood: String) {
        viewModelScope.launch {
            _addEntryState.value = AddEntryState.Loading
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    // Generate AI Insight locally
                    val insight = JournalAIHelper.generateInsight(content, mood)

                    val newEntry = hashMapOf(
                        "patientId" to userId,
                        "title" to "",
                        "content" to content,
                        "mood" to mood,
                        "timestamp" to Date(),
                        "aiSummary" to insight.summary,
                        "aiSuggestion" to insight.suggestion
                    )
                    db.collection("journals").add(newEntry).await()
                    
                    // Client-side notification trigger for Doctor
                    createNotificationForDoctor(userId, "New Journal Entry", "A patient has submitted a new reflection.")
                    
                    _addEntryState.value = AddEntryState.Success(insight)
                    fetchJournalEntries()
                } else {
                    _addEntryState.value = AddEntryState.Error("User not logged in.")
                }
            } catch (e: Exception) {
                _addEntryState.value = AddEntryState.Error(e.message ?: "Failed to add journal entry.")
            }
        }
    }

    fun deleteJournalEntry(entryId: String) {
        viewModelScope.launch {
            try {
                // Optimistic UI update
                val currentState = _journalState.value
                if (currentState is JournalState.Success) {
                    val updatedEntries = currentState.entries.filter { it.id != entryId }
                    val updatedTrend = updatedEntries.take(14).reversed().map { 
                        EnergyPoint(it.timestamp, getEnergyScore(it.mood))
                    }
                    _journalState.value = JournalState.Success(updatedEntries, updatedTrend)
                }

                db.collection("journals").document(entryId).delete().await()
            } catch (e: Exception) {
                // On error, refresh from server
                fetchJournalEntries()
            }
        }
    }

    private suspend fun createNotificationForDoctor(patientId: String, title: String, msg: String) {
        val userDoc = db.collection("users").document(patientId).get().await()
        val profile = userDoc.toObject<UserProfile>()
        profile?.assignedDoctorId?.let { doctorId ->
            val notification = hashMapOf(
                "userId" to doctorId,
                "title" to title,
                "message" to msg,
                "type" to "journal",
                "relatedId" to patientId,
                "timestamp" to Date(),
                "read" to false
            )
            db.collection("notifications").add(notification)
        }
    }

    fun resetAddEntryState() {
        _addEntryState.value = AddEntryState.Idle
    }
}
