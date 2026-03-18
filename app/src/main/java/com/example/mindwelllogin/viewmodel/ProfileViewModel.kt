package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ProfileState {
    object Loading : ProfileState()
    data class Success(val profile: UserProfile) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState

    fun fetchUserProfile() {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val userDocRef = db.collection("users").document(currentUser.uid)
                    val snapshot = userDocRef.get().await()

                    if (snapshot.exists()) {
                        val userProfile = snapshot.toObject<UserProfile>()
                        if (userProfile != null) {
                            _profileState.value = ProfileState.Success(userProfile)
                        } else {
                            _profileState.value = ProfileState.Error("Profile mapping failed.")
                        }
                    } else {
                        val newProfile = UserProfile(
                            name = currentUser.displayName ?: "New User",
                            email = currentUser.email ?: ""
                        )
                        userDocRef.set(newProfile).await()
                        _profileState.value = ProfileState.Success(newProfile)
                    }
                } else {
                    _profileState.value = ProfileState.Error("Not logged in.")
                }
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error: ${e.message}")
                _profileState.value = ProfileState.Error("Access Denied or Connection Error")
            }
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            try {
                val userId = auth.currentUser?.uid ?: return@launch
                db.collection("users").document(userId).set(profile).await()
                fetchUserProfile()
            } catch (e: Exception) {
                Log.e("ProfileVM", "Update failed: ${e.message}")
            }
        }
    }
}
