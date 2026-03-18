package com.example.mindwelllogin.ui.test

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.TestViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestListScreen(navController: NavController, testViewModel: TestViewModel = viewModel()) {
    val tests by testViewModel.allTests.collectAsState()
    val customTests by testViewModel.assignedCustomTests.collectAsState()
    val isFetching by testViewModel.isFetchingTests.collectAsState()

    LaunchedEffect(Unit) {
        testViewModel.refreshTests()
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
                            "ASSESSMENTS", 
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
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
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (isFetching && tests.isEmpty() && customTests.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 6.dp)
                    }
                } else if (tests.isEmpty() && customTests.isEmpty()) {
                    EmptyTestZenStatePremium()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (customTests.isNotEmpty()) {
                            item {
                                SectionZenHeaderPremium(title = "CLINICAL SANCTUARY", icon = Icons.Rounded.AutoFixHigh, color = MaterialTheme.colorScheme.primary)
                            }
                            itemsIndexed(customTests) { index, customTest ->
                                ZenAssessmentItemPremium(
                                    title = customTest.title,
                                    description = customTest.description,
                                    icon = Icons.Rounded.Description,
                                    badgeText = "REQUIRED",
                                    color = MaterialTheme.colorScheme.primary,
                                    onClick = { navController.navigate("test/${customTest.id}") }
                                )
                                HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 8.dp))
                            }
                            item { Spacer(Modifier.height(24.dp)) }
                        }

                        item {
                            SectionZenHeaderPremium(title = "STANDARD EVALUATIONS", icon = Icons.Rounded.Analytics, color = MaterialTheme.colorScheme.secondary)
                        }
                        itemsIndexed(tests) { index, test ->
                            ZenAssessmentItemPremium(
                                title = test.name,
                                description = test.description,
                                icon = Icons.Rounded.Quiz,
                                badgeText = "ROUTINE",
                                color = MaterialTheme.colorScheme.secondary,
                                onClick = { navController.navigate("test/${test.id}") }
                            )
                            HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(top = 8.dp))
                        }
                        item { Spacer(Modifier.height(120.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionZenHeaderPremium(title: String, icon: ImageVector, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(32.dp).background(color.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
            color = color.copy(alpha = 0.8f),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ZenAssessmentItemPremium(
    title: String,
    description: String,
    icon: ImageVector,
    badgeText: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(color.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
        }
        
        Spacer(Modifier.width(20.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    modifier = Modifier.padding(start = 12.dp),
                    color = color.copy(alpha = 0.15f),
                    shape = CircleShape
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                        color = color
                    )
                }
            }
            
            if (description.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = Color.White.copy(alpha = 0.5f),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
        
        Spacer(Modifier.width(16.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos, 
            contentDescription = null, 
            modifier = Modifier.size(20.dp), 
            tint = Color.White.copy(alpha = 0.15f)
        )
    }
}

@Composable
fun EmptyTestZenStatePremium() {
    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(Color.White.copy(alpha = 0.03f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.FilterDrama, 
                null, 
                modifier = Modifier.size(80.dp), 
                tint = Color.White.copy(alpha = 0.08f)
            )
        }
        Spacer(Modifier.height(40.dp))
        Text(
            "CLEAR HORIZONS", 
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp),
            color = Color.White.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Text(
            "No evaluations are required for your journey at this moment.",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            color = Color.White.copy(alpha = 0.3f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
