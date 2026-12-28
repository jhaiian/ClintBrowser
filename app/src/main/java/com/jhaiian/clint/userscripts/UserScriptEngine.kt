package com.jhaiian.clint.userscripts

import android.content.Context
import androidx.webkit.WebViewFeature
import com.jhaiian.clint.browser.webview.loadJsAsset
import org.json.JSONArray
import org.json.JSONObject

class UserScriptBundle(val scripts: List<String>)

object UserScriptEngine {

    private const val RUNTIME_ASSET = "userscript_runtime.js"

    private val API_NAMES = listOf(
        "GM", "GM_info", "GM_log", "GM_addStyle", "GM_addElement",
        "GM_getValue", "GM_setValue", "GM_deleteValue", "GM_listValues",
        "GM_addValueChangeListener", "GM_removeValueChangeListener",
        "GM_openInTab", "GM_setClipboard", "GM_notification",
        "GM_xmlhttpRequest", "GM_xmlHttpRequest", "GM_download",
        "GM_getResourceText", "GM_getResourceURL",
        "GM_registerMenuCommand", "GM_unregisterMenuCommand"
    )

    private var cacheKey: String? = null
    private var cachedBundle: UserScriptBundle? = null

    fun isSupported(): Boolean =
        WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT) &&
            WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)

    @Synchronized
    fun bundle(context: Context): UserScriptBundle? {
        val key = "${UserScriptState.isEnabled(context)}:${UserScriptState.getDataVersion(context)}"
        if (key != cacheKey) {
            cachedBundle = build(context.applicationContext)
            cacheKey = key
        }
        return cachedBundle
    }

    private fun build(context: Context): UserScriptBundle? {
        if (!UserScriptState.isEnabled(context)) return null
        val scripts = UserScriptDatabase(context).getAll().filter { it.enabled }
        if (scripts.isEmpty()) return null
        val handoff = "__us" + UserScriptGrants.newToken().take(16)
        val queue = "__usq" + UserScriptGrants.newToken().take(16)
        val runtimeConfig = JSONObject()
            .put("token", UserScriptGrants.runtimeToken)
            .put("total", scripts.size)
            .put("handoff", handoff)
            .put("queue", queue)
        val runtime = context.loadJsAsset(RUNTIME_ASSET).trimEnd() + "($runtimeConfig);"
        return UserScriptBundle(listOf(runtime) + scripts.map { scriptBlock(it, handoff, queue) })
    }

    private fun scriptBlock(script: UserScript, handoff: String, queue: String): String {
        val meta = UserScriptMetadataParser.parse(script.code, "Untitled Script")
        val config = JSONObject()
            .put("token", UserScriptGrants.issue(script.id, meta.name, meta.connects))
            .put("key", UserScriptStore.storageKey(script.id))
            .put("match", patterns(meta.matches.mapNotNull(UserScriptMatcher::matchPattern) + meta.includes.map(UserScriptMatcher::glob)))
            .put("exclude", patterns(meta.excludeMatches.mapNotNull(UserScriptMatcher::matchPattern) + meta.excludes.map(UserScriptMatcher::glob)))
            .put("noframes", meta.noframes)
            .put("runAt", meta.runAt)
            .put("resources", resources(script))
            .put("metaStr", UserScriptMetadataParser.header(script.code))
            .put("updatable", !script.isLocal)
            .put("info", info(meta))
        val requires = UserScriptRequireFetcher.parseSources(script.requiresCache).joinToString("\n")
        val handoffName = JSONObject.quote(handoff)
        val queueName = JSONObject.quote(queue)
        val api = API_NAMES.joinToString(",") { "$it=__a.$it" }
        return "(function(){var __c=$config;" +
            "function __main(__a){var $api,unsafeWindow=window;__a.run(function(){\n$requires\n${script.code}\n});}" +
            "var __h=window[$handoffName];if(__h){__h(__c,__main);return;}" +
            "var __q=window[$queueName];if(!__q){__q=[];Object.defineProperty(window,$queueName,{value:__q,configurable:true});}" +
            "__q.push([__c,__main]);})();"
    }

    private fun patterns(list: List<UserScriptUrlPattern>): JSONArray = JSONArray(list.map { it.toJson() })

    private fun resources(script: UserScript): JSONObject {
        val out = JSONObject()
        for (resource in UserScriptRequireFetcher.parseResources(script.requiresCache)) {
            out.put(resource.name, JSONObject().put("mime", resource.mime).put("base64", resource.base64).put("url", resource.url))
        }
        return out
    }

    private fun info(meta: UserScriptMetadata): JSONObject = JSONObject()
        .put("name", meta.name)
        .put("namespace", meta.namespace)
        .put("version", meta.version)
        .put("description", meta.description)
        .put("author", meta.author)
        .put("icon", meta.icon)
        .put("matches", JSONArray(meta.matches))
        .put("includes", JSONArray(meta.includes))
        .put("excludes", JSONArray(meta.excludes))
        .put("excludeMatches", JSONArray(meta.excludeMatches))
        .put("resources", JSONArray(meta.resources.map { (name, url) -> JSONObject().put("name", name).put("url", url) }))
        .put("connects", JSONArray(meta.connects))
        .put("grant", JSONArray(meta.grants))
        .put("runAt", meta.runAt)
        .put("noframes", meta.noframes)
        .put("unwrap", meta.unwrap)
}
