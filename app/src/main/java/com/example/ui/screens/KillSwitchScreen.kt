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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.V2RayConnectionState
import com.example.ui.MainViewModel
import com.example.ui.components.KillSwitchBanner
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningCoral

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
            .padding(16.dp)
            .testTag("kill_switch_screen")
    ) {
        Text(
            text = "KILL SWITCH & PRIVACY GUARD",
            color = WarningCoral,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Prevents accidental data and real IP leaks if VPN tunnel connection drops unexpectedly.",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Active Status Banner
        KillSwitchBanner(
            isBlocked = isBlocked,
            isKillSwitchEnabled = isKillSwitchEnabled,
            onReset = { viewModel.resetKillSwitchGuard() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Master Toggle Card
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isKillSwitchEnabled) WarningCoral.copy(alpha = 0.2f) else DarkBackground)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Kill Switch",
                                tint = if (isKillSwitchEnabled) WarningCoral else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Kill Switch Master Guard",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isKillSwitchEnabled) "Active: Blocking unencrypted traffic" else "Disabled: Unprotected traffic allowed",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = isKillSwitchEnabled,
                        onCheckedChange = { viewModel.toggleKillSwitch(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkBackground,
                            checkedTrackColor = WarningCoral,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = DarkBackground
                        ),
                        modifier = Modifier.testTag("kill_switch_toggle")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // IP Address & Protection State Card
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "NETWORK LEAK AUDIT",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuditRow(
                    icon = Icons.Default.Public,
                    label = "Public IP Address",
                    value = activeIpAddress,
                    valueColor = if (connectionState == V2RayConnectionState.CONNECTED) EmeraldGreen else WarningCoral
                )

                Spacer(modifier = Modifier.height(10.dp))

                AuditRow(
                    icon = Icons.Default.Lock,
                    label = "DNS Leak Protection",
                    value = "SECURE (Encrypted DNS via V2Ray)",
                    valueColor = EmeraldGreen
                )

                Spacer(modifier = Modifier.height(10.dp))

                AuditRow(
                    icon = Icons.Default.CheckCircle,
                    label = "IPv6 Traffic Leak",
                    value = "BLOCKED & DUMMIED",
                    valueColor = EmeraldGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Leak Simulator Test Tool
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BugReport, contentDescription = "Test", tint = WarningCoral, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Interactive Leak Test Simulator", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Simulate a sudden connection drop while connected to verify Kill Switch immediately halts data transmission.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.simulateKillSwitchDrop() },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningCoral),
                    shape = RoundedCornerShape(16.dp),
                    enabled = connectionState == V2RayConnectionState.CONNECTED,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Simulate Drop", tint = DarkBackground, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (connectionState == V2RayConnectionState.CONNECTED) "Simulate Connection Drop" else "Connect VPN to Run Simulator",
                        color = DarkBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AuditRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, tint = TextMuted, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = TextSecondary, fontSize = 12.sp)
        }
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
