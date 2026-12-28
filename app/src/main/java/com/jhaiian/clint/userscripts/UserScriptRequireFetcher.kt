package com.jhaiian.clint.userscripts

import android.util.Base64
import com.jhaiian.clint.downloads.ClintDownloadManager
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject

class UserScriptAssets(val cache: String, val failed: List<String>)

internal fun ResponseBody.bytesUpTo(limit: Long): ByteArray {
    if (contentLength() > limit) throw IOException("response is larger than $limit bytes")
    val output = ByteArrayOutputStream()
    byteStream().use { input ->
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > limit) throw IOException("response is larger than $limit bytes")
            output.write(buffer, 0, read)
        }
    }
    return output.toByteArray()
}

object UserScriptRequireFetcher {

    private const val MAX_ASSET_BYTES = 20L * 1024 * 1024
    private val DIGESTS = mapOf(
        "md5" to "MD5",
        "sha1" to "SHA-1",
        "sha256" to "SHA-256",
        "sha384" to "SHA-384",
        "sha512" to "SHA-512"
    )

    fun fetchAssets(metadata: UserScriptMetadata): UserScriptAssets {
        val failed = mutableListOf<String>()
        val requiresArray = JSONArray()
        for (url in metadata.requires) {
            val source = fetchOrNull(url) { response, bytes ->
                String(bytes, response.body.contentType()?.charset() ?: Charsets.UTF_8)
            }
            if (source == null) failed += url
            else requiresArray.put(JSONObject().put("url", url).put("source", source))
        }

        val resourcesArray = JSONArray()
        for ((name, url) in metadata.resources) {
            val fetched = fetchOrNull(url) { response, bytes ->
                val mime = response.header("Content-Type")?.substringBefore(";") ?: "application/octet-stream"
                mime to Base64.encodeToString(bytes, Base64.NO_WRAP)
            }
            if (fetched == null) {
                failed += url
                continue
            }
            resourcesArray.put(
                JSONObject()
                    .put("name", name)
                    .put("url", url)
                    .put("mime", fetched.first)
                    .put("base64", fetched.second)
            )
        }
        return UserScriptAssets(JSONObject().put("requires", requiresArray).put("resources", resourcesArray).toString(), failed)
    }

    private inline fun <T> fetchOrNull(url: String, read: (Response, ByteArray) -> T): T? = runCatching {
        ClintDownloadManager.httpClient.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val bytes = response.body.bytesUpTo(MAX_ASSET_BYTES)
            if (!matchesIntegrity(url, bytes)) throw IOException("integrity check failed")
            read(response, bytes)
        }
    }.getOrNull()

    private fun matchesIntegrity(url: String, bytes: ByteArray): Boolean {
        val fragment = url.substringAfter('#', "")
        if (fragment.isEmpty()) return true
        val checks = fragment.split(',', ';').mapNotNull { entry ->
            val separator = entry.indexOfFirst { it == '=' || it == '-' }
            if (separator <= 0) return@mapNotNull null
            val algorithm = DIGESTS[entry.substring(0, separator).trim().lowercase()] ?: return@mapNotNull null
            algorithm to entry.substring(separator + 1).trim()
        }
        return checks.all { (algorithm, expected) -> digestMatches(MessageDigest.getInstance(algorithm).digest(bytes), expected) }
    }

    private fun digestMatches(digest: ByteArray, expected: String): Boolean {
        val hex = digest.joinToString("") { "%02x".format(it) }
        if (expected.equals(hex, ignoreCase = true)) return true
        val decoded = runCatching { Base64.decode(expected, Base64.DEFAULT) }.getOrNull() ?: return false
        return MessageDigest.isEqual(decoded, digest)
    }

    fun parseSources(cache: String): List<String> {
        if (cache.isBlank()) return emptyList()
        return runCatching {
            val requiresArray = if (cache.trimStart().startsWith("{")) {
                JSONObject(cache).optJSONArray("requires") ?: JSONArray()
            } else {
                JSONArray(cache)
            }
            (0 until requiresArray.length()).map { requiresArray.getJSONObject(it).getString("source") }
        }.getOrElse { emptyList() }
    }

    data class ResourceAsset(val name: String, val url: String, val mime: String, val base64: String)

    fun parseResources(cache: String): List<ResourceAsset> {
        if (cache.isBlank() || !cache.trimStart().startsWith("{")) return emptyList()
        return runCatching {
            val resourcesArray = JSONObject(cache).optJSONArray("resources") ?: JSONArray()
            (0 until resourcesArray.length()).map {
                val entry = resourcesArray.getJSONObject(it)
                ResourceAsset(
                    name = entry.getString("name"),
                    url = entry.getString("url"),
                    mime = entry.optString("mime", "application/octet-stream"),
                    base64 = entry.getString("base64")
                )
            }
        }.getOrElse { emptyList() }
    }
}
