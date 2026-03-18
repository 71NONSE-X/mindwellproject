package com.example.mindwelllogin.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindwelllogin.data.model.doctor.DailyTask
import com.example.mindwelllogin.data.model.doctor.DoctorNote
import com.example.mindwelllogin.data.model.doctor.PatientJournal
import com.example.mindwelllogin.data.model.doctor.PatientTestResult
import com.example.mindwelllogin.data.model.doctor.TaskSubmission
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.example.mindwelllogin.data.repository.DoctorRepository
import com.example.mindwelllogin.data.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

data class WellnessState(
    val score: Int = 0,
    val message: String = "Analyzing inner harmony...",
    val secondaryMessage: String = "Synchronizing with sanctuary data...",
    val improvementText: String = "0% improvement this week",
    val statusColor: Long = 0xFF4CAF50 // Default Green
)

class PatientDetailViewModel(
    private val repository: DoctorRepository = DoctorRepository(),
    private val taskRepository: TaskRepository = TaskRepository()
) : ViewModel() {
    
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _journals = MutableStateFlow<List<PatientJournal>>(emptyList())
    val journals = _journals.asStateFlow()

    private val _standardTests = MutableStateFlow<List<PatientTestResult>>(emptyList())
    private val _customTests = MutableStateFlow<List<PatientTestResult>>(emptyList())

    val tests: StateFlow<List<PatientTestResult>> = combine(_standardTests, _customTests) { standard, custom ->
        (standard + custom).sortedByDescending { it.timestamp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _notes = MutableStateFlow<List<DoctorNote>>(emptyList())
    val notes = _notes.asStateFlow()

    private val _tasks = MutableStateFlow<List<DailyTask>>(emptyList())
    val tasks = _tasks.asStateFlow()

    private val _wellnessState = MutableStateFlow(WellnessState())
    val wellnessState = _wellnessState.asStateFlow()

    private var journalListener: ListenerRegistration? = null
    private var testListener: ListenerRegistration? = null
    private var customTestListener: ListenerRegistration? = null
    private var notesListener: ListenerRegistration? = null

    init {
        // Observe data changes to re-calculate wellness score
        combine(tests, journals, tasks) { tests, journals, tasks ->
            calculateWellness(tests, journals, tasks)
        }.onEach { 
            _wellnessState.value = it 
        }.launchIn(viewModelScope)
    }

    private fun calculateWellness(
        tests: List<PatientTestResult>,
        journals: List<PatientJournal>,
        tasks: List<DailyTask>
    ): WellnessState {
        if (tests.isEmpty() && journals.isEmpty() && tasks.isEmpty()) {
            return WellnessState(score = 50, message = "Welcome to MindWell", secondaryMessage = "Complete your first assessment to begin.")
        }

        // 1. Normalized Test Scores (Higher score usually means more symptoms in clinical tests)
        val depressionScore = tests.find { it.testId.contains("phq", true) }?.let { (it.totalScore.toFloat() / 27f) * 100 } ?: 0f
        val anxietyScore = tests.find { it.testId.contains("gad", true) }?.let { (it.totalScore.toFloat() / 21f) * 100 } ?: 0f
        val stressScore = tests.find { it.testId.contains("dass", true) }?.let { (it.totalScore.toFloat() / 63f) * 100 } ?: 0f

        // 2. Task Completion Rate (Last 7 days)
        val lastWeek = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.time
        val recentTasks = tasks.filter { it.assignedDate.toDate().after(lastWeek) }
        val taskRate = if (recentTasks.isNotEmpty()) {
            (recentTasks.count { it.status == "approved" || it.status == "completed" }.toFloat() / recentTasks.size.toFloat()) * 100
        } else 100f // Don't penalize if no tasks assigned

        // 3. Journal Activity (Last 7 days) - Target 5 entries/week
        val recentJournals = journals.filter { it.timestamp.toDate().after(lastWeek) }
        val journalScore = (recentJournals.size.coerceAtMost(5).toFloat() / 5f) * 100

        // 4. Formula Calculation
        val tranquilityScore = ((100 - depressionScore) * 0.3f) +
                               ((100 - anxietyScore) * 0.3f) +
                               ((100 - stressScore) * 0.2f) +
                               (taskRate * 0.1f) +
                               (journalScore * 0.1f)
        
        val finalScore = tranquilityScore.coerceIn(0f, 100f).toInt()

        // 5. Dynamic Messaging & Colors
        val (message, color) = when {
            finalScore >= 80 -> "Inner Balance Achieved" to 0xFF81C784 // Green
            finalScore >= 60 -> "Emotional Stability Improving" to 0xFF64B5F6 // Blue
            finalScore >= 40 -> "Mind Needs Gentle Care" to 0xFFFFD54F // Yellow
            finalScore >= 20 -> "Stress Detected – Focus on self-care tasks" to 0xFFFFB74D // Orange
            else -> "Professional Support Recommended" to 0xFFE57373 // Red
        }

        return WellnessState(
            score = finalScore,
            message = message,
            secondaryMessage = if (tasks.none { it.status == "pending" }) "All daily quests are complete." else "Continue your growth journey.",
            improvementText = "${finalScore}% Harmony Baseline",
            statusColor = color
        )
    }

    fun loadPatientData(patientId: String, doctorId: String? = null) {
        val effectiveDoctorId = doctorId ?: auth.currentUser?.uid
        
        journalListener?.remove()
        testListener?.remove()
        customTestListener?.remove()
        notesListener?.remove()

        journalListener = repository.getPatientJournals(patientId).addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            _journals.value = snapshot?.toObjects(PatientJournal::class.java) ?: emptyList()
        }
        
        testListener = repository.getPatientTests(patientId).addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            _standardTests.value = snapshot?.toObjects(PatientTestResult::class.java) ?: emptyList()
        }

        customTestListener = repository.getPatientCustomTests(patientId).addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val mappedResults = snapshot?.documents?.mapNotNull { doc ->
                val submission = doc.toObject(TestSubmission::class.java)
                submission?.let {
                    PatientTestResult(
                        id = doc.id,
                        testId = it.testId,
                        testName = it.testTitle,
                        totalScore = it.totalScore,
                        interpretation = it.riskLevel,
                        reviewed = it.reviewed,
                        timestamp = it.submittedAt,
                        doctorComments = it.doctorComment
                    )
                }
            } ?: emptyList()
            _customTests.value = mappedResults
        }

        if (effectiveDoctorId != null) {
            notesListener = repository.getPatientNotes(patientId, effectiveDoctorId).addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                _notes.value = snapshot?.toObjects(DoctorNote::class.java) ?: emptyList()
            }
        }

        viewModelScope.launch {
            taskRepository.getPatientTasks(patientId)
                .catch { e -> _tasks.value = emptyList() }
                .collect { _tasks.value = it }
        }
    }

    fun markAsReviewed(resultId: String, patientId: String, comments: String = "") {
        viewModelScope.launch {
            try {
                repository.markTestAsReviewed(resultId, comments)
                
                // NOTIFICATION TRIGGER: Notify Patient
                val notification = hashMapOf(
                    "userId" to patientId,
                    "title" to "Assessment Reviewed",
                    "message" to "A clinician has reviewed your recent submission.",
                    "type" to "review",
                    "relatedId" to resultId,
                    "timestamp" to Date(),
                    "read" to false
                )
                db.collection("notifications").add(notification)
                
            } catch (e: Exception) {
                Log.e("PatientDetailVM", "Review update failed: ${e.message}")
            }
        }
    }

    fun addNote(patientId: String, content: String) {
        val doctorId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.saveDoctorNote(patientId, doctorId, content)
        }
    }

    fun deleteNote(noteId: String, patientId: String) {
        viewModelScope.launch {
            repository.deleteDoctorNote(noteId)
        }
    }

    fun submitTask(submission: TaskSubmission) {
        viewModelScope.launch {
            try {
                taskRepository.submitTask(submission.taskId, submission.submissionText, null)
            } catch (e: Exception) {
                Log.e("PatientDetailVM", "Task submission failed: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        journalListener?.remove()
        testListener?.remove()
        customTestListener?.remove()
        notesListener?.remove()
    }
}
