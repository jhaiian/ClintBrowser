package com.jhaiian.clint.browser

import androidx.lifecycle.Lifecycle
import com.jhaiian.clint.browser.delegates.applyDataSaverSettings
import com.jhaiian.clint.browser.delegates.onBackgroundPlaybackCommand
import com.jhaiian.clint.browser.delegates.onNetworkChanged
import com.jhaiian.clint.browser.delegates.onTranslationOffered
import com.jhaiian.clint.browser.media.BackgroundPlayback
import com.jhaiian.clint.browser.network.NetworkSwitchMonitor
import com.jhaiian.clint.browser.webview.ClintWebView
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.settings.datasaver.DataSaverMode
import com.jhaiian.clint.translation.ClintTranslations
import java.util.concurrent.CopyOnWriteArrayList

internal object BrowserHosts {

    private val hosts = CopyOnWriteArrayList<MainActivity>()

    fun register(host: MainActivity) {
        hosts.remove(host)
        hosts.add(host)
        if (hosts.size == 1) attachHooks()
    }

    fun bringToFront(host: MainActivity) {
        if (hosts.remove(host)) hosts.add(host)
    }

    fun unregister(host: MainActivity) {
        if (hosts.remove(host) && hosts.isEmpty()) detachHooks()
    }

    fun usesProfile(profileId: String): Boolean =
        hosts.any { host -> host.tabManager.tabs.any { !it.isIncognito && it.profileId == profileId } }

    fun hasWebApps(): Boolean = hosts.any { it.isWebApp }

    private fun hostOfTab(tabId: String): MainActivity? =
        hosts.firstOrNull { host -> host.tabManager.find(tabId) != null }

    private fun hostOf(view: ClintWebView): MainActivity? =
        hosts.firstOrNull { host -> host.tabManager.tabs.any { it.webView === view } }

    private fun attachHooks() {
        DataSaverMode.onActiveChanged = { hosts.forEach { it.applyDataSaverSettings() } }
        ClintDownloadManager.incognitoSource = {
            hosts.any { it.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && it.tabManager.activeTab?.isIncognito == true }
        }
        ClintTranslations.offerHandler = { view ->
            hostOf(view)?.let { host -> host.runOnUiThread { host.onTranslationOffered(view) } }
        }
        NetworkSwitchMonitor.listener = { change -> hosts.forEach { it.onNetworkChanged(change) } }
        BackgroundPlayback.commandHandler = { command ->
            val host = BackgroundPlayback.session.value?.tabId?.let(::hostOfTab)
            if (host == null) BackgroundPlayback.clear() else host.runOnUiThread { host.onBackgroundPlaybackCommand(command) }
        }
        BackgroundPlayback.contentIntentResolver = { tabId -> hostOfTab(tabId)?.tabIntent(tabId) }
    }

    private fun detachHooks() {
        DataSaverMode.onActiveChanged = null
        ClintDownloadManager.incognitoSource = null
        ClintTranslations.offerHandler = null
        NetworkSwitchMonitor.listener = null
        BackgroundPlayback.commandHandler = null
        BackgroundPlayback.contentIntentResolver = null
    }
}
