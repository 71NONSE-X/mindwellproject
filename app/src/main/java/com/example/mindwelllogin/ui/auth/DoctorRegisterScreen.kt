package com.example.mindwelllogin.ui.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.doctor.DoctorProfile
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.AuthState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorRegisterScreen(navController: NavController, authViewModel: AuthViewModel) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var yearsOfPractice by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    
    var isVerified by remember { mutableStateOf<Boolean?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    
    val authState by authViewModel.authState.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(authState) {
        if (authState is AuthState.LoggedInDoctor) {
            navController.navigate("doctor_dashboard") {
                popUpTo("login") { inclusive = true }
            }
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
                            "CLINICAL ONBOARDING", 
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
                    .padding(horizontal = 32.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(40.dp))
                
                Text(
                    "VERIFY CREDENTIALS", 
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Join the professional mental health nexus", 
                    style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 1.sp),
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(48.dp))

                // Verification Section
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        "STEP 1: IDENTITY VALIDATION", 
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), 
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(24.dp))
                    
                    ZenTextFieldPremium(
                        value = regNo,
                        onValueChange = { 
                            regNo = it
                            isVerified = null 
                        },
                        label = "Medical Registration No.",
                        icon = Icons.Rounded.VerifiedUser,
                        trailingIcon = {
                            if (isVerifying) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                            } else if (isVerified == true) {
                                Icon(Icons.Rounded.CheckCircle, "Verified", tint = Color(0xFF4CAF50))
                            } else if (isVerified == false) {
                                Icon(Icons.Rounded.Error, "Failed", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    )
                    
                    Spacer(Modifier.height(32.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                isVerifying = true
                                val result = authViewModel.verifyDoctorRegistration(regNo)
                                isVerified = result != null && (result.verified)
                                if (isVerified == true && result != null) {
                                    name = result.name
                                    qualification = result.qualification
                                    specialization = result.specialization
                                }
                                isVerifying = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = regNo.isNotBlank() && !isVerifying,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text("VALIDATE REGISTRATION", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
                    }
                }

                Spacer(Modifier.height(40.dp))

                // Profile Information (Enabled only after verification)
                AnimatedVisibility(
                    visible = isVerified == true,
                    enter = expandVertically(animationSpec = tween(600)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            "STEP 2: FINALIZATION", 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), 
                            color = MaterialTheme.colorScheme.primary
                        )

                        ZenTextFieldPremium(value = name, onValueChange = { name = it }, label = "Full Name", icon = Icons.Rounded.Badge)
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            ZenTextFieldPremium(value = age, onValueChange = { age = it }, label = "Age", icon = Icons.Rounded.Cake, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            ZenTextFieldPremium(value = yearsOfPractice, onValueChange = { yearsOfPractice = it }, label = "Exp.", icon = Icons.Rounded.History, modifier = Modifier.weight(0.8f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        }
                        
                        ZenTextFieldPremium(value = qualification, onValueChange = { qualification = it }, label = "Qualification", icon = Icons.Rounded.School)
                        ZenTextFieldPremium(value = specialization, onValueChange = { specialization = it }, label = "Specialization", icon = Icons.Rounded.Psychology)
                        ZenTextFieldPremium(value = email, onValueChange = { email = it }, label = "Professional Email", icon = Icons.Rounded.AlternateEmail, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                        
                        ZenTextFieldPremium(
                            value = password,
                            onValueChange = { password = it },
                            label = "Portal Passcode",
                            icon = Icons.Rounded.VpnKey,
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onPasswordToggle = { passwordVisible = !passwordVisible }
                        )
                        
                        Spacer(Modifier.height(20.dp))
                        
                        Button(
                            onClick = {
                                val profile = DoctorProfile(
                                    name = name,
                                    age = age.toIntOrNull() ?: 0,
                                    qualification = qualification,
                                    specialization = specialization,
                                    yearsOfPractice = yearsOfPractice.toIntOrNull() ?: 0,
                                    email = email,
                                    registrationNo = regNo
                                )
                                authViewModel.registerDoctor(profile, password)
                            },
                            modifier = Modifier.fillMaxWidth().height(64.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("INITIALIZE CLINICAL ACCESS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
                        }
                    }
                }

                if (isVerified == false) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Validation failed. Credentials not found in central registry.", 
                            color = MaterialTheme.colorScheme.error, 
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
                
                Spacer(Modifier.height(80.dp))
            }
        }
        
        if (authState is AuthState.Loading) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).blur(15.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 6.dp, modifier = Modifier.size(60.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenTextFieldPremium(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)) },
            readOnly = readOnly,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = trailingIcon ?: if (isPassword) {
                {
                    IconButton(onClick = onPasswordToggle) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            null,
                            tint = Color.White.copy(alpha = 0.3f)
                        )
                    }
                }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}
