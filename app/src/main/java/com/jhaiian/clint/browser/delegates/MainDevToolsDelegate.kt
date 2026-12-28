package com.jhaiian.clint.browser.delegates

import android.os.Handler
import android.os.Looper
import androidx.webkit.WebViewFeature
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.webview.ClintWebView
import com.jhaiian.clint.browser.webview.PageScriptGuard
import com.jhaiian.clint.browser.webview.loadJsAsset
import com.jhaiian.clint.devtools.DevToolsDom
import com.jhaiian.clint.devtools.DevToolsEval
import com.jhaiian.clint.devtools.DevToolsPick
import com.jhaiian.clint.devtools.DevToolsPrefs
import com.jhaiian.clint.devtools.DevToolsRequest
import com.jhaiian.clint.devtools.DevToolsSession
import com.jhaiian.clint.devtools.DevToolsSource
import com.jhaiian.clint.tabs.BrowserTab
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.set

private const val EVAL_TIMEOUT_MS = 1500L

private val mainHandler = Handler(Looper.getMainLooper())

internal fun MainActivity.addDevToolsScript(tab: BrowserTab) {
    removeDevToolsScript(tab)
    if (!prefs[DevToolsPrefs.ENABLED]) return
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    devToolsScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadJsAsset("devtools_console.js") + "\n" + loadJsAsset("devtools_network.js"), setOf("*"))
}

internal fun MainActivity.removeDevToolsScript(tab: BrowserTab) {
    devToolsScriptHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.applyDevToolsSettings() {
    tabManager.tabs.forEach { addDevToolsScript(it) }
}

internal fun MainActivity.openDevTools(initialPick: List<Int>? = null) {
    val webView = tabManager.activeTab?.webView ?: return
    webView.evaluateJavascript(loadJsAsset("devtools_console.js") + "\n" + loadJsAsset("devtools_network.js"), null)
    uiState.devToolsRequest = DevToolsRequest(
        session = webView.devTools,
        preserveLog = prefs[DevToolsPrefs.PRESERVE_LOG],
        onPreserveLogChange = { prefs[DevToolsPrefs.PRESERVE_LOG] = it },
        onRun = { expression -> runDevToolsExpression(webView, webView.devTools, expression) },
        onLoadSource = { callback -> webView.evaluateJavascript(DevToolsSource.SCRIPT) { callback(it) } },
        onStorage = { payload, callback -> runPageFunction(webView, "devtools_storage.js", "clintDevToolsStorage", payload, callback) },
        onDom = { payload, callback -> runPageFunction(webView, "devtools_dom.js", "clintDevToolsDom", payload, callback) },
        initialPick = initialPick,
        onPick = { startElementPick(webView) }
    )
}

private fun MainActivity.startElementPick(webView: ClintWebView) {
    val session = webView.devTools
    val run = { op: String -> runPageFunction(webView, "devtools_dom.js", "clintDevToolsDom", DevToolsDom.request(op, emptyList())) {} }
    uiState.devToolsRequest = null
    uiState.devToolsPick = DevToolsPick(onCancel = {
        session.onPicked = null
        uiState.devToolsPick = null
        run("pickStop")
        openDevTools()
    })
    session.onPicked = { path ->
        session.onPicked = null
        uiState.devToolsPick = null
        openDevTools(path)
    }
    run("pickStart")
}

private fun MainActivity.runPageFunction(
    webView: ClintWebView,
    asset: String,
    function: String,
    payload: String,
    callback: (String?) -> Unit
) {
    webView.evaluateJavascript("(function(){" + loadJsAsset(asset) + ";return JSON.stringify(" + function + "(" + payload + "));})()") { callback(it) }
}

private fun MainActivity.runDevToolsExpression(webView: ClintWebView, session: DevToolsSession, expression: String) {
    val id = session.beginEval(expression)
    val blockedMessage = getString(R.string.devtools_eval_blocked)
    webView.evaluateJavascript(DevToolsEval.script(id, expression), null)
    mainHandler.postDelayed({ session.expireEval(id, blockedMessage) }, EVAL_TIMEOUT_MS)
}
