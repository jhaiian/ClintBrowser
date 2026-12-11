package com.jhaiian.clint.browser.webview

import android.webkit.WebView
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat

object PageScriptGuard {

    private val GUARD_HOSTS = listOf(
        "challenges.cloudflare.com", "hcaptcha.com", "recaptcha.net", "arkoselabs.com", "funcaptcha.com", "arkoselabs.cn", "geetest.com"
    )

    private val GUARD_PATHS = listOf("/recaptcha/", "/cdn-cgi/challenge-platform/", "/turnstile/")

    private val PREFIX: String by lazy {
        val hosts = GUARD_HOSTS.joinToString(",") { "'$it'" }
        val paths = GUARD_PATHS.joinToString(",") { "'$it'" }
        "if(!(function(){var h='',p='';" +
            "try{var o=window.origin;if(o&&o!=='null')h=new URL(o).hostname.toLowerCase();}catch(e){}" +
            "try{if(!h)h=String(location.hostname||'').toLowerCase();p=String(location.pathname||'').toLowerCase();}catch(e){}" +
            "var hs=[$hosts];for(var i=0;i<hs.length;i++){if(h===hs[i]||h.endsWith('.'+hs[i]))return true;}" +
            "if(window===window.top)return false;" +
            "var ps=[$paths];for(var j=0;j<ps.length;j++){if(p.indexOf(ps[j])!==-1)return true;}" +
            "return false;})()){\n"
    }

    fun wrap(code: String): String = PREFIX + code + "\n}"

    fun add(webView: WebView, code: String, allowedOriginRules: Set<String>): ScriptHandler =
        WebViewCompat.addDocumentStartJavaScript(webView, wrap(code), allowedOriginRules)
}
