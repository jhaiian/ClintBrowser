package com.jhaiian.clint.util

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import com.jhaiian.clint.R
import com.jhaiian.clint.downloads.ClintDownloadManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import okhttp3.Request
import java.io.IOException
import java.io.OutputStream

internal object RemoteTextFetch {

    private const val PROGRESS_INTERVAL_MS = 80L

    class Validators(val etag: String?, val lastModified: String?)

    class Fetched(val etag: String?, val lastModified: String?)

    class HttpException(val code: Int) : IOException("HTTP $code")

    fun isValidUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) return false
        return !Uri.parse(trimmed).host.isNullOrBlank()
    }

    fun errorMessage(context: Context, error: Exception): String =
        if (error is HttpException) context.getString(R.string.quiver_guard_download_error_http, error.code)
        else context.getString(R.string.quiver_guard_download_error_network)

    suspend fun fetch(
        url: String,
        headers: Map<String, String>,
        output: OutputStream,
        onProgress: suspend (bytesRead: Long, totalBytes: Long) -> Unit
    ): Fetched = fetchIfChanged(url, headers, null, output, onProgress) ?: throw HttpException(304)

    suspend fun fetchIfChanged(
        url: String,
        headers: Map<String, String>,
        validators: Validators?,
        output: OutputStream,
        onProgress: suspend (bytesRead: Long, totalBytes: Long) -> Unit
    ): Fetched? {
        val builder = Request.Builder().url(url)
        headers.forEach { (name, value) -> builder.header(name, value) }
        if (validators != null) {
            if (!validators.etag.isNullOrBlank()) builder.header("If-None-Match", validators.etag)
            else if (!validators.lastModified.isNullOrBlank()) builder.header("If-Modified-Since", validators.lastModified)
        }
        val call = ClintDownloadManager.httpClient.newCall(builder.build())
        currentCoroutineContext()[Job]?.invokeOnCompletion { call.cancel() }
        call.execute().use { response ->
            if (response.code == 304) return null
            if (!response.isSuccessful) throw HttpException(response.code)
            val etag = response.header("ETag")
            if (validators != null && !etag.isNullOrBlank() && etag == validators.etag) return null
            val body = response.body
            val totalBytes = body.contentLength()
            var bytesRead = 0L
            var lastEmitMillis = 0L
            onProgress(0L, totalBytes)
            body.byteStream().use { input ->
                val buffer = ByteArray(8 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    bytesRead += read
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastEmitMillis >= PROGRESS_INTERVAL_MS || bytesRead == totalBytes) {
                        lastEmitMillis = now
                        onProgress(bytesRead, totalBytes)
                    }
                }
            }
            output.flush()
            currentCoroutineContext().ensureActive()
            return Fetched(etag, response.header("Last-Modified"))
        }
    }
}
