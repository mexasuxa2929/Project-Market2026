package mexa.club.desktop_app.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val latestVersion: String, val url: String)

/**
 * GitHub Releases'dan yangi versiyani tekshiradi (auto-install emas —
 * foydalanuvchiga banner ko'rsatiladi va yuklab olish sahifasi ochiladi).
 */
object UpdateChecker {

    const val REPO = "mexasuxa2929/Project-Market2026"
    const val CURRENT_VERSION = "1.1.0"

    fun isNewer(latest: String, current: String = CURRENT_VERSION): Boolean {
        fun parts(v: String): List<Int> = v.trim()
            .removePrefix("v")
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: 0 }

        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    fun check(): UpdateInfo? = runCatching {
        val connection = (URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection).apply {
            connectTimeout = 4_000
            readTimeout = 4_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "mexa-desktop")
        }
        if (connection.responseCode !in 200..299) return null
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val root = Json.parseToJsonElement(body) as? JsonObject ?: return null
        val tag = (root["tag_name"] as? JsonPrimitive)?.content ?: return null
        val url = (root["html_url"] as? JsonPrimitive)?.content ?: return null
        if (isNewer(tag)) UpdateInfo(tag, url) else null
    }.getOrNull()
}
