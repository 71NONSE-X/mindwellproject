package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.UserProfile
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.data.model.doctor.VerifiedDoctor
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                updateFcmToken(currentUser.uid)
                determineUserRoleAndState(currentUser.uid)
            } else {
                _authState.value = AuthState.LoggedOut
            }
        }
    }

    private fun updateFcmToken(uid: String) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("AuthVM", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            val token = task.result
            
            viewModelScope.launch {
                try {
                    val userRef = db.collection("users").document(uid)
                    val doctorRef = db.collection("doctors").document(uid)
                    
                    val userDoc = userRef.get().await()
                    if (userDoc.exists()) {
                        userRef.update("fcmToken", token)
                    } else {
                        val doctorDoc = doctorRef.get().await()
                        if (doctorDoc.exists()) {
                            doctorRef.update("fcmToken", token)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AuthVM", "FCM Token update failed: ${e.message}")
                }
            }
        })
    }

    private suspend fun determineUserRoleAndState(uid: String) {
        try {
            val userCheck = viewModelScope.async { 
                try {
                    db.collection("users").document(uid).get().await().exists()
                } catch (_: Exception) { false }
            }
            val doctorCheck = viewModelScope.async { 
                try {
                    db.collection("doctors").document(uid).get().await().exists()
                } catch (_: Exception) { false }
            }

            if (userCheck.await()) {
                _authState.value = AuthState.LoggedInPatient
            } else if (doctorCheck.await()) {
                _authState.value = AuthState.LoggedInDoctor
            } else {
                _authState.value = AuthState.LoggedOut
            }
        } catch (e: Exception) {
            Log.e("AuthVM", "Initialization critical error: ${e.message}")
            _authState.value = AuthState.Error("Session Initialization Failed")
        }
    }

    fun loginUser(email: String, pass: String, selectedRole: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(email, pass).await()
                val uid = auth.currentUser?.uid ?: throw Exception("User ID not found")
                updateFcmToken(uid)
                
                if (selectedRole == "doctor") {
                    val doctorDoc = db.collection("doctors").document(uid).get().await()
                    if (doctorDoc.exists()) {
                        _authState.value = AuthState.LoggedInDoctor
                    } else {
                        auth.signOut()
                        _authState.value = AuthState.Error("This account is not registered as a doctor.")
                    }
                } else {
                    val userDoc = db.collection("users").document(uid).get().await()
                    if (userDoc.exists()) {
                        _authState.value = AuthState.LoggedInPatient
                    } else {
                        auth.signOut()
                        _authState.value = AuthState.Error("This account is not registered as a patient.")
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun registerUser(email: String, pass: String, name: String, age: Int, gender: String, occupation: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    val userProfile = UserProfile(
                        name = name,
                        email = email,
                        age = age,
                        gender = gender,
                        occupation = occupation,
                        role = "patient"
                    )
                    db.collection("users").document(firebaseUser.uid).set(userProfile).await()
                    updateFcmToken(firebaseUser.uid)
                    _authState.value = AuthState.LoggedInPatient
                } else {
                    _authState.value = AuthState.Error("User creation failed.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    suspend fun verifyDoctorRegistration(regNo: String): VerifiedDoctor? {
        return try {
            val cleanRegNo = regNo.trim()
            val doc = db.collection("verified_doctors").document(cleanRegNo).get().await()
            if (doc.exists()) {
                VerifiedDoctor(
                    name = doc.getString("name") ?: "",
                    qualification = doc.getString("qualification") ?: "",
                    specialization = doc.getString("specialization") ?: "",
                    verified = doc.getBoolean("isVerified") ?: false
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun registerDoctor(profile: DoctorProfile, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val authResult = auth.createUserWithEmailAndPassword(profile.email, pass).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    db.collection("doctors").document(firebaseUser.uid).set(profile).await()
                    updateFcmToken(firebaseUser.uid)
                    _authState.value = AuthState.LoggedInDoctor
                } else {
                    _authState.value = AuthState.Error("Doctor account creation failed.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Doctor registration failed")
            }
        }
    }

    fun logout() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // Remove FCM token on logout to prevent notifications to logged out devices
            db.collection("users").document(uid).update("fcmToken", null)
            db.collection("doctors").document(uid).update("fcmToken", null)
        }
        auth.signOut()
        _authState.value = AuthState.LoggedOut
    }

    fun resetAuthStateToLoggedOut() {
        _authState.value = AuthState.LoggedOut
    }

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                _authState.value = AuthState.PasswordResetSent
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Reset link failed")
            }
        }
    }
}

sealed class AuthState {
    object LoggedInPatient : AuthState()
    object LoggedInDoctor : AuthState()
    object LoggedOut : AuthState()
    object Loading : AuthState()
    object PasswordResetSent : AuthState()
    data class Error(val message: String) : AuthState()
}
