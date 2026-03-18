package com.example.mindwelllogin.ui.doctor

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.data.model.doctor.Patient
import com.example.mindwelllogin.ui.auth.ZenTextFieldPremium
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.DoctorViewModel
import com.example.mindwelllogin.viewmodel.NotificationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: DoctorViewModel = viewModel(),
    notificationViewModel: NotificationViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val profile by viewModel.doctorProfile.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = Color.Black.copy(alpha = 0.2f),
                    tonalElevation = 0.dp
                ) {
                    val items = listOf(
                        Triple("Monitor", Icons.Rounded.Dashboard, 0),
                        Triple("Seekers", Icons.Rounded.Group, 1),
                        Triple("Center", Icons.Rounded.Person, 2)
                    )
                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icon, null) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.White.copy(alpha = 0.4f),
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "tab"
                ) { tab ->
                    when (tab) {
                        0 -> DoctorHomeContent(navController, viewModel, notificationViewModel)
                        1 -> PatientListContent(navController, viewModel)
                        2 -> DoctorProfileContent(authViewModel, viewModel, profile)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorHomeContent(
    navController: NavController, 
    viewModel: DoctorViewModel,
    notificationViewModel: NotificationViewModel
) {
    val patients by viewModel.patients.collectAsState()
    val highRiskCount by viewModel.highRiskPatientsCount.collectAsState()
    val pendingCount by viewModel.pendingReviewsCount.collectAsState()
    val unreadNotifications by notificationViewModel.unreadCount.collectAsState()
    val profile by viewModel.doctorProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(28.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "CLINICAL OVERSIGHT", 
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (profile?.name != null) "Dr. ${profile?.name}" else "SYSTEM PULSE",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                
                BadgedBox(
                    badge = {
                        if (unreadNotifications > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ) {
                                Text(unreadNotifications.toString())
                            }
                        }
                    }
                ) {
                    IconButton(
                        onClick = { navController.navigate("notifications") },
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Notifications, null, tint = Color.White)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                GlassStatCardPremium(
                    label = "ACTIVE CASES", 
                    value = patients.size.toString(),
                    icon = Icons.Rounded.Analytics,
                    modifier = Modifier.weight(1f)
                )
                GlassStatCardPremium(
                    label = "CRITICAL FLAGGED", 
                    value = highRiskCount.toString(), 
                    icon = Icons.Rounded.WarningAmber,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f), 
                    isAlert = highRiskCount > 0
                )
            }
        }

        item {
            GlassStatCardPremium(
                label = "PENDING VALIDATIONS", 
                value = pendingCount.toString(), 
                icon = Icons.Rounded.Rule,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.fillMaxWidth(), 
                isAlert = pendingCount > 0
            )
        }

        item {
            Text(
                "QUICK OPERATIONS", 
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), 
                color = Color.White.copy(alpha = 0.4f)
            )
        }

        item {
            OperationCardPremium(
                label = "New Assessment", 
                icon = Icons.Rounded.LibraryAdd, 
                modifier = Modifier.fillMaxWidth(), 
                onClick = { navController.navigate("create_test") }
            )
        }
    }
}

@Composable
fun GlassStatCardPremium(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, isAlert: Boolean = false) {
    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier.size(48.dp).background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, modifier = Modifier.size(24.dp), tint = color)
        }
        Spacer(Modifier.height(16.dp))
        Text(value, style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black), color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.5f))
    }
}

@Composable
fun OperationCardPremium(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .height(80.dp)
            .clickable { onClick() }
            .padding(horizontal = 8.dp), 
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
fun PatientListContent(navController: NavController, viewModel: DoctorViewModel) {
    val patients by viewModel.patients.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val filteredPatients = patients.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.padding(horizontal = 28.dp, vertical = 40.dp)) {
        Text(
            "DIRECTORY", 
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Active Seekers", 
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White
        )
        Spacer(Modifier.height(32.dp))
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by name...", color = Color.White.copy(alpha = 0.3f)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = Color.White
            )
        )
        
        Spacer(Modifier.height(32.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredPatients) { patient ->
                PatientGlassItemPremium(patient) {
                    navController.navigate("patient_detail/${patient.id}")
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 8.dp))
            }
            item { Spacer(Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun PatientGlassItemPremium(patient: Patient, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp), 
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isHighRisk = patient.riskLevel == "High"
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    (if(isHighRisk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary).copy(alpha = 0.1f), 
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                patient.name.take(1).uppercase(), 
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if(isHighRisk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(patient.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if(isHighRisk) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
                Box(modifier = Modifier.size(10.dp).background(statusColor, CircleShape))
                Spacer(Modifier.width(10.dp))
                Text(patient.riskLevel.uppercase(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.5f))
            }
        }
        Icon(Icons.Rounded.ChevronRight, null, modifier = Modifier.size(24.dp), tint = Color.White.copy(alpha = 0.2f))
    }
}

@Composable
fun DoctorProfileContent(authViewModel: AuthViewModel, doctorViewModel: DoctorViewModel, profile: DoctorProfile?) {
    var isEditing by remember { mutableStateOf(false) }
    
    // Edit fields
    var editName by remember { mutableStateOf(profile?.name ?: "") }
    var editQualification by remember { mutableStateOf(profile?.qualification ?: "") }
    var editSpecialization by remember { mutableStateOf(profile?.specialization ?: "") }
    var editExperience by remember { mutableStateOf(profile?.yearsOfPractice?.toString() ?: "0") }

    LaunchedEffect(profile) {
        if (!isEditing) {
            editName = profile?.name ?: ""
            editQualification = profile?.qualification ?: ""
            editSpecialization = profile?.specialization ?: ""
            editExperience = profile?.yearsOfPractice?.toString() ?: "0"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 40.dp).verticalScroll(rememberScrollState()), 
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Color.White.copy(alpha = 0.03f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.AccountCircle, null, modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
        }
        Spacer(Modifier.height(24.dp))
        
        if (isEditing) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ZenTextFieldPremium(value = editName, onValueChange = { editName = it }, label = "Full Name", icon = Icons.Rounded.Badge)
                ZenTextFieldPremium(value = editQualification, onValueChange = { editQualification = it }, label = "Qualification", icon = Icons.Rounded.School)
                ZenTextFieldPremium(value = editSpecialization, onValueChange = { editSpecialization = it }, label = "Specialization", icon = Icons.Rounded.Psychology)
                ZenTextFieldPremium(value = editExperience, onValueChange = { editExperience = it }, label = "Years of Practice", icon = Icons.Rounded.History)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = { isEditing = false },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("CANCEL")
                    }
                    Button(
                        onClick = {
                            doctorViewModel.updateProfile(
                                name = editName,
                                qualification = editQualification,
                                specialization = editSpecialization,
                                experience = editExperience.toIntOrNull() ?: 0
                            )
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("SAVE CHANGES")
                    }
                }
            }
        } else {
            Text("Dr. ${profile?.name ?: "Clinician"}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
            Text(profile?.specialization?.uppercase() ?: "PSYCHIATRIST", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.primary)
            
            Spacer(Modifier.height(32.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                ZenInfoRowPremium("Medical License ID", profile?.registrationNo ?: "---", Icons.Rounded.Tag)
                ZenInfoRowPremium("Clinical Credentials", profile?.qualification ?: "---", Icons.Rounded.School)
                ZenInfoRowPremium("Official Email", profile?.email ?: "---", Icons.Rounded.Mail)
                ZenInfoRowPremium("Years of Practice", "${profile?.yearsOfPractice ?: 0} Years", Icons.Rounded.History)
            }
            
            Spacer(Modifier.height(32.dp))
            
            Button(
                onClick = { isEditing = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.Edit, null)
                Spacer(Modifier.width(12.dp))
                Text("UPDATE CREDENTIALS", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
        
        Spacer(Modifier.height(40.dp))
        
        Button(
            onClick = { authViewModel.logout() }, 
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(Icons.Rounded.Logout, null)
            Spacer(Modifier.width(16.dp))
            Text("TERMINATE CLINICAL SESSION", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp))
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun ZenInfoRowPremium(label: String, value: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.4f))
            Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
        }
    }
}
