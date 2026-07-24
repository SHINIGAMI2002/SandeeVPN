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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaPanel
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val autoSwitchEnabled by viewModel.serviceManager.autoSwitchEnabled.collectAsStateWithLifecycle()
    val mangaEffectsEnabled by viewModel.mangaEffectsEnabled.collectAsStateWithLifecycle()
    val misalignedPrintEnabled by viewModel.misalignedPrintEnabled.collectAsStateWithLifecycle()

    var autoConnectOnLaunch by remember { mutableStateOf(true) }
    var bypassLocalLan by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MangaTokens.GutterMedium)
            .testTag("settings_screen")
    ) {
        Text(
            text = "PREFERENCES & ROUTING [設定]",
            color = InkBlack,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Configure routing rules, automatic connection behavior, and ink aesthetics",
            color = InkMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Connection Behavior Card
        MangaPanel(
            screentoneDensity = 0f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text("TUNNEL BEHAVIOR [動作設定]", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    icon = Icons.Default.PowerSettingsNew,
                    title = "Auto-Connect on Launch",
                    subtitle = "Automatically establish V2Ray tunnel when app opens",
                    checked = autoConnectOnLaunch,
                    onCheckedChange = { autoConnectOnLaunch = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    icon = Icons.Default.AutoAwesome,
                    title = "Auto Server Selector",
                    subtitle = "Switch to lowest latency node if current server degrades",
                    checked = autoSwitchEnabled,
                    onCheckedChange = { viewModel.toggleAutoSwitch(it) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    icon = Icons.Default.CallSplit,
                    title = "Bypass Local LAN Traffic",
                    subtitle = "Directly route 192.168.x.x local devices around VPN",
                    checked = bypassLocalLan,
                    onCheckedChange = { bypassLocalLan = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // UI & Appearance Card
        MangaPanel(
            screentoneDensity = MangaTokens.ScreentoneLight,
            paperGrainEnabled = mangaEffectsEnabled,
            handDrawnBordersEnabled = mangaEffectsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text("MANGA DESIGN SYSTEM [描画仕様]", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    icon = Icons.Default.DarkMode,
                    title = "Paper Grain & Ink Irregularity",
                    subtitle = "Organic paper texture overlay & hand-drawn contour lines",
                    checked = mangaEffectsEnabled,
                    onCheckedChange = { viewModel.toggleMangaEffects(it) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingSwitchRow(
                    icon = Icons.Default.DarkMode,
                    title = "Misaligned Spot-Color Print",
                    subtitle = "Slight registration offset on active spot red accents",
                    checked = misalignedPrintEnabled,
                    onCheckedChange = { viewModel.toggleMisalignedPrint(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Maintenance Card
        MangaPanel(
            screentoneDensity = 0f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text("MAINTENANCE [点検]", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)

                Spacer(modifier = Modifier.height(10.dp))

                MangaButton(
                    text = "RE-INDEX NODE LATENCY & RESET LOGS [初期化]",
                    onClick = { viewModel.testPingAll() },
                    isSecondary = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(InkBlack)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = PaperSurface, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(text = title, color = InkBlack, fontSize = 13.sp, fontWeight = FontWeight.Black)
                Text(text = subtitle, color = InkDark, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PaperSurface,
                checkedTrackColor = SpotRed,
                uncheckedThumbColor = InkMuted,
                uncheckedTrackColor = PaperSurface
            )
        )
    }
}
