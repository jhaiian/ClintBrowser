package com.jhaiian.clint.userscripts

import android.util.Base64
import com.jhaiian.clint.downloads.ClintDownloadManager
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

object UserScriptRequireFetcher {

    fun fetchAssets(metadata: UserScriptMetadata): String {
        val requiresArray = JSONArray()
        for (url in metadata.requires) {
            val source = fetchOrNull(url) { it.body.string() } ?: continue
            requiresArray.put(JSONObject().put("url", url).put("source", source))
        }

        val resourcesArray = JSONArray()
        for ((name, url) in metadata.resources) {
            val fetched = fetchOrNull(url) { response ->
                val mime = response.header("Content-Type")?.substringBefore(";") ?: "application/octet-stream"
                mime to Base64.encodeToString(response.body.bytes(), Base64.NO_WRAP)
            } ?: continue
            resourcesArray.put(
                JSONObject()
                    .put("name", name)
                    .put("url", url)
                    .put("mime", fetched.first)
                    .put("base64", fetched.second)
            )
        }
        return JSONObject().put("requires", requiresArray).put("resources", resourcesArray).toString()
    }

    private inline fun <T> fetchOrNull(url: String, read: (Response) -> T): T? = runCatching {
        ClintDownloadManager.httpClient.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
            read(response)
        }
    }.getOrNull()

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
