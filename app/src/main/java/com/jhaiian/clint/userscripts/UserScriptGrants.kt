package com.jhaiian.clint.userscripts

import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

internal class UserScriptGrant(val scriptId: Long, val name: String, private val connects: List<String>) {
    val storageKey = UserScriptStore.storageKey(scriptId)

    fun allowsRequestTo(host: String, pageHost: String): Boolean {
        val target = host.lowercase()
        return connects.isEmpty() || target == pageHost.lowercase() ||
            connects.any { it == "*" || target == it || target.endsWith(".$it") }
    }

    fun ownsCommand(id: String): Boolean = id.startsWith("$storageKey:")
}

internal object UserScriptGrants {
    private val random = SecureRandom()
    private val tokens = ConcurrentHashMap<Long, String>()
    private val grants = ConcurrentHashMap<String, UserScriptGrant>()

    val runtimeToken: String = newToken()

    fun issue(scriptId: Long, name: String, connects: List<String>): String {
        val token = tokens.computeIfAbsent(scriptId) { newToken() }
        grants[token] = UserScriptGrant(scriptId, name, connects.map(::connectHost).filter { it.isNotEmpty() })
        return token
    }

    fun forToken(token: String): UserScriptGrant? = grants[token]

    fun revoke(scriptIds: Collection<Long>) {
        scriptIds.forEach { id -> tokens.remove(id)?.let(grants::remove) }
    }

    fun connectHost(entry: String): String =
        entry.trim().lowercase().substringAfter("://").substringBefore('/').substringBefore(':')

    fun newToken(): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
