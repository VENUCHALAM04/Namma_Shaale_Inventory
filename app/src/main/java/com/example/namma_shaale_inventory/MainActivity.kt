package com.example.namma_shaale_inventory

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.namma_shaale_inventory.ui.*
import com.example.namma_shaale_inventory.ui.theme.Namma_Shaale_InventoryTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Namma_Shaale_InventoryTheme {
                MainScreen()
            }
        }
    }
}

sealed class BottomNavScreen(val route: String, val icon: ImageVector, val label: String) {
    object Dashboard : BottomNavScreen(Screen.Dashboard.route, Icons.Default.Dashboard, "Dashboard")
    object Inventory : BottomNavScreen(Screen.Inventory.route, Icons.Default.Inventory, "Inventory")
    object Audit : BottomNavScreen(Screen.Audit.route, Icons.Default.Assignment, "Audit")
    object Repair : BottomNavScreen(Screen.RepairRequests.route, Icons.Default.Build, "Needs Attention")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val viewModel: InventoryViewModel = hiltViewModel()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // FR-5.2: Offline Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF22C55E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.data_saved),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF22C55E)
                        )
                    }
                }
            )
        },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            
            val items = listOf(
                BottomNavScreen.Dashboard,
                BottomNavScreen.Inventory,
                BottomNavScreen.Audit,
                BottomNavScreen.Repair
            )

            NavigationBar(
                containerColor = Color(0xFF111827),
                contentColor = Color.White
            ) {
                items.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { 
                            Text(
                                text = when(screen) {
                                    BottomNavScreen.Dashboard -> stringResource(R.string.dashboard)
                                    BottomNavScreen.Inventory -> stringResource(R.string.inventory)
                                    BottomNavScreen.Audit -> stringResource(R.string.audit)
                                    BottomNavScreen.Repair -> stringResource(R.string.needs_attention)
                                    else -> ""
                                },
                                fontSize = 10.sp
                            )
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFF374151)
                        )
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
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onStartAudit = { navController.navigate(Screen.Audit.route) },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.Inventory.route) {
                InventoryScreen(
                    viewModel = viewModel,
                    onAddAsset = { navController.navigate(Screen.AddAsset.route) },
                    onAssetClick = { assetId -> 
                        navController.navigate(Screen.AssetDetail.createRoute(assetId))
                    }
                )
            }
            composable(Screen.Audit.route) {
                AuditScreen(
                    viewModel = viewModel,
                    onAuditCommitted = { 
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
            composable(Screen.RepairRequests.route) {
                RepairRequestsScreen(
                    viewModel = viewModel,
                    onAssetClick = { assetId ->
                        navController.navigate(Screen.AssetDetail.createRoute(assetId))
                    }
                )
            }
            composable(Screen.AddAsset.route) {
                AddAssetScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onAssetAdded = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.AssetDetail.route) { backStackEntry ->
                val assetId = backStackEntry.arguments?.getString("assetId")?.toLongOrNull() ?: 0L
                AssetDetailScreen(
                    assetId = assetId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
