package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "v2ray_servers")
data class V2RayServer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val protocol: String, // VLESS, VMess, Trojan, Shadowsocks
    val server: String,
    val port: Int,
    val uuidOrPassword: String,
    val alterId: Int = 0,
    val security: String = "auto", // auto, aes-128-gcm, chacha20-poly1305, none
    val network: String = "tcp", // tcp, ws, grpc, kcp
    val path: String = "/",
    val sniHost: String = "",
    val tls: Boolean = true,
    val pingMs: Long = -1, // -1 = untested, -2 = timeout, >0 = ms
    val loadPercent: Int = 28, // 0-100% server load
    val successRatePercent: Int = 99, // 0-100% connection success rate
    val healthStatus: String = "Healthy", // Healthy, Moderate, High Load, Offline
    val countryCode: String = "JP",
    val flagEmoji: String = "🇯🇵",
    val isFavorite: Boolean = false,
    val rawUri: String = "",
    val createdTimestamp: Long = System.currentTimeMillis()
)
