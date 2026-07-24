package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

@Composable
fun KillSwitchBanner(
    isBlocked: Boolean,
    isKillSwitchEnabled: Boolean,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isBlocked && !isKillSwitchEnabled) return

    val borderColor = if (isBlocked) SpotRed else InkBlack
    val title = if (isBlocked) "KILL SWITCH ACTIVATED [緊急遮断]" else "KILL SWITCH ACTIVE [遮断保護]"
    val subtitle = if (isBlocked)
        "Connection interrupted! Internet traffic is safely isolated to prevent real IP leaks."
    else
        "Traffic leak protection is guarding your DNS and real IP address."

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(PaperSurface)
            .border(
                width = if (isBlocked) MangaTokens.ContourThick else MangaTokens.ContourMedium,
                color = borderColor,
                shape = RoundedCornerShape(0.dp)
            )
            .screentoneBackground(
                density = if (isBlocked) MangaTokens.ScreentoneMedium else MangaTokens.ScreentoneLight,
                dotColor = if (isBlocked) SpotRed.copy(alpha = 0.25f) else InkBlack.copy(alpha = 0.15f)
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .background(if (isBlocked) SpotRed else InkBlack)
            ) {
                Icon(
                    imageVector = if (isBlocked) Icons.Default.Warning else Icons.Default.Shield,
                    contentDescription = "Kill Switch Status",
                    tint = PaperSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isBlocked) SpotRed else InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = InkDark,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (isBlocked) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(SpotRed)
                        .border(MangaTokens.Hairline, InkBlack, RoundedCornerShape(0.dp))
                        .clickable(onClick = onReset)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "UNBLOCK",
                        color = PaperSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
