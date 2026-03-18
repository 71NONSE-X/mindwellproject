package com.example.mindwelllogin.data.model.doctor

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class DoctorNote(
    @DocumentId val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val note: String = "",
    val timestamp: Timestamp = Timestamp.now()
)
