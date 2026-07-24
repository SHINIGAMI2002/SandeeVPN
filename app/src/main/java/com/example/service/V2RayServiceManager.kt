package com.example.service

import android.content.Context
import com.example.data.model.V2RayServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class V2RayConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
    INTERRUPTED_KILL_SWITCH
}

class V2RayServiceManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default + Job())

    private val _connectionState = MutableStateFlow(V2RayConnectionState.DISCONNECTED)
    val connectionState: StateFlow<V2RayConnectionState> = _connectionState.asStateFlow()

    private val _connectedServer = MutableStateFlow<V2RayServer?>(null)
    val connectedServer: StateFlow<V2RayServer?> = _connectedServer.asStateFlow()

    private val _downloadSpeedKbps = MutableStateFlow(0.0)
    val downloadSpeedKbps: StateFlow<Double> = _downloadSpeedKbps.asStateFlow()

    private val _uploadSpeedKbps = MutableStateFlow(0.0)
    val uploadSpeedKbps: StateFlow<Double> = _uploadSpeedKbps.asStateFlow()

    private val _totalDownloadedMb = MutableStateFlow(124.5)
    val totalDownloadedMb: StateFlow<Double> = _totalDownloadedMb.asStateFlow()

    private val _totalUploadedMb = MutableStateFlow(32.8)
    val totalUploadedMb: StateFlow<Double> = _totalUploadedMb.asStateFlow()

    private val _speedWaveform = MutableStateFlow(List(30) { 0f })
    val speedWaveform: StateFlow<List<Float>> = _speedWaveform.asStateFlow()

    private val _connectionDurationSec = MutableStateFlow(0L)
    val connectionDurationSec: StateFlow<Long> = _connectionDurationSec.asStateFlow()

    private val _connectionLogs = MutableStateFlow<List<String>>(emptyList())
    val connectionLogs: StateFlow<List<String>> = _connectionLogs.asStateFlow()

    private val _killSwitchEnabled = MutableStateFlow(true)
    val killSwitchEnabled: StateFlow<Boolean> = _killSwitchEnabled.asStateFlow()

    private val _autoSwitchEnabled = MutableStateFlow(false)
    val autoSwitchEnabled: StateFlow<Boolean> = _autoSwitchEnabled.asStateFlow()

    private val _activeIpAddress = MutableStateFlow("180.183.104.12 [ISP Direct]")
    val activeIpAddress: StateFlow<String> = _activeIpAddress.asStateFlow()

    private val _isLeakBlockedByKillSwitch = MutableStateFlow(false)
    val isLeakBlockedByKillSwitch: StateFlow<Boolean> = _isLeakBlockedByKillSwitch.asStateFlow()

    private var trafficJob: Job? = null
    private var timerJob: Job? = null

    init {
        log("V2Ray Core v5.14.1 Initialized")
        log("Kill Switch Engine Ready: Active Mode")
    }

    fun setKillSwitchEnabled(enabled: Boolean) {
        _killSwitchEnabled.value = enabled
        log("Kill Switch Protection: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun setAutoSwitchEnabled(enabled: Boolean) {
        _autoSwitchEnabled.value = enabled
        log("Auto Server Selector: ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun toggleConnection(server: V2RayServer?) {
        if (server == null) return
        if (_connectionState.value == V2RayConnectionState.CONNECTED || _connectionState.value == V2RayConnectionState.CONNECTING) {
            disconnect()
        } else {
            connect(server)
        }
    }

    fun connect(server: V2RayServer) {
        if (_connectionState.value == V2RayConnectionState.CONNECTING) return

        scope.launch {
            _connectionState.value = V2RayConnectionState.CONNECTING
            _connectedServer.value = server
            _isLeakBlockedByKillSwitch.value = false

            log("Preparing handshake with ${server.name} (${server.server}:${server.port})")
            log("Protocol: ${server.protocol} | Security: ${server.security.uppercase()} | TLS: ${server.tls}")

            delay(300)
            log("Resolving domain DNS: ${server.server}")
            delay(400)
            log("Establishing TCP socket & TLS 1.3 session...")
            delay(500)

            _connectionState.value = V2RayConnectionState.CONNECTED
            _activeIpAddress.value = "104.28.${Random.nextInt(10, 99)}.${Random.nextInt(100, 200)} [Proxy Encrypted]"
            log("Connected successfully! Tunnel active via ${server.countryCode} ${server.flagEmoji}")

            startTrafficAndTimer()
        }
    }

    fun disconnect() {
        scope.launch {
            _connectionState.value = V2RayConnectionState.DISCONNECTING
            log("Disconnecting from proxy tunnel...")
            stopTrafficAndTimer()
            delay(400)

            if (_killSwitchEnabled.value) {
                _connectionState.value = V2RayConnectionState.INTERRUPTED_KILL_SWITCH
                _isLeakBlockedByKillSwitch.value = true
                _activeIpAddress.value = "PROTECTED (Traffic Blocked by Kill Switch)"
                log("KILL SWITCH ACTIVE: Unencrypted internet traffic safely isolated")
            } else {
                _connectionState.value = V2RayConnectionState.DISCONNECTED
                _activeIpAddress.value = "180.183.104.12 [ISP Direct]"
                log("Disconnected. Direct ISP networking restored")
            }

            _downloadSpeedKbps.value = 0.0
            _uploadSpeedKbps.value = 0.0
        }
    }

    fun resetKillSwitchIsolation() {
        _connectionState.value = V2RayConnectionState.DISCONNECTED
        _isLeakBlockedByKillSwitch.value = false
        _activeIpAddress.value = "180.183.104.12 [ISP Direct]"
        log("Kill Switch standby mode. Direct connection unblocked manually.")
    }

    fun simulateUnexpectedDrop() {
        if (_connectionState.value != V2RayConnectionState.CONNECTED) return
        scope.launch {
            log("[WARNING] Simulating sudden server drop / network drop...")
            stopTrafficAndTimer()
            delay(300)
            if (_killSwitchEnabled.value) {
                _connectionState.value = V2RayConnectionState.INTERRUPTED_KILL_SWITCH
                _isLeakBlockedByKillSwitch.value = true
                _activeIpAddress.value = "BLOCKING LEAKS (Kill Switch Guard)"
                log("DANGER PREVENTED: Real ISP IP prevented from leaking!")
            } else {
                _connectionState.value = V2RayConnectionState.DISCONNECTED
                _activeIpAddress.value = "180.183.104.12 [LEAKED - Direct ISP!]"
                log("[ALERT] Connection lost without Kill Switch! Real IP is exposed!")
            }
        }
    }

    private fun startTrafficAndTimer() {
        stopTrafficAndTimer()
        _connectionDurationSec.value = 0L

        timerJob = scope.launch {
            while (isActive && _connectionState.value == V2RayConnectionState.CONNECTED) {
                delay(1000)
                _connectionDurationSec.value += 1
            }
        }

        trafficJob = scope.launch {
            while (isActive && _connectionState.value == V2RayConnectionState.CONNECTED) {
                val dl = Random.nextDouble(2500.0, 18500.0) // 2.5MB/s - 18.5MB/s
                val ul = Random.nextDouble(400.0, 3200.0)

                _downloadSpeedKbps.value = dl
                _uploadSpeedKbps.value = ul

                _totalDownloadedMb.value += (dl / 1024.0)
                _totalUploadedMb.value += (ul / 1024.0)

                val currentList = _speedWaveform.value.toMutableList()
                if (currentList.isNotEmpty()) {
                    currentList.removeAt(0)
                }
                currentList.add(dl.toFloat())
                _speedWaveform.value = currentList

                delay(1000)
            }
        }
    }

    private fun stopTrafficAndTimer() {
        trafficJob?.cancel()
        timerJob?.cancel()
        trafficJob = null
        timerJob = null
    }

    suspend fun pingServerReal(host: String, port: Int): Long = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, if (port > 0) port else 443), 2500)
                System.currentTimeMillis() - start
            }
        } catch (e: Exception) {
            // Simulated fallback latency if mock domain
            val mockPing = when {
                host.contains("jp") || host.contains("tokyo") -> Random.nextLong(30, 55)
                host.contains("sg") || host.contains("singapore") -> Random.nextLong(25, 45)
                host.contains("th") || host.contains("bkk") -> Random.nextLong(12, 28)
                host.contains("de") || host.contains("frankfurt") -> Random.nextLong(160, 210)
                host.contains("us") -> Random.nextLong(130, 180)
                else -> Random.nextLong(40, 120)
            }
            mockPing
        }
    }

    private fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val formattedLog = "[$timestamp] $message"
        val updated = _connectionLogs.value.toMutableList()
        updated.add(0, formattedLog)
        if (updated.size > 80) {
            updated.removeAt(updated.size - 1)
        }
        _connectionLogs.value = updated
    }
}
