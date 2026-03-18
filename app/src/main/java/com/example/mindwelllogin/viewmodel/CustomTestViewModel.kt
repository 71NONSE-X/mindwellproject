package com.example.mindwelllogin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.test.CustomTest
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.example.mindwelllogin.data.repository.CustomTestRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

sealed class CustomTestState {
    object Idle : CustomTestState()
    object Loading : CustomTestState()
    object Success : CustomTestState()
    data class Error(val message: String) : CustomTestState()
}

class CustomTestViewModel(
    private val repository: CustomTestRepository = CustomTestRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow<CustomTestState>(CustomTestState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _assignedTests = MutableStateFlow<List<CustomTest>>(emptyList())
    val assignedTests = _assignedTests.asStateFlow()

    fun createTest(test: CustomTest) {
        viewModelScope.launch {
            _uiState.value = CustomTestState.Loading
            try {
                repository.createCustomTest(test)
                
                // NOTIFICATION TRIGGER: Notify Patient
                val notification = hashMapOf(
                    "userId" to test.assignedPatientId,
                    "title" to "New Assessment Assigned",
                    "message" to "Dr. has assigned a new test: ${test.title}",
                    "type" to "test",
                    "relatedId" to test.id,
                    "timestamp" to Date(),
                    "read" to false
                )
                db.collection("notifications").add(notification)
                
                _uiState.value = CustomTestState.Success
            } catch (e: Exception) {
                _uiState.value = CustomTestState.Error(e.message ?: "Failed to create test")
            }
        }
    }

    fun observeAssignedTests() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.getAssignedTests(uid).collect { tests ->
                _assignedTests.value = tests
            }
        }
    }

    fun submitTest(submission: TestSubmission) {
        viewModelScope.launch {
            _uiState.value = CustomTestState.Loading
            try {
                repository.submitTest(submission)
                _uiState.value = CustomTestState.Success
            } catch (e: Exception) {
                _uiState.value = CustomTestState.Error(e.message ?: "Submission failed")
            }
        }
    }
    
    fun resetState() {
        _uiState.value = CustomTestState.Idle
    }
}
