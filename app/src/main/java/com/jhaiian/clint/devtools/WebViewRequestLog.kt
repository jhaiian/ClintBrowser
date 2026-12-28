package com.jhaiian.clint.devtools

class RecordedRequest(val method: String, val headers: List<Pair<String, String>>)

class WebViewRequestLog {
    private val requests = object : LinkedHashMap<String, RecordedRequest>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, RecordedRequest>?): Boolean =
            size > MAX_RECORDED_REQUESTS
    }

    @Synchronized
    fun record(url: String, method: String, headers: Map<String, String>) {
        requests[url] = RecordedRequest(method, headers.map { it.key to it.value })
    }

    @Synchronized
    fun take(url: String): RecordedRequest? = requests.remove(url)

    private companion object {
        const val MAX_RECORDED_REQUESTS = 20_000
    }
}
