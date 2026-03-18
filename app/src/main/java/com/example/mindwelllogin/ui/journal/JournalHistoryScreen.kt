package com.example.mindwelllogin.ui.journal

import android.graphics.Color as AndroidColor
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.R
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.EnergyPoint
import com.example.mindwelllogin.viewmodel.JournalEntry
import com.example.mindwelllogin.viewmodel.JournalState
import com.example.mindwelllogin.viewmodel.JournalViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalHistoryScreen(navController: NavController, journalViewModel: JournalViewModel = viewModel()) {
    val journalState by journalViewModel.journalState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 for Reflections, 1 for Energy Map
    
    var entryToDelete by remember { mutableStateOf<JournalEntry?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                journalViewModel.fetchJournalEntries()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(ZenGradientStart, ZenGradientEnd))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("journal_entry") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("add_journal_fab")
                ) {
                    Icon(Icons.Rounded.AutoStories, "New Entry", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(modifier = Modifier.padding(horizontal = 28.dp, vertical = 40.dp)) {
                    Text(
                        "REFLECTIONS", 
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Your Sanctuary", 
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    
                    Spacer(Modifier.height(32.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ZenFilterChipPremium("ALL REFLECTIONS", selectedTab == 0, Modifier.weight(1f).testTag("tab_reflections")) { selectedTab = 0 }
                        ZenFilterChipPremium("ENERGY MAP", selectedTab == 1, Modifier.weight(1f).testTag("tab_energy_map")) { selectedTab = 1 }
                    }
                }

                when (val state = journalState) {
                    is JournalState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is JournalState.Success -> {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content"
                        ) { tab ->
                            if (tab == 0) {
                                if (state.entries.isEmpty()) {
                                    EmptyHistoryStatePremium()
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.testTag("journal_list"),
                                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 8.dp)
                                    ) {
                                        items(state.entries, key = { it.id }) { entry ->
                                            ZenJournalCardPremium(
                                                entry = entry, 
                                                onDelete = { entryToDelete = entry }
                                            )
                                            HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 12.dp))
                                        }
                                        item { Spacer(Modifier.height(120.dp)) }
                                    }
                                }
                            } else {
                                EnergyMapContent(state.energyTrend)
                            }
                        }
                    }
                    is JournalState.Error -> {
                        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Connection to sanctuary lost.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        
        if (entryToDelete != null) {
            AlertDialog(
                onDismissRequest = { entryToDelete = null },
                title = { Text("Delete Reflection?") },
                text = { Text("Do you really want to remove this memory from your sanctuary? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            journalViewModel.deleteJournalEntry(entryToDelete!!.id)
                            entryToDelete = null
                        }
                    ) {
                        Text("YES, DELETE", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { entryToDelete = null }) {
                        Text("CANCEL", color = Color.White.copy(alpha = 0.6f))
                    }
                },
                containerColor = ZenGradientEnd,
                shape = RoundedCornerShape(28.dp)
            )
        }
    }
}

@Composable
fun EnergyMapContent(trend: List<EnergyPoint>) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
    ) {
        Text(
            "EMOTIONAL RESONANCE",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
            color = Color.White.copy(alpha = 0.4f)
        )
        Spacer(Modifier.height(24.dp))
        
        if (trend.size < 2) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Continue documenting your spirit to map your energy patterns.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.3f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .testTag("energy_chart"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    factory = { ctx ->
                        LineChart(ctx).apply {
                            description.isEnabled = false
                            setTouchEnabled(true)
                            setDragEnabled(true)
                            setScaleEnabled(false)
                            setPinchZoom(false)
                            setDrawGridBackground(false)
                            
                            xAxis.apply {
                                position = XAxis.XAxisPosition.BOTTOM
                                textColor = AndroidColor.WHITE
                                setDrawGridLines(false)
                                textSize = 10f
                                granularity = 1f
                                valueFormatter = IndexAxisValueFormatter(trend.map { 
                                    SimpleDateFormat("dd MMM", Locale.getDefault()).format(it.date) 
                                })
                            }
                            
                            axisLeft.apply {
                                textColor = AndroidColor.WHITE
                                axisMinimum = 0f
                                axisMaximum = 100f
                                setDrawGridLines(true)
                                gridColor = AndroidColor.parseColor("#1AFFFFFF")
                                textSize = 10f
                            }
                            
                            axisRight.isEnabled = false
                            legend.isEnabled = false
                        }
                    },
                    update = { chart ->
                        val entries = trend.mapIndexed { index, point ->
                            Entry(index.toFloat(), point.score)
                        }
                        
                        val dataSet = LineDataSet(entries, "Energy Level").apply {
                            color = primaryColor.toArgb()
                            setCircleColor(primaryColor.toArgb())
                            lineWidth = 3f
                            circleRadius = 5f
                            setDrawCircleHole(true)
                            circleHoleColor = AndroidColor.BLACK
                            valueTextColor = AndroidColor.WHITE
                            valueTextSize = 0f // Hide values on top of points
                            mode = LineDataSet.Mode.CUBIC_BEZIER
                            setDrawFilled(true)
                            fillDrawable = ContextCompat.getDrawable(context, R.drawable.background_gradient)
                            setDrawHorizontalHighlightIndicator(false)
                            highlightLineWidth = 2f
                            highLightColor = primaryColor.toArgb()
                        }
                        
                        chart.data = LineData(dataSet)
                        chart.invalidate()
                    }
                )
            }
            
            Spacer(Modifier.height(32.dp))
            
            EnergyInsightBox(trend.last().score)
        }
    }
}

@Composable
fun EnergyInsightBox(currentScore: Float) {
    val (title, description) = when {
        currentScore >= 80 -> "HIGH VIBRANCY" to "Your spiritual energy is at a peak. Maintain this flow through mindful presence."
        currentScore >= 60 -> "BALANCED RESONANCE" to "You are in a state of stable equilibrium. A perfect time for creative exploration."
        currentScore >= 40 -> "MILD TURBULENCE" to "Energy levels are fluctuating. Ground yourself with gentle breathing exercises."
        else -> "LOW RESONANCE" to "Your sanctuary requires deep rest. Prioritize silence and restoration today."
    }
    
    Surface(
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.testTag("energy_insight")
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Insights, null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ZenJournalCardPremium(entry: JournalEntry, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val moodColor = getMoodColor(entry.mood)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 12.dp)
            .testTag("journal_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(entry.timestamp),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = Color.White.copy(alpha = 0.4f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    entry.mood.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                    color = Color(moodColor)
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(20.dp))
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        Text(
            entry.content,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f),
            maxLines = if (expanded) Int.MAX_VALUE else 2,
            lineHeight = 24.sp
        )
        
        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(Modifier.height(20.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("AI REFLECTION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(entry.aiSummary, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ZEN GUIDANCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(entry.aiSuggestion, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun getMoodColor(mood: String): Long {
    return when (mood.uppercase()) {
        "HAPPY", "EXCITED" -> 0xFF81C784
        "SAD", "TIRED" -> 0xFF64B5F6
        "STRESSED", "ANXIOUS" -> 0xFFFFB74D
        "NEUTRAL" -> 0xFFE0E0E0
        else -> 0xFFB0BEC5
    }
}

@Composable
fun ZenFilterChipPremium(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val backgroundColor by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.05f), label = "bg")
    val textColor by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.White.copy(alpha = 0.4f), label = "text")

    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = textColor)
        }
    }
}

@Composable
fun EmptyHistoryStatePremium() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.CloudQueue, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(24.dp))
        Text("EMPTY SANCTUARY", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.4f))
        Text("Your journey begins with a single reflection.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.2f))
    }
}
