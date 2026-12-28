package com.jhaiian.clint.userscripts

import java.net.URI
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal object UserScriptCodeHolder {
    private val codes = ConcurrentHashMap<String, String>()

    fun put(code: String, token: String? = null): String {
        val key = token ?: UUID.randomUUID().toString()
        codes[key] = code
        return key
    }

    fun get(token: String?): String? = token?.let(codes::get)

    fun release(token: String?) {
        if (token != null) codes.remove(token)
    }
}

sealed interface UserScriptWarning {
    data object AnyHostRequests : UserScriptWarning
    data class HostRequests(val hosts: List<String>) : UserScriptWarning
    data object Downloads : UserScriptWarning
    data object PageAccess : UserScriptWarning
    data object OpenTabs : UserScriptWarning
    data object Clipboard : UserScriptWarning
}

class UserScriptHeaderEntry(val key: String, val value: String, val line: Int)

private class UserScriptApi(val grants: Set<String>, val usage: Regex) {
    fun isUsed(grants: Set<String>, code: String): Boolean =
        grants.any { it in this.grants } || usage.containsMatchIn(code)
}

private val REQUEST_API = UserScriptApi(
    setOf("gm_xmlhttprequest", "gm.xmlhttprequest"),
    Regex("\\bGM(?:_xml[hH]ttpRequest|\\.xmlHttpRequest)\\b")
)
private val DOWNLOAD_API = UserScriptApi(setOf("gm_download", "gm.download"), Regex("\\bGM[_.]download\\b"))
private val PAGE_API = UserScriptApi(setOf("unsafewindow"), Regex("\\bunsafeWindow\\b"))
private val TABS_API = UserScriptApi(setOf("gm_openintab", "gm.openintab"), Regex("\\bGM[_.]openInTab\\b"))
private val CLIPBOARD_API = UserScriptApi(setOf("gm_setclipboard", "gm.setclipboard"), Regex("\\bGM[_.]setClipboard\\b"))

private val ALL_SITES_PATTERN = Regex("^(?:\\*|https?\\*?)://\\*(?:/\\*?)?$")
private val HEADER_START = Regex("^\\s*//\\s*==UserScript==")
private val HEADER_END = Regex("^\\s*//\\s*==/UserScript==")
private val HEADER_TAG = Regex("^\\s*//\\s*@(\\S+)\\s*(.*)$")

fun runsOnAllSites(metadata: UserScriptMetadata): Boolean {
    val patterns = metadata.matches + metadata.includes
    return patterns.isEmpty() || patterns.any {
        val pattern = it.trim()
        pattern == "*" || pattern == "<all_urls>" || ALL_SITES_PATTERN.matches(pattern)
    }
}

fun userScriptWarnings(metadata: UserScriptMetadata, code: String): List<UserScriptWarning> {
    val grants = metadata.grants.map { it.trim().lowercase() }.toSet()
    return buildList {
        if (metadata.connects.isNotEmpty() || REQUEST_API.isUsed(grants, code)) {
            val hosts = metadata.connects.map(UserScriptGrants::connectHost).filter { it.isNotEmpty() }.distinct()
            add(if (hosts.isEmpty() || "*" in hosts) UserScriptWarning.AnyHostRequests else UserScriptWarning.HostRequests(hosts))
        }
        if (DOWNLOAD_API.isUsed(grants, code)) add(UserScriptWarning.Downloads)
        if (PAGE_API.isUsed(grants, code)) add(UserScriptWarning.PageAccess)
        if (TABS_API.isUsed(grants, code)) add(UserScriptWarning.OpenTabs)
        if (CLIPBOARD_API.isUsed(grants, code)) add(UserScriptWarning.Clipboard)
    }
}

fun userScriptHeaderEntries(code: String): List<UserScriptHeaderEntry> {
    val entries = mutableListOf<UserScriptHeaderEntry>()
    var inHeader = false
    code.lineSequence().forEachIndexed { index, line ->
        when {
            !inHeader -> inHeader = HEADER_START.containsMatchIn(line)
            HEADER_END.containsMatchIn(line) -> return entries
            else -> HEADER_TAG.find(line)?.let { match ->
                entries += UserScriptHeaderEntry(match.groupValues[1].lowercase(), match.groupValues[2].trim(), index)
            }
        }
    }
    return entries
}

fun userScriptSourceHost(sourceUrl: String?): String? {
    if (sourceUrl.isNullOrBlank()) return null
    return runCatching { URI(sourceUrl).host }.getOrNull()?.removePrefix("www.")?.takeIf { it.isNotBlank() }
}
