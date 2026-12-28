package com.jhaiian.clint.devtools

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import androidx.preference.PreferenceManager
import org.json.JSONArray
import com.jhaiian.clint.util.get

class DevToolsBridge(
    context: Context,
    private val session: DevToolsSession,
    private val requestLog: WebViewRequestLog
) {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
    private val main = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun log(level: String?, message: String?, source: String?, line: Int) {
        if (!prefs[DevToolsPrefs.ENABLED]) return
        val entryLevel = ConsoleLevel.fromKey(level)
        main.post { session.addConsole(entryLevel, message.orEmpty(), source.orEmpty(), line) }
    }

    @JavascriptInterface
    fun page() {
        if (!prefs[DevToolsPrefs.ENABLED]) return
        main.post {
            val preserve = prefs[DevToolsPrefs.PRESERVE_LOG]
            session.onPageStarted(preserve)
            session.onNavigationStarted(preserve)
        }
    }

    @JavascriptInterface
    fun body(url: String?, method: String?, status: Int, text: String?) {
        if (!prefs[DevToolsPrefs.ENABLED] || url.isNullOrEmpty() || text == null) return
        main.post { session.addBody(url, method.orEmpty().ifEmpty { "GET" }, text) }
    }

    @JavascriptInterface
    fun pick(path: String?) {
        val array = runCatching { JSONArray(path.orEmpty()) }.getOrNull() ?: return
        val list = List(array.length()) { array.optInt(it) }
        main.post { session.onPicked?.invoke(list) }
    }

    @JavascriptInterface
    fun evalDone(id: Int) {
        main.post { session.finishEval(id) }
    }

    @JavascriptInterface
    fun net(url: String?, type: String?, status: Int, size: Double, durationMs: Double, fromCache: Boolean) {
        if (!prefs[DevToolsPrefs.ENABLED] || url.isNullOrEmpty()) return
        val recorded = requestLog.take(url)
        main.post {
            session.addNetwork(
                NetworkEntry(
                    id = session.nextNetworkId(),
                    method = recorded?.method ?: "GET",
                    url = url,
                    type = type.orEmpty().ifEmpty { "other" },
                    status = status,
                    statusText = "",
                    durationMs = durationMs.toLong(),
                    sizeBytes = size.toLong(),
                    fromCache = fromCache,
                    error = "",
                    requestHeaders = recorded?.headers.orEmpty(),
                    responseHeaders = emptyList()
                )
            )
        }
    }
}
