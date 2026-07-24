package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.V2RayServer
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningCoral
import com.example.util.V2RayUriParser

@Composable
fun ManualServerDialog(
    serverToEdit: V2RayServer? = null,
    onDismiss: () -> Unit,
    onSave: (V2RayServer) -> Unit
) {
    val protocols = listOf("VLESS", "VMess", "Trojan", "Shadowsocks")
    val networks = listOf("tcp", "ws", "grpc", "kcp")
    val securityProtocols = listOf("auto", "aes-128-gcm", "chacha20-poly1305", "none")

    var selectedProtocol by remember { mutableStateOf(serverToEdit?.protocol ?: "VLESS") }
    var name by remember { mutableStateOf(serverToEdit?.name ?: "Custom V2Ray Server") }
    var serverHost by remember { mutableStateOf(serverToEdit?.server ?: "") }
    var portText by remember { mutableStateOf((serverToEdit?.port ?: 443).toString()) }
    var uuidOrPass by remember { mutableStateOf(serverToEdit?.uuidOrPassword ?: "") }
    var alterIdText by remember { mutableStateOf((serverToEdit?.alterId ?: 0).toString()) }
    var selectedSecurity by remember { mutableStateOf(serverToEdit?.security ?: "auto") }
    var network by remember { mutableStateOf(serverToEdit?.network ?: "ws") }
    var path by remember { mutableStateOf(serverToEdit?.path ?: "/") }
    var sniHost by remember { mutableStateOf(serverToEdit?.sniHost ?: "") }
    var tlsEnabled by remember { mutableStateOf(serverToEdit?.tls ?: true) }

    // Validation State
    val isHostValid by remember(serverHost) {
        derivedStateOf { serverHost.isNotBlank() && !serverHost.contains(" ") }
    }
    val portInt = portText.toIntOrNull()
    val isPortValid by remember(portText) {
        derivedStateOf { portInt != null && portInt in 1..65535 }
    }
    val alterIdInt = alterIdText.toIntOrNull()
    val isAlterIdValid by remember(alterIdText) {
        derivedStateOf { alterIdInt != null && alterIdInt in 0..65535 }
    }
    val isUuidValid by remember(uuidOrPass, selectedProtocol) {
        derivedStateOf {
            if (selectedProtocol == "VLESS" || selectedProtocol == "VMess") {
                uuidOrPass.trim().length >= 16 // UUID length validation check
            } else {
                uuidOrPass.isNotBlank()
            }
        }
    }

    val isFormValid by remember(isHostValid, isPortValid, isAlterIdValid, isUuidValid) {
        derivedStateOf { isHostValid && isPortValid && isAlterIdValid && isUuidValid }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
                .testTag("manual_server_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (serverToEdit == null) "ADD MANUAL V2RAY NODE" else "EDIT V2RAY NODE",
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkBackground)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isFormValid) "Config Valid" else "Incomplete",
                            color = if (isFormValid) EmeraldGreen else WarningCoral,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Protocol Selector
                Text("PROTOCOL TYPE", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(protocols) { proto ->
                        val isSel = selectedProtocol.equals(proto, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) NeonCyan else DarkBackground)
                                .clickable { selectedProtocol = proto }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(text = proto, color = if (isSel) Color(0xFF381E72) else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                SettingExplanation("VLESS & VMess are standard V2Ray proxy protocols. Trojan disguises as HTTPS web traffic.")

                Spacer(modifier = Modifier.height(12.dp))

                // Node Name
                FormTextField(
                    label = "Node Name",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "e.g. Tokyo High Speed Node",
                    explanation = "A descriptive title for identifying this server in your list."
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Host & Port Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormTextField(
                        label = "Server Address *",
                        value = serverHost,
                        onValueChange = { serverHost = it },
                        placeholder = "sub.domain.com or IP",
                        isError = !isHostValid && serverHost.isNotEmpty(),
                        errorMsg = "Invalid host address or spaces found",
                        explanation = "Target remote server IP address or domain name.",
                        modifier = Modifier.weight(1.8f)
                    )
                    FormTextField(
                        label = "Port *",
                        value = portText,
                        onValueChange = { portText = it },
                        placeholder = "443",
                        isError = !isPortValid && portText.isNotEmpty(),
                        errorMsg = "Port must be 1-65535",
                        explanation = "Port number (1-65535).",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // UUID / Password
                FormTextField(
                    label = if (selectedProtocol == "Trojan" || selectedProtocol == "Shadowsocks") "Password *" else "User ID (UUID) *",
                    value = uuidOrPass,
                    onValueChange = { uuidOrPass = it },
                    isError = !isUuidValid && uuidOrPass.isNotEmpty(),
                    errorMsg = if (selectedProtocol == "Trojan") "Password cannot be blank" else "Invalid UUID string format",
                    placeholder = if (selectedProtocol == "Trojan") "SecretPassword123" else "e1a90c33-4f80-4965-b1a8-8e6d67b2d111",
                    explanation = if (selectedProtocol == "Trojan") "Secret authentication key configured on Trojan server." else "128-bit unique client UUID for authenticating with V2Ray core."
                )

                if (selectedProtocol == "VMess") {
                    Spacer(modifier = Modifier.height(10.dp))
                    FormTextField(
                        label = "Alter ID",
                        value = alterIdText,
                        onValueChange = { alterIdText = it },
                        placeholder = "0",
                        isError = !isAlterIdValid && alterIdText.isNotEmpty(),
                        errorMsg = "Alter ID must be 0-65535",
                        explanation = "Legacy VMess request padding parameter. Modern V2Ray servers require 0.",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Security Protocol Ciphers
                Text("SECURITY PROTOCOL (CIPHER)", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(securityProtocols) { sec ->
                        val isSel = selectedSecurity.equals(sec, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) NeonCyan else DarkBackground)
                                .clickable { selectedSecurity = sec }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = sec, color = if (isSel) Color(0xFF381E72) else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                SettingExplanation("Encryption cipher algorithm used for obfuscating payload packet streams.")

                Spacer(modifier = Modifier.height(12.dp))

                // Transport Network
                Text("NETWORK TRANSPORT TYPE", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(networks) { net ->
                        val isSel = network.equals(net, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) EmeraldGreen else DarkBackground)
                                .clickable { network = net }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = net.uppercase(), color = if (isSel) DarkBackground else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                SettingExplanation("Transport layer: WebSocket (ws) allows CDN proxying; gRPC offers high multiplex speed.")

                Spacer(modifier = Modifier.height(10.dp))

                // Path & SNI
                FormTextField(
                    label = "WebSocket / gRPC Path",
                    value = path,
                    onValueChange = { path = it },
                    placeholder = "/",
                    explanation = "HTTP request path used during WebSocket or gRPC transport handshake."
                )

                Spacer(modifier = Modifier.height(10.dp))

                FormTextField(
                    label = "SNI Host (Server Name Indication)",
                    value = sniHost,
                    onValueChange = { sniHost = it },
                    placeholder = "sni.domain.com",
                    explanation = "Camouflaged domain sent during TLS handshake to disguise traffic."
                )

                Spacer(modifier = Modifier.height(12.dp))

                // TLS Switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TLS Encryption", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Wraps connection in TLS certificate layer", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = tlsEnabled,
                        onCheckedChange = { tlsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkBackground,
                            checkedTrackColor = EmeraldGreen
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Text("Cancel", color = TextSecondary, fontSize = 12.sp)
                    }

                    Button(
                        enabled = isFormValid,
                        onClick = {
                            if (isFormValid) {
                                val pInt = portInt ?: 443
                                val aInt = alterIdInt ?: 0
                                val countryCode = if (serverHost.contains(".jp") || name.contains("Japan")) "JP" else "SG"
                                val flag = V2RayUriParser.countryCodeToFlag(countryCode)

                                val newServer = (serverToEdit ?: V2RayServer(
                                    name = name,
                                    protocol = selectedProtocol,
                                    server = serverHost,
                                    port = pInt,
                                    uuidOrPassword = uuidOrPass
                                )).copy(
                                    name = if (name.isEmpty()) "Custom Node" else name,
                                    protocol = selectedProtocol,
                                    server = serverHost,
                                    port = pInt,
                                    uuidOrPassword = uuidOrPass,
                                    alterId = aInt,
                                    security = selectedSecurity,
                                    network = network,
                                    path = path,
                                    sniHost = sniHost,
                                    tls = tlsEnabled,
                                    countryCode = countryCode,
                                    flagEmoji = flag
                                )

                                onSave(newServer)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            disabledContainerColor = NeonCyan.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("Save Node", color = if (isFormValid) Color(0xFF381E72) else TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingExplanation(text: String) {
    Spacer(modifier = Modifier.height(4.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info",
            tint = TextMuted,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = TextMuted,
            fontSize = 10.sp,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    explanation: String? = null,
    isError: Boolean = false,
    errorMsg: String? = null,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = modifier) {
        Text(text = label, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = isError,
            placeholder = { Text(placeholder, color = TextMuted, fontSize = 12.sp) },
            singleLine = true,
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkBackground,
                unfocusedContainerColor = DarkBackground,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CardBorder,
                errorBorderColor = WarningCoral,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (isError && errorMsg != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = "Error", tint = WarningCoral, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = errorMsg, color = WarningCoral, fontSize = 10.sp)
            }
        } else if (explanation != null) {
            SettingExplanation(explanation)
        }
    }
}
