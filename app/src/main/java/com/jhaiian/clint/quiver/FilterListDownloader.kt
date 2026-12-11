package com.jhaiian.clint.quiver

import android.content.Context
import android.webkit.WebSettings
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteTextFetch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

sealed class FilterListDownloadProgress {
    data class Progress(val bytesRead: Long, val totalBytes: Long) : FilterListDownloadProgress()
    data class Success(
        val file: File,
        val bytesTotal: Long,
        val ruleCount: Long,

        val etag: String? = null,
        val lastModified: String? = null
    ) : FilterListDownloadProgress()
}

class FilterListDownloadException(message: String) : Exception(message)

internal object FilterListDownloader {

    fun localFileFor(context: Context, filterListId: Long): File {
        val dir = File(context.applicationContext.filesDir, "quiver_guard")
        return File(dir, "filter_list_$filterListId.txt")
    }

    fun requestHeaders(context: Context): Map<String, String> = mapOf(
        "User-Agent" to WebSettings.getDefaultUserAgent(context),
        "Accept" to "text/plain, */*;q=0.8"
    )

    fun install(tempFile: File, targetFile: File) {
        if (targetFile.exists()) targetFile.delete()
        if (!tempFile.renameTo(targetFile)) {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
        }
    }

    fun download(context: Context, filterList: FilterList): Flow<FilterListDownloadProgress> = flow {
        val appContext = context.applicationContext
        val targetFile = localFileFor(appContext, filterList.id)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
        targetFile.parentFile?.mkdirs()

        try {
            val fetched = tempFile.outputStream().use { output ->
                RemoteTextFetch.fetch(filterList.downloadUrl, requestHeaders(appContext), output) { bytesRead, totalBytes ->
                    emit(FilterListDownloadProgress.Progress(bytesRead, totalBytes))
                }
            }
            val analysis = FilterListContentValidator.validate(tempFile)
                ?: throw FilterListDownloadException(appContext.getString(R.string.filter_list_update_validation_failed, filterList.name))
            install(tempFile, targetFile)
            emit(FilterListDownloadProgress.Success(
                targetFile,
                targetFile.length(),
                analysis.ruleCount,
                fetched.etag,
                fetched.lastModified
            ))
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: FilterListDownloadException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            throw FilterListDownloadException(RemoteTextFetch.errorMessage(appContext, e))
        }
    }.flowOn(Dispatchers.IO)
}
