package com.example.mindwelllogin.data.repository

import com.example.mindwelllogin.data.model.test.TestResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TestRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // The old seeding and test-fetching functions have been removed as they are
    // incompatible with the new Firestore structure and are now handled by TestViewModel.

    /**
     * This function remains in case other parts of the app use it, but the primary
     * test-saving logic is now within TestViewModel to match the required DB structure.
     */
    suspend fun saveTestResult(result: TestResult) {
        val userId = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")
        try {
            // Note: The new TestViewModel saves to a different path to match requirements.
            // This path is: /users/{userId}/test_results/{resultId}
            db.collection("users").document(userId).collection("test_results").add(result).await()
        } catch (e: Exception) {
            // Propagate exception to the caller.
            throw e
        }
    }
}
