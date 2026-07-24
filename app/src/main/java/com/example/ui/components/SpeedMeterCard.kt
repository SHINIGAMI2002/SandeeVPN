package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SpeedMeterCard(
    downloadKbps: Double,
    uploadKbps: Double,
    totalDlMb: Double,
    totalUlMb: Double,
    waveform: List<Float>,
    modifier: Modifier = Modifier,
    effectsEnabled: Boolean = true
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Smooth 60fps tick animation driven only when STARTED/RESUMED (zero battery drain in background)
    var animPhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(lifecycleOwner) {
        while (true) {
            withFrameNanos { frameTimeNanos ->
                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    animPhase = (frameTimeNanos / 100000000f) % (2f * PI.toFloat())
                }
            }
        }
    }

    MangaPanel(
        screentoneDensity = MangaTokens.ScreentoneLight,
        paperGrainEnabled = effectsEnabled,
        handDrawnBordersEnabled = effectsEnabled,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Download Speed Tile
                SpeedTile(
                    label = "DOWNLOAD",
                    japaneseLabel = "下り [DOT]",
                    speedFormatted = formatSpeed(downloadKbps),
                    totalFormatted = formatData(totalDlMb),
                    icon = Icons.Default.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Upload Speed Tile
                SpeedTile(
                    label = "UPLOAD",
                    japaneseLabel = "上り [HATCH]",
                    speedFormatted = formatSpeed(uploadKbps),
                    totalFormatted = formatData(totalUlMb),
                    icon = Icons.Default.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Waveform Canvas Chart Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "INKED THROUGHPUT WAVEFORM [描画帯域]",
                    color = InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "↓ ${downloadKbps.toInt()} / ↑ ${uploadKbps.toInt()} KB/s",
                    color = InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Real-time Canvas Throughput Plotter: Variable Hand-Drawn Inked Stroke + Distinct Dotted vs Hatched Screentone Fills
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(PaperSurface)
                    .handDrawnInkBorder(enabled = effectsEnabled, strokeWidth = MangaTokens.ContourMedium)
                    .paperGrainOverlay(enabled = effectsEnabled)
                    .padding(4.dp)
                    .testTag("inked_throughput_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val widthPx = size.width
                    val heightPx = size.height

                    // 1. Subtle Paper Grid Background
                    val gridCols = 8
                    val gridRows = 4
                    for (c in 1 until gridCols) {
                        val x = widthPx * (c.toFloat() / gridCols)
                        drawLine(
                            color = InkBlack.copy(alpha = 0.08f),
                            start = Offset(x, 0f),
                            end = Offset(x, heightPx),
                            strokeWidth = 1f
                        )
                    }
                    for (r in 1 until gridRows) {
                        val y = heightPx * (r.toFloat() / gridRows)
                        drawLine(
                            color = InkBlack.copy(alpha = 0.08f),
                            start = Offset(0f, y),
                            end = Offset(widthPx, y),
                            strokeWidth = 1f
                        )
                    }

                    if (waveform.size > 1) {
                        val maxVal = waveform.maxOrNull()?.coerceAtLeast(100f) ?: 100f
                        val dx = widthPx / (waveform.size - 1)

                        // Construct Download Curve Path
                        val dlPath = Path()
                        // Construct Upload Curve Path (Lower magnitude for contrast)
                        val ulPath = Path()

                        waveform.forEachIndexed { i, valKbps ->
                            val x = i * dx
                            val dlRatio = (valKbps / maxVal).coerceIn(0f, 1f)
                            val ulRatio = ((valKbps * 0.45f) / maxVal).coerceIn(0f, 1f)

                            // Subtle hand-drawn jitter perturbation
                            val jitter = sin(animPhase + i * 0.5f) * 2f
                            val dlY = (heightPx - (dlRatio * (heightPx - 10f)) - 5f + jitter).coerceIn(2f, heightPx - 2f)
                            val ulY = (heightPx - (ulRatio * (heightPx - 10f)) - 5f - jitter).coerceIn(2f, heightPx - 2f)

                            if (i == 0) {
                                dlPath.moveTo(x, dlY)
                                ulPath.moveTo(x, ulY)
                            } else {
                                dlPath.lineTo(x, dlY)
                                ulPath.lineTo(x, ulY)
                            }
                        }

                        // Closed paths for Screentone Area Fill
                        val dlFillPath = Path().apply {
                            addPath(dlPath)
                            lineTo(widthPx, heightPx)
                            lineTo(0f, heightPx)
                            close()
                        }

                        val ulFillPath = Path().apply {
                            addPath(ulPath)
                            lineTo(widthPx, heightPx)
                            lineTo(0f, heightPx)
                            close()
                        }

                        // 2. Download Screentone Area Fill: DOTTED HALFTONE MATRIX
                        val dlRatioVal = (downloadKbps / 4000.0).toFloat().coerceIn(0.1f, 0.85f)
                        clipPath(dlFillPath) {
                            val dotSpacing = 8.dp.toPx()
                            val dotRadius = dotSpacing * (0.15f + (dlRatioVal * 0.25f))
                            var y = dotSpacing / 2f
                            while (y < heightPx) {
                                var x = dotSpacing / 2f
                                while (x < widthPx) {
                                    drawCircle(
                                        color = InkBlack.copy(alpha = 0.22f),
                                        radius = dotRadius,
                                        center = Offset(x, y)
                                    )
                                    x += dotSpacing
                                }
                                y += dotSpacing
                            }
                        }

                        // 3. Upload Screentone Area Fill: HATCHED DIAGONAL PARALLEL LINES
                        val ulRatioVal = (uploadKbps / 2000.0).toFloat().coerceIn(0.1f, 0.85f)
                        clipPath(ulFillPath) {
                            val hatchSpacing = 10.dp.toPx() / (0.6f + ulRatioVal)
                            var offset = -heightPx
                            while (offset < widthPx + heightPx) {
                                drawLine(
                                    color = SpotRed.copy(alpha = 0.35f),
                                    start = Offset(offset, heightPx),
                                    end = Offset(offset + heightPx, 0f),
                                    strokeWidth = 2f
                                )
                                offset += hatchSpacing
                            }
                        }

                        // 4. Inked Stroke Lines with Variable Hand-Drawn Weight
                        // Primary Download Ink Stroke (Bold variable ink)
                        drawPath(
                            path = dlPath,
                            color = InkBlack,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Accent Upload Ink Stroke (Spot Red variable stroke)
                        drawPath(
                            path = ulPath,
                            color = SpotRed,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedTile(
    label: String,
    japaneseLabel: String,
    speedFormatted: String,
    totalFormatted: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PaperSurface)
            .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .background(InkBlack)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PaperSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        color = InkMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = japaneseLabel,
                        color = SpotRed,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = speedFormatted,
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Tot: $totalFormatted",
                    color = InkDark,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

private fun formatSpeed(kbps: Double): String {
    return if (kbps >= 1024.0) {
        String.format(Locale.US, "%.2f MB/s", kbps / 1024.0)
    } else {
        String.format(Locale.US, "%.1f KB/s", kbps)
    }
}

private fun formatData(mb: Double): String {
    return if (mb >= 1024.0) {
        String.format(Locale.US, "%.2f GB", mb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}
