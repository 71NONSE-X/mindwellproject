package com.example.mindwelllogin.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.mindwelllogin.MainActivity
import com.example.mindwelllogin.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Prefer notification payload if available
        remoteMessage.notification?.let {
            showNotification(it.title ?: "MindWell", it.body ?: "")
        } ?: run {
            // Fallback to data payload (often used for chat/custom triggers)
            val title = remoteMessage.data["title"] ?: "New MindWell Alert"
            val body = remoteMessage.data["message"] ?: remoteMessage.data["body"] ?: "Check your dashboard for updates."
            showNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        sendTokenToServer(token)
    }

    private fun sendTokenToServer(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        
        // Update token in users or doctors collection to ensure correct routing
        db.collection("users").document(uid).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                db.collection("users").document(uid).update("fcmToken", token)
            } else {
                db.collection("doctors").document(uid).get().addOnSuccessListener { doc2 ->
                    if (doc2.exists()) {
                        db.collection("doctors").document(uid).update("fcmToken", token)
                    }
                }
            }
        }
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "mindwell_notifications"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "MindWell Sanctuary Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Mental health alerts and clinical notifications"
                enableLights(true)
                lightColor = android.graphics.Color.BLUE
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_app_logo) // Using your app logo
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message)) // Expandable preview

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
