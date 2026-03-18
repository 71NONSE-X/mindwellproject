package com.example.mindwelllogin.data.repository

import android.net.Uri
import android.util.Log
import com.example.mindwelllogin.data.model.doctor.DailyTask
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TaskRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val collectionName = "dailyTasks"

    // Create Task (Doctor)
    suspend fun assignTask(task: DailyTask) {
        db.collection(collectionName).add(task).await()
    }

    // Get Tasks for Patient (Real-time)
    fun getPatientTasks(patientId: String): Flow<List<DailyTask>> = callbackFlow {
        val subscription = db.collection(collectionName)
            .whereEqualTo("patientId", patientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("TaskRepository", "Error fetching patient tasks: ${error.message}")
                    trySend(emptyList()) // Send empty list instead of closing with error to avoid crash
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(DailyTask::class.java)?.copy(taskId = document.id)
                } ?: emptyList()
                trySend(tasks)
            }
        awaitClose { subscription.remove() }
    }

    // Submit Task (Patient)
    suspend fun submitTask(taskId: String, submissionText: String?, imageUri: Uri?) {
        var downloadUrl: String? = null
        
        if (imageUri != null) {
            val ref = storage.reference.child("task_submissions/${taskId}_${System.currentTimeMillis()}.jpg")
            ref.putFile(imageUri).await()
            downloadUrl = ref.downloadUrl.await().toString()
        }

        db.collection(collectionName).document(taskId).update(
            mapOf(
                "status" to "submitted",
                "submissionText" to submissionText,
                "submissionUrl" to downloadUrl,
                "submissionTimestamp" to Timestamp.now()
            )
        ).await()
    }

    // Get All Submissions for Doctor (Real-time)
    fun getDoctorSubmissions(doctorId: String): Flow<List<DailyTask>> = callbackFlow {
        val subscription = db.collection(collectionName)
            .whereEqualTo("doctorId", doctorId)
            .whereEqualTo("status", "submitted")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("TaskRepository", "Error fetching doctor submissions: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(DailyTask::class.java)?.copy(taskId = document.id)
                } ?: emptyList()
                trySend(tasks)
            }
        awaitClose { subscription.remove() }
    }

    // Review Task (Doctor)
    suspend fun reviewTask(taskId: String, status: String, feedback: String?) {
        db.collection(collectionName).document(taskId).update(
            mapOf(
                "status" to status,
                "doctorFeedback" to feedback
            )
        ).await()
    }
}
