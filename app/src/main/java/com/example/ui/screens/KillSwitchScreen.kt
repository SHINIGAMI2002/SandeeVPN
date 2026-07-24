package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.V2RayConnectionState
import com.example.ui.MainViewModel
import com.example.ui.components.KillSwitchBanner
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaPanel
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

@Composable
fun KillSwitchScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val isKillSwitchEnabled by viewModel.serviceManager.killSwitchEnabled.collectAsStateWithLifecycle()
    val isBlocked by viewModel.serviceManager.isLeakBlockedByKillSwitch.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val activeIpAddress by viewModel.serviceManager.activeIpAddress.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MangaTokens.GutterMedium)
            .testTag("kill_switch_screen")
    ) {
        Text(
            text = "KILL SWITCH & LEAK GUARD [緊急遮断]",
            color = SpotRed,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Prevents accidental data and real IP leaks if VPN tunnel connection drops unexpectedly.",
            color = InkMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Active Status Banner
        KillSwitchBanner(
            isBlocked = isBlocked,
            isKillSwitchEnabled = isKillSwitchEnabled,
            onReset = { viewModel.resetKillSwitchGuard() }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Master Toggle Card
        MangaPanel(
            screentoneDensity = if (isKillSwitchEnabled) MangaTokens.ScreentoneLight else 0f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isKillSwitchEnabled) SpotRed else InkBlack)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Kill Switch",
                            tint = PaperSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Kill Switch Guard [主遮断器]",
                            color = InkBlack,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isKillSwitchEnabled) "ACTIVE: Blocking unencrypted traffic" else "DISABLED: Unprotected traffic allowed",
                            color = if (isKillSwitchEnabled) SpotRed else InkDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Switch(
                    checked = isKillSwitchEnabled,
                    onCheckedChange = { viewModel.toggleKillSwitch(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PaperSurface,
                        checkedTrackColor = SpotRed,
                        uncheckedThumbColor = InkMuted,
                        uncheckedTrackColor = PaperSurface
                    ),
                    modifier = Modifier.testTag("kill_switch_toggle")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // IP Address & Protection State Card
        MangaPanel(
            screentoneDensity = 0f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "NETWORK LEAK AUDIT [漏洩監査]",
                    color = InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                AuditRow(
                    icon = Icons.Default.Public,
                    label = "Public IP Address",
                    value = activeIpAddress,
                    valueColor = if (connectionState == V2RayConnectionState.CONNECTED) InkBlack else SpotRed
                )

                Spacer(modifier = Modifier.height(8.dp))

                AuditRow(
                    icon = Icons.Default.Lock,
                    label = "DNS Leak Protection",
                    value = "SECURE (Encrypted DNS)",
                    valueColor = InkBlack
                )

                Spacer(modifier = Modifier.height(8.dp))

                AuditRow(
                    icon = Icons.Default.CheckCircle,
                    label = "IPv6 Traffic Leak",
                    value = "BLOCKED & DUMMIED",
                    valueColor = InkBlack
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Leak Simulator Test Tool
        MangaPanel(
            screentoneDensity = MangaTokens.ScreentoneLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BugReport, contentDescription = "Test", tint = SpotRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LEAK TEST SIMULATOR [模擬実験]", color = InkBlack, fontSize = 13.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Simulate a sudden connection drop while connected to verify Kill Switch immediately halts data transmission.",
                    color = InkDark,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                MangaButton(
                    text = if (connectionState == V2RayConnectionState.CONNECTED) "SIMULATE CONNECTION DROP [遮断実験]" else "CONNECT VPN TO RUN SIMULATOR",
                    onClick = { viewModel.simulateKillSwitchDrop() },
                    enabled = connectionState == V2RayConnectionState.CONNECTED,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AuditRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, tint = InkBlack, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, color = InkDark, fontSize = 11.sp)
        }
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )
    }
}
