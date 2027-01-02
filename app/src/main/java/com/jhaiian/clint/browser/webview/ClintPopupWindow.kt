package com.jhaiian.clint.browser.webview

class ClintPopupWindow internal constructor(
    val url: String,
    val webView: ClintWebView
) {

    private var isSettled = false

    fun accept(): Boolean {
        if (isSettled) return false
        isSettled = true
        return true
    }

    fun decline() {
        if (accept()) webView.destroy()
    }
}
