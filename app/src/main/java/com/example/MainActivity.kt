package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.NetworkScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CipherViewModel

enum class AppDestination(val label: String) {
    FEED("Telemetry Feed"),
    REELS("Quantum Reels"),
    DIRECTORY("Peer Nodes"),
    PROFILE("My Dossier"),
    CHAT("Session Channel")
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val viewModel: CipherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentDestination by remember { mutableStateOf(AppDestination.FEED) }
                // Holds a reference destination if back tracking is required
                var previousDestination by remember { mutableStateOf(AppDestination.FEED) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Display common Top Bar except when inside the full-bleed secure chat screen
                        if (currentDestination != AppDestination.CHAT) {
                            CenterAlignedTopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VpnLock,
                                            contentDescription = "Logo",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "CIPHERNET",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .offset(y = (-6).dp)
                                                .background(
                                                    MaterialTheme.colorScheme.tertiary,
                                                    shape = MaterialTheme.shapes.small
                                                )
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "SECURE",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onTertiary,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                )
                            )
                        }
                    },
                    bottomBar = {
                        // Display navigation tabs except when inside chat screen
                        if (currentDestination != AppDestination.CHAT) {
                            NavigationBar(
                                modifier = Modifier.testTag("app_navigation_bar"),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                windowInsets = WindowInsets.navigationBars // Satisfies notch-gesture compliance safely!
                            ) {
                                NavigationBarItem(
                                    selected = currentDestination == AppDestination.FEED,
                                    onClick = { currentDestination = AppDestination.FEED },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.RssFeed,
                                            contentDescription = "Feed activity"
                                        )
                                    },
                                    label = { Text("Feed") },
                                    modifier = Modifier.testTag("nav_btn_feed")
                                )

                                NavigationBarItem(
                                    selected = currentDestination == AppDestination.REELS,
                                    onClick = { currentDestination = AppDestination.REELS },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircle,
                                            contentDescription = "Quantum reels loop"
                                        )
                                    },
                                    label = { Text("Reels") },
                                    modifier = Modifier.testTag("nav_btn_reels")
                                )

                                NavigationBarItem(
                                    selected = currentDestination == AppDestination.DIRECTORY,
                                    onClick = { currentDestination = AppDestination.DIRECTORY },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Hub,
                                            contentDescription = "Peer nodes directory"
                                        )
                                    },
                                    label = { Text("Directory") },
                                    modifier = Modifier.testTag("nav_btn_directory")
                                )

                                NavigationBarItem(
                                    selected = currentDestination == AppDestination.PROFILE,
                                    onClick = { currentDestination = AppDestination.PROFILE },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.AdminPanelSettings,
                                            contentDescription = "My cryptography dossier"
                                        )
                                    },
                                    label = { Text("Dossier") },
                                    modifier = Modifier.testTag("nav_btn_profile")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentDestination,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_routing"
                        ) { targetState ->
                            when (targetState) {
                                AppDestination.FEED -> {
                                    FeedScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                AppDestination.REELS -> {
                                    ReelsScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                AppDestination.DIRECTORY -> {
                                    NetworkScreen(
                                        viewModel = viewModel,
                                        onNavigateToChat = {
                                            previousDestination = AppDestination.DIRECTORY
                                            currentDestination = AppDestination.CHAT
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                AppDestination.PROFILE -> {
                                    ProfileScreen(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                AppDestination.CHAT -> {
                                    ChatScreen(
                                        viewModel = viewModel,
                                        onBack = {
                                            currentDestination = previousDestination
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
