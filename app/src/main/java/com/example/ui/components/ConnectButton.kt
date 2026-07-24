package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.V2RayConnectionState
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WarningCoral

@Composable
fun ConnectButton(
    connectionState: V2RayConnectionState,
    connectionDurationSec: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(connectionState) {
        if (connectionState == V2RayConnectionState.CONNECTING || connectionState == V2RayConnectionState.CONNECTED) {
            scaleAnim.animateTo(
                targetValue = 1.08f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            scaleAnim.snapTo(1f)
        }
    }

    val (glowColor, iconColor, statusText, subText) = when (connectionState) {
        V2RayConnectionState.CONNECTED -> Quadruple(
            EmeraldGreen,
            EmeraldGreen,
            "CONNECTED",
            formatDuration(connectionDurationSec)
        )
        V2RayConnectionState.CONNECTING -> Quadruple(
            NeonCyan,
            NeonCyan,
            "CONNECTING...",
            "Handshaking V2Ray"
        )
        V2RayConnectionState.DISCONNECTING -> Quadruple(
            ElectricPurple,
            ElectricPurple,
            "DISCONNECTING",
            "Closing Tunnel"
        )
        V2RayConnectionState.INTERRUPTED_KILL_SWITCH -> Quadruple(
            WarningCoral,
            WarningCoral,
            "KILL SWITCH ACTIVE",
            "Traffic Blocked"
        )
        V2RayConnectionState.DISCONNECTED -> Quadruple(
            TextMuted,
            TextPrimary,
            "DISCONNECTED",
            "Click to Connect"
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(190.dp)
                .scale(scaleAnim.value)
        ) {
            // Outer Ring Decorative
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .border(2.dp, CardBorder, CircleShape)
            )

            // Inner Ring Decorative
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clip(CircleShape)
                    .border(3.dp, glowColor.copy(alpha = 0.3f), CircleShape)
            )

            // Main Core Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(135.dp)
                    .clip(CircleShape)
                    .background(glowColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
                    .testTag("connect_v2ray_button")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when (connectionState) {
                            V2RayConnectionState.INTERRUPTED_KILL_SWITCH -> Icons.Default.Warning
                            V2RayConnectionState.CONNECTED -> Icons.Default.Shield
                            else -> Icons.Default.PowerSettingsNew
                        },
                        contentDescription = "Connection Button",
                        tint = Color(0xFF381E72),
                        modifier = Modifier.size(52.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = statusText,
            color = glowColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subText,
            color = TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
