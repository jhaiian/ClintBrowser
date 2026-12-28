package com.jhaiian.clint.devtools

import android.content.Context
import android.webkit.WebView
import com.jhaiian.clint.util.BoolPref

object DevToolsPrefs {
    val ENABLED = BoolPref("devtools_enabled", false)
    val PRESERVE_LOG = BoolPref("devtools_preserve_log", false)

    private const val LOCAL_FILE = "devtools_local"
    private const val KEY_REMOTE_DEBUGGING = "remote_debugging"

    private fun Context.localPrefs() = applicationContext.getSharedPreferences(LOCAL_FILE, Context.MODE_PRIVATE)

    fun isRemoteDebuggingEnabled(context: Context): Boolean =
        context.localPrefs().getBoolean(KEY_REMOTE_DEBUGGING, false)

    fun applyRemoteDebugging(context: Context) {
        WebView.setWebContentsDebuggingEnabled(isRemoteDebuggingEnabled(context))
    }

    fun setRemoteDebuggingEnabled(context: Context, enabled: Boolean) {
        context.localPrefs().edit().putBoolean(KEY_REMOTE_DEBUGGING, enabled).apply()
        WebView.setWebContentsDebuggingEnabled(enabled)
    }
}
