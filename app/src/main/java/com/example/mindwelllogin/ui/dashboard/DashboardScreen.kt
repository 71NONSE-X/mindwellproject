package com.example.mindwelllogin.ui.dashboard

import android.graphics.Color as AndroidColor
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.mindwelllogin.R
import com.example.mindwelllogin.data.model.doctor.DailyTask
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.viewmodel.NotificationViewModel
import com.example.mindwelllogin.viewmodel.PatientDetailViewModel
import com.example.mindwelllogin.viewmodel.ProfileState
import com.example.mindwelllogin.viewmodel.ProfileViewModel
import com.example.mindwelllogin.viewmodel.WellnessState
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed class BottomBarScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomBarScreen("dashboard", "Home", Icons.Rounded.Home)
    object Journal : BottomBarScreen("journal_history", "Journal", Icons.Rounded.Book)
    object Profile : BottomBarScreen("profile", "Profile", Icons.Rounded.Person)
}

@Composable
fun HomeDashboardContent(
    navController: NavController, 
    profileViewModel: ProfileViewModel,
    patientDetailViewModel: PatientDetailViewModel,
    notificationViewModel: NotificationViewModel,
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    val profileState by profileViewModel.profileState.collectAsState()
    val user = (profileState as? ProfileState.Success)?.profile
    val tasks by patientDetailViewModel.tasks.collectAsState()
    val wellnessState by patientDetailViewModel.wellnessState.collectAsState()
    val unreadNotifications by notificationViewModel.unreadCount.collectAsState()
    val greeting = remember { getGreeting() }
    
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            patientDetailViewModel.loadPatientData(userId, null)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("dashboard_lazy_column"),
            contentPadding = PaddingValues(
                top = 60.dp,
                bottom = paddingValues.calculateBottomPadding() + 100.dp,
                start = 28.dp,
                end = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Header Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            greeting, 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                        Text(
                            user?.name ?: "Seeker", 
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { 
                            val doctorId = user?.assignedDoctorId
                            if (!doctorId.isNullOrEmpty()) {
                                navController.navigate("chat/$doctorId/Doctor")
                            } else {
                                // Fallback or warning if no doctor is assigned
                                println("Debug: No doctor assigned for user ${user?.name}")
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, "Chat", tint = MaterialTheme.colorScheme.primary)
                        }
                        
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge { Text(unreadNotifications.toString()) }
                                }
                            }
                        ) {
                            IconButton(onClick = { navController.navigate("notifications") }) {
                                Icon(Icons.Rounded.NotificationsNone, "Notifications", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }

            item { WellnessScoreCardPremium(wellnessState) }

            // Line Graph Section
            item {
                Column {
                    Text(
                        "SERENITY TREND",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(16.dp))
                    SerenityTrendChart(wellnessState)
                }
            }

            // Tasks Section
            val pendingTasks = tasks.filter { it.status == "pending" || it.status == "revision_required" }
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            "DAILY QUESTS",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                            color = Color.White.copy(alpha = 0.4f)
                        )
                        if (pendingTasks.isNotEmpty()) {
                            Text(
                                "View All", 
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { /* TODO */ }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    if (pendingTasks.isNotEmpty()) {
                        PendingTasksSectionPremium(pendingTasks, userId, navController)
                    } else {
                        EmptyTasksState(wellnessState)
                    }
                }
            }

            // Quick Actions
            item {
                Column {
                    Text(
                        "ZEN OPERATIONS",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionPremium(
                            icon = Icons.Rounded.AutoStories,
                            text = "Journal",
                            color = MaterialTheme.colorScheme.primary,
                            onClick = { navController.navigate("journal_history") },
                            testTag = "quick_action_journal"
                        )
                        QuickActionPremium(
                            icon = Icons.Rounded.SelfImprovement,
                            text = "Meditation",
                            color = MaterialTheme.colorScheme.tertiary,
                            onClick = { navController.navigate("meditation") },
                            testTag = "quick_action_meditation"
                        )
                        QuickActionPremium(
                            icon = Icons.AutoMirrored.Rounded.ListAlt,
                            text = "Assessments",
                            color = MaterialTheme.colorScheme.secondary,
                            onClick = { navController.navigate("test_list") },
                            testTag = "quick_action_assessments"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SerenityTrendChart(wellnessState: WellnessState) {
    // In a real app, you would fetch historical scores. 
    // For now, we'll generate a trend based on the current score for visual consistency.
    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.primary
    
    val trendData = remember(wellnessState.score) {
        List(7) { i -> 
            val variation = ((-10..10).random()).toFloat()
            (wellnessState.score.toFloat() + variation).coerceIn(0f, 100f)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            factory = { ctx ->
                LineChart(ctx).apply {
                    description.isEnabled = false
                    setTouchEnabled(false)
                    setDrawGridBackground(false)
                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        textColor = AndroidColor.WHITE
                        setDrawGridLines(false)
                        setDrawAxisLine(false)
                        textSize = 8f
                        granularity = 1f
                        valueFormatter = IndexAxisValueFormatter(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"))
                    }
                    axisLeft.apply {
                        textColor = AndroidColor.WHITE
                        axisMinimum = 0f
                        axisMaximum = 100f
                        setDrawGridLines(true)
                        gridColor = AndroidColor.parseColor("#1AFFFFFF")
                        setDrawAxisLine(false)
                        textSize = 8f
                    }
                    axisRight.isEnabled = false
                    legend.isEnabled = false
                }
            },
            update = { chart ->
                val entries = trendData.mapIndexed { index, score ->
                    Entry(index.toFloat(), score)
                }
                
                val dataSet = LineDataSet(entries, "Serenity").apply {
                    color = primaryColor.toArgb()
                    setCircleColor(primaryColor.toArgb())
                    lineWidth = 2.5f
                    circleRadius = 4f
                    setDrawCircleHole(true)
                    circleHoleColor = AndroidColor.parseColor("#121212")
                    setDrawValues(false)
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    setDrawFilled(true)
                    fillDrawable = ContextCompat.getDrawable(context, R.drawable.background_gradient)
                }
                
                chart.data = LineData(dataSet)
                chart.animateX(1500)
            }
        )
    }
}

@Composable
fun WellnessScoreCardPremium(wellnessState: WellnessState) {
    val animatedScore by animateFloatAsState(
        targetValue = wellnessState.score.toFloat(), 
        animationSpec = tween(2500, easing = FastOutSlowInEasing), 
        label="wellness_score"
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "MIND HARMONY",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Inner Tranquility", 
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = Color(wellnessState.statusColor), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        wellnessState.improvementText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 6.dp,
                    color = Color.White.copy(alpha = 0.05f)
                )
                CircularProgressIndicator(
                    progress = { animatedScore / 100 },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 10.dp,
                    color = Color(wellnessState.statusColor),
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${animatedScore.toInt()}",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                    Text(
                        "ZEN",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = Color(wellnessState.statusColor)
                    )
                }
            }
        }
    }
}

@Composable
fun PendingTasksSectionPremium(tasks: List<DailyTask>, userId: String, navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        tasks.take(3).forEach { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("task_detail/${task.taskId}/$userId") }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (icon, color) = when(task.taskType) {
                    "BREATHING" -> Icons.Rounded.Air to MaterialTheme.colorScheme.primary
                    "DRAWING" -> Icons.Rounded.Brush to MaterialTheme.colorScheme.tertiary
                    "JOURNALING" -> Icons.Rounded.EditNote to MaterialTheme.colorScheme.secondary
                    "ACTIVITY" -> Icons.AutoMirrored.Rounded.DirectionsRun to Color(0xFFFF9800)
                    else -> Icons.Rounded.TaskAlt to Color.White
                }
                
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(color.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(30.dp))
                }
                
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        if (task.status == "revision_required") "REVISION REQUESTED" else task.description, 
                        style = MaterialTheme.typography.bodySmall, 
                        color = if (task.status == "revision_required") MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.5f),
                        maxLines = 1,
                        fontWeight = if (task.status == "revision_required") FontWeight.Bold else FontWeight.Normal
                    )
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(24.dp))
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun QuickActionPremium(icon: ImageVector, text: String, color: Color, onClick: () -> Unit, testTag: String = "") {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1f, label = "click_scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .testTag(testTag)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(Color.White.copy(alpha = 0.04f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = text, tint = color, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EmptyTasksState(wellnessState: WellnessState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.DoneAll, 
            null, 
            tint = Color(wellnessState.statusColor).copy(alpha = 0.4f), 
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            wellnessState.secondaryMessage, 
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), 
            color = Color.White.copy(alpha = 0.6f), 
            textAlign = TextAlign.Center
        )
    }
}

private fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "MORNING SERENITY"
        in 12..16 -> "AFTERNOON CALM"
        else -> "EVENING TRANQUILITY"
    }
}
