package com.jhaiian.clint.userscripts

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.webkit.JavaScriptReplyProxy
import org.json.JSONArray
import org.json.JSONObject

internal object UserScriptValues {

    private const val MAX_CHANGES = 64
    private const val MAX_LISTENERS = 64

    private class Slot(val value: String?)

    private class Change(val seq: Int, val key: String, val oldValue: String?, val newValue: String?, val document: String)

    private class Channel {
        var seq = 0
        val changes = ArrayDeque<Change>()
        val listeners = LinkedHashSet<JavaScriptReplyProxy>()
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val channels = HashMap<String, Channel>()
    private val incognitoValues = HashMap<Long, HashMap<String, Slot>>()
    private var database: UserScriptDatabase? = null

    private fun db(context: Context): UserScriptDatabase =
        database ?: UserScriptDatabase(context.applicationContext).also { database = it }

    private fun channel(storageKey: String, incognito: Boolean): Channel =
        channels.getOrPut(if (incognito) "$storageKey#incognito" else storageKey) { Channel() }

    @Synchronized
    fun get(context: Context, scriptId: Long, key: String, incognito: Boolean): String? {
        if (incognito) incognitoValues[scriptId]?.get(key)?.let { return it.value }
        return db(context).getValue(scriptId, key)
    }

    @Synchronized
    fun keys(context: Context, scriptId: Long, incognito: Boolean): List<String> {
        val keys = LinkedHashSet(db(context).valueKeys(scriptId))
        if (incognito) {
            incognitoValues[scriptId]?.forEach { (key, slot) -> if (slot.value == null) keys.remove(key) else keys.add(key) }
        }
        return keys.toList()
    }

    fun put(context: Context, grant: UserScriptGrant, key: String, value: String?, incognito: Boolean, document: String) {
        val pings = synchronized(this) {
            val previous = get(context, grant.scriptId, key, incognito)
            when {
                incognito -> incognitoValues.getOrPut(grant.scriptId) { HashMap() }[key] = Slot(value)
                value == null -> db(context).deleteValue(grant.scriptId, key)
                else -> db(context).putValue(grant.scriptId, key, value)
            }
            val channel = channel(grant.storageKey, incognito)
            channel.seq++
            channel.changes.addLast(Change(channel.seq, key, previous, value, document))
            while (channel.changes.size > MAX_CHANGES) channel.changes.removeFirst()
            channel.listeners.toList()
        }
        if (pings.isEmpty()) return
        mainHandler.post { pings.forEach { it.postMessage("v:${grant.storageKey}") } }
    }

    @Synchronized
    fun sequence(grant: UserScriptGrant, incognito: Boolean): Int = channel(grant.storageKey, incognito).seq

    @Synchronized
    fun changesSince(grant: UserScriptGrant, incognito: Boolean, since: Int): String {
        val out = JSONArray()
        channel(grant.storageKey, incognito).changes.filter { it.seq > since }.forEach { change ->
            out.put(
                JSONObject()
                    .put("seq", change.seq)
                    .put("k", change.key)
                    .put("o", change.oldValue ?: JSONObject.NULL)
                    .put("n", change.newValue ?: JSONObject.NULL)
                    .put("d", change.document)
            )
        }
        return out.toString()
    }

    @Synchronized
    fun listen(grant: UserScriptGrant, incognito: Boolean, proxy: JavaScriptReplyProxy) {
        val listeners = channel(grant.storageKey, incognito).listeners
        listeners.remove(proxy)
        listeners.add(proxy)
        while (listeners.size > MAX_LISTENERS) listeners.remove(listeners.first())
    }

    @Synchronized
    fun forget(scriptIds: Collection<Long>) {
        scriptIds.forEach { id ->
            incognitoValues.remove(id)
            val storageKey = UserScriptStore.storageKey(id)
            channels.remove(storageKey)
            channels.remove("$storageKey#incognito")
        }
    }

    @Synchronized
    fun clearIncognito() {
        incognitoValues.clear()
        channels.keys.removeAll { it.endsWith("#incognito") }
    }
}
