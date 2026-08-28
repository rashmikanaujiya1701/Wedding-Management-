package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.WeddingViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Guests : Screen("guests", "RSVPs & Seats", Icons.Default.Group)
    object Budget : Screen("budget", "Budget", Icons.Default.AttachMoney)
    object Vendors : Screen("vendors", "Vendors", Icons.Default.Store)
    object Gallery : Screen("gallery", "Gallery", Icons.Default.PhotoLibrary)
    object OfflineDocs : Screen("offline", "Offline Docs", Icons.Default.CloudOff)
    object Alerts : Screen("alerts", "Alerts & Profile", Icons.Default.Security)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: WeddingViewModel = viewModel()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val screens = listOf(
                    Screen.Dashboard,
                    Screen.Guests,
                    Screen.Budget,
                    Screen.Vendors,
                    Screen.Gallery,
                    Screen.OfflineDocs,
                    Screen.Alerts
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            screens.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(screen.icon, contentDescription = screen.title) },
                                    label = { Text(screen.title, maxLines = 1) },
                                    selected = currentRoute == screen.route,
                                    onClick = {
                                        if (currentRoute != screen.route) {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
                        composable(Screen.Guests.route) { GuestSeatScreen(viewModel) }
                        composable(Screen.Budget.route) { BudgetScreen(viewModel) }
                        composable(Screen.Vendors.route) { VendorScreen(viewModel) }
                        composable(Screen.Gallery.route) { GalleryScreen(viewModel) }
                        composable(Screen.OfflineDocs.route) { OfflineDocsScreen(viewModel) }
                        composable(Screen.Alerts.route) { AlertsProfileScreen(viewModel) }
                    }
                }
            }
        }
    }
}
