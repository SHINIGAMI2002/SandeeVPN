package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.V2RayServer
import com.example.service.V2RayConnectionState
import com.example.ui.MainViewModel
import com.example.ui.components.ConnectButton
import com.example.ui.components.DataUsageGraphCard
import com.example.ui.components.KillSwitchBanner
import com.example.ui.components.MangaBadge
import com.example.ui.components.MangaPanel
import com.example.ui.components.SpeedMeterCard
import com.example.ui.components.TerminalLogView
import com.example.ui.components.screentoneBackground
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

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
    val mangaEffectsEnabled by viewModel.mangaEffectsEnabled.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MangaTokens.GutterMedium)
            .testTag("dashboard_screen")
    ) {
        // Manga Chapter Title Banner (PANEL 01)
        MangaPanel(
            screentoneDensity = MangaTokens.ScreentoneLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "MANGA PAGE 01 • V2RAY CORE",
                        color = InkMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "SAFE VPN TUNNEL [要塞]",
                        color = InkBlack,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "PUBLIC IP: $activeIpAddress",
                        color = InkDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                MangaBadge(
                    text = if (connectionState == V2RayConnectionState.CONNECTED) "PROTECTED" else "UNPROTECTED",
                    isActive = connectionState == V2RayConnectionState.CONNECTED
                )
            }
        }

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Kill Switch Warning Banner
        KillSwitchBanner(
            isBlocked = isLeakBlocked,
            isKillSwitchEnabled = isKillSwitchEnabled,
            onReset = { viewModel.resetKillSwitchGuard() }
        )

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Main Manga Core Connection Panel (PANEL 02: Disconnected Quiet Panel -> Speed Lines -> Impact Frame -> Inked Tunnel)
        ConnectButton(
            connectionState = connectionState,
            connectionDurationSec = durationSec,
            dlSpeedKbps = dlSpeed,
            ulSpeedKbps = ulSpeed,
            onClick = { viewModel.toggleConnect() },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Selected Server Card (PANEL 03)
        SelectedServerCard(
            server = selectedServer,
            onClick = onNavigateToServers
        )

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Speed Meter & Waveform Card (PANEL 04)
        SpeedMeterCard(
            downloadKbps = dlSpeed,
            uploadKbps = ulSpeed,
            totalDlMb = totalDl,
            totalUlMb = totalUl,
            waveform = waveform,
            effectsEnabled = mangaEffectsEnabled
        )

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Data Usage Graph Card
        DataUsageGraphCard(
            currentSessionDlMb = totalDl,
            currentSessionUlMb = totalUl,
            effectsEnabled = mangaEffectsEnabled
        )

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Quick Action Chips Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MangaTokens.GutterSmall)
        ) {
            QuickActionChip(
                icon = Icons.Default.QrCodeScanner,
                title = "Scan QR",
                japaneseLabel = "読込",
                onClick = onNavigateToScan,
                modifier = Modifier.weight(1f)
            )

            QuickActionChip(
                icon = Icons.Default.Speed,
                title = "Auto Best",
                japaneseLabel = "最適",
                onClick = { viewModel.autoSelectBestServer() },
                modifier = Modifier.weight(1f)
            )

            QuickActionChip(
                icon = Icons.Default.Security,
                title = "Kill Switch",
                japaneseLabel = "遮断",
                onClick = onNavigateToKillSwitch,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(MangaTokens.GutterMedium))

        // Terminal Log Terminal View
        TerminalLogView(logs = logs)
    }
}

@Composable
private fun SelectedServerCard(
    server: V2RayServer?,
    onClick: () -> Unit
) {
    MangaPanel(
        screentoneDensity = 0f,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("selected_server_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(InkBlack)
            ) {
                Text(
                    text = server?.flagEmoji ?: "🌐",
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CURRENT NODE [選択サーバー]",
                    color = InkMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = server?.name ?: "Tap to Select Server",
                    color = InkBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (server != null) "${server.protocol} • ${server.server}:${server.port}" else "No node selected",
                    color = InkDark,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (server != null && server.pingMs > 0) {
                Box(
                    modifier = Modifier
                        .background(InkBlack)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${server.pingMs}ms",
                        color = PaperSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Switch Server",
                tint = InkBlack,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    japaneseLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PaperSurface)
            .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = InkBlack,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    color = InkBlack,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                Text(
                    text = japaneseLabel,
                    color = SpotRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
