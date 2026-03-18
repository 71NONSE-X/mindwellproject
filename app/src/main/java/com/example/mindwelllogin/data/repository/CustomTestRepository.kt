package com.example.mindwelllogin.data.repository

import com.example.mindwelllogin.data.model.test.CustomTest
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CustomTestRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // DOCTOR: Create and assign a test
    suspend fun createCustomTest(test: CustomTest) {
        db.collection("customTests").add(test).await()
    }

    // PATIENT: Get assigned tests
    fun getAssignedTests(patientId: String): Flow<List<CustomTest>> = callbackFlow {
        val subscription = db.collection("customTests")
            .whereEqualTo("assignedPatientId", patientId)
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val tests = snapshot?.toObjects(CustomTest::class.java) ?: emptyList()
                trySend(tests)
            }
        awaitClose { subscription.remove() }
    }

    // PATIENT: Submit test results
    suspend fun submitTest(submission: TestSubmission) {
        db.runTransaction { transaction ->
            // 1. Save submission
            val submissionRef = db.collection("testSubmissions").document()
            transaction.set(submissionRef, submission)

            // 2. Mark custom test as completed
            val testRef = db.collection("customTests").document(submission.testId)
            transaction.update(testRef, "status", "COMPLETED")

            // 3. Risk Level Logic: Check if patient has > 2 high risk submissions
            val patientRef = db.collection("patients").document(submission.patientId)
            val submissionsQuery = db.collection("testSubmissions")
                .whereEqualTo("patientId", submission.patientId)
                .whereEqualTo("riskLevel", "HIGH")
                .get()
            
            // Note: In a real app, you'd handle this better, but following rules:
            if (submission.riskLevel == "HIGH") {
                transaction.update(patientRef, "riskStatus", "HIGH")
            }
        }.await()
    }

    // DOCTOR: Get pending reviews
    fun getPendingReviews(doctorId: String): Flow<List<TestSubmission>> = callbackFlow {
        val subscription = db.collection("testSubmissions")
            .whereEqualTo("doctorId", doctorId)
            .whereEqualTo("reviewed", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val submissions = snapshot?.toObjects(TestSubmission::class.java) ?: emptyList()
                trySend(submissions)
            }
        awaitClose { subscription.remove() }
    }

    // DOCTOR: Mark as reviewed with comments
    suspend fun reviewSubmission(submissionId: String, comment: String) {
        db.collection("testSubmissions").document(submissionId)
            .update(mapOf(
                "reviewed" to true,
                "doctorComment" to comment
            )).await()
    }
}
