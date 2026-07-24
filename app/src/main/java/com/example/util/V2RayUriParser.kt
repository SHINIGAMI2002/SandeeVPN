package com.example.util

import android.net.Uri
import android.util.Base64
import com.example.data.model.V2RayServer
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object V2RayUriParser {

    fun parseUri(rawUri: String): V2RayServer? {
        val trimmed = rawUri.trim()
        return when {
            trimmed.startsWith("vmess://", ignoreCase = true) -> parseVMess(trimmed)
            trimmed.startsWith("vless://", ignoreCase = true) -> parseVLess(trimmed)
            trimmed.startsWith("trojan://", ignoreCase = true) -> parseTrojan(trimmed)
            trimmed.startsWith("ss://", ignoreCase = true) || trimmed.startsWith("shadowsocks://", ignoreCase = true) -> parseShadowsocks(trimmed)
            else -> null
        }
    }

    private fun parseVMess(uri: String): V2RayServer? {
        return try {
            val base64Data = uri.substring(8).trim()
            val jsonString = String(Base64.decode(base64Data, Base64.DEFAULT), StandardCharsets.UTF_8)
            val json = JSONObject(jsonString)

            val ps = json.optString("ps", "VMess Server")
            val add = json.optString("add", "")
            val port = json.optInt("port", 443)
            val id = json.optString("id", "")
            val aid = json.optInt("aid", 0)
            val net = json.optString("net", "tcp")
            val path = json.optString("path", "/")
            val host = json.optString("host", "")
            val tls = json.optString("tls", "") == "tls"

            val countryCode = detectCountry(ps, add)
            val flagEmoji = countryCodeToFlag(countryCode)

            V2RayServer(
                name = ps,
                protocol = "VMess",
                server = add,
                port = port,
                uuidOrPassword = id,
                alterId = aid,
                network = net,
                path = path,
                sniHost = host,
                tls = tls,
                countryCode = countryCode,
                flagEmoji = flagEmoji,
                rawUri = uri
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseVLess(uriStr: String): V2RayServer? {
        return try {
            val uri = Uri.parse(uriStr)
            val name = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "VLESS Server"
            val uuid = uri.userInfo ?: ""
            val host = uri.host ?: ""
            val port = if (uri.port != -1) uri.port else 443
            val type = uri.getQueryParameter("type") ?: "tcp"
            val security = uri.getQueryParameter("security") ?: "none"
            val path = uri.getQueryParameter("path") ?: "/"
            val sni = uri.getQueryParameter("sni") ?: uri.getQueryParameter("host") ?: ""

            val countryCode = detectCountry(name, host)

            V2RayServer(
                name = name,
                protocol = "VLESS",
                server = host,
                port = port,
                uuidOrPassword = uuid,
                network = type,
                path = path,
                sniHost = sni,
                tls = (security == "tls" || security == "xtls" || security == "reality"),
                countryCode = countryCode,
                flagEmoji = countryCodeToFlag(countryCode),
                rawUri = uriStr
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseTrojan(uriStr: String): V2RayServer? {
        return try {
            val uri = Uri.parse(uriStr)
            val name = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "Trojan Server"
            val password = uri.userInfo ?: ""
            val host = uri.host ?: ""
            val port = if (uri.port != -1) uri.port else 443
            val sni = uri.getQueryParameter("sni") ?: uri.getQueryParameter("peer") ?: host
            val type = uri.getQueryParameter("type") ?: "tcp"

            val countryCode = detectCountry(name, host)

            V2RayServer(
                name = name,
                protocol = "Trojan",
                server = host,
                port = port,
                uuidOrPassword = password,
                network = type,
                sniHost = sni,
                tls = true,
                countryCode = countryCode,
                flagEmoji = countryCodeToFlag(countryCode),
                rawUri = uriStr
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseShadowsocks(uriStr: String): V2RayServer? {
        return try {
            val uri = Uri.parse(uriStr)
            val name = if (!uri.fragment.isNullOrEmpty()) URLDecoder.decode(uri.fragment, "UTF-8") else "Shadowsocks Server"
            var host = uri.host ?: ""
            var port = if (uri.port != -1) uri.port else 8388
            var userInfo = uri.userInfo ?: ""

            if (userInfo.isEmpty() && host.isNotEmpty()) {
                // Legacy ss://base64(method:password@host:port)#name format
                try {
                    val decoded = String(Base64.decode(host, Base64.DEFAULT), StandardCharsets.UTF_8)
                    val atIndex = decoded.lastIndexOf('@')
                    if (atIndex != -1) {
                        userInfo = decoded.substring(0, atIndex)
                        val hostPort = decoded.substring(atIndex + 1).split(":")
                        if (hostPort.size >= 2) {
                            host = hostPort[0]
                            port = hostPort[1].toIntOrNull() ?: 8388
                        }
                    }
                } catch (ignored: Exception) {}
            }

            val countryCode = detectCountry(name, host)

            V2RayServer(
                name = name,
                protocol = "Shadowsocks",
                server = host,
                port = port,
                uuidOrPassword = userInfo,
                countryCode = countryCode,
                flagEmoji = countryCodeToFlag(countryCode),
                rawUri = uriStr
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun generateUri(server: V2RayServer): String {
        val encodedName = URLEncoder.encode(server.name, "UTF-8")
        return when (server.protocol.uppercase()) {
            "VMESS" -> {
                val json = JSONObject().apply {
                    put("v", "2")
                    put("ps", server.name)
                    put("add", server.server)
                    put("port", server.port)
                    put("id", server.uuidOrPassword)
                    put("aid", server.alterId)
                    put("net", server.network)
                    put("path", server.path)
                    put("host", server.sniHost)
                    put("tls", if (server.tls) "tls" else "")
                }
                "vmess://" + Base64.encodeToString(json.toString().toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
            }
            "VLESS" -> {
                val tlsStr = if (server.tls) "security=tls&" else "security=none&"
                "vless://${server.uuidOrPassword}@${server.server}:${server.port}?${tlsStr}type=${server.network}&path=${server.path}&sni=${server.sniHost}#$encodedName"
            }
            "TROJAN" -> {
                "trojan://${server.uuidOrPassword}@${server.server}:${server.port}?sni=${server.sniHost}&type=${server.network}#$encodedName"
            }
            "SHADOWSOCKS" -> {
                "ss://${server.uuidOrPassword}@${server.server}:${server.port}#$encodedName"
            }
            else -> "vless://${server.uuidOrPassword}@${server.server}:${server.port}#$encodedName"
        }
    }

    private fun detectCountry(name: String, host: String): String {
        val combined = "$name $host".lowercase()
        return when {
            combined.contains("tokyo") || combined.contains("japan") || combined.contains(".jp") -> "JP"
            combined.contains("singapore") || combined.contains("sg") || combined.contains(".sg") -> "SG"
            combined.contains("germany") || combined.contains("frankfurt") || combined.contains(".de") -> "DE"
            combined.contains("us") || combined.contains("united states") || combined.contains("america") || combined.contains("california") -> "US"
            combined.contains("hong kong") || combined.contains("hk") || combined.contains(".hk") -> "HK"
            combined.contains("thailand") || combined.contains("bangkok") || combined.contains(".th") -> "TH"
            combined.contains("korea") || combined.contains("seoul") || combined.contains(".kr") -> "KR"
            combined.contains("uk") || combined.contains("london") || combined.contains(".uk") -> "GB"
            else -> "GLOBAL"
        }
    }

    fun countryCodeToFlag(code: String): String {
        return when (code.uppercase()) {
            "JP" -> "🇯🇵"
            "SG" -> "🇸🇬"
            "DE" -> "🇩🇪"
            "US" -> "🇺🇸"
            "HK" -> "🇭🇰"
            "TH" -> "🇹🇭"
            "KR" -> "🇰🇷"
            "GB" -> "🇬🇧"
            else -> "🛡️"
        }
    }
}
