package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwipeUp
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.V2RayConnectionState
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ConnectButton(
    connectionState: V2RayConnectionState,
    connectionDurationSec: Long,
    dlSpeedKbps: Double = 0.0,
    ulSpeedKbps: Double = 0.0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Arming & Gesture State
    var isArming by remember { mutableStateOf(false) }
    var armProgress by remember { mutableFloatStateOf(0f) }
    var totalDragY by remember { mutableFloatStateOf(0f) }
    var showImpactFrame by remember { mutableStateOf(false) }

    // Pulsing Scale Animation
    val scaleAnim = remember { Animatable(1f) }
    val rotationAnim = remember { Animatable(0f) }

    // Throughput-driven Tunnel Inked Line metrics
    val totalSpeedKbps = dlSpeedKbps + ulSpeedKbps
    val throughputRatio = (totalSpeedKbps / 8000.0).toFloat().coerceIn(0f, 1f)

    val strokeWidthDp by animateFloatAsState(
        targetValue = if (connectionState == V2RayConnectionState.CONNECTED) (4f + (throughputRatio * 14f)) else 2f,
        animationSpec = tween(500),
        label = "strokeWidth"
    )

    val screentoneDensity by animateFloatAsState(
        targetValue = when (connectionState) {
            V2RayConnectionState.CONNECTED -> (0.15f + (throughputRatio * 0.35f))
            V2RayConnectionState.CONNECTING -> 0.25f
            else -> 0.04f
        },
        animationSpec = tween(500),
        label = "screentoneDensity"
    )

    // Trigger Impact Frame Flash on Transition to Connected
    var previousState by remember { mutableStateOf(connectionState) }
    LaunchedEffect(connectionState) {
        if (connectionState == V2RayConnectionState.CONNECTED && previousState != V2RayConnectionState.CONNECTED) {
            // Trigger Connect Haptic
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            showImpactFrame = true
            delay(750)
            showImpactFrame = false
        } else if (connectionState == V2RayConnectionState.DISCONNECTED && previousState == V2RayConnectionState.CONNECTED) {
            // Disconnect Haptic
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        previousState = connectionState
    }

    // Continuous Animation for Speed Lines & Inked Line Flow
    val timeAnim = remember { Animatable(0f) }
    LaunchedEffect(connectionState, isArming) {
        if (connectionState == V2RayConnectionState.CONNECTED || connectionState == V2RayConnectionState.CONNECTING || isArming) {
            timeAnim.animateTo(
                targetValue = 1000f,
                animationSpec = infiniteRepeatable(
                    animation = tween(10000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        }
    }

    val isConnected = connectionState == V2RayConnectionState.CONNECTED
    val isConnecting = connectionState == V2RayConnectionState.CONNECTING || isArming

    // Manga Panel Box Frame
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(PaperSurface)
            .border(
                width = if (isConnected) MangaTokens.ContourThick + 1.dp else MangaTokens.ContourThick,
                color = if (isConnected) SpotRed else InkBlack,
                shape = RoundedCornerShape(2.dp)
            )
            .screentoneBackground(
                density = screentoneDensity,
                dotColor = if (isConnected) SpotRed.copy(alpha = 0.25f) else InkBlack.copy(alpha = 0.12f)
            )
            .padding(14.dp)
            .testTag("manga_connect_panel")
    ) {
        // Impact Frame Burst Overlay (Breaks panel borders!)
        if (showImpactFrame) {
            MangaImpactFrameOverlay()
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Status Bar inside Panel
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(if (isConnected) SpotRed else InkBlack)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isConnected) "PANEL 02 • LIVE" else if (isConnecting) "PANEL 02 • ARMING" else "PANEL 02 • QUIET",
                            color = PaperSurface,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isConnected) "TUNNEL ONLINE" else "V2RAY MANGA CORE",
                        color = InkBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                MangaBadge(
                    text = when (connectionState) {
                        V2RayConnectionState.CONNECTED -> "CONNECTED [展開]"
                        V2RayConnectionState.CONNECTING -> "HANDSHAKE [構築]"
                        V2RayConnectionState.DISCONNECTING -> "TERMINATING [切断]"
                        else -> "DISCONNECTED [静寂]"
                    },
                    isActive = isConnected
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Central Area: Speed Lines + Continuous Flowing Tunnel Inked Line + Core Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                // Background Canvas: Converging Speed Lines & Continuous Inked Line Flowing Across Panels
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val centerX = width / 2f
                    val centerY = height / 2f
                    val time = timeAnim.value

                    // 1. Sparse Linework in Disconnected State
                    if (!isConnected && !isConnecting) {
                        // Quiet, delicate panel diagonal background lines
                        for (i in -4..4) {
                            val xOffset = i * 60f
                            drawLine(
                                color = InkBlack.copy(alpha = 0.08f),
                                start = Offset(xOffset, 0f),
                                end = Offset(xOffset + width, height),
                                strokeWidth = 1f
                            )
                        }
                    }

                    // 2. Converging Speed Lines during Arming / Connecting
                    if (isConnecting) {
                        val numLines = 24
                        for (i in 0 until numLines) {
                            val angle = (i * 360f / numLines) + (time * 20f) % 360f
                            val rad = angle * PI / 180f
                            val outerDist = maxOf(width, height)
                            val innerDist = 65f + ((time * 15f + i * 10f) % 30f)

                            val startX = (centerX + outerDist * cos(rad)).toFloat()
                            val startY = (centerY + outerDist * sin(rad)).toFloat()
                            val endX = (centerX + innerDist * cos(rad)).toFloat()
                            val endY = (centerY + innerDist * sin(rad)).toFloat()

                            drawLine(
                                color = SpotRed.copy(alpha = 0.65f),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = if (i % 2 == 0) 3.5f else 1.5f
                            )
                        }
                    }

                    // 3. Continuous Inked Line Flowing Across Panel (Tunnel Visualizer)
                    if (isConnected) {
                        val strokePx = strokeWidthDp.dp.toPx()
                        val path = Path()
                        path.moveTo(0f, centerY)

                        val numSegments = 60
                        val waveFreq = 0.05f
                        val waveAmplitude = 12f + (throughputRatio * 28f)
                        val speedPhase = time * 12f

                        for (i in 0..numSegments) {
                            val x = (width / numSegments) * i
                            val y = centerY + sin(((x * waveFreq) + speedPhase).toDouble()).toFloat() * waveAmplitude
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }

                        // Outer bold ink stroke
                        drawPath(
                            path = path,
                            color = InkBlack,
                            style = Stroke(width = strokePx + 4f, cap = StrokeCap.Round)
                        )
                        // Inner active spot red stroke
                        drawPath(
                            path = path,
                            color = SpotRed,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }

                // Drawn Onomatopoeia Overlay (E.g. シーン..., ゴゴゴ..., ギュイーン!!)
                MangaOnomatopoeiaOverlay(
                    connectionState = connectionState,
                    isArming = isArming,
                    throughputRatio = throughputRatio
                )

                // Central Gesture Core Node (Long-Press / Swipe)
                val coreNodeBg = if (isConnected) SpotRed else InkBlack
                val vibrationX = if (isArming) Random.nextInt(-4, 5).dp else 0.dp
                val vibrationY = if (isArming) Random.nextInt(-4, 5).dp else 0.dp

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = vibrationX, y = vibrationY)
                        .size(115.dp)
                        .scale(if (isArming) 1.08f else 1f)
                        .background(coreNodeBg)
                        .border(MangaTokens.ContourThick, InkBlack, RoundedCornerShape(0.dp))
                        .pointerInput(connectionState) {
                            detectTapGestures(
                                onPress = {
                                    // Trigger arming start
                                    isArming = true
                                    armProgress = 0f
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                                    var heldMs = 0L
                                    val armJob = scope.launch {
                                        while (heldMs < 500L) {
                                            delay(20)
                                            heldMs += 20
                                            armProgress = heldMs / 500f
                                        }
                                        // Arm complete -> trigger connection toggle!
                                        isArming = false
                                        armProgress = 0f
                                        onClick()
                                    }

                                    tryAwaitRelease()
                                    // Released early before 500ms
                                    if (heldMs < 500L) {
                                        armJob.cancel()
                                        isArming = false
                                        armProgress = 0f
                                    }
                                }
                            )
                        }
                        .pointerInput(connectionState) {
                            detectDragGestures(
                                onDragStart = {
                                    totalDragY = 0f
                                    isArming = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragEnd = {
                                    if (totalDragY < -100f) { // Swiped UP threshold
                                        onClick()
                                    }
                                    isArming = false
                                    armProgress = 0f
                                },
                                onDragCancel = {
                                    isArming = false
                                    armProgress = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    totalDragY += dragAmount.y
                                    armProgress = (-totalDragY / 150f).coerceIn(0f, 1f)
                                }
                            )
                        }
                        .testTag("connect_v2ray_button")
                ) {
                    // Arm Progress Radial Indicator
                    if (isArming && armProgress > 0f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = PaperSurface,
                                startAngle = -90f,
                                sweepAngle = 360f * armProgress,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx())
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = when (connectionState) {
                                V2RayConnectionState.INTERRUPTED_KILL_SWITCH -> Icons.Default.Warning
                                V2RayConnectionState.CONNECTED -> Icons.Default.Shield
                                else -> Icons.Default.PowerSettingsNew
                            },
                            contentDescription = "Connection Node",
                            tint = PaperSurface,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isConnected) "ONLINE" else if (isArming) "ARMING..." else "CORE NODE",
                            color = PaperSurface,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Gesture Instruction Sub-Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperBackground)
                    .border(MangaTokens.Hairline, InkBlack, RoundedCornerShape(0.dp))
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Gesture",
                    tint = SpotRed,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isConnected) "〔長押しまたは上スワイプで切断〕 LONG-PRESS OR SWIPE UP TO DISCONNECT"
                    else "〔長押しまたは上スワイプで起動〕 LONG-PRESS OR SWIPE UP TO ARM TUNNEL",
                    color = InkBlack,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Functional Telemetry Row (Clean Monospace so it remains readable!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SESSION TIME [経過時間]",
                        color = InkMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (isConnected) formatDuration(connectionDurationSec) else "00:00:00",
                        color = if (isConnected) SpotRed else InkBlack,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "LIVE THROUGHPUT [通信速度]",
                        color = InkMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "↓ ${dlSpeedKbps.toInt()}KB/s  ↑ ${ulSpeedKbps.toInt()}KB/s",
                        color = if (isConnected) SpotRed else InkBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

/**
 * Manga Drawn Ink Onomatopoeia Overlay with rotation and dynamic Japanese text styling.
 */
@Composable
private fun MangaOnomatopoeiaOverlay(
    connectionState: V2RayConnectionState,
    isArming: Boolean,
    throughputRatio: Float
) {
    val (onomatopoeiaText, textRotation, textColor) = when {
        isArming || connectionState == V2RayConnectionState.CONNECTING -> Triple("ゴゴゴゴ...", -8f, SpotRed)
        connectionState == V2RayConnectionState.CONNECTED -> {
            if (throughputRatio > 0.4f) Triple("ギュイイイーン!!", -6f, SpotRed)
            else Triple("ズズズズ...", 4f, InkBlack)
        }
        connectionState == V2RayConnectionState.DISCONNECTING -> Triple("シュッ...", 10f, InkDark)
        else -> Triple("シーン...", -4f, InkMuted) // Disconnected silence
    }

    // Vibration jitter offset for arming/rumble
    val jitterX = if (isArming) Random.nextInt(-3, 4).dp else 0.dp
    val jitterY = if (isArming) Random.nextInt(-3, 4).dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Top Left Drawn Ink Onomatopoeia
        Text(
            text = onomatopoeiaText,
            color = textColor,
            fontSize = if (isArming || connectionState == V2RayConnectionState.CONNECTED) 26.sp else 20.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = jitterX, y = jitterY)
                .rotate(textRotation)
        )

        // Bottom Right Complementary Sound Effect Text
        if (connectionState == V2RayConnectionState.CONNECTED) {
            Text(
                text = "ババババ!!",
                color = InkBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .rotate(8f)
            )
        }
    }
}

/**
 * Moment of Connection Impact Frame (Breaks panel borders with full-bleed radiating ink burst lines!)
 */
@Composable
private fun MangaImpactFrameOverlay() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack) // Stark inverted high contrast black
    ) {
        // Radiating Impact Frame Burst Lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = maxOf(size.width, size.height) * 1.2f
            val numRays = 40

            for (i in 0 until numRays) {
                val angle = (i * 360f / numRays) * (PI / 180f)
                val endX = (center.x + maxRadius * cos(angle)).toFloat()
                val endY = (center.y + maxRadius * sin(angle)).toFloat()

                drawLine(
                    color = PaperSurface,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = if (i % 2 == 0) 8f else 3f
                )
            }
        }

        // Giant Drawn Manga Impact Sound Effect Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ドッギャアアアン!!",
                color = SpotRed,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.rotate(-6f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .background(PaperSurface)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "IMPACT CONNECTION ESTABLISHED!",
                    color = InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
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
