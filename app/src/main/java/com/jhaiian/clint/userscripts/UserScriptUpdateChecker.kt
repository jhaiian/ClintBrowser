package com.jhaiian.clint.userscripts

import android.content.Context
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteTextFetch
import com.jhaiian.clint.util.RemoteUpdateEvent
import com.jhaiian.clint.util.remoteItemUpdates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.io.ByteArrayOutputStream

class UserScriptRemoteState(val hash: String, val etag: String?, val lastModified: String?)

sealed class UserScriptUpdateItemResult {
    data class UpToDate(val script: UserScript, val checked: UserScriptRemoteState? = null) : UserScriptUpdateItemResult()
    data class Updated(
        val script: UserScript,
        val newCode: String,
        val newRequiresCache: String,
        val newEtag: String?,
        val newLastModified: String?
    ) : UserScriptUpdateItemResult()
    data class LocallyModified(val script: UserScript) : UserScriptUpdateItemResult()
    data class Failed(val script: UserScript, val message: String) : UserScriptUpdateItemResult()
}

internal object UserScriptUpdateChecker {

    private class Sources(val codeUrl: String, val metaUrl: String?)

    fun checkAndUpdateAll(
        context: Context,
        scripts: List<UserScript>,
        forceUpdate: Boolean = false
    ): Flow<RemoteUpdateEvent<UserScript, UserScriptUpdateItemResult>> {
        val appContext = context.applicationContext
        return remoteItemUpdates(scripts.filter { !it.isLocal }) { script, onProgress ->
            tryCheckAndUpdate(appContext, script, forceUpdate, onProgress)
        }
    }

    private suspend fun tryCheckAndUpdate(
        context: Context,
        script: UserScript,
        forceUpdate: Boolean,
        onDownloadProgress: suspend (Long, Long) -> Unit
    ): UserScriptUpdateItemResult {
        val installed = UserScriptMetadataParser.parse(script.code, "")
        val sources = resolveSources(installed, script)
            ?: return UserScriptUpdateItemResult.Failed(script, context.getString(R.string.user_scripts_item_local_no_update))

        return try {
            if (!forceUpdate && sources.metaUrl != null) {
                val remoteVersion = UserScriptMetadataParser.parse(download(context, sources.metaUrl), "").version
                if (!UserScriptVersion.isNewer(remoteVersion, installed.version)) return UserScriptUpdateItemResult.UpToDate(script)
            }

            val output = ByteArrayOutputStream()
            val validators = if (forceUpdate) null else RemoteTextFetch.Validators(script.etag, script.lastModified)
            val fetched = RemoteTextFetch.fetchIfChanged(
                sources.codeUrl,
                UserScriptFetcher.requestHeaders(context, sources.codeUrl),
                validators,
                output,
                onDownloadProgress
            ) ?: return UserScriptUpdateItemResult.UpToDate(script)

            val newCode = output.toString("UTF-8")
            if (!UserScriptFetcher.isScriptSource(newCode) ||
                (UserScriptMetadataParser.isHeaderOnly(newCode) && !UserScriptMetadataParser.isHeaderOnly(script.code))
            ) {
                return UserScriptUpdateItemResult.Failed(script, context.getString(R.string.user_scripts_add_error_invalid_format))
            }

            if (!forceUpdate) {
                val remote = UserScriptRemoteState(UserScriptStore.codeHash(newCode), fetched.etag, fetched.lastModified)
                if (remote.hash == script.remoteHash || newCode == script.code) {
                    return UserScriptUpdateItemResult.UpToDate(script, remote)
                }
                val newVersion = UserScriptMetadataParser.parse(newCode, "").version
                if (UserScriptVersion.isOlder(newVersion, installed.version)) return UserScriptUpdateItemResult.UpToDate(script)
                if (UserScriptStore.isLocallyModified(script)) return UserScriptUpdateItemResult.LocallyModified(script)
            }

            val assets = UserScriptStore.assetsFor(newCode)
            assets.failed.firstOrNull()?.let { url ->
                return UserScriptUpdateItemResult.Failed(script, context.getString(R.string.user_scripts_require_failed, url))
            }

            UserScriptUpdateItemResult.Updated(script, newCode, assets.cache, fetched.etag, fetched.lastModified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UserScriptUpdateItemResult.Failed(script, RemoteTextFetch.errorMessage(context, e))
        }
    }

    private suspend fun download(context: Context, url: String): String {
        val output = ByteArrayOutputStream()
        RemoteTextFetch.fetch(url, UserScriptFetcher.requestHeaders(context, url), output) { _, _ -> }
        return output.toString("UTF-8")
    }

    private fun resolveSources(metadata: UserScriptMetadata, script: UserScript): Sources? {
        val updateUrl = metadata.updateUrl.takeIf { it.isNotBlank() }
        val metaUrl = updateUrl?.takeIf(::isMetaUrl)
        val codeUrl = metadata.downloadUrl.takeIf { it.isNotBlank() }
            ?: updateUrl?.takeUnless(::isMetaUrl)
            ?: script.sourceUrl?.takeIf { it.isNotBlank() && !isMetaUrl(it) }
            ?: metaUrl?.let(::userUrlFor)
            ?: return null
        return Sources(codeUrl, metaUrl)
    }

    private fun isMetaUrl(url: String): Boolean =
        url.substringBefore('#').substringBefore('?').endsWith(".meta.js", ignoreCase = true)

    private fun userUrlFor(metaUrl: String): String {
        val path = metaUrl.substringBefore('#').substringBefore('?')
        return path.dropLast(".meta.js".length) + ".user.js" + metaUrl.substring(path.length)
    }
}
