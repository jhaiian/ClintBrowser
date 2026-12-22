package com.jhaiian.clint.blocker

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

class WebsiteBlockerDownloaderTest {
    @get:Rule val files = TemporaryFolder()

    private fun server() = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).apply {
        soTimeout = 5000
    }

    private fun Socket.reply(headers: String, body: String = "") {
        soTimeout = 5000
        val request = getInputStream().bufferedReader()
        while (!request.readLine().isNullOrEmpty()) { /* Consume request headers. */ }
        getOutputStream().write("HTTP/1.1 $headers\r\nConnection: close\r\n\r\n$body".toByteArray())
    }

    @Test
    fun cancelDuringStalledBodyKeepsTheInstalledList() = runBlocking {
        val destination = files.newFile("hosts").apply { writeText("installed") }
        val started = CompletableDeferred<Unit>()
        server().use { server ->
            val download = async(Dispatchers.Default) {
                WebsiteBlockerDownloader.download("http://127.0.0.1:${server.localPort}/", destination, null, null) { _, _ ->
                    started.complete(Unit)
                }
            }
            server.accept().use { socket ->
                socket.reply("200 OK\r\nContent-Length: 100", "partial")
                withTimeout(5000) { started.await() }
                download.cancel()
                // A cancelled job must finish even while the server keeps the socket open.
                withTimeout(3000) { download.join() }
                assertTrue(download.isCancelled)
            }
        }
        assertEquals("installed", destination.readText())
        assertEquals(listOf("hosts"), files.root.list()!!.toList())
    }

    @Test
    fun truncatedResponseLeavesNoPartialList() = runBlocking {
        val destination = files.newFile("hosts").apply { writeText("installed") }
        server().use { server ->
            val download = async(Dispatchers.Default) {
                WebsiteBlockerDownloader.download("http://127.0.0.1:${server.localPort}/", destination, null, null) { _, _ -> }
            }
            server.accept().use { it.reply("200 OK\r\nContent-Length: 100", "partial") }
            assertTrue(download.await() is WebsiteBlockerDownloader.Result.Failure)
        }
        assertEquals("installed", destination.readText())
        assertEquals(listOf("hosts"), files.root.list()!!.toList())
    }

    @Test
    fun completedResponseReplacesListAndReportsMetadata() = runBlocking {
        val destination = files.newFile("hosts").apply { writeText("installed") }
        server().use { server ->
            val download = async(Dispatchers.Default) {
                WebsiteBlockerDownloader.download("http://127.0.0.1:${server.localPort}/", destination, null, null) { _, _ -> }
            }
            server.accept().use { it.reply("200 OK\r\nContent-Length: 3\r\nETag: v2", "new") }
            assertEquals(WebsiteBlockerDownloader.Result.Success("v2", null, 3), download.await())
        }
        assertEquals("new", destination.readText())
        assertEquals(listOf("hosts"), files.root.list()!!.toList())
    }
}
