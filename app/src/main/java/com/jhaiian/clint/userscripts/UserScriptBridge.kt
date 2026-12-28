package com.jhaiian.clint.userscripts

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.os.Build
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.core.text.HtmlCompat
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewCompat
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.delegates.downloadBase64Blob
import com.jhaiian.clint.browser.delegates.openNewTab
import com.jhaiian.clint.browser.delegates.openNewTabInBackground
import com.jhaiian.clint.browser.delegates.postWebNotification
import com.jhaiian.clint.browser.delegates.showDownloadDialog
import com.jhaiian.clint.downloads.DownloadFilenameResolver
import com.jhaiian.clint.profiles.WebProfiles
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONArray
import org.json.JSONObject

class UserScriptBridge(
    private val activity: MainActivity,
    private val webView: WebView,
    private val incognito: Boolean
) : WebViewCompat.WebMessageListener {
    private val profileId = WebProfiles.profileOf(webView)
    private val requests = UserScriptRequests(profileId, incognito)
    private val openedTabs = ConcurrentHashMap<String, String>()

    @JavascriptInterface
    fun isIncognito(): Boolean = incognito

    @JavascriptInterface
    fun getValue(token: String, key: String): String? {
        val grant = UserScriptGrants.forToken(token) ?: return null
        return UserScriptValues.get(activity, grant.scriptId, key, incognito)
    }

    @JavascriptInterface
    fun setValue(token: String, document: String, key: String, jsonValue: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        UserScriptValues.put(activity, grant, key, jsonValue, incognito, document)
    }

    @JavascriptInterface
    fun deleteValue(token: String, document: String, key: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        UserScriptValues.put(activity, grant, key, null, incognito, document)
    }

    @JavascriptInterface
    fun listValues(token: String): String {
        val grant = UserScriptGrants.forToken(token) ?: return "[]"
        return JSONArray(UserScriptValues.keys(activity, grant.scriptId, incognito)).toString()
    }

    @JavascriptInterface
    fun valueSeq(token: String): Int {
        val grant = UserScriptGrants.forToken(token) ?: return 0
        return UserScriptValues.sequence(grant, incognito)
    }

    @JavascriptInterface
    fun valueChanges(token: String, since: Int): String {
        val grant = UserScriptGrants.forToken(token) ?: return "[]"
        return UserScriptValues.changesSince(grant, incognito, since)
    }

    @JavascriptInterface
    fun take(token: String, id: String): String? {
        val grant = UserScriptGrants.forToken(token) ?: return null
        return requests.take(grant, id)
    }

    @JavascriptInterface
    fun abort(token: String, id: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        requests.abort(grant, id)
    }

    @JavascriptInterface
    fun takeMenu(token: String, document: String): String? {
        if (token != UserScriptGrants.runtimeToken) return null
        return UserScriptCommands.take(webView, document)
    }

    @JavascriptInterface
    fun notify(token: String, title: String, text: String, origin: String) {
        val grant = UserScriptGrants.forToken(token) ?: return
        val displayTitle = title.ifBlank { grant.name }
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
    fun download(token: String, detailsJson: String): String? {
        UserScriptGrants.forToken(token) ?: return "not_permitted"
        val details = runCatching { JSONObject(detailsJson) }.getOrNull() ?: return "not_supported"
        val url = details.optString("url").toHttpUrlOrNull()?.toString() ?: return "not_supported"
        val headers = details.optJSONObject("headers") ?: JSONObject()
        activity.runOnUiThread {
            val name = details.optString("name").ifBlank { DownloadFilenameResolver.resolve(url, null, null) }
            val userAgent = header(headers, "User-Agent") ?: webView.settings.userAgentString
            val referer = header(headers, "Referer") ?: details.optString("page")
            val cookies = if (incognito) "" else WebProfiles.cookieFor(profileId, url)
            activity.showDownloadDialog(url, name, userAgent, referer, cookies)
        }
        return null
    }

    @JavascriptInterface
    fun downloadData(token: String, base64: String, filename: String, mimeType: String) {
        UserScriptGrants.forToken(token) ?: return
        activity.downloadBase64Blob(base64, filename, mimeType)
    }

    @JavascriptInterface
    fun openTab(token: String, url: String, active: Boolean): String? {
        UserScriptGrants.forToken(token) ?: return null
        val target = url.toHttpUrlOrNull()?.toString() ?: return null
        val handle = UUID.randomUUID().toString()
        activity.runOnUiThread {
            val opener = activity.tabManager.tabs.find { it.webView === webView } ?: return@runOnUiThread
            val tabId = if (active) {
                activity.openNewTab(opener.isIncognito, target, openerTabId = opener.id)
                activity.tabManager.activeTab?.id
            } else {
                activity.openNewTabInBackground(target, opener.id).id
            }
            if (tabId != null) openedTabs[handle] = tabId
        }
        return handle
    }

    @JavascriptInterface
    fun closeTab(token: String, handle: String) {
        UserScriptGrants.forToken(token) ?: return
        activity.runOnUiThread { openedTabs.remove(handle)?.let(activity::onTabClosed) }
    }

    @JavascriptInterface
    fun setClipboard(token: String, data: String, mimeType: String) {
        UserScriptGrants.forToken(token) ?: return
        activity.runOnUiThread {
            val clipboard = activity.getSystemService(ClipboardManager::class.java) ?: return@runOnUiThread
            val clip = if (mimeType.startsWith("text/html", ignoreCase = true)) {
                ClipData.newHtmlText("", HtmlCompat.fromHtml(data, HtmlCompat.FROM_HTML_MODE_LEGACY).toString(), data)
            } else {
                ClipData.newPlainText("", data)
            }
            clipboard.setPrimaryClip(clip)
        }
    }

    override fun onPostMessage(
        view: WebView,
        message: WebMessageCompat,
        sourceOrigin: Uri,
        isMainFrame: Boolean,
        replyProxy: JavaScriptReplyProxy
    ) {
        val data = message.data?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return
        val token = data.optString("t")
        val document = data.optString("doc")
        if (data.optString("op") == "begin") {
            if (isMainFrame && token == UserScriptGrants.runtimeToken) UserScriptCommands.begin(webView, document, replyProxy)
            return
        }
        val grant = UserScriptGrants.forToken(token) ?: return
        when (data.optString("op")) {
            "menu" -> if (isMainFrame && grant.ownsCommand(data.optString("id"))) {
                UserScriptCommands.register(webView, document, UserScriptCommand(data.optString("id"), data.optString("caption"), grant.name))
            }
            "unmenu" -> if (isMainFrame && grant.ownsCommand(data.optString("id"))) {
                UserScriptCommands.unregister(webView, document, data.optString("id"))
            }
            "listen" -> UserScriptValues.listen(grant, incognito, replyProxy)
            "xhr" -> requests.start(grant, data, sourceOrigin.host.orEmpty(), webView.settings.userAgentString) { replyProxy.postMessage(it) }
        }
    }

    private fun header(headers: JSONObject, name: String): String? =
        headers.keys().asSequence().firstOrNull { it.equals(name, ignoreCase = true) }?.let(headers::optString)?.ifBlank { null }

    companion object {
        const val PORT_NAME = "ClintUserScriptPort"
    }
}
