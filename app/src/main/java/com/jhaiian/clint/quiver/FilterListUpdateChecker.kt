package com.jhaiian.clint.quiver

import android.content.Context
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteTextFetch
import com.jhaiian.clint.util.RemoteUpdateEvent
import com.jhaiian.clint.util.remoteItemUpdates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

sealed class FilterListUpdateItemResult {

    data class Skipped(val filterList: FilterList) : FilterListUpdateItemResult()

    data class UpToDate(val filterList: FilterList) : FilterListUpdateItemResult()
    data class Updated(
        val filterList: FilterList,
        val newRuleCount: Long,
        val newFileSizeBytes: Long,
        val newEtag: String?,
        val newLastModified: String?
    ) : FilterListUpdateItemResult()
    data class Failed(val filterList: FilterList, val message: String) : FilterListUpdateItemResult()
}

internal object FilterListUpdateChecker {

    private val updateMutex = Mutex()

    fun checkAndUpdateAll(
        context: Context,
        filterLists: List<FilterList>,
        forceUpdate: Boolean = false
    ): Flow<RemoteUpdateEvent<FilterList, FilterListUpdateItemResult>> {
        val appContext = context.applicationContext
        return remoteItemUpdates(filterLists.filter { it.isDownloaded && !it.isLocal }) { filterList, onProgress ->
            updateMutex.withLock { tryCheckAndUpdate(appContext, filterList, forceUpdate, onProgress) }
        }
    }

    private suspend fun tryCheckAndUpdate(
        context: Context,
        filterList: FilterList,
        forceUpdate: Boolean = false,
        onDownloadProgress: suspend (Long, Long) -> Unit
    ): FilterListUpdateItemResult {
        val targetFile = FilterListDownloader.localFileFor(context, filterList.id)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.update.part")

        return try {
            tempFile.parentFile?.mkdirs()
            val validators = if (forceUpdate) null else RemoteTextFetch.Validators(filterList.etag, filterList.lastModified)
            val fetched = tempFile.outputStream().use { output ->
                RemoteTextFetch.fetchIfChanged(
                    filterList.downloadUrl,
                    FilterListDownloader.requestHeaders(context),
                    validators,
                    output,
                    onDownloadProgress
                )
            }
            if (fetched == null) {
                tempFile.delete()
                return FilterListUpdateItemResult.UpToDate(filterList)
            }

            val analysis = FilterListContentValidator.validate(tempFile)
            if (analysis == null) {
                tempFile.delete()
                return FilterListUpdateItemResult.Failed(
                    filterList,
                    context.getString(R.string.filter_list_update_validation_failed, filterList.name)
                )
            }

            val newFileSize = tempFile.length()
            FilterListDownloader.install(tempFile, targetFile)

            FilterListUpdateItemResult.Updated(
                filterList,
                analysis.ruleCount,
                newFileSize,
                fetched.etag,
                fetched.lastModified
            )
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            FilterListUpdateItemResult.Failed(filterList, RemoteTextFetch.errorMessage(context, e))
        }
    }
}
