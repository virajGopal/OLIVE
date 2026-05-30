package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Instantiate central state manager
            val mainViewModel: SmartClassViewModel = viewModel()
            
            MyApplicationTheme(darkTheme = mainViewModel.isBlackTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContentManager(viewModel = mainViewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContentManager(viewModel: SmartClassViewModel) {
    if (!viewModel.isLoggedIn) {
        // Render Portal Entry Login with selective theme parameters
        val loginAccent = if (viewModel.isBlackTheme) Color(0xFF30A2FF) else Color(0xFF1E88E5)
        LoginScreen(viewModel = viewModel, accentColor = loginAccent)
    } else {
        // Unified Logged-In Scaffold
        MainPortalScaffold(viewModel = viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPortalScaffold(viewModel: SmartClassViewModel) {
    // Top Bar Theme Accent
    val activeAccent = if (viewModel.isBlackTheme) Color(0xFF30A2FF) else Color(0xFF1E88E5)

    // Layout configuration detection for responsive screen class
    val configuration = LocalConfiguration.current
    val isTabletDesktop = configuration.screenWidthDp > 600

    // Currently selected Navigation index:
    // 0: Analytics Dashboard, 1: Student Ledger, 2: Announcements, 3: Chatroom, 4: Sandbox HW
    var currentNavIndex by remember { mutableStateOf(0) }

    val navigationItems = listOf(
        NavDestinationData("Dashboard", Icons.Default.Dashboard, "dashboard_tab"),
        NavDestinationData("Ledger", Icons.Default.People, "student_ledger_tab"),
        NavDestinationData("Notices", Icons.Default.Campaign, "notices_tab"),
        NavDestinationData("Chatroom", Icons.Default.Forum, "chat_tab"),
        NavDestinationData("Sandbox HW", Icons.Default.CloudQueue, "homework_tab")
    )

    Row(modifier = Modifier.fillMaxSize()) {
        // RESPONSIVE SIDE NAVIGATION RAIL (Shown on screens wider than 600dp like Tables or Desktops)
        if (isTabletDesktop) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                header = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 24.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User",
                            tint = activeAccent
                        )
                    }
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        navigationItems.forEachIndexed { index, item ->
                            NavigationRailItem(
                                selected = currentNavIndex == index,
                                onClick = { currentNavIndex = index },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, fontSize = 11.sp) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                    
                    // Logout button in rail bottom
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.padding(bottom = 20.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = "Exit Portal", tint = Color.Red)
                    }
                }
            }
            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        }

        // Main screen area (Scaffold + content scroll)
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (currentNavIndex) {
                                    0 -> "Classroom Analytics Arena"
                                    1 -> "Student Performance Ledger"
                                    2 -> "Notice Broadcast Bulletin"
                                    3 -> "Classroom General Chatroom"
                                    else -> "Secure Homework Sandbox"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            // Subtitle showing current roll/teacher label
                            Text(
                                text = if (viewModel.currentUserRole == "Teacher") "Faculty Access" else "Student Portal (${viewModel.currentUserRoll})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = activeAccent
                            )
                        }
                    },
                    actions = {
                        // ACCESSIBILITY SWITCH LIGHT/OLED DARK AT HEAD
                        IconButton(onClick = { viewModel.toggleTheme() }) {
                            Icon(
                                imageVector = if (viewModel.isBlackTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Accessibility mode switch",
                                tint = activeAccent
                            )
                        }

                        // Logout button (only in mobile bar, rail has its own)
                        if (!isTabletDesktop) {
                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                // RESPONSIVE BOTTOM NAVIGATION BAR (Shown on phones / compact widths below 600dp)
                if (!isTabletDesktop) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navigationItems.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = currentNavIndex == index,
                                onClick = { currentNavIndex = index },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Main visual switch board logic for the screens
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp)
                ) {
                    // Quick classroom scenario switcher row directly on the dashboard
                    if (currentNavIndex == 0) {
                        ClassroomSceneTabs(
                            activeScene = viewModel.selectedSceneName,
                            onSceneSelected = { scene -> 
                                viewModel.runClassroomScan(scene)
                            },
                            accentColor = activeAccent
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Render selected content screen
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentNavIndex) {
                            0 -> DashboardOverviewScreen(viewModel = viewModel, accentColor = activeAccent)
                            1 -> StudentProfileScreen(viewModel = viewModel, accentColor = activeAccent)
                            2 -> NoticeBoardScreen(viewModel = viewModel, accentColor = activeAccent)
                            3 -> ChatPlatformScreen(viewModel = viewModel, accentColor = activeAccent)
                            4 -> HomeworkSandboxScreen(viewModel = viewModel, accentColor = activeAccent)
                        }
                    }
                }

                // FLOATING POP-UP TOAST NOTIFICATIONS TRAY SYSTEM
                NotificationToastTray(
                    notifications = viewModel.notificationsList,
                    onDismiss = { id -> viewModel.dismissNotification(id) }
                )
            }
        }
    }
}

@Composable
fun ClassroomSceneTabs(
    activeScene: String,
    onSceneSelected: (String) -> Unit,
    accentColor: Color
) {
    val scenes = listOf("Active Lecture", "Exam Session", "Group Discussion", "End of Day fatigue")
    
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = "SELECT ACTIVE CCTV CHANNEL:",
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scenes) { scene ->
                    val isSelected = scene == activeScene
                    Box(
                        modifier = Modifier
                            .testTag("scene_tab_$scene")
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onSceneSelected(scene) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = scene.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

data class NavDestinationData(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
