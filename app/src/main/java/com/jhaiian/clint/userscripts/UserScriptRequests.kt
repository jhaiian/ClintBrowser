package com.jhaiian.clint.userscripts

import android.os.Handler
import android.os.Looper
import android.util.Base64
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.profiles.WebProfiles
import java.io.IOException
import java.io.InterruptedIOException
import java.nio.charset.Charset
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Credentials
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject

internal class UserScriptRequests(private val profileId: String, private val incognito: Boolean) {

    private class Result(val storageKey: String, val json: String)

    private val mainHandler = Handler(Looper.getMainLooper())
    private val calls = ConcurrentHashMap<String, Call>()
    private val aborted = ConcurrentHashMap.newKeySet<String>()
    private val results = LinkedHashMap<String, Result>()

    fun start(grant: UserScriptGrant, details: JSONObject, pageHost: String, userAgent: String, ping: (String) -> Unit) {
        val id = details.optString("id")
        if (id.isEmpty() || aborted.remove(id)) return
        val call = try {
            newCall(grant, details, pageHost, userAgent)
        } catch (e: Exception) {
            complete(grant, id, error(e.message ?: "request error"), ping)
            return
        }
        calls[id] = call
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                calls.remove(id)
                if (aborted.remove(id)) return
                complete(grant, id, error(if (e is InterruptedIOException) "timeout" else e.message ?: "network error"), ping)
            }

            override fun onResponse(call: Call, response: Response) {
                calls.remove(id)
                val json = response.use { runCatching { success(it, details) }.getOrElse { e -> error(e.message ?: "network error") } }
                if (!aborted.remove(id)) complete(grant, id, json, ping)
            }
        })
    }

    fun abort(grant: UserScriptGrant, id: String) {
        aborted.add(id)
        calls.remove(id)?.cancel()
        synchronized(results) {
            if (results[id]?.storageKey == grant.storageKey) results.remove(id)
        }
    }

    fun take(grant: UserScriptGrant, id: String): String? = synchronized(results) {
        val result = results[id]?.takeIf { it.storageKey == grant.storageKey } ?: return null
        results.remove(id)
        result.json
    }

    private fun complete(grant: UserScriptGrant, id: String, json: String, ping: (String) -> Unit) {
        synchronized(results) {
            results[id] = Result(grant.storageKey, json)
            while (results.size > MAX_RESULTS) results.remove(results.keys.first())
        }
        mainHandler.post { ping("x:$id") }
    }

    private fun newCall(grant: UserScriptGrant, details: JSONObject, pageHost: String, userAgent: String): Call {
        val url = details.optString("url").toHttpUrlOrNull() ?: throw IOException("unsupported url")
        if (!grant.allowsRequestTo(url.host, pageHost)) throw IOException("${url.host} is not listed in @connect")
        val method = details.optString("method", "GET").uppercase().ifBlank { "GET" }
        val headers = details.optJSONObject("headers") ?: JSONObject()
        val builder = Request.Builder().url(url).method(method, body(method, details, headers))
        val cookies = listOfNotNull(
            WebProfiles.cookieFor(profileId, url.toString()).takeIf { !incognito && !details.optBoolean("anonymous") },
            details.optString("cookie")
        ).filter { it.isNotBlank() }
        if (cookies.isNotEmpty()) builder.header("Cookie", cookies.joinToString("; "))
        headers.keys().forEach { name -> builder.header(name, headers.optString(name)) }
        if (header(headers, "User-Agent") == null) builder.header("User-Agent", userAgent)
        val user = details.optString("user")
        if (user.isNotEmpty() && header(headers, "Authorization") == null) {
            builder.header("Authorization", Credentials.basic(user, details.optString("password")))
        }
        val timeout = details.optLong("timeout")
        val client = if (timeout > 0) {
            ClintDownloadManager.httpClient.newBuilder().callTimeout(timeout, TimeUnit.MILLISECONDS).build()
        } else {
            ClintDownloadManager.httpClient
        }
        return client.newCall(builder.build())
    }

    private fun body(method: String, details: JSONObject, headers: JSONObject): RequestBody? {
        if (method == "GET" || method == "HEAD") return null
        val contentType = (header(headers, "Content-Type") ?: details.optString("contentType").ifEmpty { null })?.toMediaTypeOrNull()
        return when {
            details.has("data64") -> Base64.decode(details.getString("data64"), Base64.DEFAULT).toRequestBody(contentType)
            details.has("data") -> details.getString("data").toRequestBody(contentType ?: "text/plain;charset=UTF-8".toMediaTypeOrNull())
            else -> ByteArray(0).toRequestBody(null)
        }
    }

    private fun success(response: Response, details: JSONObject): String {
        val bytes = response.body.bytesUpTo(MAX_RESPONSE_BYTES)
        val mediaType = response.body.contentType()
        val headerText = StringBuilder()
        for (i in 0 until response.headers.size) {
            headerText.append(response.headers.name(i)).append(": ").append(response.headers.value(i)).append("\r\n")
        }
        val result = JSONObject()
            .put("status", response.code)
            .put("statusText", response.message)
            .put("finalUrl", response.request.url.toString())
            .put("responseHeaders", headerText.toString())
            .put("mime", mediaType?.let { "${it.type}/${it.subtype}" }.orEmpty())
            .put("size", bytes.size)
        if (details.optBoolean("binary")) {
            result.put("body64", Base64.encodeToString(bytes, Base64.NO_WRAP))
        } else {
            result.put("text", String(bytes, charsetFor(details.optString("overrideMimeType"), mediaType)))
        }
        return result.toString()
    }

    private fun charsetFor(overrideMimeType: String, mediaType: MediaType?): Charset =
        overrideMimeType.toMediaTypeOrNull()?.charset() ?: mediaType?.charset() ?: Charsets.UTF_8

    private fun header(headers: JSONObject, name: String): String? =
        headers.keys().asSequence().firstOrNull { it.equals(name, ignoreCase = true) }?.let(headers::optString)

    private fun error(message: String): String = JSONObject().put("error", message).toString()

    private companion object {
        const val MAX_RESULTS = 32
        const val MAX_RESPONSE_BYTES = 32L * 1024 * 1024
    }
}
