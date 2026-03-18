package com.example.mindwelllogin.data.repository

import android.util.Log
import com.example.mindwelllogin.data.model.doctor.*
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

class DoctorRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getAssignedPatients(doctorId: String): Flow<List<Patient>> = callbackFlow {
        if (doctorId.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = db.collection("patients")
            .whereEqualTo("assignedDoctorId", doctorId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DoctorRepo", "Patients fetch error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val patients = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Patient::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(patients)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getDoctorProfile(doctorId: String): DoctorProfile? {
        return try {
            db.collection("doctors").document(doctorId).get().await().toObject(DoctorProfile::class.java)
        } catch (e: Exception) {
            Log.e("DoctorRepo", "Error fetching doctor profile: ${e.message}")
            null
        }
    }

    suspend fun updateDoctorProfile(doctorId: String, profile: Map<String, Any>) {
        try {
            db.collection("doctors").document(doctorId).update(profile).await()
        } catch (e: Exception) {
            Log.e("DoctorRepo", "Error updating doctor profile: ${e.message}")
            throw e
        }
    }

    fun getPendingReviewsCount(doctorId: String): Flow<Int> = combine(
        getPendingStandardReviews(doctorId),
        getPendingCustomReviews(doctorId)
    ) { standard, custom ->
        standard + custom
    }

    private fun getPendingStandardReviews(doctorId: String): Flow<Int> = callbackFlow {
        val patientsSub = db.collection("patients")
            .whereEqualTo("assignedDoctorId", doctorId)
            .addSnapshotListener { patientSnapshot, _ ->
                val patientIds = patientSnapshot?.documents?.map { it.id } ?: emptyList()
                
                if (patientIds.isEmpty()) {
                    trySend(0)
                    return@addSnapshotListener
                }

                db.collection("testResults")
                    .whereIn("uid", patientIds)
                    .whereEqualTo("reviewed", false)
                    .addSnapshotListener { testSnapshot, _ ->
                        trySend(testSnapshot?.size() ?: 0)
                    }
            }
        awaitClose { patientsSub.remove() }
    }

    private fun getPendingCustomReviews(doctorId: String): Flow<Int> = callbackFlow {
        val sub = db.collection("testSubmissions")
            .whereEqualTo("doctorId", doctorId)
            .whereEqualTo("reviewed", false)
            .addSnapshotListener { s, _ -> 
                trySend(s?.size() ?: 0) 
            }
        awaitClose { sub.remove() }
    }

    suspend fun markTestAsReviewed(resultId: String, doctorComments: String) {
        try {
            val standardDoc = db.collection("testResults").document(resultId).get().await()
            if (standardDoc.exists()) {
                db.collection("testResults").document(resultId).update(
                    mapOf("reviewed" to true, "doctorComments" to doctorComments)
                ).await()
                return
            }
            
            db.collection("testSubmissions").document(resultId).update(
                mapOf("reviewed" to true, "doctorComment" to doctorComments)
            ).await()
        } catch (e: Exception) {
            Log.e("DoctorRepo", "Review update failed: ${e.message}")
        }
    }

    suspend fun processHighRiskDetection(patientId: String, isNewTestHighRisk: Boolean) {
        try {
            val patientRef = db.collection("patients").document(patientId)
            val userRef = db.collection("users").document(patientId)
            
            db.runTransaction { transaction ->
                val snapshot = transaction.get(patientRef)
                if (snapshot.exists()) {
                    var currentRiskCount = snapshot.getLong("riskCount") ?: 0L
                    if (isNewTestHighRisk) currentRiskCount++
                    
                    // Logic: categorised as HIGH only if evaluation > 2 times
                    val isFlagged = currentRiskCount > 2
                    val newStatus = if (isFlagged) "HIGH" else "NORMAL"
                    val newLevel = if (isFlagged) "High" else "Normal"
                    
                    transaction.update(patientRef, "riskCount", currentRiskCount)
                    transaction.update(patientRef, "riskStatus", newStatus)
                    transaction.update(patientRef, "riskLevel", newLevel)
                    
                    // Also update user profile for consistency
                    transaction.update(userRef, "riskLevel", newLevel)
                }
            }.await()
        } catch (e: Exception) {
            Log.e("DoctorRepo", "High risk logic failed: ${e.message}")
        }
    }

    // Removed .orderBy to avoid FAILED_PRECONDITION (missing composite index) errors
    fun getPatientJournals(patientId: String): Query = db.collection("journals")
        .whereEqualTo("patientId", patientId)

    fun getPatientTests(patientId: String): Query = db.collection("testResults")
        .whereEqualTo("uid", patientId)

    fun getPatientCustomTests(patientId: String): Query = db.collection("testSubmissions")
        .whereEqualTo("patientId", patientId)

    suspend fun saveDoctorNote(patientId: String, doctorId: String, noteContent: String) {
        try {
            val note = hashMapOf(
                "doctorId" to doctorId,
                "patientId" to patientId,
                "note" to noteContent,
                "timestamp" to Timestamp.now()
            )
            db.collection("doctorNotes").add(note).await()
        } catch (e: Exception) {
            Log.e("DoctorRepo", "Note save failed: ${e.message}")
        }
    }

    suspend fun deleteDoctorNote(noteId: String) {
        try {
            db.collection("doctorNotes").document(noteId).delete().await()
        } catch (e: Exception) {
            Log.e("DoctorRepo", "Note deletion failed: ${e.message}")
        }
    }

    fun getPatientNotes(patientId: String, doctorId: String): Query = db.collection("doctorNotes")
        .whereEqualTo("patientId", patientId)
        .whereEqualTo("doctorId", doctorId)

    // --- Daily Tasks Methods ---
    suspend fun assignDailyTask(task: DailyTask) {
        db.collection("dailyTasks").add(task).await()
    }

    fun getPatientTasks(patientId: String): Flow<List<DailyTask>> = callbackFlow {
        val subscription = db.collection("dailyTasks")
            .whereEqualTo("patientId", patientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(DailyTask::class.java) ?: emptyList())
            }
        awaitClose { subscription.remove() }
    }

    suspend fun submitTaskProof(submission: TaskSubmission) {
        db.runTransaction { transaction ->
            val submissionRef = db.collection("taskSubmissions").document()
            transaction.set(submissionRef, submission)
            
            val taskRef = db.collection("dailyTasks").document(submission.taskId)
            transaction.update(taskRef, "status", "submitted")
            transaction.update(taskRef, "submissionText", submission.submissionText)
            transaction.update(taskRef, "submissionUrl", submission.imageUrl)
            transaction.update(taskRef, "submissionTimestamp", submission.submittedAt)
        }.await()
    }

    suspend fun reviewTask(taskId: String, status: String, feedback: String?) {
        db.collection("dailyTasks").document(taskId).update(
            mapOf(
                "status" to status,
                "doctorFeedback" to feedback
            )
        ).await()
    }
}
