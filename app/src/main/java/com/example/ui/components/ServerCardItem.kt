package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.V2RayServer
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningCoral
import com.example.ui.theme.WarningOrange

@Composable
fun ServerCardItem(
    server: V2RayServer,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPing: () -> Unit,
    onShareQr: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) NeonCyan else CardBorder
    val containerColor = if (isSelected) Color(0xFF381E72).copy(alpha = 0.25f) else DarkSurface

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onSelect)
            .testTag("server_card_${server.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            // Flag Emoji Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceVariant)
            ) {
                Text(
                    text = server.flagEmoji,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Server Title & Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = server.name,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Protocol Tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(getProtocolColor(server.protocol).copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = server.protocol,
                            color = getProtocolColor(server.protocol),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Host:Port
                    Text(
                        text = "${server.server}:${server.port}",
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Real-Time Server Health & Status Metrics Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Health Status Indicator Dot + Label
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(getHealthColor(server.healthStatus).copy(alpha = 0.15f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(getHealthColor(server.healthStatus))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = server.healthStatus,
                            color = getHealthColor(server.healthStatus),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Current Load %
                    Text(
                        text = "Load: ${server.loadPercent}%",
                        color = if (server.loadPercent > 70) WarningCoral else TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(text = "•", color = TextMuted, fontSize = 9.sp)

                    // Connection Success Rate %
                    Text(
                        text = "Success: ${server.successRatePercent}%",
                        color = EmeraldGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Ping Badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(getPingBgColor(server.pingMs))
                    .clickable(onClick = onPing)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Ping",
                        tint = getPingTextColor(server.pingMs),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatPing(server.pingMs),
                        color = getPingTextColor(server.pingMs),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // QR Code Share
            IconButton(
                onClick = onShareQr,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = "Share QR Code",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Delete
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Server",
                    tint = WarningCoral.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun getHealthColor(status: String): Color {
    return when (status.lowercase()) {
        "healthy" -> EmeraldGreen
        "moderate" -> WarningOrange
        "high load" -> WarningCoral
        "offline" -> WarningCoral
        else -> NeonCyan
    }
}

private fun getProtocolColor(protocol: String): Color {
    return when (protocol.uppercase()) {
        "VLESS" -> EmeraldGreen
        "VMESS" -> NeonCyan
        "TROJAN" -> ElectricPurple
        "SHADOWSOCKS" -> WarningOrange
        else -> NeonCyan
    }
}

private fun formatPing(pingMs: Long): String {
    return when {
        pingMs > 0 -> "${pingMs}ms"
        pingMs == -2L -> "Timeout"
        else -> "Test"
    }
}

private fun getPingBgColor(pingMs: Long): Color {
    return when {
        pingMs in 1..99 -> EmeraldGreen.copy(alpha = 0.15f)
        pingMs in 100..250 -> WarningOrange.copy(alpha = 0.15f)
        pingMs > 250 || pingMs == -2L -> WarningCoral.copy(alpha = 0.15f)
        else -> DarkSurfaceVariant
    }
}

private fun getPingTextColor(pingMs: Long): Color {
    return when {
        pingMs in 1..99 -> EmeraldGreen
        pingMs in 100..250 -> WarningOrange
        pingMs > 250 || pingMs == -2L -> WarningCoral
        else -> TextSecondary
    }
}
