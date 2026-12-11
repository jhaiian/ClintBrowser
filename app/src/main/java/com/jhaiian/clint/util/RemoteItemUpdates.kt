package com.jhaiian.clint.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

sealed interface RemoteUpdateEvent<out T, out R> {
    class Checking<T>(val item: T, val index: Int) : RemoteUpdateEvent<T, Nothing>
    class Downloading<T>(val item: T, val bytesRead: Long, val totalBytes: Long) : RemoteUpdateEvent<T, Nothing>
    class Complete<R>(val result: R) : RemoteUpdateEvent<Nothing, R>
}

internal fun <T, R> remoteItemUpdates(
    items: List<T>,
    check: suspend (item: T, onProgress: suspend (bytesRead: Long, totalBytes: Long) -> Unit) -> R
): Flow<RemoteUpdateEvent<T, R>> = flow {
    for ((index, item) in items.withIndex()) {
        currentCoroutineContext().ensureActive()
        emit(RemoteUpdateEvent.Checking(item, index))
        val result = check(item) { bytesRead, totalBytes ->
            emit(RemoteUpdateEvent.Downloading(item, bytesRead, totalBytes))
        }
        currentCoroutineContext().ensureActive()
        emit(RemoteUpdateEvent.Complete(result))
    }
}.flowOn(Dispatchers.IO)
