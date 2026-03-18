package com.example.mindwelllogin.data.repository

import com.example.mindwelllogin.data.model.JournalEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class JournalRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /**
     * Adds a new journal entry to a user-specific sub-collection in Firestore.
     */
    suspend fun addJournalEntry(entry: JournalEntry) {
        val userId = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")
        try {
            db.collection("users").document(userId).collection("journal_entries").add(entry).await()
        } catch (e: Exception) {
            // In a real app, handle this with more specific error logging
            throw e
        }
    }

    /**
     * Fetches all journal entries for the current user, ordered from newest to oldest.
     */
    suspend fun getJournalEntriesForUser(): List<JournalEntry> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        return try {
            val snapshot = db.collection("users").document(userId).collection("journal_entries")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(JournalEntry::class.java)
        } catch (e: Exception) {
            // In a real app, handle this with more specific error logging
            emptyList()
        }
    }
}
