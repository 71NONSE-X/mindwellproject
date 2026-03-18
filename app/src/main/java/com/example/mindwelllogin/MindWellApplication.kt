package com.example.mindwelllogin

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.PersistentCacheSettings

class MindWellApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase once at application start
        FirebaseApp.initializeApp(this)
        
        // Explicitly configure Firestore for faster startup and offline usage
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
    }
}
