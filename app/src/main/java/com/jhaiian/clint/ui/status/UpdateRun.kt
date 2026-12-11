package com.jhaiian.clint.ui.status

import android.content.Context
import android.widget.Toast
import com.jhaiian.clint.R
import com.jhaiian.clint.util.RemoteUpdateEvent
import com.jhaiian.clint.util.formatFileSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

interface UpdateRunState {
    var isUpdateRunning: Boolean
    var updateProgress: UpdateProgressUi?
}

internal fun <T, R> Context.launchUpdateRun(
    scope: CoroutineScope,
    state: UpdateRunState,
    title: String,
    forceUpdate: Boolean,
    totalCount: Int,
    events: Flow<RemoteUpdateEvent<T, R>>,
    nameOf: (T) -> String,
    onResult: (R) -> Unit,
    onComplete: () -> Unit,
    onFinish: () -> Unit = {}
): Job {
    val checkingText = getString(
        if (forceUpdate) R.string.filter_list_force_update_progress_preparing else R.string.filter_list_update_progress_checking
    )
    state.isUpdateRunning = true
    state.updateProgress = UpdateProgressUi(title = title, totalCount = totalCount, statusText = checkingText)
    return scope.launch {
        try {
            events.collect { event ->
                when (event) {
                    is RemoteUpdateEvent.Checking -> state.updateProgress = state.updateProgress?.copy(
                        processedCount = event.index,
                        statusText = checkingText,
                        currentListName = nameOf(event.item)
                    )
                    is RemoteUpdateEvent.Downloading -> state.updateProgress = state.updateProgress?.copy(
                        statusText = downloadStatusText(event.bytesRead, event.totalBytes)
                    )
                    is RemoteUpdateEvent.Complete -> {
                        state.updateProgress = state.updateProgress?.let { it.copy(processedCount = it.processedCount + 1) }
                        onResult(event.result)
                    }
                }
            }
            state.updateProgress = null
            onComplete()
        } catch (e: CancellationException) {
            state.updateProgress = null
            Toast.makeText(this@launchUpdateRun, getString(R.string.filter_list_update_cancelled), Toast.LENGTH_SHORT).show()
            throw e
        } catch (_: Exception) {
            state.updateProgress = null
            Toast.makeText(this@launchUpdateRun, getString(R.string.filter_list_update_error_generic), Toast.LENGTH_SHORT).show()
        } finally {
            state.isUpdateRunning = false
            onFinish()
        }
    }
}

private fun Context.downloadStatusText(bytesRead: Long, totalBytes: Long): String =
    if (totalBytes > 0L) {
        getString(R.string.filter_list_update_progress_downloading_known, formatFileSize(bytesRead), formatFileSize(totalBytes))
    } else {
        getString(R.string.filter_list_update_progress_downloading_unknown, formatFileSize(bytesRead))
    }
