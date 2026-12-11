package com.jhaiian.clint.userscripts

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserScriptStore(context: Context) {
    private val appContext = context.applicationContext
    private val db = UserScriptDatabase(appContext)

    fun all(): List<UserScript> = db.getAll()

    fun get(id: Long): UserScript? = db.getById(id)

    suspend fun install(code: String, sourceUrl: String? = null): Long {
        val requiresCache = requiresCacheFor(code)
        val id = withContext(Dispatchers.IO) { db.insert(code, requiresCache, true, sourceUrl) }
        UserScriptState.bumpDataVersion(appContext)
        return id
    }

    suspend fun save(id: Long, code: String) {
        val requiresCache = requiresCacheFor(code)
        withContext(Dispatchers.IO) { db.update(id, code, requiresCache) }
        UserScriptState.bumpDataVersion(appContext)
    }

    fun applyUpdate(result: UserScriptUpdateItemResult.Updated) {
        db.applyUpdateResult(
            result.script.id, result.newCode, result.newRequiresCache,
            result.newEtag, result.newLastModified, System.currentTimeMillis()
        )
        UserScriptState.bumpDataVersion(appContext)
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        db.setEnabled(id, enabled)
        UserScriptState.bumpDataVersion(appContext)
    }

    fun remove(ids: Set<Long>) {
        if (ids.isEmpty()) return
        db.removeAll(ids)
        val values = appContext.getSharedPreferences(GM_VALUES_PREFS, Context.MODE_PRIVATE)
        val prefixes = ids.map { "${storageKey(it)}|" }
        val editor = values.edit()
        values.all.keys.filter { key -> prefixes.any { key.startsWith(it) } }.forEach { editor.remove(it) }
        editor.apply()
        UserScriptState.bumpDataVersion(appContext)
    }

    companion object {
        const val GM_VALUES_PREFS = "user_script_gm_values"

        fun storageKey(scriptId: Long): String = "us_$scriptId"

        suspend fun requiresCacheFor(code: String): String = withContext(Dispatchers.IO) {
            val meta = UserScriptMetadataParser.parse(code, "")
            if (meta.requires.isEmpty() && meta.resources.isEmpty()) "" else UserScriptRequireFetcher.fetchAssets(meta)
        }
    }
}
