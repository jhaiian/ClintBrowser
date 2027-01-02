package com.jhaiian.clint.browser.webview

import android.app.Activity
import android.webkit.JavascriptInterface
import android.webkit.WebView

internal class WebShareBridge(private val activity: Activity, private val webView: WebView) {

    @JavascriptInterface
    fun share(title: String, text: String, url: String) {
        activity.runOnUiThread {
            if (webView.isShown && webView.hasWindowFocus()) WebShare.open(activity, title, text, url)
        }
    }

    companion object {
        const val NAME = "ClintShareBridge"
        const val ASSET = "web_share_bridge.js"
    }
}
