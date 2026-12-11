package com.jhaiian.clint.userscripts

import android.content.Context
import android.webkit.CookieManager
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.webview.GenericUserAgent
import com.jhaiian.clint.util.RemoteTextFetch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.ByteArrayOutputStream

sealed class UserScriptFetchProgress {
    data class Progress(val bytesRead: Long, val totalBytes: Long) : UserScriptFetchProgress()
    data class Success(val code: String, val metadata: UserScriptMetadata) : UserScriptFetchProgress()
}

class UserScriptFetchException(message: String) : Exception(message)

internal object UserScriptFetcher {

    fun requestHeaders(context: Context, url: String): Map<String, String> = buildMap {
        put("User-Agent", GenericUserAgent.resolve(context))
        put("Accept", "text/javascript, application/javascript, text/plain, */*;q=0.8")
        runCatching { CookieManager.getInstance().getCookie(url) }.getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?.let { put("Cookie", it) }
    }

    fun isScriptSource(code: String): Boolean {
        val trimmed = code.trimStart()
        return trimmed.isNotEmpty() &&
            !trimmed.startsWith("<!doctype html", ignoreCase = true) &&
            !trimmed.startsWith("<html", ignoreCase = true)
    }

    fun fetch(context: Context, url: String): Flow<UserScriptFetchProgress> = flow {
        val appContext = context.applicationContext
        try {
            val output = ByteArrayOutputStream()
            RemoteTextFetch.fetch(url, requestHeaders(appContext, url), output) { bytesRead, totalBytes ->
                emit(UserScriptFetchProgress.Progress(bytesRead, totalBytes))
            }
            val code = output.toString("UTF-8")
            if (!isScriptSource(code)) {
                throw UserScriptFetchException(appContext.getString(R.string.user_scripts_add_error_invalid_format))
            }
            emit(UserScriptFetchProgress.Success(code, UserScriptMetadataParser.parse(code, "Untitled Script")))
        } catch (e: CancellationException) {
            throw e
        } catch (e: UserScriptFetchException) {
            throw e
        } catch (e: Exception) {
            throw UserScriptFetchException(RemoteTextFetch.errorMessage(appContext, e))
        }
    }.flowOn(Dispatchers.IO)
}
