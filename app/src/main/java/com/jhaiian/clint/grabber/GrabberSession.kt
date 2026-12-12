package com.jhaiian.clint.grabber

import com.jhaiian.clint.profiles.WebProfiles
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class GrabberSession(
    val userAgent: String,
    val profileId: String?,
    val isIncognito: Boolean
) {
    private val cookieCache = ConcurrentHashMap<String, String>()

    fun cookiesFor(url: HttpUrl): String = cookieCache.getOrPut(url.host) { WebProfiles.cookieFor(profileId, url.toString()) }

    fun request(url: HttpUrl, referer: String? = null, accept: String? = null): Request.Builder {
        val builder = Request.Builder().url(url).header("User-Agent", userAgent)
        if (!referer.isNullOrEmpty()) builder.header("Referer", referer)
        if (accept != null) builder.header("Accept", accept)
        val cookies = cookiesFor(url)
        if (cookies.isNotEmpty()) builder.header("Cookie", cookies)
        return builder
    }
}

internal suspend fun Call.awaitResponse(): Response = suspendCancellableCoroutine { continuation ->
    val call = this
    continuation.invokeOnCancellation { call.cancel() }
    call.enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            continuation.resume(response)
        }
    })
}
