package com.example.mindwelllogin.data.model.doctor

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class DailyTask(
    @DocumentId val taskId: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val title: String = "",
    val description: String = "",
    val taskType: String = "BREATHING", // BREATHING, DRAWING, JOURNALING, ACTIVITY, CUSTOM
    val requiredProofType: String = "CHECKBOX", // IMAGE, TEXT, FILE, CHECKBOX
    val assignedDate: Timestamp = Timestamp.now(),
    val dueDate: Timestamp? = null,
    val frequency: String = "ONE_TIME", // ONE_TIME, DAILY
    val status: String = "pending", // pending, submitted, approved, revision_required
    val submissionUrl: String? = null,
    val submissionText: String? = null,
    val submissionTimestamp: Timestamp? = null,
    val doctorFeedback: String? = null
)

data class TaskSubmission(
    val taskId: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val submissionText: String? = null,
    val imageUrl: String? = null,
    val submittedAt: Timestamp = Timestamp.now()
)
