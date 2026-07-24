package com.example.data.repository

import com.example.data.db.ServerDao
import com.example.data.model.V2RayServer
import kotlinx.coroutines.flow.Flow

class ServerRepository(private val serverDao: ServerDao) {
    val allServers: Flow<List<V2RayServer>> = serverDao.getAllServers()

    suspend fun getServerById(id: Long): V2RayServer? = serverDao.getServerById(id)

    suspend fun getBestServer(): V2RayServer? = serverDao.getBestServer()

    suspend fun insertServer(server: V2RayServer): Long = serverDao.insertServer(server)

    suspend fun updateServer(server: V2RayServer) = serverDao.updateServer(server)

    suspend fun updatePing(id: Long, pingMs: Long) = serverDao.updatePing(id, pingMs)

    suspend fun updateMetrics(id: Long, pingMs: Long, loadPercent: Int, successRate: Int, health: String) =
        serverDao.updateMetrics(id, pingMs, loadPercent, successRate, health)

    suspend fun deleteServer(server: V2RayServer) = serverDao.deleteServer(server)

    suspend fun deleteServerById(id: Long) = serverDao.deleteServerById(id)

    suspend fun seedDefaultServersIfEmpty() {
        // Pre-populate curated default V2Ray servers if DB is empty
        val defaultServers = listOf(
            V2RayServer(
                name = "Tokyo Ultra-Fast VLESS",
                protocol = "VLESS",
                server = "jp-tokyo.v2ray-secure.net",
                port = 443,
                uuidOrPassword = "e1a90c33-4f80-4965-b1a8-8e6d67b2d111",
                security = "auto",
                network = "grpc",
                sniHost = "jp-tokyo.v2ray-secure.net",
                tls = true,
                pingMs = 42,
                loadPercent = 18,
                successRatePercent = 99,
                healthStatus = "Healthy",
                countryCode = "JP",
                flagEmoji = "🇯🇵",
                isFavorite = true,
                rawUri = "vless://e1a90c33-4f80-4965-b1a8-8e6d67b2d111@jp-tokyo.v2ray-secure.net:443?security=tls&encryption=none&type=grpc&serviceName=v2ray-grpc#Tokyo%20Ultra-Fast%20VLESS"
            ),
            V2RayServer(
                name = "Singapore Low-Latency VMess",
                protocol = "VMess",
                server = "sg-node1.v2ray-express.io",
                port = 8443,
                uuidOrPassword = "8d1b32e0-22c1-4b10-91a5-3a01a88b1f22",
                alterId = 0,
                security = "auto",
                network = "ws",
                path = "/v2ray-ws",
                sniHost = "sg-node1.v2ray-express.io",
                tls = true,
                pingMs = 38,
                loadPercent = 25,
                successRatePercent = 100,
                healthStatus = "Healthy",
                countryCode = "SG",
                flagEmoji = "🇸🇬",
                isFavorite = true,
                rawUri = "vmess://eyJ2IjoiMiIsInBzIjoiU2luZ2Fwb3JlIExvdy1MYXRlbmN5IFZNZXNzIiwiYWRkIjoic2ctbm9kZTEudjJyYXktZXhwcmVzcy5pbyIsInBvcnQiOjg0NDMsImlkIjoiOGQxYjMyZTAtMjJjMS00YjEwLTkxYTUtM2EwMWE4OGIxZjIyIiwiYWlkIjowLCJuZXQiOiJ3cyIsInBhdGgiOiIvdjJyYXktd3MiLCJob3N0Ijoic2ctbm9kZTEudjJyYXktZXhwcmVzcy5pbyIsInRscyI6InRscyJ9"
            ),
            V2RayServer(
                name = "Frankfurt Privacy Trojan",
                protocol = "Trojan",
                server = "de-frankfurt.v2ray-shield.de",
                port = 443,
                uuidOrPassword = "TrojanSecurePass2026!",
                security = "auto",
                network = "tcp",
                sniHost = "de-frankfurt.v2ray-shield.de",
                tls = true,
                pingMs = 185,
                loadPercent = 72,
                successRatePercent = 94,
                healthStatus = "Moderate",
                countryCode = "DE",
                flagEmoji = "🇩🇪",
                isFavorite = false,
                rawUri = "trojan://TrojanSecurePass2026!@de-frankfurt.v2ray-shield.de:443?sni=de-frankfurt.v2ray-shield.de#Frankfurt%20Privacy%20Trojan"
            ),
            V2RayServer(
                name = "US West High-Speed Shadowsocks",
                protocol = "Shadowsocks",
                server = "us-la.v2ray-core.org",
                port = 8388,
                uuidOrPassword = "chacha20-ietf-poly1305:USWestSecretKey99",
                security = "chacha20-poly1305",
                network = "tcp",
                pingMs = 145,
                loadPercent = 45,
                successRatePercent = 97,
                healthStatus = "Healthy",
                countryCode = "US",
                flagEmoji = "🇺🇸",
                isFavorite = false,
                rawUri = "ss://Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTpVU1dlc3RTZWNyZXRLZXk5OUB1cy1sYS52MnJheS1jb3JlLm9yZzo4Mzg4#US%20West%20High-Speed%20Shadowsocks"
            ),
            V2RayServer(
                name = "Bangkok Direct VLESS",
                protocol = "VLESS",
                server = "th-bkk.v2ray-direct.th",
                port = 443,
                uuidOrPassword = "3f910a22-11c2-48a0-bb23-99d8112e4400",
                security = "auto",
                network = "ws",
                path = "/stream",
                sniHost = "th-bkk.v2ray-direct.th",
                tls = true,
                pingMs = 18,
                loadPercent = 12,
                successRatePercent = 100,
                healthStatus = "Healthy",
                countryCode = "TH",
                flagEmoji = "🇹🇭",
                isFavorite = true,
                rawUri = "vless://3f910a22-11c2-48a0-bb23-99d8112e4400@th-bkk.v2ray-direct.th:443?security=tls&encryption=none&type=ws&path=/stream#Bangkok%20Direct%20VLESS"
            )
        )
        serverDao.insertServers(defaultServers)
    }
}
