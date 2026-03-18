package com.example.mindwelllogin.ui.doctor

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.test.CustomOption
import com.example.mindwelllogin.data.model.test.CustomQuestion
import com.example.mindwelllogin.data.model.test.CustomTest
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.CustomTestState
import com.example.mindwelllogin.viewmodel.CustomTestViewModel
import com.example.mindwelllogin.viewmodel.DoctorViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCustomTestScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    doctorViewModel: DoctorViewModel = viewModel(),
    customTestViewModel: CustomTestViewModel = viewModel()
) {
    val doctorProfile by doctorViewModel.doctorProfile.collectAsState()
    val patients by doctorViewModel.patients.collectAsState()
    val uiState by customTestViewModel.uiState.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPatientId by remember { mutableStateOf("") }
    
    var questions by remember { mutableStateOf(listOf<CustomQuestion>()) }
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState) {
        if (uiState is CustomTestState.Success) {
            customTestViewModel.resetState()
            navController.popBackStack()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "ASSESSMENT BUILDER", 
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 28.dp)
            ) {
                Spacer(Modifier.height(32.dp))
                
                Text(
                    "CONSTRUCT FRAMEWORK", 
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Diagnostic Design", 
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold), 
                    color = Color.White
                )

                Spacer(Modifier.height(40.dp))

                // Clinical Context Section
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionLabelPremiumMinimal(text = "CLINICAL CONTEXT", icon = Icons.Rounded.Description)
                    Spacer(Modifier.height(24.dp))
                    ZenBuildFieldMinimal(value = title, onValueChange = { title = it }, label = "Assessment Title", icon = Icons.Rounded.Title)
                    Spacer(Modifier.height(24.dp))
                    ZenBuildFieldMinimal(value = description, onValueChange = { description = it }, label = "Purpose & Guidelines", icon = Icons.AutoMirrored.Rounded.Notes)
                }

                Spacer(Modifier.height(48.dp))

                // Patient Assignment Section
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionLabelPremiumMinimal(text = "PATIENT ASSIGNMENT", icon = Icons.Rounded.AssignmentInd)
                    Spacer(Modifier.height(24.dp))
                    
                    var expanded by remember { mutableStateOf(false) }
                    val selectedPatient = patients.find { it.id == selectedPatientId }
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = selectedPatient?.name ?: "Select Target Patient",
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Rounded.PersonSearch, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded, 
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(ZenGradientStart).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        ) {
                            patients.forEach { patient ->
                                DropdownMenuItem(
                                    text = { Text(patient.name, color = Color.White) },
                                    onClick = {
                                        selectedPatientId = patient.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(48.dp))

                // Questions Section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ASSESSMENT ITEMS", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .clickable { 
                                questions = questions + CustomQuestion(
                                    id = UUID.randomUUID().toString(), 
                                    text = "", 
                                    options = listOf(CustomOption("Normal", 0))
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ADD ITEM", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                
                if (questions.isEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No items added to the framework.", color = Color.White.copy(alpha = 0.2f), style = MaterialTheme.typography.bodyLarge)
                    }
                }

                questions.forEachIndexed { qIndex, question ->
                    key(question.id) {
                        QuestionItemCardMinimal(
                            index = qIndex,
                            question = question,
                            onUpdate = { updated ->
                                val newList = questions.toMutableList()
                                newList[qIndex] = updated
                                questions = newList
                            },
                            onRemove = {
                                questions = questions.toMutableList().apply { removeAt(qIndex) }
                            }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 16.dp))
                    }
                }
                
                Spacer(Modifier.height(40.dp))
                
                Button(
                    onClick = {
                        val test = CustomTest(
                            doctorId = authViewModel.authState.value.let { if(it is com.example.mindwelllogin.viewmodel.AuthState.LoggedInDoctor) doctorProfile?.id ?: "" else "" },
                            assignedPatientId = selectedPatientId,
                            title = title,
                            description = description,
                            questions = questions,
                            scoringThreshold = 0 
                        )
                        customTestViewModel.createTest(test)
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    enabled = title.isNotBlank() && selectedPatientId.isNotBlank() && questions.isNotEmpty() && uiState !is CustomTestState.Loading,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (uiState is CustomTestState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.Send, null)
                            Spacer(Modifier.width(12.dp))
                            Text("FINALIZE & DEPLOY", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
                        }
                    }
                }
                
                if (uiState is CustomTestState.Error) {
                    Spacer(Modifier.height(12.dp))
                    Text((uiState as CustomTestState.Error).message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                
                Spacer(Modifier.height(100.dp)) 
            }
        }
    }
}

@Composable
fun SectionLabelPremiumMinimal(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenBuildFieldMinimal(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = Color.White.copy(alpha = 0.3f),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(24.dp)) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = Color.White.copy(alpha = 0.1f),
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@Composable
fun QuestionItemCardMinimal(
    index: Int,
    question: CustomQuestion,
    onUpdate: (CustomQuestion) -> Unit,
    onRemove: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("${index + 1}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(16.dp))
            ZenBuildFieldMinimal(
                value = question.text,
                onValueChange = { onUpdate(question.copy(text = it)) },
                label = "Clinical Question",
                icon = Icons.Rounded.Quiz
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Text("SCORING PARAMETERS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.4f), modifier = Modifier.padding(start = 56.dp))
        Spacer(Modifier.height(12.dp))
        
        Column(modifier = Modifier.padding(start = 56.dp)) {
            question.options.forEachIndexed { oIndex, option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically, 
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    TextField(
                        value = option.text,
                        onValueChange = { newText ->
                            val newOptions = question.options.toMutableList()
                            newOptions[oIndex] = option.copy(text = newText)
                            onUpdate(question.copy(options = newOptions))
                        },
                        placeholder = { Text("Response Label", color = Color.White.copy(alpha = 0.2f)) },
                        modifier = Modifier.weight(2f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            unfocusedIndicatorColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(Modifier.width(12.dp))
                    TextField(
                        value = option.score?.toString() ?: "",
                        onValueChange = { newScore ->
                            val newOptions = question.options.toMutableList()
                            newOptions[oIndex] = option.copy(score = newScore.toIntOrNull())
                            onUpdate(question.copy(options = newOptions))
                        },
                        placeholder = { Text("Pts", color = Color.White.copy(alpha = 0.2f)) },
                        modifier = Modifier.width(72.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            unfocusedIndicatorColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (question.options.size > 1) {
                        IconButton(onClick = {
                            val newOptions = question.options.toMutableList().apply { removeAt(oIndex) }
                            onUpdate(question.copy(options = newOptions))
                        }) {
                            Icon(Icons.Rounded.RemoveCircleOutline, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                        }
                    } else {
                        Spacer(Modifier.width(48.dp))
                    }
                }
            }
            
            TextButton(
                onClick = { 
                    onUpdate(question.copy(options = question.options + CustomOption("", 0)))
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(Icons.Rounded.AddCircleOutline, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text("ADD RESPONSE OPTION", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
