package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.V2RayServer
import com.example.service.V2RayConnectionState
import com.example.ui.MainViewModel
import com.example.ui.components.ConnectButton
import com.example.ui.components.KillSwitchBanner
import com.example.ui.components.SpeedMeterCard
import com.example.ui.components.TerminalLogView
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningCoral

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToServers: () -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToKillSwitch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()
    val dlSpeed by viewModel.serviceManager.downloadSpeedKbps.collectAsStateWithLifecycle()
    val ulSpeed by viewModel.serviceManager.uploadSpeedKbps.collectAsStateWithLifecycle()
    val totalDl by viewModel.serviceManager.totalDownloadedMb.collectAsStateWithLifecycle()
    val totalUl by viewModel.serviceManager.totalUploadedMb.collectAsStateWithLifecycle()
    val waveform by viewModel.serviceManager.speedWaveform.collectAsStateWithLifecycle()
    val durationSec by viewModel.serviceManager.connectionDurationSec.collectAsStateWithLifecycle()
    val logs by viewModel.serviceManager.connectionLogs.collectAsStateWithLifecycle()
    val isKillSwitchEnabled by viewModel.serviceManager.killSwitchEnabled.collectAsStateWithLifecycle()
    val isLeakBlocked by viewModel.serviceManager.isLeakBlockedByKillSwitch.collectAsStateWithLifecycle()
    val activeIpAddress by viewModel.serviceManager.activeIpAddress.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("dashboard_screen")
    ) {
        // Hero Graphic Banner Header
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vpn_shield_hero_1784916569003),
                    contentDescription = "VPN Shield Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp))
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "V2RAY SAFE VPN",
                                color = NeonCyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "IP: $activeIpAddress",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (connectionState == V2RayConnectionState.CONNECTED) EmeraldGreen.copy(alpha = 0.2f) else WarningCoral.copy(alpha = 0.2f))
                                .border(1.dp, if (connectionState == V2RayConnectionState.CONNECTED) EmeraldGreen else WarningCoral, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (connectionState == V2RayConnectionState.CONNECTED) "PROTECTED" else "UNPROTECTED",
                                color = if (connectionState == V2RayConnectionState.CONNECTED) EmeraldGreen else WarningCoral,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Kill Switch Warning Banner
        KillSwitchBanner(
            isBlocked = isLeakBlocked,
            isKillSwitchEnabled = isKillSwitchEnabled,
            onReset = { viewModel.resetKillSwitchGuard() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Main One-Click Connect Button
        ConnectButton(
            connectionState = connectionState,
            connectionDurationSec = durationSec,
            onClick = { viewModel.toggleConnect() },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Selected Server Selector Card
        SelectedServerCard(
            server = selectedServer,
            onClick = onNavigateToServers
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Real-Time Speed & Bandwidth Waveform
        SpeedMeterCard(
            downloadKbps = dlSpeed,
            uploadKbps = ulSpeed,
            totalDlMb = totalDl,
            totalUlMb = totalUl,
            waveform = waveform
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Data Usage Analytics & Visual Graph
        com.example.ui.components.DataUsageGraphCard(
            currentSessionDlMb = totalDl,
            currentSessionUlMb = totalUl
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Action Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionChip(
                icon = Icons.Default.QrCodeScanner,
                title = "Scan QR",
                color = NeonCyan,
                onClick = onNavigateToScan,
                modifier = Modifier.weight(1f)
            )

            QuickActionChip(
                icon = Icons.Default.Speed,
                title = "Auto Best",
                color = EmeraldGreen,
                onClick = { viewModel.autoSelectBestServer() },
                modifier = Modifier.weight(1f)
            )

            QuickActionChip(
                icon = Icons.Default.Security,
                title = "Kill Switch",
                color = WarningCoral,
                onClick = onNavigateToKillSwitch,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Terminal Log Terminal View
        TerminalLogView(logs = logs)
    }
}

@Composable
private fun SelectedServerCard(
    server: V2RayServer?,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("selected_server_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceVariant)
            ) {
                Text(
                    text = server?.flagEmoji ?: "🌐",
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "CURRENT SERVER",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = server?.name ?: "Tap to Select Server",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (server != null) "${server.protocol} • ${server.server}:${server.port}" else "No node selected",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (server != null && server.pingMs > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${server.pingMs}ms",
                        color = EmeraldGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Switch Server",
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
