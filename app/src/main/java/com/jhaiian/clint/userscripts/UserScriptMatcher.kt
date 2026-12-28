package com.jhaiian.clint.userscripts

import org.json.JSONObject

class UserScriptUrlPattern(val source: String, val flags: String, val wholeUrl: Boolean) {
    fun toJson(): JSONObject = JSONObject().put("s", source).put("f", flags).put("w", wholeUrl)
}

object UserScriptMatcher {

    private val MATCH_PATTERN_REGEX = Regex("^(\\*|https?|ftp|file)://(\\*|(?:\\*\\.)?[^/*]+|)(/.*)?$", RegexOption.IGNORE_CASE)
    private val REGEX_LITERAL = Regex("^/(.+)/([a-zA-Z]*)$")
    private const val SAFE_FLAGS = "imsu"

    private fun escapeJsRegex(s: String): String {
        val builder = StringBuilder()
        for (c in s) {
            if (c == '.' || c == '+' || c == '?' || c == '^' || c == '$' ||
                c == '{' || c == '}' || c == '(' || c == ')' || c == '|' ||
                c == '[' || c == ']' || c == '\\' || c == '/'
            ) {
                builder.append('\\')
            }
            builder.append(c)
        }
        return builder.toString()
    }

    fun matchPattern(pattern: String): UserScriptUrlPattern? {
        val trimmed = pattern.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed == "<all_urls>") return UserScriptUrlPattern("^(?:https?|ftp|file)://.*$", "", false)
        val found = MATCH_PATTERN_REGEX.find(trimmed) ?: return null
        val (scheme, rawHost, pathRaw) = found.destructured
        val host = rawHost.lowercase()
        val schemePattern = if (scheme == "*") "https?" else escapeJsRegex(scheme.lowercase())
        val hostPattern = when {
            host == "*" -> "[^/]*"
            host.startsWith("*.") -> "(?:[^/]*\\.)?" + escapeJsRegex(host.removePrefix("*."))
            else -> escapeJsRegex(host)
        }
        val pathPattern = if (pathRaw.isEmpty()) "/.*" else pathRaw.split("*").joinToString(".*") { escapeJsRegex(it) }
        return UserScriptUrlPattern("^$schemePattern://$hostPattern(?::\\d+)?$pathPattern$", "", false)
    }

    fun glob(pattern: String): UserScriptUrlPattern {
        val trimmed = pattern.trim()
        REGEX_LITERAL.matchEntire(trimmed)?.let { literal ->
            val flags = literal.groupValues[2].filter { it in SAFE_FLAGS }.toSet().joinToString("")
            return UserScriptUrlPattern(literal.groupValues[1], flags, true)
        }
        return UserScriptUrlPattern("^" + trimmed.split("*").joinToString(".*") { escapeJsRegex(it) } + "$", "", true)
    }
}
