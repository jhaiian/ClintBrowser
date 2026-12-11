package com.jhaiian.clint.userscripts

import android.content.Context
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteTextFetch
import com.jhaiian.clint.util.RemoteUpdateEvent
import com.jhaiian.clint.util.remoteItemUpdates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.io.ByteArrayOutputStream

sealed class UserScriptUpdateItemResult {
    data class UpToDate(val script: UserScript) : UserScriptUpdateItemResult()
    data class Updated(
        val script: UserScript,
        val newCode: String,
        val newRequiresCache: String,
        val newEtag: String?,
        val newLastModified: String?
    ) : UserScriptUpdateItemResult()
    data class Failed(val script: UserScript, val message: String) : UserScriptUpdateItemResult()
}

internal object UserScriptUpdateChecker {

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
        val url = resolveUpdateUrl(script)
            ?: return UserScriptUpdateItemResult.Failed(script, context.getString(R.string.user_scripts_item_local_no_update))

        return try {
            val output = ByteArrayOutputStream()
            val validators = if (forceUpdate) null else RemoteTextFetch.Validators(script.etag, script.lastModified)
            val fetched = RemoteTextFetch.fetchIfChanged(
                url,
                UserScriptFetcher.requestHeaders(context, url),
                validators,
                output,
                onDownloadProgress
            ) ?: return UserScriptUpdateItemResult.UpToDate(script)

            val newCode = output.toString("UTF-8")
            if (!UserScriptFetcher.isScriptSource(newCode)) {
                return UserScriptUpdateItemResult.Failed(script, context.getString(R.string.user_scripts_add_error_invalid_format))
            }

            if (!forceUpdate && newCode == script.code) {
                return UserScriptUpdateItemResult.UpToDate(script)
            }

            val newRequiresCache = UserScriptStore.requiresCacheFor(newCode)

            UserScriptUpdateItemResult.Updated(script, newCode, newRequiresCache, fetched.etag, fetched.lastModified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UserScriptUpdateItemResult.Failed(script, RemoteTextFetch.errorMessage(context, e))
        }
    }

    private fun resolveUpdateUrl(script: UserScript): String? {
        val metadata = UserScriptMetadataParser.parse(script.code, "")
        return metadata.downloadUrl.takeIf { it.isNotBlank() }
            ?: metadata.updateUrl.takeIf { it.isNotBlank() }
            ?: script.sourceUrl?.takeIf { it.isNotBlank() }
    }
}
