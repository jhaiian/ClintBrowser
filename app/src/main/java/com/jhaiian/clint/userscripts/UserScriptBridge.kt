package com.jhaiian.clint.userscripts

import android.Manifest
import android.content.Context
import android.os.Build
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.delegates.downloadBase64Blob
import com.jhaiian.clint.browser.delegates.postWebNotification
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.profiles.WebProfiles
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

class UserScriptBridge(private val activity: MainActivity, private val webView: WebView) {
    private val values = activity.getSharedPreferences(UserScriptStore.GM_VALUES_PREFS, Context.MODE_PRIVATE)
    private val calls = ConcurrentHashMap<String, Call>()
    private val profileId = WebProfiles.profileOf(webView)

    @JavascriptInterface
    fun getValue(token: String, key: String): String? {
        val grant = UserScriptGrants.forToken(token) ?: return null
        return values.getString("${grant.storageKey}|$key", null)
    }

    @JavascriptInterface
    fun setValue(token: String, key: String, jsonValue: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        values.edit().putString("${grant.storageKey}|$key", jsonValue).apply()
        announceValueChange(grant, key, JSONObject.quote(jsonValue))
    }

    @JavascriptInterface
    fun deleteValue(token: String, key: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        values.edit().remove("${grant.storageKey}|$key").apply()
        announceValueChange(grant, key, "null")
    }

    @JavascriptInterface
    fun listValues(token: String): String {
        val grant = UserScriptGrants.forToken(token) ?: return "[]"
        val prefix = "${grant.storageKey}|"
        val out = JSONArray()
        values.all.keys.filter { it.startsWith(prefix) }.forEach { out.put(it.removePrefix(prefix)) }
        return out.toString()
    }

    @JavascriptInterface
    fun notify(token: String, scriptName: String, title: String, text: String, origin: String) {
        UserScriptGrants.forToken(token) ?: return
        val displayTitle = title.ifBlank { scriptName }
        activity.runOnUiThread {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                activity.isSystemPermissionGranted(Manifest.permission.POST_NOTIFICATIONS)
            ) {
                activity.postWebNotification(displayTitle, text, "", origin)
            } else {
                activity.requestSystemPermission(Manifest.permission.POST_NOTIFICATIONS) { granted ->
                    if (granted) activity.postWebNotification(displayTitle, text, "", origin)
                }
            }
        }
    }

    @JavascriptInterface
    fun download(token: String, base64: String, filename: String, mimeType: String) {
        UserScriptGrants.forToken(token) ?: return
        activity.downloadBase64Blob(base64, filename, mimeType)
    }

    @JavascriptInterface
    fun abort(token: String, id: String) {
        UserScriptGrants.forToken(token) ?: return
        calls.remove(id.replace("'", ""))?.cancel()
    }

    @JavascriptInterface
    fun xhr(token: String, id: String, detailsJson: String, pageHost: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        val safeId = id.replace("'", "")
        try {
            val details = JSONObject(detailsJson)
            val url = details.getString("url").toHttpUrlOrNull() ?: throw IOException("unsupported url")
            if (!grant.allowsRequestTo(url.host, pageHost)) throw IOException("${url.host} is not listed in @connect")
            val method = details.optString("method", "GET").ifBlank { "GET" }
            val headers = details.optJSONObject("headers")
            val contentType = headers?.optString("Content-Type")?.ifEmpty { null }
                ?: headers?.optString("content-type")?.ifEmpty { null }
            val requestBody = when {
                details.has("data") && !details.isNull("data") ->
                    details.optString("data", "").toRequestBody((contentType ?: "text/plain;charset=UTF-8").toMediaTypeOrNull())
                method != "GET" && method != "HEAD" -> ByteArray(0).toRequestBody(null)
                else -> null
            }
            val builder = Request.Builder().url(url).method(method, requestBody)
            val cookie = WebProfiles.cookieFor(profileId, url.toString())
            if (cookie.isNotBlank()) builder.header("Cookie", cookie)
            headers?.keys()?.forEach { k -> builder.header(k, headers.optString(k)) }
            if (headers?.has("User-Agent") != true) builder.header("User-Agent", WebSettings.getDefaultUserAgent(activity))
            val call = ClintDownloadManager.httpClient.newCall(builder.build())
            calls[safeId] = call
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    calls.remove(safeId)
                    deliver(safeId, null, JSONObject().put("error", e.message ?: "network error"))
                }

                override fun onResponse(call: Call, response: Response) {
                    calls.remove(safeId)
                    response.use { r ->
                        val text = runCatching { r.body.string() }.getOrDefault("")
                        val headerText = StringBuilder()
                        for (i in 0 until r.headers.size) {
                            headerText.append(r.headers.name(i)).append(": ").append(r.headers.value(i)).append("\r\n")
                        }
                        val result = JSONObject()
                            .put("status", r.code)
                            .put("statusText", r.message)
                            .put("responseText", text)
                            .put("responseHeaders", headerText.toString())
                            .put("finalUrl", r.request.url.toString())
                        deliver(safeId, result, null)
                    }
                }
            })
        } catch (e: Exception) {
            deliver(safeId, null, JSONObject().put("error", e.message ?: "request error"))
        }
    }

    private fun deliver(id: String, result: JSONObject?, error: JSONObject?) {
        webView.post {
            webView.evaluateJavascript("window.__usXhrCallback&&window.__usXhrCallback('$id',${result ?: "null"},${error ?: "null"})", null)
        }
    }

    private fun announceValueChange(grant: UserScriptGrant, key: String, quotedValue: String) {
        activity.runOnUiThread {
            webView.evaluateJavascript(
                "window.__usValueChanged&&window.__usValueChanged('${grant.storageKey}',${JSONObject.quote(key)},$quotedValue)", null
            )
        }
    }
}
