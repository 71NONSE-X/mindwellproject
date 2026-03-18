package com.example.mindwelllogin.ui.journal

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
import androidx.compose.material.icons.automirrored.rounded.Notes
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.AddEntryState
import com.example.mindwelllogin.viewmodel.JournalViewModel

data class MoodData(val name: String, val icon: ImageVector, val color: Color)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun JournalEntryScreen(navController: NavController, journalViewModel: JournalViewModel = viewModel()) {
    var journalText by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("NEUTRAL") }
    val moods = listOf(
        MoodData("HAPPY", Icons.Rounded.SentimentVerySatisfied, Color(0xFFB2FF59)),
        MoodData("SAD", Icons.Rounded.SentimentVeryDissatisfied, Color(0xFF80D8FF)),
        MoodData("STRESSED", Icons.Rounded.Warning, Color(0xFFFF8A80)),
        MoodData("NEUTRAL", Icons.Rounded.SentimentSatisfied, Color(0xFFCFD8DC))
    )
    val addEntryState by journalViewModel.addEntryState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(addEntryState) {
        when (val state = addEntryState) {
            is AddEntryState.Success -> {
                Toast.makeText(context, "Reflection preserved in sanctuary", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
                journalViewModel.resetAddEntryState()
            }
            is AddEntryState.Error -> {
                Toast.makeText(context, "Sanctuary connection failed: ${state.message}", Toast.LENGTH_LONG).show()
                journalViewModel.resetAddEntryState()
            }
            else -> Unit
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
                            "JOURNAL RECORD", 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                            color = Color.White.copy(alpha = 0.7f)
                        ) 
                    },
                    navigationIcon = { 
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Rounded.ChevronLeft, "Back", tint = Color.White, modifier = Modifier.size(32.dp))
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
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(32.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.HistoryEdu, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            "INNER LOG", 
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Document your spirit", 
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
                
                Spacer(Modifier.height(48.dp))

                Text(
                    "SPIRITUAL RESONANCE", 
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = Color.White.copy(alpha = 0.4f)
                )
                
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    moods.forEach { mood ->
                        ZenMoodItemStylish(
                            data = mood,
                            isSelected = mood.name == selectedMood,
                            onClick = { selectedMood = mood.name }
                        )
                    }
                }

                Spacer(Modifier.height(48.dp))

                Text(
                    "CONSCIOUSNESS FLOW", 
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                    color = Color.White.copy(alpha = 0.4f)
                )
                
                Spacer(Modifier.height(16.dp))

                TextField(
                    value = journalText,
                    onValueChange = { journalText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .testTag("journal_input_field"),
                    placeholder = { 
                        Text(
                            "Pour your heart into the digital sanctuary...", 
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.2f)
                        ) 
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.White.copy(alpha = 0.1f),
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.05f),
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 32.sp)
                )

                Spacer(Modifier.height(48.dp))

                Button(
                    onClick = { journalViewModel.addJournalEntry(journalText, selectedMood) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("save_journal_button"),
                    enabled = journalText.isNotBlank() && addEntryState !is AddEntryState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = Color.White.copy(alpha = 0.05f)
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Notes, null)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "PRESERVE REFLECTION", 
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    )
                }
                
                Spacer(Modifier.height(80.dp))
            }
        }

        if (addEntryState is AddEntryState.Loading) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 4.dp, modifier = Modifier.size(60.dp))
            }
        }
    }
}

@Composable
fun ZenMoodItemStylish(data: MoodData, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isSelected) 1.1f else 1f, label = "scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .testTag("mood_item_${data.name}")
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(
                    if (isSelected) data.color.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                data.icon, 
                null, 
                tint = if(isSelected) data.color else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            data.name, 
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = if(isSelected) Color.White else Color.White.copy(alpha = 0.4f),
            fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
