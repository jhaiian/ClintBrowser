package com.jhaiian.clint.browser.delegates
import com.jhaiian.clint.browser.webview.*
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.ui.SystemBars

import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.core.view.WindowCompat

internal fun MainActivity.onShowCustomView(view: View, callback: WebChromeClient.CustomViewCallback) {
    if (fullscreenView != null) { callback.onCustomViewHidden(); return }
    fullscreenCallback = callback
    fullscreenView = view
    fullscreenWebView = tabManager.activeTab?.webView
    fullscreenContainerView.addView(view, ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    ))
    uiState.isFullscreen = true
    val ctrl = WindowCompat.getInsetsController(window, window.decorView)
    ctrl.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    applyFullscreenOrientation(view, retry = true)
}

private fun MainActivity.applyFullscreenOrientation(view: View, retry: Boolean) {
    val webView = tabManager.activeTab?.webView ?: return
    webView.evaluateJavascript(loadJsAsset("video_dimensions.js")) { result ->
        if (fullscreenView !== view || requestedOrientation != shortcutOrientation()) return@evaluateJavascript
        val size = result?.trim('"')
        val parts = size?.split(",")
        val vw = parts?.getOrNull(0)?.toIntOrNull() ?: 0
        val vh = parts?.getOrNull(1)?.toIntOrNull() ?: 0
        if ((vw <= 0 || vh <= 0) && retry) {
            view.postDelayed({ if (fullscreenView === view) applyFullscreenOrientation(view, retry = false) }, 400)
            return@evaluateJavascript
        }
        if (size == "none") return@evaluateJavascript
        requestedOrientation = when {
            vw > 0 && vh > 0 && vh > vw -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }
}

internal fun MainActivity.applyVideoOrientation(width: Int, height: Int) {
    if (width <= 0 || height <= 0 || uiState.video.inPip || requestedOrientation != shortcutOrientation()) return
    requestedOrientation = if (height > width) {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    } else {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
}

internal fun MainActivity.lockPageOrientation(webView: WebView, type: String?) {
    if (fullscreenView == null || tabManager.activeTab?.webView !== webView) return
    requestedOrientation = when (type) {
        "any" -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        "portrait" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        "portrait-primary" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        "portrait-secondary" -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
        "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        "landscape-primary" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        "landscape-secondary" -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
        else -> return
    }
}

internal fun MainActivity.unlockPageOrientation(webView: WebView) {
    if (fullscreenView == null || tabManager.activeTab?.webView !== webView) return
    requestedOrientation = shortcutOrientation()
}

internal fun MainActivity.exitFullscreen() {
    fullscreenCallback?.onCustomViewHidden()
    fullscreenCallback = null
    fullscreenView?.let { fullscreenContainerView.removeView(it) }
    fullscreenView = null
    uiState.isFullscreen = false
    onVideoTakeoverEnded()
    resetBars()
    val ctrl = WindowCompat.getInsetsController(window, window.decorView)
    ctrl.show(WindowInsetsCompat.Type.navigationBars())
    applySystemUiVisibility()
    window.decorView.post {
        requestedOrientation = shortcutOrientation()
        uiState.topBarFullHeightPx = 0
        uiState.bottomBarFullHeightPx = 0
    }
}

internal fun MainActivity.applySystemUiVisibility() {
    val systemBars = if (uiState.shortcutOverrides?.fullscreen == true) SystemBars(hideStatusBar = true, hideSystemNavigation = true) else SystemBars.read(this)
    uiState.hideStatusBar = systemBars.hideStatusBar
    uiState.hideSystemNavigation = systemBars.hideSystemNavigation
    systemBars.applyTo(window)
}
