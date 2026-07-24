package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class TutorialGuideItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badge: String,
    val steps: List<GuideStep>,
    val quickActionLabel: String? = null,
    val quickActionRoute: String? = null
)

data class GuideStep(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val tip: String? = null
)

@Composable
fun GuidesScreen(
    onNavigateToRoute: (String) -> Unit = {}
) {
    val guides = remember {
        listOf(
            TutorialGuideItem(
                id = "vpn_basics",
                title = "What is V2Ray & How VPN Works",
                subtitle = "Learn packet obfuscation, encryption, and bypassing censors",
                icon = Icons.Default.Lock,
                badge = "ESSENTIAL",
                steps = listOf(
                    GuideStep(
                        stepNumber = 1,
                        title = "Virtual Private Network (VPN) Concept",
                        description = "A VPN establishes an encrypted tunnel between your Android device and a remote server. All network traffic passes through this tunnel, hiding your original IP address.",
                        tip = "Protects public Wi-Fi connections from sniffing and snooping."
                    ),
                    GuideStep(
                        stepNumber = 2,
                        title = "Why V2Ray Protocol?",
                        description = "Traditional VPNs (OpenVPN, WireGuard) are easily identified by Deep Packet Inspection (DPI). V2Ray (VMess/VLESS/Trojan) disguises traffic as regular HTTPS web browsing.",
                        tip = "Supports WebSocket, gRPC, and TLS camouflage for maximum stealth."
                    ),
                    GuideStep(
                        stepNumber = 3,
                        title = "Encryption & Anonymity",
                        description = "Your outgoing requests are wrapped in AES-128-GCM or ChaCha20-Poly1305 encryption before leaving the device. Even ISPs only see encrypted TLS streams.",
                        tip = "Use VLESS with TLS or gRPC transport for optimal speed & privacy."
                    )
                ),
                quickActionLabel = "Select Server Node",
                quickActionRoute = "servers"
            ),
            TutorialGuideItem(
                id = "connection_setup",
                title = "Setting Up & Importing Connections",
                subtitle = "Import nodes via QR scanner, subscription link, or manual fields",
                icon = Icons.Default.QrCode,
                badge = "BEGINNER",
                steps = listOf(
                    GuideStep(
                        stepNumber = 1,
                        title = "QR Code Live Scanner",
                        description = "Tap 'QR Import' in the bottom navigation bar. Point your camera at any V2Ray, VMess, VLESS, or Trojan QR code to instantly parse and add the node.",
                        tip = "You can also pick a saved QR image from your photo gallery."
                    ),
                    GuideStep(
                        stepNumber = 2,
                        title = "Direct URI Clipboard Paste",
                        description = "Copy a server config link starting with vmess://, vless://, trojan://, or ss://, then paste it into the URI import field.",
                        tip = "Tap 'Paste Clipboard' to auto-populate from your phone clipboard."
                    ),
                    GuideStep(
                        stepNumber = 3,
                        title = "Manual Configuration",
                        description = "Tap '+' on the Servers tab to open the advanced manual configuration dialog for custom domain, port, UUID, alter ID, and transport type.",
                        tip = "Field validation auto-checks domain format, port numbers, and UUID length."
                    )
                ),
                quickActionLabel = "Open QR Scanner",
                quickActionRoute = "scan_import"
            ),
            TutorialGuideItem(
                id = "statistics_guide",
                title = "Understanding Speed & Data Statistics",
                subtitle = "Interpret latency (ping ms), speed graphs, and usage history",
                icon = Icons.Default.Speed,
                badge = "ANALYTICS",
                steps = listOf(
                    GuideStep(
                        stepNumber = 1,
                        title = "Server Latency / Ping (ms)",
                        description = "Ping measures response round-trip time in milliseconds. Lower ping means faster connection setup. Green (<80ms) is ideal for gaming and streaming.",
                        tip = "Tap 'Ping All' on the Servers screen to refresh live latency."
                    ),
                    GuideStep(
                        stepNumber = 2,
                        title = "Real-Time Throughput Meters",
                        description = "The Dashboard features live speed gauges for Download (KB/s or MB/s) and Upload bandwidth along with a real-time waveform display.",
                        tip = "Waveform fluctuations reflect active internet activity."
                    ),
                    GuideStep(
                        stepNumber = 3,
                        title = "Data Usage Analytics Graph",
                        description = "Monitor your total data consumption over time. Switch between Daily (7-day history), Weekly, and Monthly views to track bandwidth consumption.",
                        tip = "Examine protocol breakdowns to see which protocol transfers the most data."
                    )
                ),
                quickActionLabel = "View Data Usage",
                quickActionRoute = "dashboard"
            ),
            TutorialGuideItem(
                id = "kill_switch_guide",
                title = "Kill Switch & Leak Prevention",
                subtitle = "Prevent DNS and IP leaks when unexpected disconnections occur",
                icon = Icons.Default.Security,
                badge = "SECURITY",
                steps = listOf(
                    GuideStep(
                        stepNumber = 1,
                        title = "What is a Kill Switch?",
                        description = "If your VPN connection drops unexpectedly, your device might revert to raw cellular or Wi-Fi data, leaking your real IP address. The Kill Switch instantly blocks non-VPN traffic.",
                        tip = "Enable Kill Switch in the Kill Switch tab for maximum privacy."
                    ),
                    GuideStep(
                        stepNumber = 2,
                        title = "Real-Time Leak Shield Indicator",
                        description = "The application actively monitors network interface state. When traffic is protected, the status shows 'IP & DNS Protected'.",
                        tip = "Use the Leak Test Simulator on the Kill Switch screen to safely test drop recovery."
                    )
                ),
                quickActionLabel = "Configure Kill Switch",
                quickActionRoute = "kill_switch"
            ),
            TutorialGuideItem(
                id = "advanced_customization",
                title = "Advanced Server Settings & Protocols",
                subtitle = "Configure AlterID, Security ciphers, SNI camouflage, and transport",
                icon = Icons.Default.Tune,
                badge = "ADVANCED",
                steps = listOf(
                    GuideStep(
                        stepNumber = 1,
                        title = "UUID & AlterID Parameters",
                        description = "UUID acts as your secret security key. AlterID is a VMess legacy parameter—modern V2Ray servers recommend setting AlterID to 0.",
                        tip = "Ensure UUID matches your V2Ray server configuration exactly."
                    ),
                    GuideStep(
                        stepNumber = 2,
                        title = "Transport Layers (gRPC, WS, TCP)",
                        description = "WebSocket (ws) allows proxying through Cloudflare CDN. gRPC provides efficient multiplexing with minimal overhead. TCP is standard direct transport.",
                        tip = "gRPC with TLS is recommended for high-bandwidth streaming."
                    ),
                    GuideStep(
                        stepNumber = 3,
                        title = "SNI Camouflage (Server Name Indication)",
                        description = "SNI specifies the hostname during TLS handshake. Camouflaging SNI with popular domain names helps bypass strict firewall filters.",
                        tip = "Enable TLS and set SNI Host to match your server's domain certificate."
                    )
                ),
                quickActionLabel = "Open Settings",
                quickActionRoute = "settings"
            )
        )
    }

    var expandedItemId by remember { mutableStateOf<String?>("vpn_basics") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("guides_screen_container")
    ) {
        // Top Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Guides",
                    tint = NeonCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "V2Ray Guides & Tutorials",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Beginner guides, protocols, and security tips",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(guides) { _, item ->
                val isExpanded = expandedItemId == item.id
                val rotateAngle by animateFloatAsState(if (isExpanded) 180f else 0f, label = "rotate")

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(if (isExpanded) 1.5.dp else 1.dp, if (isExpanded) NeonCyan else CardBorder, RoundedCornerShape(24.dp))
                        .testTag("guide_card_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Header bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedItemId = if (isExpanded) null else item.id
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isExpanded) ElectricPurple else DarkSurfaceVariant)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (isExpanded) Color(0xFF381E72) else NeonCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.title,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonCyan.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = item.badge,
                                            color = NeonCyan,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.subtitle,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = "Expand",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .rotate(rotateAngle)
                                    .size(24.dp)
                            )
                        }

                        // Expanded content
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                item.steps.forEach { step ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldGreen.copy(alpha = 0.2f))
                                                .border(1.dp, EmeraldGreen, CircleShape)
                                        ) {
                                            Text(
                                                text = "${step.stepNumber}",
                                                color = EmeraldGreen,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = step.title,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = step.description,
                                                color = TextSecondary,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            )

                                            if (step.tip != null) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(DarkSurfaceVariant)
                                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lightbulb,
                                                        contentDescription = "Tip",
                                                        tint = NeonCyan,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = step.tip,
                                                        color = TextPrimary,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (item.quickActionLabel != null && item.quickActionRoute != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { onNavigateToRoute(item.quickActionRoute) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                    ) {
                                        Text(
                                            text = item.quickActionLabel,
                                            color = Color(0xFF381E72),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Color(0xFF381E72),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
