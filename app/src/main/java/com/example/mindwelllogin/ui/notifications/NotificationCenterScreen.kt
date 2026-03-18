package com.example.mindwelllogin.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.AppNotification
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    navController: NavController,
    viewModel: NotificationViewModel
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "NOTIFICATIONS (${unreadCount})",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (notifications.any { !it.read }) {
                        IconButton(onClick = { viewModel.markAllAsRead() }) {
                            Icon(Icons.Rounded.DoneAll, "Mark all as read", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ZenGradientStart)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd)))
                .padding(padding)
        ) {
            if (notifications.isEmpty()) {
                EmptyNotifications()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onMarkAsRead = { viewModel.markAsRead(notification.id) },
                            onClick = {
                                viewModel.markAsRead(notification.id)
                                // Enhanced Deep link logic
                                when (notification.type) {
                                    "chat" -> {
                                        val name = notification.title.removePrefix("New Message from ")
                                        navController.navigate("chat/${notification.relatedId}/$name")
                                    }
                                    "test" -> navController.navigate("test_list")
                                    "review" -> {
                                        if (notification.title.contains("Pending", ignoreCase = true)) {
                                            // For Doctors: relatedId is patientId
                                            navController.navigate("patient_detail/${notification.relatedId}")
                                        } else {
                                            // For Patients: Navigate to results or list
                                            navController.navigate("test_list")
                                        }
                                    }
                                    "journal" -> navController.navigate("journal_history")
                                    else -> {}
                                }
                            }
                        )
                    }
                    
                    if (notifications.any { it.read }) {
                        item {
                            Spacer(Modifier.height(24.dp))
                            Button(
                                onClick = { viewModel.clearReadNotifications() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.05f),
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, null)
                                Spacer(Modifier.width(12.dp))
                                Text("CLEAR READ HISTORY", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp))
                            }
                            Spacer(Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: AppNotification, 
    onMarkAsRead: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (notification.read) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.08f),
        border = if (notification.read) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        (if (notification.read) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)), 
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Notifications,
                    null,
                    tint = if (notification.read) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    notification.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (notification.read) FontWeight.SemiBold else FontWeight.Black
                    ),
                    color = if (notification.read) Color.White.copy(alpha = 0.6f) else Color.White
                )
                Text(
                    notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (notification.read) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.8f),
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                val time = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(notification.timestamp.toDate())
                Text(
                    time,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.3f)
                )
            }
            
            if (!notification.read) {
                IconButton(onClick = { onMarkAsRead() }) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = "Mark as read",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyNotifications() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.Notifications,
            null,
            modifier = Modifier.size(64.dp),
            tint = Color.White.copy(alpha = 0.1f)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "NO NEW NOTIFICATIONS",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
            color = Color.White.copy(alpha = 0.3f)
        )
    }
}
