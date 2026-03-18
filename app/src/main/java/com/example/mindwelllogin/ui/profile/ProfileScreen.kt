package com.example.mindwelllogin.ui.profile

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.data.model.UserProfile
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.ui.theme.neon_glow
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.ProfileState
import com.example.mindwelllogin.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, profileViewModel: ProfileViewModel, authViewModel: AuthViewModel) {
    val profileState by profileViewModel.profileState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        when (val state = profileState) {
            is ProfileState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is ProfileState.Success -> ProfileContentPremium(navController, profileViewModel, authViewModel, state.profile)
            is ProfileState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sanctuary identity lost.", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContentPremium(navController: NavController, profileViewModel: ProfileViewModel, authViewModel: AuthViewModel, userProfile: UserProfile) {
    var name by remember { mutableStateOf(userProfile.name) }
    var age by remember { mutableStateOf(userProfile.age.toString()) }
    var gender by remember { mutableStateOf(userProfile.gender) }
    var occupation by remember { mutableStateOf(userProfile.occupation) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(80.dp))
        
        // Clean Avatar
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        Icons.Rounded.AccountCircle, 
                        null, 
                        modifier = Modifier.size(120.dp), 
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }
            }
            
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-8).dp, y = (-8).dp)
                    .clickable { /* TODO: Edit */ },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Text(
            userProfile.name, 
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold), 
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            userProfile.email.uppercase(), 
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp), 
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(48.dp))

        // Simplified Profile Form
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(
                "IDENTITY PARAMETERS", 
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                color = Color.White.copy(alpha = 0.4f)
            )

            ZenProfileFieldPremium(name, { name = it }, "Full Name", Icons.Rounded.Person)
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ZenProfileFieldPremium(age, { age = it }, "Age", Icons.Rounded.Cake, modifier = Modifier.weight(1f))
                ZenGenderDropdownPremium(gender, { gender = it }, modifier = Modifier.weight(1.8f))
            }
            
            ZenProfileFieldPremium(occupation, { occupation = it }, "Designation", Icons.Rounded.WorkOutline)
        }

        Spacer(Modifier.height(40.dp))
        
        Button(
            onClick = { 
                profileViewModel.updateUserProfile(UserProfile(name, userProfile.email, age.toIntOrNull() ?: 0, gender, occupation, userProfile.role)) 
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                "UPDATE SANCTUARY IDENTITY", 
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            )
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = { 
                authViewModel.logout()
                navController.navigate("login") { popUpTo(0) { inclusive = true } }
            },
            modifier = Modifier.fillMaxWidth().height(60.dp).testTag("logout_button"),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        ) {
            Text("TERMINATE SESSION", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.sp))
        }
        
        Spacer(Modifier.height(120.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenProfileFieldPremium(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(24.dp)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenGenderDropdownPremium(selectedGender: String, onGenderSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val genders = listOf("Male", "Female", "Other")

    Column(modifier = modifier) {
        Text(
            "GENDER", 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = selectedGender,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                maxLines = 1,
                leadingIcon = { Icon(Icons.Rounded.PeopleOutline, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(24.dp)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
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
                    DropdownMenuItem(text = { Text(gender, color = Color.White) }, onClick = { onGenderSelect(gender); expanded = false })
                }
            }
        }
    }
}
