package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.data.repository.DoctorRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class DoctorViewModel(private val repository: DoctorRepository = DoctorRepository()) : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _doctorProfile = MutableStateFlow<DoctorProfile?>(null)
    val doctorProfile: StateFlow<DoctorProfile?> = _doctorProfile

    private val doctorId = auth.currentUser?.uid ?: ""

    // Real-time Dashboard Stats
    val patients = repository.getAssignedPatients(doctorId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val pendingReviewsCount = repository.getPendingReviewsCount(doctorId)
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val highRiskPatientsCount = patients.map { list ->
        list.count { it.riskLevel == "High" }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    init {
        fetchDoctorProfile()
    }

    private fun fetchDoctorProfile() {
        if (doctorId.isEmpty()) return
        viewModelScope.launch {
            try {
                val doc = db.collection("doctors").document(doctorId).get().await()
                val profile = doc.toObject(DoctorProfile::class.java)
                if (profile?.verified == true) {
                    _doctorProfile.value = profile
                }
            } catch (e: Exception) {
                // Error handled in UI state
            }
        }
    }

    fun updateProfile(name: String, qualification: String, specialization: String, experience: Int) {
        if (doctorId.isEmpty()) return
        viewModelScope.launch {
            try {
                val updates = mapOf(
                    "name" to name,
                    "qualification" to qualification,
                    "specialization" to specialization,
                    "yearsOfPractice" to experience
                )
                repository.updateDoctorProfile(doctorId, updates)
                fetchDoctorProfile() // Refresh local state
            } catch (e: Exception) {
                Log.e("DoctorVM", "Update failed: ${e.message}")
            }
        }
    }

    fun runRiskAnalysis(patientId: String, isNewTestHighRisk: Boolean) {
        viewModelScope.launch {
            repository.processHighRiskDetection(patientId, isNewTestHighRisk)
        }
    }
}
