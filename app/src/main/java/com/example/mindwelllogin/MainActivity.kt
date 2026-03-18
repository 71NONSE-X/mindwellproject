package com.example.mindwelllogin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mindwelllogin.ui.auth.DoctorRegisterScreen
import com.example.mindwelllogin.ui.auth.LoginScreen
import com.example.mindwelllogin.ui.auth.RegisterScreen
import com.example.mindwelllogin.ui.chat.ChatScreen
import com.example.mindwelllogin.ui.dashboard.BottomBarScreen
import com.example.mindwelllogin.ui.dashboard.HomeDashboardContent
import com.example.mindwelllogin.ui.doctor.CreateCustomTestScreen
import com.example.mindwelllogin.ui.doctor.DoctorDashboardScreen
import com.example.mindwelllogin.ui.doctor.PatientDetailScreen
import com.example.mindwelllogin.ui.journal.JournalEntryScreen
import com.example.mindwelllogin.ui.journal.JournalHistoryScreen
import com.example.mindwelllogin.ui.meditation.MeditationScreen
import com.example.mindwelllogin.ui.notifications.NotificationCenterScreen
import com.example.mindwelllogin.ui.profile.ProfileScreen
import com.example.mindwelllogin.ui.test.TaskDetailScreen
import com.example.mindwelllogin.ui.test.TestListScreen
import com.example.mindwelllogin.ui.test.TestScreen
import com.example.mindwelllogin.ui.theme.MindWellTheme
import com.example.mindwelllogin.ui.theme.ZenGradientStart
import com.example.mindwelllogin.ui.theme.ZenGradientEnd
import com.example.mindwelllogin.viewmodel.AuthState
import com.example.mindwelllogin.viewmodel.AuthViewModel
import com.example.mindwelllogin.viewmodel.ChatViewModel
import com.example.mindwelllogin.viewmodel.JournalViewModel
import com.example.mindwelllogin.viewmodel.NotificationViewModel
import com.example.mindwelllogin.viewmodel.PatientDetailViewModel
import com.example.mindwelllogin.viewmodel.ProfileViewModel
import com.example.mindwelllogin.viewmodel.TestViewModel
import com.google.firebase.FirebaseApp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Spa

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            MindWellTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppScaffold(navController: NavController, content: @Composable (PaddingValues) -> Unit) {
    val screens = listOf(BottomBarScreen.Home, BottomBarScreen.Journal, BottomBarScreen.Profile)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = screens.any { it.route == currentDestination?.route }

    Scaffold(
        containerColor = ZenGradientStart,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    AppBottomNavigationBar(navController = navController, screens = screens)
                }
            }
        },
        content = content
    )
}

@Composable
fun AppBottomNavigationBar(navController: NavController, screens: List<BottomBarScreen>){
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.03f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            screens.forEach { screen -> 
                val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                val animatedScale by animateFloatAsState(if(isSelected) 1.25f else 1f, 
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "scale")
                val tint by animateColorAsState(if(isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f), label = "color")

                Column(
                    modifier = Modifier
                        .clip(CircleShape)
                        .testTag("bottom_nav_${screen.route}")
                        .clickable { 
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                         }
                        .padding(8.dp)
                        .scale(animatedScale),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = screen.icon, 
                        contentDescription = screen.title, 
                        tint = tint,
                        modifier = Modifier.size(28.dp)
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(4.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val testViewModel: TestViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val patientDetailViewModel: PatientDetailViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()
    val notificationViewModel: NotificationViewModel = viewModel()

    val authState by authViewModel.authState.collectAsState()

    when (authState) {
        is AuthState.Loading -> {
            MindWellLoadingScreen()
        }
        else -> {
            val startDestination = when (authState) {
                is AuthState.LoggedInPatient -> BottomBarScreen.Home.route
                is AuthState.LoggedInDoctor -> "doctor_dashboard"
                else -> "login"
            }

            AppScaffold(navController = navController) { paddingValues ->
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.padding(paddingValues),
                    enterTransition = { fadeIn(tween(800)) + slideInHorizontally(initialOffsetX = { 400 }) },
                    exitTransition = { fadeOut(tween(800)) + slideOutHorizontally(targetOffsetX = { -400 }) },
                    popEnterTransition = { fadeIn(tween(800)) + slideInHorizontally(initialOffsetX = { -400 }) },
                    popExitTransition = { fadeOut(tween(800)) + slideOutHorizontally(targetOffsetX = { 400 }) }
                ) {
                    composable("login") { LoginScreen(navController, authViewModel) }
                    composable("register") { RegisterScreen(navController, authViewModel) }
                    composable("doctor_register") { DoctorRegisterScreen(navController, authViewModel) }
                    composable("doctor_dashboard") { DoctorDashboardScreen(navController, authViewModel, notificationViewModel = notificationViewModel) }
                    composable("create_test") { CreateCustomTestScreen(navController, authViewModel) }
                    composable(
                        "patient_detail/{patientId}",
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType })
                    ) {
                        val patientId = it.arguments?.getString("patientId") ?: ""
                        PatientDetailScreen(navController, patientId, notificationViewModel = notificationViewModel)
                    }

                    composable(BottomBarScreen.Home.route) {
                        LaunchedEffect(Unit) { profileViewModel.fetchUserProfile() }
                        HomeDashboardContent(navController, profileViewModel, patientDetailViewModel, notificationViewModel = notificationViewModel)
                    }
                    composable(BottomBarScreen.Journal.route) {
                        LaunchedEffect(Unit) { journalViewModel.fetchJournalEntries() }
                        JournalHistoryScreen(navController, journalViewModel)
                    }
                    composable(BottomBarScreen.Profile.route) {
                        LaunchedEffect(Unit) { profileViewModel.fetchUserProfile() }
                        ProfileScreen(navController, profileViewModel, authViewModel)
                    }
                    composable("journal_entry") { JournalEntryScreen(navController, journalViewModel) }
                    composable("meditation") { MeditationScreen(navController) }
                    composable("test_list") { TestListScreen(navController, testViewModel) }
                    composable(
                        "test/{testId}",
                        arguments = listOf(navArgument("testId") { type = NavType.StringType })
                    ) {
                        val testId = it.arguments?.getString("testId") ?: ""
                        TestScreen(navController, testId, testViewModel)
                    }
                    composable("task_detail/{taskId}/{patientId}", arguments = listOf(
                        navArgument("taskId") { type = NavType.StringType },
                        navArgument("patientId") { type = NavType.StringType }
                    )) {
                        val taskId = it.arguments?.getString("taskId") ?: ""
                        val pId = it.arguments?.getString("patientId") ?: ""
                        TaskDetailScreen(navController, taskId, pId, patientDetailViewModel)
                    }
                    composable(
                        "chat/{otherUserId}/{otherUserName}",
                        arguments = listOf(
                            navArgument("otherUserId") { type = NavType.StringType },
                            navArgument("otherUserName") { type = NavType.StringType }
                        )
                    ) {
                        val otherUserId = it.arguments?.getString("otherUserId") ?: ""
                        val otherUserName = it.arguments?.getString("otherUserName") ?: ""
                        ChatScreen(navController, otherUserId, otherUserName, chatViewModel, notificationViewModel = notificationViewModel)
                    }
                    composable("notifications") {
                        NotificationCenterScreen(navController, notificationViewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MindWellLoadingScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(ZenGradientEnd, ZenGradientStart),
                    radius = 1500f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                // Expanding Zen Rings
                repeat(4) { index ->
                    val waveScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 3f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(3000, delayMillis = index * 500, easing = LinearOutSlowInEasing),
                            repeatMode = RepeatMode.Restart
                        ), label = "wave_$index"
                    )
                    val waveAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(3000, delayMillis = index * 500, easing = LinearOutSlowInEasing),
                            repeatMode = RepeatMode.Restart
                        ), label = "alpha_$index"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .scale(waveScale)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = waveAlpha), CircleShape)
                    )
                }

                // Central Lotus Logo - Straight
                Icon(
                    painter = painterResource(id = R.drawable.ic_app_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(90.dp)
                        .scale(pulseScale)
                        .graphicsLayer {
                            shadowElevation = 20f
                            shape = CircleShape
                            clip = true
                        },
                    tint = Color.Unspecified
                )
            }
            Spacer(Modifier.height(80.dp))
            Text(
                "MINDWELL",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = 16.sp
                ),
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                "Harmonizing your digital sanctuary...",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 3.sp
                ),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
        }
    }
}
