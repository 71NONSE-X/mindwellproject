package com.example.mindwelllogin.ui.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.AuthState

@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("patient") }
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.LoggedInPatient -> {
                navController.navigate("dashboard") { 
                    popUpTo(navController.graph.id) { inclusive = true } 
                }
            }
            is AuthState.LoggedInDoctor -> {
                navController.navigate("doctor_dashboard") { 
                    popUpTo(navController.graph.id) { inclusive = true } 
                }
            }
            is AuthState.PasswordResetSent -> {
                Toast.makeText(context, "Harmony restoration link sent to your email.", Toast.LENGTH_LONG).show()
                authViewModel.resetAuthStateToLoggedOut()
            }
            is AuthState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                authViewModel.resetAuthStateToLoggedOut()
            }
            else -> Unit
        }
    }

    fun validate(): Boolean {
        var isValid = true
        if (email.isBlank()) {
            emailError = "Identity required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Invalid identifier"
            isValid = false
        } else { emailError = null }

        if (password.isBlank()) {
            passwordError = "Passcode required"
            isValid = false
        } else { passwordError = null }
        return isValid
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))
            
            Icon(
                Icons.Rounded.Spa, 
                contentDescription = null, 
                modifier = Modifier.size(80.dp), 
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.height(32.dp))
            
            Text(
                "MINDWELL NEXUS", 
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = 8.sp
                ),
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                "Cognitive Harmony Portal", 
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(64.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoleTabMinimal("SEEKER", selectedRole == "patient", Modifier.weight(1f).testTag("role_seeker")) { selectedRole = "patient" }
                RoleTabMinimal("GUIDE", selectedRole == "doctor", Modifier.weight(1f).testTag("role_guide")) { selectedRole = "doctor" }
            }

            Spacer(Modifier.height(48.dp))

            ZenTextFieldMinimal(
                email,
                { email = it },
                "Sanctuary Identity",
                Icons.Rounded.AlternateEmail,
                isError = emailError != null,
                testTag = "email_field"
            )
            
            Spacer(Modifier.height(24.dp))

            ZenTextFieldMinimal(
                password,
                { password = it },
                "Secure Passcode",
                Icons.Rounded.VpnKey,
                isPassword = true,
                passwordVisible = passwordVisible,
                onPasswordToggle = { passwordVisible = !passwordVisible },
                isError = passwordError != null,
                testTag = "password_field"
            )

            Spacer(Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    "Lost Access?", 
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable { 
                        if (email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            authViewModel.sendPasswordResetEmail(email)
                        } else {
                            Toast.makeText(context, "Enter your sanctuary identity (email) first.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            Spacer(Modifier.height(48.dp))

            Button(
                onClick = { if (validate()) authViewModel.loginUser(email, password, selectedRole) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("login_button"),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "INITIALIZE ACCESS", 
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
            }

            Spacer(Modifier.height(32.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to the sanctuary?", color = Color.White.copy(alpha = 0.4f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { 
                    if (selectedRole == "doctor") navController.navigate("doctor_register")
                    else navController.navigate("register")
                }, modifier = Modifier.testTag("go_to_register")) {
                    Text(
                        "Join Us", 
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            
            Spacer(Modifier.height(40.dp))
        }

        if (authState is AuthState.Loading) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 4.dp)
            }
        }
    }
}

@Composable
fun RoleTabMinimal(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val textColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f), label = "text"
    )
    val indicatorWidth by animateDpAsState(if (isSelected) 40.dp else 0.dp, label = "width")

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            label, 
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 3.sp
            ), 
            color = textColor
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .height(2.dp)
                .width(indicatorWidth)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenTextFieldMinimal(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    isError: Boolean = false,
    testTag: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
            color = Color.White.copy(alpha = 0.3f),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = { Icon(icon, null, tint = if(isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.size(20.dp)) },
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onPasswordToggle) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            null,
                            tint = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            modifier = Modifier.fillMaxWidth().then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = Color.White.copy(alpha = 0.1f),
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}
