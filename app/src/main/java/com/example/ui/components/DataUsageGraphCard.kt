package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

enum class UsageTimeframe(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class DataUsageBarPoint(
    val label: String,
    val panelTitle: String,
    val downloadMb: Float,
    val uploadMb: Float
) {
    val totalMb: Float get() = downloadMb + uploadMb
}

@Composable
fun DataUsageGraphCard(
    currentSessionDlMb: Double,
    currentSessionUlMb: Double,
    modifier: Modifier = Modifier,
    effectsEnabled: Boolean = true
) {
    var selectedTimeframe by remember { mutableStateOf(UsageTimeframe.DAILY) }

    val dailyData = remember(currentSessionDlMb, currentSessionUlMb) {
        listOf(
            DataUsageBarPoint("Mon", "第7コマ", 320f, 85f),
            DataUsageBarPoint("Tue", "第6コマ", 540f, 120f),
            DataUsageBarPoint("Wed", "第5コマ", 890f, 210f),
            DataUsageBarPoint("Thu", "第4コマ", 420f, 95f),
            DataUsageBarPoint("Fri", "第3コマ", 1250f, 340f),
            DataUsageBarPoint("Sat", "第2コマ", 980f, 280f),
            DataUsageBarPoint("Today", "第1コマ", (620f + currentSessionDlMb.toFloat()), (150f + currentSessionUlMb.toFloat()))
        )
    }

    val weeklyData = remember(currentSessionDlMb) {
        listOf(
            DataUsageBarPoint("Wk 1", "第4コマ", 3200f, 850f),
            DataUsageBarPoint("Wk 2", "第3コマ", 4800f, 1200f),
            DataUsageBarPoint("Wk 3", "第2コマ", 2900f, 710f),
            DataUsageBarPoint("Wk 4", "第1コマ", (5100f + (currentSessionDlMb * 2).toFloat()), 1400f)
        )
    }

    val monthlyData = remember(currentSessionDlMb) {
        listOf(
            DataUsageBarPoint("Feb", "第6コマ", 12.5f * 1024, 3.2f * 1024),
            DataUsageBarPoint("Mar", "第5コマ", 18.2f * 1024, 4.1f * 1024),
            DataUsageBarPoint("Apr", "第4コマ", 15.0f * 1024, 3.8f * 1024),
            DataUsageBarPoint("May", "第3コマ", 22.4f * 1024, 5.6f * 1024),
            DataUsageBarPoint("Jun", "第2コマ", 19.8f * 1024, 4.9f * 1024),
            DataUsageBarPoint("Jul", "第1コマ", (24.1f * 1024 + currentSessionDlMb.toFloat()), 6.2f * 1024)
        )
    }

    val activePoints = when (selectedTimeframe) {
        UsageTimeframe.DAILY -> dailyData
        UsageTimeframe.WEEKLY -> weeklyData
        UsageTimeframe.MONTHLY -> monthlyData
    }

    // Manga Reading Order: Right to Left sequence
    val rtlActivePoints = remember(activePoints) { activePoints.reversed() }

    var selectedBarIndex by remember(selectedTimeframe) { mutableIntStateOf(0) } // Default to newest (Rightmost / First in RTL)
    val selectedPoint = rtlActivePoints.getOrElse(selectedBarIndex) { rtlActivePoints.first() }

    val totalPeriodDlMb = activePoints.sumOf { it.downloadMb.toDouble() }
    val totalPeriodUlMb = activePoints.sumOf { it.uploadMb.toDouble() }
    val maxBarMb = (activePoints.maxOfOrNull { it.totalMb } ?: 100f).coerceAtLeast(10f)

    MangaPanel(
        screentoneDensity = MangaTokens.ScreentoneLight,
        paperGrainEnabled = effectsEnabled,
        handDrawnBordersEnabled = effectsEnabled,
        modifier = modifier
            .fillMaxWidth()
            .testTag("data_usage_graph_card")
    ) {
        Column {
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
                            .background(InkBlack)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DataUsage,
                            contentDescription = "Data Usage",
                            tint = PaperSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HISTORICAL PANELS [右開きコマ sequence]",
                            color = InkBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Manga Reading Order: Right → Left",
                            color = InkDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Timeframe Selector Sharp Tabs
                Row(
                    modifier = Modifier
                        .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                        .background(PaperSurface),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    UsageTimeframe.entries.forEach { tf ->
                        val isSelected = selectedTimeframe == tf
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .background(if (isSelected) InkBlack else PaperSurface)
                                .clickable { selectedTimeframe = tf }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = tf.label.uppercase(),
                                color = if (isSelected) PaperSurface else InkBlack,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Total Usage Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UsageStatBox(
                    title = "Total Download",
                    valueFormatted = formatMbOrGb(totalPeriodDlMb),
                    icon = Icons.Default.Download,
                    modifier = Modifier.weight(1f)
                )
                UsageStatBox(
                    title = "Total Upload",
                    valueFormatted = formatMbOrGb(totalPeriodUlMb),
                    icon = Icons.Default.Upload,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Right-to-Left (RTL) Manga Panel Sequence Carousel
            Text(
                text = "MANGA PANEL SEQUENCE (LATEST ON RIGHT [新コマ])",
                color = InkMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(rtlActivePoints) { idx, pt ->
                    val isSelected = idx == selectedBarIndex
                    val dlHeightRatio = (pt.downloadMb / maxBarMb).coerceIn(0.08f, 1f)
                    val ulHeightRatio = (pt.uploadMb / maxBarMb).coerceIn(0.08f, 1f)

                    MangaHistoryPanelCard(
                        panelNumberLabel = pt.panelTitle,
                        timeLabel = pt.label,
                        downloadMb = pt.downloadMb.toDouble(),
                        uploadMb = pt.uploadMb.toDouble(),
                        dlHeightRatio = dlHeightRatio,
                        ulHeightRatio = ulHeightRatio,
                        isSelected = isSelected,
                        effectsEnabled = effectsEnabled,
                        onClick = { selectedBarIndex = idx }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected Panel Highlight Technical Telemetry
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperSurface)
                    .border(MangaTokens.Hairline, InkBlack, RoundedCornerShape(0.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Selected",
                        tint = SpotRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${selectedPoint.panelTitle} (${selectedPoint.label}):",
                        color = InkBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${formatMbOrGb(selectedPoint.totalMb.toDouble())} (${formatMbOrGb(selectedPoint.downloadMb.toDouble())} ↓ / ${formatMbOrGb(selectedPoint.uploadMb.toDouble())} ↑)",
                    color = SpotRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun MangaHistoryPanelCard(
    panelNumberLabel: String,
    timeLabel: String,
    downloadMb: Double,
    uploadMb: Double,
    dlHeightRatio: Float,
    ulHeightRatio: Float,
    isSelected: Boolean,
    effectsEnabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(85.dp)
            .height(125.dp)
            .background(if (isSelected) SpotRed.copy(alpha = 0.1f) else PaperSurface)
            .border(
                width = if (isSelected) MangaTokens.ContourThick else MangaTokens.ContourMedium,
                color = if (isSelected) SpotRed else InkBlack,
                shape = RoundedCornerShape(0.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = panelNumberLabel,
                    color = if (isSelected) SpotRed else InkMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = timeLabel,
                    color = InkBlack,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Visual Dotted vs Hatched Screentone Bars
            Canvas(modifier = Modifier.fillMaxWidth().height(65.dp)) {
                val w = size.width
                val h = size.height

                val barW = w * 0.38f
                val dlBarH = h * dlHeightRatio
                val ulBarH = h * ulHeightRatio

                // Download Bar (DOTTED SCREEN)
                val dlTopY = h - dlBarH
                drawRect(color = InkBlack, topLeft = Offset(2f, dlTopY), size = Size(barW, dlBarH))
                // White inner dots on download bar
                var dotY = dlTopY + 4f
                while (dotY < h - 2f) {
                    drawCircle(color = PaperSurface, radius = 1.2f, center = Offset(2f + barW / 2f, dotY))
                    dotY += 6f
                }

                // Upload Bar (HATCHED SCREEN)
                val ulX = w - barW - 2f
                val ulTopY = h - ulBarH
                drawRect(color = SpotRed, topLeft = Offset(ulX, ulTopY), size = Size(barW, ulBarH))
                // Diagonal hatch lines
                var hatchY = ulTopY
                while (hatchY < h) {
                    drawLine(
                        color = PaperSurface,
                        start = Offset(ulX, hatchY),
                        end = Offset(ulX + barW, hatchY + 4f),
                        strokeWidth = 1.2f
                    )
                    hatchY += 5f
                }
            }

            Text(
                text = formatMbOrGb(downloadMb + uploadMb),
                color = if (isSelected) SpotRed else InkBlack,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun UsageStatBox(
    title: String,
    valueFormatted: String,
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
                    .size(30.dp)
                    .background(InkBlack)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = PaperSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = InkMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = valueFormatted,
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

private fun formatMbOrGb(mb: Double): String {
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}
