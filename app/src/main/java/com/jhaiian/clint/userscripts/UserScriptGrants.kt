package com.jhaiian.clint.userscripts

import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

internal class UserScriptGrant(scriptId: Long, private val connects: List<String>) {
    val storageKey = UserScriptStore.storageKey(scriptId)

    fun allowsRequestTo(host: String, pageHost: String): Boolean {
        val target = host.lowercase()
        return connects.isEmpty() || target == pageHost.lowercase() ||
            connects.any { it == "*" || target == it || target.endsWith(".$it") }
    }
}

internal object UserScriptGrants {
    private val random = SecureRandom()
    private val tokens = ConcurrentHashMap<Long, String>()
    private val grants = ConcurrentHashMap<String, UserScriptGrant>()

    fun issue(scriptId: Long, connects: List<String>): String {
        val token = tokens.computeIfAbsent(scriptId) { newToken() }
        grants[token] = UserScriptGrant(scriptId, connects.map(::connectHost).filter { it.isNotEmpty() })
        return token
    }

    fun forToken(token: String): UserScriptGrant? = grants[token]

    private fun connectHost(entry: String): String =
        entry.trim().lowercase().substringAfter("://").substringBefore('/').substringBefore(':')

    private fun newToken(): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
