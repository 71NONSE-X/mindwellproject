package com.example.mindwelllogin.ui.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.neon_glow
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.AuthState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, authViewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    
    var nameError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    
    var passwordVisible by remember { mutableStateOf(false) }
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.LoggedInPatient -> {
                navController.navigate("dashboard") { 
                    popUpTo(navController.graph.id) { inclusive = true } 
                }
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
        if (name.isBlank()) { nameError = "Name required"; isValid = false } else { nameError = null }
        val ageInt = age.toIntOrNull()
        if (age.isBlank() || ageInt == null || ageInt !in 1..120) { ageError = "Valid age required"; isValid = false } else { ageError = null }
        if (gender.isBlank()) { genderError = "Gender required"; isValid = false } else { genderError = null }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailError = "Valid email required"; isValid = false } else { emailError = null }
        if (password.isBlank() || password.length < 6) { passwordError = "Min 6 characters"; isValid = false } else { passwordError = null }
        return isValid
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientEnd, ZenGradientStart))
    )) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(80.dp))
            
            Text(
                "JOIN THE SANCTUARY", 
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                "Begin your journey to mindfulness", 
                style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 1.sp),
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(48.dp))

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ZenTextFieldPremium(
                    name,
                    { name = it },
                    "Full Name",
                    Icons.Rounded.Person,
                    isError = nameError != null,
                    testTag = "reg_name_field"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ZenTextFieldPremium(
                        age,
                        { age = it },
                        "Age",
                        Icons.Rounded.Cake,
                        isError = ageError != null,
                        modifier = Modifier.weight(0.4f),
                        testTag = "reg_age_field"
                    )
                    ZenGenderDropdownPremium(
                        selectedGender = gender,
                        onGenderSelect = { gender = it },
                        isError = genderError != null,
                        modifier = Modifier.weight(0.6f),
                        testTag = "reg_gender_dropdown"
                    )
                }

                ZenTextFieldPremium(
                    occupation,
                    { occupation = it },
                    "Occupation",
                    Icons.Rounded.WorkOutline,
                    isError = false,
                    testTag = "reg_occ_field"
                )

                ZenTextFieldPremium(
                    email,
                    { email = it },
                    "Email Address",
                    Icons.Rounded.AlternateEmail,
                    isError = emailError != null,
                    testTag = "reg_email_field"
                )

                ZenTextFieldPremium(
                    password,
                    { password = it },
                    "Secure Passcode",
                    Icons.Rounded.VpnKey,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onPasswordToggle = { passwordVisible = !passwordVisible },
                    isError = passwordError != null,
                    testTag = "reg_password_field"
                )
            }

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = { 
                    if (validate()) {
                        authViewModel.registerUser(email, password, name, age.toIntOrNull() ?: 0, gender, occupation)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("reg_submit_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "INITIALIZE ACCOUNT", 
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
            }

            Spacer(Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already registered?", color = Color.White.copy(alpha = 0.4f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { navController.popBackStack() }) {
                    Text(
                        "Sign In", 
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            
            Spacer(Modifier.height(60.dp))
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
fun ZenGenderDropdownPremium(
    selectedGender: String, 
    onGenderSelect: (String) -> Unit, 
    isError: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val genders = listOf("Male", "Female", "Other")

    Column(modifier = modifier) {
        Text(
            "GENDER", 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        ExposedDropdownMenuBox(
            expanded = expanded, 
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedGender,
                onValueChange = {},
                readOnly = true,
                leadingIcon = { Icon(Icons.Rounded.PeopleOutline, null, tint = if(isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                isError = isError,
                modifier = Modifier.fillMaxWidth().menuAnchor().testTag(testTag),
                shape = RoundedCornerShape(20.dp),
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
            ExposedDropdownMenu(
                expanded = expanded, 
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ZenGradientStart).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                genders.forEach { gender ->
                    DropdownMenuItem(
                        text = { Text(gender, color = Color.White) },
                        onClick = {
                            onGenderSelect(gender)
                            expanded = false
                        },
                        modifier = Modifier.testTag("gender_option_$gender")
                    )
                }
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    isError: Boolean = false,
    testTag: String = ""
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
            leadingIcon = { Icon(icon, null, tint = if(isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) },
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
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
            isError = isError,
            modifier = Modifier.fillMaxWidth().testTag(testTag),
            shape = RoundedCornerShape(20.dp),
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
