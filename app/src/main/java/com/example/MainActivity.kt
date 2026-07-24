package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.V2RayServer
import com.example.ui.MainViewModel
import com.example.ui.components.QrCodeDialog
import com.example.ui.dialogs.ManualServerDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.KillSwitchScreen
import com.example.ui.screens.QrScanImportScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.V2RayVpnTheme

import android.os.Build
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Shield)
    object Servers : Screen("servers", "Servers", Icons.Default.Dns)
    object ScanImport : Screen("scan_import", "QR Import", Icons.Default.QrCodeScanner)
    object Guides : Screen("guides", "Guides", Icons.AutoMirrored.Filled.MenuBook)
    object KillSwitch : Screen("kill_switch", "Kill Switch", Icons.Default.Security)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            V2RayVpnTheme {
                V2RayVpnApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun V2RayVpnApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermissionState = rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)
        LaunchedEffect(Unit) {
            if (!notificationPermissionState.status.isGranted) {
                notificationPermissionState.launchPermissionRequest()
            }
        }
    }

    var showManualAddDialog by remember { mutableStateOf(false) }
    var serverToEdit by remember { mutableStateOf<V2RayServer?>(null) }

    val qrModalServer by viewModel.qrCodeModalServer.collectAsStateWithLifecycle()
    val qrModalBitmap by viewModel.qrCodeBitmap.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val screens = listOf(
        Screen.Dashboard,
        Screen.Servers,
        Screen.ScanImport,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            NavigationBar(
                containerColor = com.example.ui.theme.PaperSurface,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .height(68.dp)
                    .border(com.example.ui.theme.MangaTokens.ContourThick, com.example.ui.theme.InkBlack, RoundedCornerShape(0.dp))
                    .testTag("bottom_navigation_bar")
            ) {
                screens.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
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
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title,
                                tint = if (selected) com.example.ui.theme.PaperSurface else com.example.ui.theme.InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                color = if (selected) com.example.ui.theme.SpotRed else com.example.ui.theme.InkDark,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = if (selected) com.example.ui.theme.SpotRed else com.example.ui.theme.InkBlack
                        )
                    )
                }
            }
        },
        containerColor = PaperSurface,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToServers = { navController.navigate(Screen.Servers.route) },
                    onNavigateToScan = { navController.navigate(Screen.ScanImport.route) },
                    onNavigateToKillSwitch = { navController.navigate(Screen.KillSwitch.route) }
                )
            }

            composable(Screen.Servers.route) {
                ServersScreen(
                    viewModel = viewModel,
                    onNavigateToScan = { navController.navigate(Screen.ScanImport.route) },
                    onOpenManualAdd = {
                        serverToEdit = null
                        showManualAddDialog = true
                    }
                )
            }

            composable(Screen.ScanImport.route) {
                QrScanImportScreen(
                    viewModel = viewModel,
                    onImportSuccess = { navController.navigate(Screen.Servers.route) }
                )
            }

            composable(Screen.Guides.route) {
                com.example.ui.screens.GuidesScreen(
                    onNavigateToRoute = { route -> navController.navigate(route) }
                )
            }

            composable(Screen.KillSwitch.route) {
                KillSwitchScreen(viewModel = viewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }

        // QR Code Modal Dialog
        qrModalServer?.let { server ->
            QrCodeDialog(
                server = server,
                bitmap = qrModalBitmap,
                onDismiss = { viewModel.closeQrCodeModal() }
            )
        }

        // Manual Server Add/Edit Dialog
        if (showManualAddDialog) {
            ManualServerDialog(
                serverToEdit = serverToEdit,
                onDismiss = { showManualAddDialog = false },
                onSave = { server ->
                    viewModel.saveCustomServer(server)
                    showManualAddDialog = false
                }
            )
        }
    }
}
