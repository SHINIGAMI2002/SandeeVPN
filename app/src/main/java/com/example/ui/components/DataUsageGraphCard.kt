package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class UsageTimeframe(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class DataUsageBarPoint(
    val label: String,
    val downloadMb: Float,
    val uploadMb: Float
) {
    val totalMb: Float get() = downloadMb + uploadMb
}

@Composable
fun DataUsageGraphCard(
    currentSessionDlMb: Double,
    currentSessionUlMb: Double,
    modifier: Modifier = Modifier
) {
    var selectedTimeframe by remember { mutableStateOf(UsageTimeframe.DAILY) }

    // Mock realistic consumption histories for Daily, Weekly, Monthly
    val dailyData = remember(currentSessionDlMb, currentSessionUlMb) {
        listOf(
            DataUsageBarPoint("Mon", 320f, 85f),
            DataUsageBarPoint("Tue", 540f, 120f),
            DataUsageBarPoint("Wed", 890f, 210f),
            DataUsageBarPoint("Thu", 420f, 95f),
            DataUsageBarPoint("Fri", 1250f, 340f),
            DataUsageBarPoint("Sat", 980f, 280f),
            DataUsageBarPoint("Today", (620f + currentSessionDlMb.toFloat()), (150f + currentSessionUlMb.toFloat()))
        )
    }

    val weeklyData = remember(currentSessionDlMb) {
        listOf(
            DataUsageBarPoint("Wk 1", 3200f, 850f),
            DataUsageBarPoint("Wk 2", 4800f, 1200f),
            DataUsageBarPoint("Wk 3", 2900f, 710f),
            DataUsageBarPoint("Wk 4", (5100f + (currentSessionDlMb * 2).toFloat()), 1400f)
        )
    }

    val monthlyData = remember(currentSessionDlMb) {
        listOf(
            DataUsageBarPoint("Feb", 12.5f * 1024, 3.2f * 1024),
            DataUsageBarPoint("Mar", 18.2f * 1024, 4.1f * 1024),
            DataUsageBarPoint("Apr", 15.0f * 1024, 3.8f * 1024),
            DataUsageBarPoint("May", 22.4f * 1024, 5.6f * 1024),
            DataUsageBarPoint("Jun", 19.8f * 1024, 4.9f * 1024),
            DataUsageBarPoint("Jul", (24.1f * 1024 + currentSessionDlMb.toFloat()), 6.2f * 1024)
        )
    }

    val activePoints = when (selectedTimeframe) {
        UsageTimeframe.DAILY -> dailyData
        UsageTimeframe.WEEKLY -> weeklyData
        UsageTimeframe.MONTHLY -> monthlyData
    }

    var selectedBarIndex by remember(selectedTimeframe) { mutableIntStateOf(activePoints.lastIndex) }
    val selectedPoint = activePoints.getOrElse(selectedBarIndex) { activePoints.last() }

    val totalPeriodDlMb = activePoints.sumOf { it.downloadMb.toDouble() }
    val totalPeriodUlMb = activePoints.sumOf { it.uploadMb.toDouble() }
    val maxBarMb = (activePoints.maxOfOrNull { it.totalMb } ?: 100f).coerceAtLeast(10f)

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(28.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
            .testTag("data_usage_graph_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Header & Timeframe Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DataUsage,
                            contentDescription = "Data Usage",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DATA USAGE STATS",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Real-Time Consumption",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Timeframe Selector Chips
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkSurfaceVariant)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    UsageTimeframe.entries.forEach { tf ->
                        val isSelected = selectedTimeframe == tf
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) NeonCyan else Color.Transparent)
                                .clickable { selectedTimeframe = tf }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tf.label,
                                color = if (isSelected) Color(0xFF381E72) else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Total Usage Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UsageStatBox(
                    title = "Total Download",
                    valueFormatted = formatMbOrGb(totalPeriodDlMb),
                    icon = Icons.Default.Download,
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                UsageStatBox(
                    title = "Total Upload",
                    valueFormatted = formatMbOrGb(totalPeriodUlMb),
                    icon = Icons.Default.Upload,
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Highlight Tooltip Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1D1F23))
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Highlight",
                        tint = ElectricPurple,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Selected (${selectedPoint.label}):",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "${formatMbOrGb(selectedPoint.totalMb.toDouble())} (${formatMbOrGb(selectedPoint.downloadMb.toDouble())} ↓ / ${formatMbOrGb(selectedPoint.uploadMb.toDouble())} ↑)",
                    color = NeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas Interactive Bar Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF15171A))
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(activePoints) {
                            detectTapGestures { offset ->
                                val barWidth = size.width / activePoints.size
                                val index = (offset.x / barWidth).toInt().coerceIn(0, activePoints.lastIndex)
                                selectedBarIndex = index
                            }
                        }
                ) {
                    val widthPx = size.width
                    val heightPx = size.height
                    val barCount = activePoints.size
                    val spacing = widthPx * 0.08f / barCount
                    val barWidth = (widthPx - spacing * (barCount + 1)) / barCount

                    // Draw baseline background grid lines
                    val gridLines = 3
                    for (i in 1..gridLines) {
                        val y = heightPx * (i.toFloat() / (gridLines + 1))
                        drawLine(
                            color = Color(0xFF2A2D32),
                            start = Offset(0f, y),
                            end = Offset(widthPx, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw Bars
                    activePoints.forEachIndexed { index, point ->
                        val x = spacing + index * (barWidth + spacing)
                        val totalHeight = (point.totalMb / maxBarMb) * (heightPx - 30f)
                        val dlHeight = (point.downloadMb / maxBarMb) * (heightPx - 30f)
                        val ulHeight = (point.uploadMb / maxBarMb) * (heightPx - 30f)

                        val topY = heightPx - 20f - totalHeight
                        val isSelected = index == selectedBarIndex

                        // Download Bar (Cyan gradient)
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = if (isSelected)
                                    listOf(NeonCyan, Color(0xFF8000FF))
                                else
                                    listOf(NeonCyan.copy(alpha = 0.7f), DarkSurfaceVariant)
                            ),
                            topLeft = Offset(x, topY),
                            size = Size(barWidth, totalHeight),
                            cornerRadius = CornerRadius(8f, 8f)
                        )

                        // Upload Overlay Segment on Top (Emerald green)
                        if (ulHeight > 0) {
                            drawRoundRect(
                                color = if (isSelected) EmeraldGreen else EmeraldGreen.copy(alpha = 0.7f),
                                topLeft = Offset(x, topY),
                                size = Size(barWidth, ulHeight.coerceAtMost(totalHeight)),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }

                        // Selected indicator glow top line
                        if (isSelected) {
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = Offset(x + barWidth / 2f, topY)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chart X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                activePoints.forEachIndexed { index, point ->
                    val isSelected = index == selectedBarIndex
                    Text(
                        text = point.label,
                        color = if (isSelected) NeonCyan else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { selectedBarIndex = index }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Protocol Transfer Breakdown Bar
            Column {
                Text(
                    text = "PROTOCOL USAGE BREAKDOWN",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                ) {
                    Box(modifier = Modifier.weight(0.48f).fillMaxSize().background(NeonCyan))
                    Box(modifier = Modifier.weight(0.30f).fillMaxSize().background(EmeraldGreen))
                    Box(modifier = Modifier.weight(0.14f).fillMaxSize().background(ElectricPurple))
                    Box(modifier = Modifier.weight(0.08f).fillMaxSize().background(Color(0xFFFFB74D)))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProtocolLegendItem("VLESS (48%)", NeonCyan)
                    ProtocolLegendItem("VMess (30%)", EmeraldGreen)
                    ProtocolLegendItem("Trojan (14%)", ElectricPurple)
                    ProtocolLegendItem("SS (8%)", Color(0xFFFFB74D))
                }
            }
        }
    }
}

@Composable
private fun UsageStatBox(
    title: String,
    valueFormatted: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceVariant)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = valueFormatted,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProtocolLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp
        )
    }
}

private fun formatMbOrGb(mb: Double): String {
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}
