package com.example.mindwelllogin.ui.test

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.doctor.TaskSubmission
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.neon_glow
import com.example.mindwelllogin.viewmodel.PatientDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    navController: NavController,
    taskId: String,
    patientId: String,
    viewModel: PatientDetailViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsState()
    val task = tasks.find { it.taskId == taskId }
    val context = LocalContext.current
    var submissionText by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            imageUri = uri
        }
    )

    LaunchedEffect(patientId) {
        viewModel.loadPatientData(patientId)
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        // Ambient background elements
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = 200.dp, y = (-100).dp)
                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f), CircleShape)
                .blur(100.dp)
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "TASK PARAMETERS", 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                            color = Color.White.copy(alpha = 0.7f)
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            if (task != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp)
                ) {
                    Spacer(Modifier.height(32.dp))
                    
                    // Task Header Card
                    Surface(
                        modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(32.dp)),
                        shape = RoundedCornerShape(32.dp),
                        color = Color.White.copy(alpha = 0.03f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(28.dp)) {
                            val (icon, color) = getTaskVisuals(task.taskType)
                            
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                    .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
                            }
                            
                            Spacer(Modifier.height(24.dp))
                            
                            Text(
                                text = task.title, 
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            
                            Spacer(Modifier.height(12.dp))
                            
                            Text(
                                text = task.description, 
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            
                            if (task.status == "revision_required") {
                                Spacer(Modifier.height(20.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Text("Revision Required by Clinician", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(40.dp))

                    Text(
                        "YOUR SUBMISSION", 
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(Modifier.height(24.dp))

                    // Submission Form
                    Surface(
                        modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(28.dp)),
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White.copy(alpha = 0.02f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            if (task.requiredProofType == "TEXT" || task.requiredProofType == "IMAGE") {
                                OutlinedTextField(
                                    value = submissionText,
                                    onValueChange = { submissionText = it },
                                    placeholder = { Text("Record your findings or experience...", color = Color.White.copy(alpha = 0.2f)) },
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedContainerColor = Color.White.copy(alpha = 0.02f),
                                        unfocusedContainerColor = Color.White.copy(alpha = 0.02f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                            }

                            if (task.requiredProofType == "IMAGE") {
                                OutlinedButton(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if(imageUri != null) Color(0xFF4CAF50).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.2f))
                                ) {
                                    Icon(if(imageUri != null) Icons.Rounded.CheckCircle else Icons.Rounded.AddPhotoAlternate, null, tint = if(imageUri != null) Color(0xFF4CAF50) else Color.White)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        if (imageUri != null) "Visual Proof Attached" else "Attach Visual Proof",
                                        color = if(imageUri != null) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                            }

                            Button(
                                onClick = {
                                    val submission = TaskSubmission(
                                        taskId = task.taskId,
                                        patientId = patientId,
                                        submissionText = submissionText,
                                        imageUrl = imageUri?.toString()
                                    )
                                    viewModel.submitTask(submission)
                                    Toast.makeText(context, "Synchronization complete", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                },
                                enabled = task.status == "pending" || task.status == "revision_required",
                                modifier = Modifier.fillMaxWidth().height(60.dp).shadow(16.dp, RoundedCornerShape(16.dp), spotColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    disabledContainerColor = Color.White.copy(alpha = 0.05f)
                                )
                            ) {
                                Text("INITIALIZE TRANSMISSION", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(80.dp))
                }
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text("Task parameters not found in nexus.", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun getTaskVisuals(type: String): Pair<ImageVector, Color> {
    return when(type) {
        "BREATHING" -> Icons.Rounded.Air to Color(0xFFD0BCFF)
        "DRAWING" -> Icons.Rounded.Brush to Color(0xFFEFB8C8)
        "JOURNALING" -> Icons.Rounded.EditNote to Color(0xFFCCC2DC)
        "ACTIVITY" -> Icons.Rounded.DirectionsRun to Color(0xFFFF9800)
        else -> Icons.Rounded.TaskAlt to Color.White
    }
}
