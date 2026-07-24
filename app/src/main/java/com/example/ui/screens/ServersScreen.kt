package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.MangaButton
import com.example.ui.components.ServerCardItem
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed

@Composable
fun ServersScreen(
    viewModel: MainViewModel,
    onNavigateToScan: () -> Unit,
    onOpenManualAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val servers by viewModel.filteredServers.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedProtocol by viewModel.protocolFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val healthFilter by viewModel.healthFilter.collectAsStateWithLifecycle()
    val isPinging by viewModel.isPinging.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current
    var showAddMenu by remember { mutableStateOf(false) }

    val protocols = listOf("ALL", "VLESS", "VMESS", "TROJAN", "SHADOWSOCKS")
    val healthFilters = listOf("ALL" to "All Status", "HEALTHY" to "Healthy Only", "LOW_LOAD" to "Low Load <50%")

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(MangaTokens.GutterMedium)
            .testTag("servers_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search TextField
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search servers by name or country...", color = InkMuted, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = InkBlack) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PaperSurface,
                    unfocusedContainerColor = PaperSurface,
                    focusedBorderColor = SpotRed,
                    unfocusedBorderColor = InkBlack,
                    focusedTextColor = InkBlack,
                    unfocusedTextColor = InkBlack
                ),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(MangaTokens.ContourThick, InkBlack, RoundedCornerShape(0.dp))
                    .testTag("server_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Protocol Filter Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(protocols) { protocol ->
                    val isSelected = selectedProtocol == protocol
                    Box(
                        modifier = Modifier
                            .background(if (isSelected) InkBlack else PaperSurface)
                            .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                            .clickable { viewModel.setProtocolFilter(protocol) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = protocol,
                            color = if (isSelected) PaperSurface else InkBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sort & Health Metric Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sort Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(com.example.ui.ServerSortOption.entries) { opt ->
                        val isSel = sortOption == opt
                        Box(
                            modifier = Modifier
                                .background(if (isSel) SpotRed else PaperSurface)
                                .border(MangaTokens.Hairline, InkBlack, RoundedCornerShape(0.dp))
                                .clickable { viewModel.setSortOption(opt) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = opt.label.uppercase(),
                                color = if (isSel) PaperSurface else InkBlack,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Health Metric Filter Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(healthFilters) { (key, label) ->
                        val isSel = healthFilter == key
                        Box(
                            modifier = Modifier
                                .background(if (isSel) InkBlack else PaperSurface)
                                .border(MangaTokens.Hairline, InkBlack, RoundedCornerShape(0.dp))
                                .clickable { viewModel.setHealthFilter(key) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label.uppercase(),
                                color = if (isSel) PaperSurface else InkBlack,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Bar: Ping All & Auto Best Server
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MangaButton(
                    text = if (isPinging) "TESTING..." else "PING ALL [一斉測定]",
                    onClick = { viewModel.testPingAll() },
                    enabled = !isPinging,
                    modifier = Modifier.weight(1f)
                )

                MangaButton(
                    text = "AUTO BEST [自動選択]",
                    onClick = { viewModel.autoSelectBestServer() },
                    isSecondary = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Servers List Header
            Text(
                text = "AVAILABLE V2RAY NODES (${servers.size}) [一覧]",
                color = InkBlack,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(servers, key = { it.id }) { server ->
                    ServerCardItem(
                        server = server,
                        isSelected = selectedServer?.id == server.id,
                        onSelect = { viewModel.selectServer(server) },
                        onPing = { viewModel.testPingSingle(server) },
                        onShareQr = { viewModel.openQrCodeModal(server) },
                        onDelete = { viewModel.deleteServer(server) }
                    )
                }
            }
        }

        // Manga FAB Menu for Adding Server
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 12.dp)
        ) {
            if (showAddMenu) {
                // Clipboard Import Option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .background(PaperSurface)
                        .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                        .clickable {
                            showAddMenu = false
                            val text = clipboardManager.getText()?.text ?: ""
                            if (text.isNotEmpty()) {
                                viewModel.addServerFromUri(text)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = "Paste", tint = InkBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import Clipboard URI", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                // QR Scan Option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .background(PaperSurface)
                        .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                        .clickable {
                            showAddMenu = false
                            onNavigateToScan()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan QR", tint = SpotRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan QR Code", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                // Manual Builder Option
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .background(PaperSurface)
                        .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                        .clickable {
                            showAddMenu = false
                            onOpenManualAdd()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Manual Form", tint = InkBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manual Add Form", color = InkBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            FloatingActionButton(
                onClick = { showAddMenu = !showAddMenu },
                containerColor = InkBlack,
                contentColor = PaperSurface,
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .border(MangaTokens.ContourThick, InkBlack, RoundedCornerShape(0.dp))
                    .testTag("add_server_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Server",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
