package com.example.mindwelllogin.ui.meditation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class BreathingPhase { INHALE, HOLD, EXHALE, READY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeditationScreen(navController: NavController) {
    var selectedDurationMinutes by remember { mutableStateOf(1f) }
    var isSessionActive by remember { mutableStateOf(false) }
    var isSessionComplete by remember { mutableStateOf(false) }
    var remainingTime by remember { mutableStateOf(0L) }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.radialGradient(
            colors = listOf(ZenGradientEnd, ZenGradientStart),
            radius = 1200f
        )
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Text(
                            "ZEN SPACE", 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                            color = Color.White.copy(alpha = 0.7f)
                        ) 
                    },
                    navigationIcon = { 
                        IconButton(onClick = { navController.popBackStack() }) { 
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Back", tint = Color.White, modifier = Modifier.size(32.dp)) 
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
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                if (isSessionComplete) {
                    CompletionZenMessagePremium {
                        isSessionComplete = false
                        isSessionActive = false
                    }
                } else {
                    BreathingZenAnimationPremium(isSessionActive)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally, 
                    modifier = Modifier.fillMaxWidth().padding(bottom = 60.dp)
                ) {
                    if (isSessionActive) {
                        Text(
                            text = formatZenTime(remainingTime), 
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraLight, letterSpacing = 8.sp), 
                            color = Color.White
                        )
                    } else if (!isSessionComplete) {
                        ZenTimeSelectorPremium(
                            selectedMinutes = selectedDurationMinutes, 
                            onTimeChange = { selectedDurationMinutes = it }
                        )
                    }
                    
                    Spacer(Modifier.height(48.dp))
                    
                    ZenSessionButtonPremium(
                        isSessionActive = isSessionActive, 
                        isComplete = isSessionComplete,
                        onClick = { 
                            if (isSessionComplete) {
                                isSessionComplete = false
                            } else {
                                isSessionActive = !isSessionActive 
                            }
                        }
                    )
                }
            }
        }
    }

    if (isSessionActive) {
        LaunchedEffect(selectedDurationMinutes, isSessionActive) {
            isSessionComplete = false
            remainingTime = (selectedDurationMinutes * 60).toLong()
            while (remainingTime > 0 && isSessionActive) {
                delay(1000)
                remainingTime--
            }
            if (remainingTime <= 0) {
                isSessionActive = false
                isSessionComplete = true
            }
        }
    }
}

@Composable
fun BreathingZenAnimationPremium(isActive: Boolean) {
    var phase by remember { mutableStateOf(BreathingPhase.READY) }

    LaunchedEffect(isActive) {
        if (isActive) {
            while (true) {
                phase = BreathingPhase.INHALE
                delay(4000)
                phase = BreathingPhase.HOLD
                delay(4000)
                phase = BreathingPhase.EXHALE
                delay(4000)
            }
        } else {
            phase = BreathingPhase.READY
        }
    }

    val scale by animateFloatAsState(
        targetValue = when (phase) {
            BreathingPhase.INHALE, BreathingPhase.HOLD -> 1.2f
            BreathingPhase.EXHALE -> 0.7f
            BreathingPhase.READY -> 0.85f
        },
        animationSpec = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
        label = "scale"
    )

    val borderAlpha by animateFloatAsState(
        targetValue = if (isActive) 0.6f else 0.1f,
        animationSpec = tween(1500), label = ""
    )

    Box(modifier = Modifier.size(320.dp), contentAlignment = Alignment.Center) {
        // Outer Rings - Minimal
        repeat(3) { index ->
            val infiniteScale by rememberInfiniteTransition().animateFloat(
                initialValue = 1f, targetValue = 1.3f + (index * 0.15f),
                animationSpec = infiniteRepeatable(tween(4000 + (index * 800), easing = LinearOutSlowInEasing), RepeatMode.Restart), label = ""
            )
            val ringAlpha by rememberInfiniteTransition().animateFloat(
                initialValue = 0.4f, targetValue = 0f,
                animationSpec = infiniteRepeatable(tween(4000 + (index * 800), easing = LinearOutSlowInEasing), RepeatMode.Restart), label = ""
            )
            
            Box(
                Modifier
                    .fillMaxSize()
                    .scale(scale * infiniteScale)
                    .alpha(if(isActive) ringAlpha else borderAlpha / (index + 2))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
            )
        }

        // Core Text - Floating
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = phase,
                transitionSpec = { fadeIn(tween(1200)) togetherWith fadeOut(tween(1200)) }, label = ""
            ) { currentPhase ->
                Text(
                    text = currentPhase.name, 
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = 6.sp
                    ), 
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun ZenTimeSelectorPremium(selectedMinutes: Float, onTimeChange: (Float) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${selectedMinutes.roundToInt()} MINUTES", 
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraLight, letterSpacing = 2.sp),
            color = Color.White
        )
        Spacer(Modifier.height(32.dp))
        Slider(
            value = selectedMinutes,
            onValueChange = onTimeChange,
            valueRange = 1f..15f,
            steps = 14,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = Color.White.copy(alpha = 0.1f),
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("1m", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
            Text("15m", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun ZenSessionButtonPremium(isSessionActive: Boolean, isComplete: Boolean, onClick: () -> Unit) {
    val buttonColor by animateColorAsState(
        if (isSessionActive) MaterialTheme.colorScheme.error.copy(alpha = 0.1f) 
        else MaterialTheme.colorScheme.primary, label = ""
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp),
        shape = RoundedCornerShape(32.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = if(isSessionActive) MaterialTheme.colorScheme.error else Color.White
        )
    ) {
        Text(
            text = if (isComplete) "BEGIN NEW JOURNEY" else if (isSessionActive) "HALT SEQUENCE" else "INITIALIZE ZEN",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold, 
                letterSpacing = 2.sp
            )
        )
    }
}

@Composable
fun CompletionZenMessagePremium(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier.padding(24.dp), 
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.Spa, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(40.dp))
        Text(
            "Serenity Achieved", 
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Your spirit is now aligned with the harmony of the digital cosmos. Take this peace with you.", 
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp), 
            color = Color.White.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

private fun formatZenTime(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}
