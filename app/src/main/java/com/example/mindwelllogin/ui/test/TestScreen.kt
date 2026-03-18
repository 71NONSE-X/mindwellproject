package com.example.mindwelllogin.ui.test

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.data.model.test.TestResult
import com.example.mindwelllogin.data.model.test.TestSubmission
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.TestState
import com.example.mindwelllogin.viewmodel.TestViewModel

@Composable
fun TestScreen(navController: NavController, testId: String, testViewModel: TestViewModel = viewModel()) {
    val state by testViewModel.testState.collectAsState()

    LaunchedEffect(testId) {
        testViewModel.startTest(testId)
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                fadeIn(tween(700)) togetherWith fadeOut(tween(700))
            },
            label = "TestState"
        ) { currentState ->
            when (currentState) {
                is TestState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 6.dp)
                    }
                }
                is TestState.TakingTest -> {
                    ZenAssessmentInterfacePremium(
                        title = currentState.test.name,
                        questionText = currentState.question.text,
                        options = currentState.question.options,
                        progress = currentState.progress,
                        onBack = { navController.popBackStack() },
                        onOptionSelected = { testViewModel.answerQuestion(currentState.question.id, it) }
                    )
                }
                is TestState.TakingCustomTest -> {
                    ZenAssessmentInterfacePremium(
                        title = currentState.test.title,
                        questionText = currentState.question.text,
                        options = currentState.question.options.map { it.text },
                        progress = currentState.progress,
                        onBack = { navController.popBackStack() },
                        onOptionSelected = { testViewModel.answerQuestion(currentState.question.id, it) }
                    )
                }
                is TestState.Result -> {
                    ZenResultViewPremium(result = currentState.result, testViewModel = testViewModel, navController = navController)
                }
                is TestState.CustomResult -> {
                    ZenCustomResultViewPremium(submission = currentState.submission, testViewModel = testViewModel, navController = navController)
                }
                is TestState.Error -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(32.dp)) {
                        Text(currentState.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenAssessmentInterfacePremium(
    title: String,
    questionText: String,
    options: List<String>,
    progress: Float,
    onBack: () -> Unit,
    onOptionSelected: (String) -> Unit
) {
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(800), label = "progress")

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        title.uppercase(), 
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 28.dp)
        ) {
            Spacer(Modifier.height(32.dp))
            
            // Progress Indicator
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "PROGRESSION", 
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), 
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "${(progress * 100).toInt()}%", 
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), 
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(60.dp))

            // Question Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Rounded.Psychology, 
                    null, 
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(32.dp))
                Text(
                    text = questionText,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Options
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 48.dp)
            ) {
                options.forEach { option ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                            .clickable { onOptionSelected(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ZenResultViewPremium(result: TestResult, testViewModel: TestViewModel, navController: NavController) {
    var showDoctorList by remember { mutableStateOf(false) }
    var selectedDoctor by remember { mutableStateOf<DoctorProfile?>(null) }
    
    val hasAssignedDoctor by testViewModel.hasAssignedDoctor.collectAsState()
    val assignedDoctor by testViewModel.assignedDoctorProfile.collectAsState()

    if (showDoctorList) {
        ZenDoctorListPremium(
            viewModel = testViewModel,
            onSelect = { 
                selectedDoctor = it
                testViewModel.assignDoctorToPatient(it.id)
                showDoctorList = false 
            }, 
            onDismiss = { showDoctorList = false }
        )
    }

    if (selectedDoctor != null || (hasAssignedDoctor && assignedDoctor != null && result.totalScore.toFloat() / result.maxScore.toFloat() >= 0.8f)) {
        val doctorToShow = selectedDoctor ?: assignedDoctor!!
        ZenDoctorContactDialogPremium(
            doctor = doctorToShow, 
            isPreAssigned = hasAssignedDoctor && selectedDoctor == null,
            onDismiss = {
                selectedDoctor = null
                if (hasAssignedDoctor) {
                    navController.navigate("test_list") {
                        popUpTo("test_list") { inclusive = true }
                    }
                }
            }
        )
    }

    val percentage = (result.totalScore.toFloat() / result.maxScore.toFloat()) * 100
    val isHighRisk = percentage >= 80
    val statusColor = when {
        isHighRisk -> MaterialTheme.colorScheme.error
        percentage >= 50 -> Color(0xFFFFA726)
        else -> Color(0xFF4CAF50)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(statusColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isHighRisk) Icons.Rounded.CrisisAlert else Icons.Rounded.DoneAll,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = statusColor
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = when {
                isHighRisk -> "CLINICAL ATTENTION"
                percentage >= 50 -> "OBSERVATION LEVEL"
                else -> "STATE OF HARMONY"
            },
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .background(statusColor.copy(alpha = 0.15f), CircleShape)
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "SYNERGY SCORE: ${result.totalScore}/${result.maxScore}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp),
                color = statusColor
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = when {
                isHighRisk -> if (hasAssignedDoctor) 
                    "Clinical concern detected. Your assigned clinician, Dr. ${assignedDoctor?.name}, has been notified and will review your results immediately."
                    else "Your responses indicate clinical concern. A verification with a professional is highly recommended to restore your cognitive baseline."
                percentage >= 50 -> "Moderate fluctuations detected in your resonance. We recommend focused grounding exercises to restore sanctuary harmony."
                else -> "Your spirit remains at a stable, tranquil baseline. Continue your journey through the mindfulness sanctuary."
            },
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp),
            color = Color.White.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(60.dp))

        if (isHighRisk) {
            Button(
                onClick = { if (!hasAssignedDoctor) showDoctorList = true else navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = statusColor)
            ) {
                Icon(if (hasAssignedDoctor) Icons.Rounded.Home else Icons.Rounded.MedicalServices, null)
                Spacer(Modifier.width(12.dp))
                Text(
                    if (hasAssignedDoctor) "RETURN TO PORTAL" else "CONSULT PROFESSIONAL", 
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                )
            }
        } else {
            Button(
                onClick = { 
                    if (percentage >= 50) navController.navigate("meditation")
                    else navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    if (percentage >= 50) "REBASE ZEN" else "RETURN TO PORTAL", 
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                )
            }
        }
    }
}

@Composable
fun ZenCustomResultViewPremium(submission: TestSubmission, testViewModel: TestViewModel, navController: NavController) {
    val isHighRisk = submission.riskLevel == "HIGH"
    val themeColor = if (isHighRisk) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
    
    val hasAssignedDoctor by testViewModel.hasAssignedDoctor.collectAsState()
    val assignedDoctor by testViewModel.assignedDoctorProfile.collectAsState()

    if (isHighRisk && hasAssignedDoctor && assignedDoctor != null) {
        ZenDoctorContactDialogPremium(
            doctor = assignedDoctor!!, 
            isPreAssigned = true,
            onDismiss = {
                navController.navigate("test_list") {
                    popUpTo("test_list") { inclusive = true }
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(120.dp).background(themeColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isHighRisk) Icons.Rounded.WarningAmber else Icons.Rounded.Verified,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = themeColor
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = if (isHighRisk) "ATTENTION REQUIRED" else "SYNCHRONIZATION COMPLETE",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = if (isHighRisk)
                if (hasAssignedDoctor) "Clinical concern detected. Your assigned clinician, Dr. ${assignedDoctor?.name}, has been notified and will review these metrics urgently."
                else "High clinical concerns detected. Your assigned clinician has been prioritized for urgent review of these metrics."
            else
                "Assessment successfully preserved. Your clinician will synthesize these behavioral data points in your next scheduled session.",
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp),
            color = Color.White.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(60.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(if (isHighRisk && hasAssignedDoctor) "GO BACK TO TEST SCREEN" else "BACK TO PORTAL", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
        }
    }
}

@Composable
fun ZenDoctorListPremium(viewModel: TestViewModel, onSelect: (DoctorProfile) -> Unit, onDismiss: () -> Unit) {
    val doctors by viewModel.availableDoctors.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "CLINICAL PROFESSIONALS", 
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), 
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.6f)
            ) 
        },
        text = {
            if (doctors.isEmpty()) {
                Text("No verified clinicians currently online within the sanctuary.", color = Color.White.copy(alpha = 0.4f))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                    items(doctors) { doctor ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onSelect(doctor) }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Person, null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text("Dr. ${doctor.name}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(doctor.specialization.uppercase(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = ZenGradientStart
    )
}

@Composable
fun ZenDoctorContactDialogPremium(
    doctor: DoctorProfile, 
    isPreAssigned: Boolean = false,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Verified, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) },
        title = { 
            Text(
                if (isPreAssigned) "CLINICIAN NOTIFIED" else "CLINICIAN ASSIGNED", 
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp), 
                color = Color.White
            ) 
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (isPreAssigned) "Dr. ${doctor.name} has been notified of your high-risk result."
                    else "Clinical connection established with Dr. ${doctor.name}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                Column(Modifier.padding(8.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Phone, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(doctor.phoneNumber, fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp).background(Color.White.copy(alpha = 0.05f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Schedule, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(doctor.availableTime, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss, 
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("UNDERSTOOD", fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = ZenGradientStart
    )
}
