package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.V2RayServer
import com.example.data.repository.ServerRepository
import com.example.service.V2RayConnectionState
import com.example.service.V2RayServiceManager
import com.example.util.QrCodeUtils
import com.example.util.V2RayUriParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

enum class ServerSortOption(val label: String) {
    PING_ASC("Ping (Fastest)"),
    LOAD_ASC("Load (Lowest)"),
    SUCCESS_DESC("Success Rate (Highest)"),
    NAME_ASC("Name (A-Z)")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ServerRepository
    val serviceManager: V2RayServiceManager

    val allServers: StateFlow<List<V2RayServer>>
    val connectionState: StateFlow<V2RayConnectionState>
    val connectedServer: StateFlow<V2RayServer?>

    private val _selectedServer = MutableStateFlow<V2RayServer?>(null)
    val selectedServer: StateFlow<V2RayServer?> = _selectedServer.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging: StateFlow<Boolean> = _isPinging.asStateFlow()

    private val _qrCodeModalServer = MutableStateFlow<V2RayServer?>(null)
    val qrCodeModalServer: StateFlow<V2RayServer?> = _qrCodeModalServer.asStateFlow()

    private val _qrCodeBitmap = MutableStateFlow<Bitmap?>(null)
    val qrCodeBitmap: StateFlow<Bitmap?> = _qrCodeBitmap.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _protocolFilter = MutableStateFlow("ALL")
    val protocolFilter: StateFlow<String> = _protocolFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(ServerSortOption.PING_ASC)
    val sortOption: StateFlow<ServerSortOption> = _sortOption.asStateFlow()

    private val _healthFilter = MutableStateFlow("ALL") // ALL, HEALTHY, LOW_LOAD
    val healthFilter: StateFlow<String> = _healthFilter.asStateFlow()

    private val _mangaEffectsEnabled = MutableStateFlow(true)
    val mangaEffectsEnabled: StateFlow<Boolean> = _mangaEffectsEnabled.asStateFlow()

    private val _misalignedPrintEnabled = MutableStateFlow(true)
    val misalignedPrintEnabled: StateFlow<Boolean> = _misalignedPrintEnabled.asStateFlow()

    val filteredServers: StateFlow<List<V2RayServer>>

    init {
        val dao = AppDatabase.getDatabase(application).serverDao()
        repository = ServerRepository(dao)
        serviceManager = V2RayServiceManager(application)

        allServers = repository.allServers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        connectionState = serviceManager.connectionState
        connectedServer = serviceManager.connectedServer

        filteredServers = combine(
            allServers,
            searchQuery,
            protocolFilter,
            sortOption,
            healthFilter
        ) { servers, query, protocol, sort, health ->
            val filtered = servers.filter { server ->
                val matchesQuery = query.isEmpty() ||
                        server.name.contains(query, ignoreCase = true) ||
                        server.server.contains(query, ignoreCase = true) ||
                        server.countryCode.contains(query, ignoreCase = true)
                val matchesProtocol = protocol == "ALL" || server.protocol.equals(protocol, ignoreCase = true)
                val matchesHealth = when (health) {
                    "HEALTHY" -> server.healthStatus.equals("Healthy", ignoreCase = true) || (server.pingMs in 1..150)
                    "LOW_LOAD" -> server.loadPercent < 50
                    else -> true
                }
                matchesQuery && matchesProtocol && matchesHealth
            }

            when (sort) {
                ServerSortOption.PING_ASC -> filtered.sortedWith(compareBy<V2RayServer> { if (it.pingMs <= 0) 999999 else it.pingMs }.thenBy { it.name })
                ServerSortOption.LOAD_ASC -> filtered.sortedBy { it.loadPercent }
                ServerSortOption.SUCCESS_DESC -> filtered.sortedByDescending { it.successRatePercent }
                ServerSortOption.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch(Dispatchers.IO) {
            repository.seedDefaultServersIfEmpty()
        }

        viewModelScope.launch {
            allServers.collect { servers ->
                if (_selectedServer.value == null && servers.isNotEmpty()) {
                    _selectedServer.value = servers.first()
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setProtocolFilter(filter: String) {
        _protocolFilter.value = filter
    }

    fun setSortOption(option: ServerSortOption) {
        _sortOption.value = option
    }

    fun setHealthFilter(filter: String) {
        _healthFilter.value = filter
    }

    fun selectServer(server: V2RayServer) {
        _selectedServer.value = server
        if (connectionState.value == V2RayConnectionState.CONNECTED) {
            // Disconnect first then reconnect to newly selected server
            serviceManager.disconnect()
            serviceManager.connect(server)
            showToast("Switching server to ${server.name}")
        }
    }

    fun toggleConnect() {
        val server = selectedServer.value ?: allServers.value.firstOrNull()
        if (server == null) {
            showToast("No V2Ray server selected. Please add or select a server.")
            return
        }
        serviceManager.toggleConnection(server)
    }

    fun testPingSingle(server: V2RayServer) {
        viewModelScope.launch(Dispatchers.IO) {
            val ms = serviceManager.pingServerReal(server.server, server.port)
            val (load, success, health) = calculateHealthMetrics(ms)
            repository.updateMetrics(server.id, ms, load, success, health)
            if (_selectedServer.value?.id == server.id) {
                _selectedServer.value = server.copy(
                    pingMs = ms,
                    loadPercent = load,
                    successRatePercent = success,
                    healthStatus = health
                )
            }
        }
    }

    private suspend fun testPingAllInternal() {
        if (_isPinging.value) return
        _isPinging.value = true
        val list = allServers.value
        coroutineScope {
            list.map { server ->
                async(Dispatchers.IO) {
                    val ms = serviceManager.pingServerReal(server.server, server.port)
                    val (load, success, health) = calculateHealthMetrics(ms)
                    repository.updateMetrics(server.id, ms, load, success, health)
                }
            }.awaitAll()
        }
        _isPinging.value = false
    }

    fun testPingAll() {
        viewModelScope.launch(Dispatchers.IO) {
            showToast("Testing latency & health metrics for all servers...")
            testPingAllInternal()
            showToast("Server health check completed!")
        }
    }

    private fun calculateHealthMetrics(pingMs: Long): Triple<Int, Int, String> {
        return when {
            pingMs <= 0 -> Triple(100, 0, "Offline")
            pingMs < 80 -> Triple((10..35).random(), (98..100).random(), "Healthy")
            pingMs < 180 -> Triple((36..65).random(), (92..97).random(), "Moderate")
            else -> Triple((66..95).random(), (75..91).random(), "High Load")
        }
    }

    fun autoSelectBestServer() {
        viewModelScope.launch(Dispatchers.IO) {
            showToast("Testing servers to select best node...")
            testPingAllInternal()
            val best = repository.getBestServer()
            if (best != null) {
                _selectedServer.value = best
                showToast("Auto-selected best server: ${best.name} (${if (best.pingMs > 0) "${best.pingMs}ms" else "Offline"})")
                if (connectionState.value == V2RayConnectionState.CONNECTED) {
                    serviceManager.disconnect()
                    serviceManager.connect(best)
                }
            } else {
                showToast("Could not find best server")
            }
        }
    }

    fun addServerFromUri(rawUri: String): Boolean {
        val parsed = V2RayUriParser.parseUri(rawUri)
        return if (parsed != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val id = repository.insertServer(parsed)
                val newServer = parsed.copy(id = id)
                _selectedServer.value = newServer
                testPingSingle(newServer)
            }
            showToast("Imported ${parsed.protocol} server: ${parsed.name}")
            true
        } else {
            showToast("Invalid V2Ray URI format. Supported: vmess://, vless://, trojan://, ss://")
            false
        }
    }

    fun saveCustomServer(server: V2RayServer) {
        viewModelScope.launch(Dispatchers.IO) {
            val uri = V2RayUriParser.generateUri(server)
            val updated = server.copy(rawUri = uri)
            val id = repository.insertServer(updated)
            val savedServer = updated.copy(id = id)
            _selectedServer.value = savedServer
            testPingSingle(savedServer)
        }
        showToast("Saved server: ${server.name}")
    }

    fun deleteServer(server: V2RayServer) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteServer(server)
            if (_selectedServer.value?.id == server.id) {
                _selectedServer.value = allServers.value.firstOrNull { it.id != server.id }
            }
        }
        showToast("Deleted server: ${server.name}")
    }

    fun openQrCodeModal(server: V2RayServer) {
        _qrCodeModalServer.value = server
        val uri = if (server.rawUri.isNotEmpty()) server.rawUri else V2RayUriParser.generateUri(server)
        _qrCodeBitmap.value = QrCodeUtils.generateQrCodeBitmap(uri, 512)
    }

    fun closeQrCodeModal() {
        _qrCodeModalServer.value = null
        _qrCodeBitmap.value = null
    }

    fun toggleKillSwitch(enabled: Boolean) {
        serviceManager.setKillSwitchEnabled(enabled)
        showToast("Kill Switch ${if (enabled) "Enabled" else "Disabled"}")
    }

    fun toggleAutoSwitch(enabled: Boolean) {
        serviceManager.setAutoSwitchEnabled(enabled)
        showToast("Auto-Switch ${if (enabled) "Enabled" else "Disabled"}")
    }

    fun simulateKillSwitchDrop() {
        serviceManager.simulateUnexpectedDrop()
    }

    fun resetKillSwitchGuard() {
        serviceManager.resetKillSwitchIsolation()
        showToast("Unblocked internet traffic")
    }

    fun toggleMangaEffects(enabled: Boolean) {
        _mangaEffectsEnabled.value = enabled
        showToast("Manga Ink & Paper Grain: ${if (enabled) "ON" else "OFF"}")
    }

    fun toggleMisalignedPrint(enabled: Boolean) {
        _misalignedPrintEnabled.value = enabled
        showToast("Misaligned Spot Color Print: ${if (enabled) "ON" else "OFF"}")
    }

    private fun showToast(msg: String) {
        viewModelScope.launch {
            _toastEvent.emit(msg)
        }
    }
}
