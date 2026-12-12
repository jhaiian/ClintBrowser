package com.jhaiian.clint.browser.webview
import android.content.Context
import java.util.concurrent.ConcurrentHashMap

private val jsAssetCache = ConcurrentHashMap<String, String>()

internal fun Context.loadJsAsset(filename: String): String {
    return jsAssetCache.getOrPut(filename) {
        assets.open("JavaScript/$filename").bufferedReader().use { it.readText() }
    }
}
