package com.jhaiian.clint.userscripts

import android.content.Context
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserScriptStore(context: Context) {
    private val appContext = context.applicationContext
    private val db = UserScriptDatabase(appContext)

    fun all(): List<UserScript> = db.getAll()

    fun get(id: Long): UserScript? = db.getById(id)

    suspend fun install(code: String, sourceUrl: String?, assets: UserScriptAssets): Long {
        val id = withContext(Dispatchers.IO) {
            db.insert(code, assets.cache, true, sourceUrl, sourceUrl?.let { codeHash(code) })
        }
        UserScriptState.bumpDataVersion(appContext)
        return id
    }

    suspend fun save(id: Long, code: String, assets: UserScriptAssets) {
        withContext(Dispatchers.IO) { db.update(id, code, assets.cache, baselineOf(id)) }
        UserScriptState.bumpDataVersion(appContext)
    }

    suspend fun replace(id: Long, code: String, sourceUrl: String?, downloaded: Boolean, assets: UserScriptAssets) {
        withContext(Dispatchers.IO) {
            val remoteHash = if (downloaded) codeHash(code) else baselineOf(id)
            db.replace(id, code, assets.cache, sourceUrl, remoteHash, System.currentTimeMillis())
        }
        UserScriptState.bumpDataVersion(appContext)
    }

    private fun baselineOf(id: Long): String? {
        val script = db.getById(id) ?: return null
        return script.remoteHash ?: script.sourceUrl?.let { codeHash(script.code) }
    }

    fun findInstalled(metadata: UserScriptMetadata, sourceUrl: String?): UserScript? {
        val scripts = all()
        if (!sourceUrl.isNullOrBlank()) {
            scripts.firstOrNull { it.sourceUrl == sourceUrl }?.let { return it }
        }
        if (!metadata.hasMetadataBlock || metadata.name.isBlank()) return null
        return scripts.firstOrNull { script ->
            val installed = UserScriptMetadataParser.parse(script.code, "")
            installed.name == metadata.name && installed.namespace == metadata.namespace
        }
    }

    fun applyUpdate(result: UserScriptUpdateItemResult.Updated) {
        db.applyUpdateResult(
            result.script.id, result.newCode, result.newRequiresCache,
            result.newEtag, result.newLastModified, codeHash(result.newCode), System.currentTimeMillis()
        )
        UserScriptState.bumpDataVersion(appContext)
    }

    fun markChecked(id: Long, remote: UserScriptRemoteState) {
        db.markChecked(id, remote.hash, remote.etag, remote.lastModified)
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        db.setEnabled(id, enabled)
        UserScriptState.bumpDataVersion(appContext)
    }

    fun remove(ids: Set<Long>) {
        if (ids.isEmpty()) return
        db.removeAll(ids)
        UserScriptGrants.revoke(ids)
        UserScriptValues.forget(ids)
        UserScriptState.bumpDataVersion(appContext)
    }

    companion object {
        fun storageKey(scriptId: Long): String = "us_$scriptId"

        fun codeHash(code: String): String =
            MessageDigest.getInstance("SHA-256").digest(code.toByteArray()).joinToString("") { "%02x".format(it) }

        fun isLocallyModified(script: UserScript): Boolean {
            val baseline = script.remoteHash ?: return script.sourceUrl == null
            return codeHash(script.code) != baseline
        }

        suspend fun assetsFor(code: String): UserScriptAssets = withContext(Dispatchers.IO) {
            val meta = UserScriptMetadataParser.parse(code, "")
            if (meta.requires.isEmpty() && meta.resources.isEmpty()) UserScriptAssets("", emptyList())
            else UserScriptRequireFetcher.fetchAssets(meta)
        }
    }
}
