package com.jhaiian.clint.quiver

import android.content.Context
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteTextFetch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.util.UUID

sealed class CustomFilterListFetchProgress {
    data class Progress(val bytesRead: Long, val totalBytes: Long) : CustomFilterListFetchProgress()
    data class Success(
        val file: File,
        val bytesTotal: Long,
        val ruleCount: Long,

        val metadata: Map<String, String>
    ) : CustomFilterListFetchProgress()
}

class CustomFilterListFetchException(message: String) : Exception(message)

internal object CustomFilterListFetcher {

    private fun tempFileFor(context: Context): File {
        val dir = File(context.applicationContext.cacheDir, "quiver_guard_fetch")
        dir.mkdirs()
        return File(dir, "fetch_${UUID.randomUUID()}.txt")
    }

    fun fetch(context: Context, url: String): Flow<CustomFilterListFetchProgress> = flow {
        val appContext = context.applicationContext
        val tempFile = tempFileFor(appContext)

        try {
            tempFile.outputStream().use { output ->
                RemoteTextFetch.fetch(url, FilterListDownloader.requestHeaders(appContext), output) { bytesRead, totalBytes ->
                    emit(CustomFilterListFetchProgress.Progress(bytesRead, totalBytes))
                }
            }
            val analysis = FilterListContentValidator.validate(tempFile)
                ?: throw CustomFilterListFetchException(appContext.getString(R.string.filter_list_add_error_invalid_format))
            emit(
                CustomFilterListFetchProgress.Success(
                    tempFile,
                    tempFile.length(),
                    analysis.ruleCount,
                    analysis.metadata
                )
            )
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: CustomFilterListFetchException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            throw CustomFilterListFetchException(RemoteTextFetch.errorMessage(appContext, e))
        }
    }.flowOn(Dispatchers.IO)
}
