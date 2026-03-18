package com.example.mindwelllogin.ui.doctor

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.doctor.DoctorNote
import com.example.mindwelllogin.data.model.doctor.PatientJournal
import com.example.mindwelllogin.data.model.doctor.PatientTestResult
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.NotificationViewModel
import com.example.mindwelllogin.viewmodel.PatientDetailViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScreen(
    navController: NavController,
    patientId: String,
    viewModel: PatientDetailViewModel = viewModel(),
    notificationViewModel: NotificationViewModel
) {
    val journals by viewModel.journals.collectAsState()
    val tests by viewModel.tests.collectAsState(initial = emptyList())
    val notes by viewModel.notes.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(patientId) {
        viewModel.loadPatientData(patientId)
        // Mark review-related notifications for this patient as read
        notificationViewModel.markNotificationsAsRead("review", patientId)
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("CLINICAL DOSSIER", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), color = Color.White.copy(alpha = 0.6f))
                            Text("ID: ${patientId.take(8).uppercase()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { 
                            navController.navigate("chat/$patientId/Patient") 
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, "Chat", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    edgePadding = 12.dp,
                    divider = {},
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            Box(
                                Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTab])
                                    .height(4.dp)
                                    .padding(horizontal = 20.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                ) {
                    val tabs = listOf("JOURNALS", "ASSESSMENTS", "NOTES", "ANALYSIS")
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { 
                                Text(
                                    title, 
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if(selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                        letterSpacing = 1.sp
                                    ),
                                    color = if(selectedTab == index) Color.White else Color.White.copy(alpha = 0.3f)
                                ) 
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Crossfade(
                    targetState = selectedTab, 
                    animationSpec = tween(700, easing = FastOutSlowInEasing), 
                    label = "tab"
                ) { tab ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (tab) {
                            0 -> JournalHistoryTabPremium(journals)
                            1 -> TestHistoryTabPremium(tests) { resultId -> viewModel.markAsReviewed(resultId, patientId) }
                            2 -> ClinicalNotesTabPremium(notes, patientId, viewModel)
                            3 -> ClinicalAnalysisTabPremium(journals, tests)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JournalHistoryTabPremium(journals: List<PatientJournal>) {
    if (journals.isEmpty()) {
        EmptyStateViewPremium("No documented reflections found.", Icons.Rounded.HistoryEdu)
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(journals) { journal ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(), 
                        horizontalArrangement = Arrangement.SpaceBetween, 
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(journal.timestamp.toDate()).uppercase(), 
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), 
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        SentimentBadgePremium(journal.mood)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        journal.content, 
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 24.dp))
                }
            }
            item { Spacer(Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun TestHistoryTabPremium(tests: List<PatientTestResult>, onReview: (String) -> Unit) {
    if (tests.isEmpty()) {
        EmptyStateViewPremium("No clinical assessments available.", Icons.AutoMirrored.Rounded.Assignment)
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp)
        ) {
            items(tests) { test ->
                AssessmentItemPremiumFixed(test, onReview)
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 16.dp))
            }
            item { Spacer(Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun AssessmentItemPremiumFixed(test: PatientTestResult, onReview: (String) -> Unit) {
    val isPending = !test.reviewed
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Title and Status Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = test.testName.ifEmpty { "Psychometric Assessment" }.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                    color = Color.White
                )
                Text(
                    text = SimpleDateFormat("MMMM dd, HH:mm", Locale.getDefault()).format(test.timestamp.toDate()).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color.White.copy(alpha = 0.3f)
                )
            }
            
            if (isPending) {
                Surface(
                    color = Color(0xFF42353B), 
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "ACTION REQUIRED",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = Color(0xFFE57373)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, Color(0xFF4CAF50).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        
        Spacer(Modifier.height(20.dp))
        
        // Score row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "SCORE: ${test.totalScore}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (test.interpretation.isNotEmpty()) {
                Spacer(Modifier.width(20.dp))
                Text(
                    text = test.interpretation,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        // Validation Button
        if (isPending) {
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = { onReview(test.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4A3B75)
                )
            ) {
                Icon(Icons.AutoMirrored.Rounded.Rule, null, modifier = Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.width(12.dp))
                Text(
                    "VALIDATE ASSESSMENT",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        } else if (test.doctorComments.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    "CLINICAL NOTE: ${test.doctorComments}", 
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), 
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun ClinicalNotesTabPremium(notes: List<DoctorNote>, patientId: String, viewModel: PatientDetailViewModel) {
    var noteContent by remember { mutableStateOf("") }
    val selectedNote = remember { mutableStateOf<DoctorNote?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.HistoryEdu, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Text("NEW OBSERVATION", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        placeholder = { Text("Document clinical shifts, behavioral mapping, or diagnostic pivots...", color = Color.White.copy(alpha = 0.2f)) },
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (noteContent.isNotBlank()) {
                                viewModel.addNote(patientId, noteContent)
                                noteContent = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        enabled = noteContent.isNotBlank()
                    ) {
                        Icon(Icons.Rounded.Save, null)
                        Spacer(Modifier.width(12.dp))
                        Text("PRESERVE TO CHRONOLOGY", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
                    }
                }
            }

            items(notes) { note ->
                Column(modifier = Modifier.fillMaxWidth().clickable { selectedNote.value = note }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(), 
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(note.timestamp.toDate()).uppercase(), 
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), 
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { viewModel.deleteNote(note.id, patientId) }) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        note.note, 
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 3
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 16.dp))
                }
            }
            item { Spacer(Modifier.height(100.dp)) }
        }

        if (selectedNote.value != null) {
            Dialog(
                onDismissRequest = { selectedNote.value = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ZenGradientStart.copy(alpha = 0.95f)
                ) {
                    Column(modifier = Modifier.padding(28.dp).verticalScroll(rememberScrollState())) {
                        IconButton(onClick = { selectedNote.value = null }, modifier = Modifier.align(Alignment.End)) {
                            Icon(Icons.Rounded.Close, null, tint = Color.White)
                        }
                        Spacer(Modifier.height(40.dp))
                        Text(
                            SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(selectedNote.value!!.timestamp.toDate()).uppercase(), 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), 
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(32.dp))
                        Text(
                            selectedNote.value!!.note,
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 42.sp, fontWeight = FontWeight.Light),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClinicalAnalysisTabPremium(journals: List<PatientJournal>, tests: List<PatientTestResult>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        AnalysisCardPremium("MOOD OSCILLATION", "Stable Baseline", Icons.Rounded.WaterfallChart)
        AnalysisCardPremium("COGNITIVE LOAD", "Moderate Activity", Icons.Rounded.BarChart)
        AnalysisCardPremium("SYSTEM RESONANCE", "High Recovery", Icons.Rounded.DonutLarge)
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
fun AnalysisCardPremium(title: String, value: String, icon: ImageVector) {
    Surface(
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), color = Color.White.copy(alpha = 0.4f))
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    }
}

@Composable
fun SentimentBadgePremium(mood: String) {
    val (color, label) = when (mood.lowercase()) {
        "happy", "great" -> Color(0xFF81C784) to "SYNERGIC"
        "sad", "low" -> Color(0xFFE57373) to "LOW RESONANCE"
        else -> MaterialTheme.colorScheme.primary to "NEUTRAL"
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Text(
            label, 
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
fun EmptyStateViewPremium(message: String, icon: ImageVector) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, modifier = Modifier.size(64.dp), tint = Color.White.copy(alpha = 0.1f))
        Spacer(Modifier.height(24.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.3f))
    }
}
