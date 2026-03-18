package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.UserProfile
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.data.model.test.CustomTest
import com.example.mindwelllogin.data.model.test.CustomQuestion
import com.example.mindwelllogin.data.model.test.Test
import com.example.mindwelllogin.data.model.test.TestQuestion
import com.example.mindwelllogin.data.model.test.TestResult
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

sealed class TestState {
    object Loading : TestState()
    data class TakingTest(val test: Test, val question: TestQuestion, val progress: Float) : TestState()
    data class TakingCustomTest(val test: CustomTest, val question: CustomQuestion, val progress: Float) : TestState()
    data class Result(val result: TestResult) : TestState()
    data class CustomResult(val submission: TestSubmission) : TestState()
    data class Error(val message: String) : TestState()
}

class TestViewModel : ViewModel() {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _testState = MutableStateFlow<TestState>(TestState.Loading)
    val testState: StateFlow<TestState> = _testState

    private val _allTests = MutableStateFlow<List<Test>>(emptyList())
    val allTests: StateFlow<List<Test>> = _allTests.asStateFlow()

    private val _assignedCustomTests = MutableStateFlow<List<CustomTest>>(emptyList())
    val assignedCustomTests: StateFlow<List<CustomTest>> = _assignedCustomTests.asStateFlow()

    private val _isFetchingTests = MutableStateFlow(false)
    val isFetchingTests: StateFlow<Boolean> = _isFetchingTests.asStateFlow()

    private val _availableDoctors = MutableStateFlow<List<DoctorProfile>>(emptyList())
    val availableDoctors: StateFlow<List<DoctorProfile>> = _availableDoctors.asStateFlow()

    private val _hasAssignedDoctor = MutableStateFlow(false)
    val hasAssignedDoctor: StateFlow<Boolean> = _hasAssignedDoctor.asStateFlow()

    private val _assignedDoctorProfile = MutableStateFlow<DoctorProfile?>(null)
    val assignedDoctorProfile: StateFlow<DoctorProfile?> = _assignedDoctorProfile.asStateFlow()

    // State properties for tracking ongoing tests
    private var currentTest: Test? = null
    private var currentCustomTest: CustomTest? = null
    private var standardQuestions: List<TestQuestion> = emptyList()
    private var customQuestions: List<CustomQuestion> = emptyList()
    private var userAnswers = mutableMapOf<String, String>()
    private var currentQuestionIndex = 0

    init {
        refreshTests()
    }

    fun refreshTests() {
        val uid = auth.currentUser?.uid ?: ""
        viewModelScope.launch {
            _isFetchingTests.value = true
            try {
                // Fetch standard tests
                val testCollection = db.collection("tests").get().await()
                val tests = testCollection.toObjects(Test::class.java)
                _allTests.value = tests
                
                // Fetch custom tests assigned to this patient
                if (uid.isNotEmpty()) {
                    val userDoc = db.collection("users").document(uid).get().await()
                    val assignedDoctorId = userDoc.getString("assignedDoctorId") ?: ""
                    _hasAssignedDoctor.value = assignedDoctorId.isNotEmpty()
                    
                    if (assignedDoctorId.isNotEmpty()) {
                        fetchAssignedDoctorProfile(assignedDoctorId)
                    }

                    val customSnapshot = db.collection("customTests")
                        .whereEqualTo("assignedPatientId", uid)
                        .whereEqualTo("status", "PENDING")
                        .get().await()
                    _assignedCustomTests.value = customSnapshot.toObjects(CustomTest::class.java)
                }

                fetchAvailableDoctors()
            } catch (e: Exception) {
                Log.e("TestVM", "Fetch failed: ${e.message}")
            } finally {
                _isFetchingTests.value = false
            }
        }
    }

    private suspend fun fetchAssignedDoctorProfile(doctorId: String) {
        try {
            val doc = db.collection("doctors").document(doctorId).get().await()
            if (doc.exists()) {
                _assignedDoctorProfile.value = DoctorProfile(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    qualification = doc.getString("qualification") ?: "",
                    specialization = doc.getString("specialization") ?: "",
                    phoneNumber = doc.getString("phoneNumber") ?: "+1 234 567 890",
                    availableTime = doc.getString("availableTime") ?: "9:00 AM - 5:00 PM",
                    email = doc.getString("email") ?: "",
                    registrationNo = doc.getString("registrationNo") ?: "",
                    verified = doc.getBoolean("verified") ?: false
                )
            }
        } catch (e: Exception) {
            Log.e("TestVM", "Assigned doctor fetch failed: ${e.message}")
        }
    }

    private fun fetchAvailableDoctors() {
        viewModelScope.launch {
            try {
                val snapshot = db.collection("doctors").get().await()
                val doctors = snapshot.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: ""
                    val isVerified = doc.getBoolean("isVerified") ?: doc.getBoolean("verified") ?: false
                    
                    if (isVerified) {
                        DoctorProfile(
                            id = doc.id,
                            name = name,
                            qualification = doc.getString("qualification") ?: "",
                            specialization = doc.getString("specialization") ?: "",
                            phoneNumber = doc.getString("phoneNumber") ?: "+1 234 567 890",
                            availableTime = doc.getString("availableTime") ?: "9:00 AM - 5:00 PM",
                            email = doc.getString("email") ?: "",
                            registrationNo = doc.getString("registrationNo") ?: "",
                            verified = true
                        )
                    } else null
                }
                _availableDoctors.value = doctors.distinctBy { it.registrationNo }
            } catch (e: Exception) {
                Log.e("TestVM", "Doctor fetch failed: ${e.message}")
            }
        }
    }

    fun assignDoctorToPatient(doctorId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(uid).update("assignedDoctorId", doctorId).await()
                _hasAssignedDoctor.value = true
                fetchAssignedDoctorProfile(doctorId)

                val userDoc = db.collection("users").document(uid).get().await()
                val profile = userDoc.toObject(UserProfile::class.java)
                if (profile != null) {
                    val patientData = mapOf(
                        "id" to uid,
                        "name" to profile.name,
                        "age" to profile.age,
                        "email" to profile.email,
                        "assignedDoctorId" to doctorId,
                        "riskLevel" to "Normal", // Initialize as Normal
                        "riskStatus" to "NORMAL",
                        "riskCount" to 0,
                        "createdAt" to com.google.firebase.Timestamp.now()
                    )
                    db.collection("patients").document(uid).set(patientData).await()
                }
            } catch (e: Exception) {
                Log.e("TestVM", "Assignment failed: ${e.message}")
            }
        }
    }

    fun startTest(testId: String) {
        viewModelScope.launch {
            _testState.value = TestState.Loading
            userAnswers.clear()
            currentQuestionIndex = 0
            
            try {
                // Try to find in standard tests first
                val testDoc = db.collection("tests").document(testId).get().await()
                if (testDoc.exists()) {
                    currentTest = testDoc.toObject(Test::class.java)
                    currentCustomTest = null
                    val questionsCollection = db.collection("tests").document(testId).collection("questions").get().await()
                    standardQuestions = questionsCollection.toObjects(TestQuestion::class.java)
                    
                    if (currentTest != null && standardQuestions.isNotEmpty()) {
                        showCurrentQuestion()
                        return@launch
                    }
                }

                // If not found, check customTests
                val customDoc = db.collection("customTests").document(testId).get().await()
                if (customDoc.exists()) {
                    currentCustomTest = customDoc.toObject(CustomTest::class.java)
                    currentTest = null
                    customQuestions = currentCustomTest?.questions ?: emptyList()
                    
                    if (currentCustomTest != null && customQuestions.isNotEmpty()) {
                        showCurrentQuestion()
                        return@launch
                    }
                }

                _testState.value = TestState.Error("Test load failed.")
            } catch (e: Exception) {
                _testState.value = TestState.Error("Access Denied: ${e.message}")
            }
        }
    }

    fun answerQuestion(questionId: String, answer: String) {
        userAnswers[questionId] = answer
        currentQuestionIndex++

        val totalQuestions = if (currentTest != null) standardQuestions.size else customQuestions.size
        if (currentQuestionIndex < totalQuestions) {
            showCurrentQuestion()
        } else {
            if (currentTest != null) processStandardTestResult() else processCustomTestResult()
        }
    }

    private fun showCurrentQuestion() {
        if (currentTest != null) {
            val progress = (currentQuestionIndex + 1).toFloat() / standardQuestions.size.toFloat()
            _testState.value = TestState.TakingTest(currentTest!!, standardQuestions[currentQuestionIndex], progress)
        } else if (currentCustomTest != null) {
            val progress = (currentQuestionIndex + 1).toFloat() / customQuestions.size.toFloat()
            _testState.value = TestState.TakingCustomTest(currentCustomTest!!, customQuestions[currentQuestionIndex], progress)
        }
    }

    private fun String.normalize(): String {
        return this.lowercase().replace("[^a-z0-9]".toRegex(), "").trim()
    }

    private fun processStandardTestResult() {
        val test = currentTest ?: return
        val uid = auth.currentUser?.uid ?: return

        var rawScore = 0
        for (question in standardQuestions) {
            val selectedOption = userAnswers[question.id]?.normalize() ?: ""
            val scoreEntry = question.scoremap.entries.find { it.key.normalize() == selectedOption }
            rawScore += scoreEntry?.value ?: 0
        }

        val maxScore = when(test.id) {
            "gad-7" -> 21
            "phq-9" -> 27
            "dass-21" -> 63
            else -> standardQuestions.size * 3
        }

        val interpretation = if (test.id == "dass-21") {
            when {
                rawScore <= 14 -> "Normal to Mild"
                rawScore <= 25 -> "Moderate"
                else -> "Severe"
            }
        } else ""

        val result = TestResult(
            testId = test.id,
            uid = uid,
            totalScore = rawScore,
            maxScore = maxScore,
            timestamp = com.google.firebase.Timestamp.now(),
            interpretation = interpretation
        )

        _testState.value = TestState.Result(result)

        viewModelScope.launch {
            try {
                val resultRef = db.collection("testResults").add(result).await()
                db.collection("users").document(uid).collection("test_results").add(result).await()

                val percentage = (rawScore.toFloat() / maxScore.toFloat()) * 100
                val isHighRisk = percentage >= 80
                
                // Risk detection with > 2 evaluation logic
                processHighRiskDetection(uid, isHighRisk)

                // Client-side notification trigger for Doctor (Standard Test)
                val userDoc = db.collection("users").document(uid).get().await()
                val doctorId = userDoc.getString("assignedDoctorId") ?: ""
                val patientName = userDoc.getString("name") ?: "A patient"

                if (doctorId.isNotEmpty()) {
                    val notification = hashMapOf(
                        "userId" to doctorId,
                        "title" to "Pending Review",
                        "message" to "$patientName completed ${test.name}.",
                        "type" to "test",
                        "relatedId" to resultRef.id,
                        "timestamp" to Date(),
                        "read" to false
                    )
                    db.collection("notifications").add(notification)
                }
            } catch (e: Exception) {
                Log.e("TestVM", "Save failed: ${e.message}")
            }
        }
    }

    private fun processCustomTestResult() {
        val test = currentCustomTest ?: return
        val uid = auth.currentUser?.uid ?: return

        var rawScore = 0
        var maxPossibleScore = 0
        for (question in customQuestions) {
            val selectedOptionText = userAnswers[question.id] ?: ""
            val option = question.options.find { it.text == selectedOptionText }
            rawScore += option?.score ?: 0
            
            val maxScoreForQuestion = question.options.maxOfOrNull { it.score ?: 0 } ?: 0
            maxPossibleScore += maxScoreForQuestion
        }

        // 80% rule: categorized as HIGH risk if score >= 80% of max possible score
        val isHighRisk = if (maxPossibleScore > 0 && (rawScore.toFloat() / maxPossibleScore.toFloat()) >= 0.8f) true else false
        val riskLevel = if (isHighRisk) "HIGH" else "NORMAL"

        val submission = TestSubmission(
            testId = test.id,
            patientId = uid,
            doctorId = test.doctorId,
            testTitle = test.title,
            answers = userAnswers,
            totalScore = rawScore,
            riskLevel = riskLevel,
            reviewed = false,
            submittedAt = com.google.firebase.Timestamp.now()
        )

        _testState.value = TestState.CustomResult(submission)

        viewModelScope.launch {
            try {
                // Save submission
                val submissionRef = db.collection("testSubmissions").add(submission).await()
                // Update test status
                db.collection("customTests").document(test.id).update("status", "COMPLETED").await()
                
                // Risk detection with > 2 evaluation logic
                processHighRiskDetection(uid, isHighRisk)

                // Client-side notification trigger for Doctor (Custom Test)
                val doctorId = test.doctorId
                if (doctorId.isNotEmpty()) {
                    val userDoc = db.collection("users").document(uid).get().await()
                    val patientName = userDoc.getString("name") ?: "A patient"

                    val notification = hashMapOf(
                        "userId" to doctorId,
                        "title" to "Pending Review",
                        "message" to "$patientName completed: ${test.title}",
                        "type" to "test",
                        "relatedId" to submissionRef.id,
                        "timestamp" to Date(),
                        "read" to false
                    )
                    db.collection("notifications").add(notification)
                }
            } catch (e: Exception) {
                Log.e("TestVM", "Custom Save failed: ${e.message}")
            }
        }
    }

    private suspend fun processHighRiskDetection(patientId: String, isNewTestHighRisk: Boolean) {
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
                    
                    transaction.update(patientRef, 
                        mapOf(
                            "riskCount" to currentRiskCount,
                            "riskStatus" to newStatus,
                            "riskLevel" to newLevel
                        )
                    )
                    
                    // Also update user profile for consistency
                    transaction.update(userRef, "riskLevel", newLevel)
                } else {
                    // Fallback for new patients not yet in patients collection
                    if (isNewTestHighRisk) {
                        // We don't flag them yet since count is only 1
                        transaction.update(userRef, "riskLevel", "Normal")
                    }
                }
            }.await()
        } catch (e: Exception) {
            Log.e("TestVM", "High risk logic failed: ${e.message}")
        }
    }
}
