package com.jhaiian.clint.browser.delegates
import com.jhaiian.clint.settings.datasaver.DataSaverBridge
import com.jhaiian.clint.settings.datasaver.DataSaverMode
import com.jhaiian.clint.settings.datasaver.DataSaverSiteException
import com.jhaiian.clint.browser.find.openFind
import com.jhaiian.clint.browser.webview.*
import com.jhaiian.clint.browser.MainActivity

import android.annotation.SuppressLint
import android.content.Context
import androidx.preference.PreferenceManager
import android.webkit.CookieManager
import android.webkit.ServiceWorkerClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.UserAgentMetadata
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.downloads.DownloadFilenameResolver
import com.jhaiian.clint.mediacapture.MediaCaptureDetector
import com.jhaiian.clint.mediacapture.MediaCaptureStore
import com.jhaiian.clint.mediacapture.MediaScanBridge
import com.jhaiian.clint.quiver.engine.QuiverGuardWebIntegration
import com.jhaiian.clint.devtools.DevToolsBridge
import com.jhaiian.clint.tabs.BrowserTab
import com.jhaiian.clint.profiles.WebProfiles
import com.jhaiian.clint.userscripts.UserScriptBridge
import com.jhaiian.clint.userscripts.UserScriptBundle
import com.jhaiian.clint.userscripts.UserScriptEngine
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.jhaiian.clint.util.get
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import com.jhaiian.clint.browser.desktop.DesktopMode
import com.jhaiian.clint.browser.home.CLINT_HOME_URL
import com.jhaiian.clint.browser.home.HOMEPAGE_CLINT
import com.jhaiian.clint.browser.home.HOMEPAGE_CUSTOM
import com.jhaiian.clint.browser.home.HOMEPAGE_SEARCH_ENGINE
import com.jhaiian.clint.browser.home.PREF_HOMEPAGE
import com.jhaiian.clint.browser.home.PREF_HOMEPAGE_CUSTOM_URL
import com.jhaiian.clint.browser.home.normalizeCustomHomepageUrl
import com.jhaiian.clint.browser.searchEngineFor
import com.jhaiian.clint.browser.searchHomeUrlFor
import com.jhaiian.clint.browser.searchQueryUrlFor
import com.jhaiian.clint.browser.video.VideoTakeoverBridge
import com.jhaiian.clint.browser.webview.PageScriptGuard
import com.jhaiian.clint.browser.webview.WebAccessibility
import com.jhaiian.clint.browser.webview.WebShareBridge
import com.jhaiian.clint.mediacapture.MediaCapturePrefs

@SuppressLint("SetJavaScriptEnabled")
internal fun MainActivity.createWebView(isIncognito: Boolean, profileId: String = WebProfiles.DEFAULT_ID, forPopup: Boolean = false): ClintWebView {
    val webFollowsAppTheme = resolveWebThemeFollow(null, isIncognito)
    val webView = ClintWebView(WebAppearance.trackedContentContext(this, prefs, webFollowsAppTheme))
    webView.incognitoTab = isIncognito
    webView.findRequestHandler = { text -> if (tabManager.activeTab?.webView === webView) openFind(text) }
    if (isIncognito) WebProfiles.bindIncognito(this, webView) else WebProfiles.bind(webView, profileId)
    val settings = webView.settings
    settings.javaScriptEnabled = prefs.getBoolean("javascript_enabled", true)
    settings.domStorageEnabled = !isIncognito || WebProfiles.isIsolated(webView)
    settings.cacheMode = if (isIncognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
    settings.setSupportZoom(true)
    settings.setSupportMultipleWindows(true)
    settings.builtInZoomControls = true
    settings.displayZoomControls = false
    settings.loadWithOverviewMode = true
    settings.useWideViewPort = true
    settings.mediaPlaybackRequiresUserGesture = DataSaverMode.isActive(prefs, DataSaverMode.DISABLE_AUTOPLAY)
    settings.allowFileAccess = false
    settings.allowContentAccess = false
    settings.safeBrowsingEnabled = false
    settings.userAgentString = buildUserAgent()
    applyUserAgentMetadata(webView)
    if (!isIncognito && WebViewFeature.isFeatureSupported(WebViewFeature.WEB_AUTHENTICATION)) {
        WebSettingsCompat.setWebAuthenticationSupport(settings, WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_APP)
    }
    syncCookies(webView)
    ClintAutofill.apply(webView, isIncognito, prefs.getBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, ClintAutofill.DEFAULT_AUTOFILL_ENABLED))
    webView.addJavascriptInterface(NestedScrollBridge(), "NestedScrollBridge")
    webView.addJavascriptInterface(VideoTakeoverBridge(this, webView), "ClintVideoBridge")
    webView.addJavascriptInterface(CanvasTouchBridge(), "CanvasTouchBridge")
    webView.addJavascriptInterface(BottomNavBridge(), "BottomNavBridge")
    webView.addJavascriptInterface(NotificationBridge(webView), "ClintNotificationBridge")
    webView.addJavascriptInterface(ClipboardBridge(webView), "ClintClipboardBridge")
    webView.addJavascriptInterface(WebShareBridge(this, webView), WebShareBridge.NAME)
    webView.addJavascriptInterface(BlobDownloadBridge(), "BlobDownloadBridge")
    webView.addJavascriptInterface(DevToolsBridge(applicationContext, webView.devTools, webView.devToolsRequests), "ClintDevTools")
    webView.addJavascriptInterface(SelectPickerBridge(webView), "SelectPickerBridge")
    webView.addJavascriptInterface(DateTimePickerBridge(this, webView), "DateTimePickerBridge")
    webView.addJavascriptInterface(ColorPickerBridge(this, webView), "ColorPickerBridge")
    webView.addJavascriptInterface(DataSaverBridge(applicationContext), "ClintDataSaverBridge")
    webView.addJavascriptInterface(MediaScanBridge(prefs) { runCatching { tabManager.tabs.find { it.webView === webView }?.id }.getOrNull() }, MediaScanBridge.NAME)
    webView.addJavascriptInterface(webView.translator.bridge, "ClintTranslateBridge")
    installBackgroundPlaybackBridge(webView)
    webView.destroyListener = {
        tabManager.tabs.firstOrNull { it.webView === webView }?.let {
            videoTakeoverScriptHandlers.remove(it.id)
            devToolsScriptHandlers.remove(it.id)
        }
        onBackgroundPlaybackWebViewDestroyed(webView)
    }
    webView.keepVisibleInBackground = { keepsMediaAlive(webView) }
    webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
        if (tabManager.activeTab?.webView !== webView) return@setDownloadListener
        if (url.startsWith("blob:")) {
            val filename = DownloadFilenameResolver.resolve(url, contentDisposition, mimetype)
            webView.evaluateJavascript(blobDownloadScript(url, filename, mimetype), null)
            return@setDownloadListener
        }
        val filename = DownloadFilenameResolver.resolve(url, contentDisposition, mimetype)
        val referer = webView.url ?: ""
        val cookies = WebProfiles.cookieFor(WebProfiles.profileOf(webView), url)
        val addNew = { showDownloadDialog(url, filename, userAgent, referer, cookies) }
        val target = refreshLinkTargetFor(url, referer)
        if (target == null) {
            addNew()
        } else {
            offerRefreshLinkUpdate(
                target,
                onUpdate = { ClintDownloadManager.updateDownloadUrl(target.downloadId, url, referer, cookies, referer) },
                onAddNew = addNew
            )
        }
    }
    WebAppearance.applyDarkMode(webView.settings, prefs, webFollowsAppTheme)
    setupLinkLongPress(webView)
    filterServiceWorkers(webView)
    if (!forPopup) installPageScripts(webView)
    return webView
}

internal fun MainActivity.installPageScripts(webView: ClintWebView) {
    val userScriptBridge = UserScriptBridge(this, webView, webView.incognitoTab)
    webView.addJavascriptInterface(userScriptBridge, "ClintUserScriptBridge")
    if (UserScriptEngine.isSupported()) {
        WebViewCompat.addWebMessageListener(webView, UserScriptBridge.PORT_NAME, setOf("*"), userScriptBridge)
    }
    QuiverGuardWebIntegration.attach(this, webView) {
        runCatching { tabManager.tabs.find { it.webView === webView }?.id }.getOrNull()
    }
    WebAccessibility.apply(this, webView)
    if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
        PageScriptGuard.add(webView, loadJsAsset("link_touch_tracker.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("image_hit_test.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("blob_url_keeper.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("web_notification_bridge.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("web_clipboard_bridge.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset(WebShareBridge.ASSET), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("select_picker.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("date_time_picker.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("color_picker.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("fullscreen_popup_guard.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset("video_dimensions.js"), setOf("*"))
        PageScriptGuard.add(webView, loadJsAsset(MediaScanBridge.ASSET), setOf("*"))
    }
}

internal fun MainActivity.syncCookies(webView: ClintWebView) {
    if (webView.incognitoTab && !WebProfiles.isIsolated(webView)) {
        CookieManager.getInstance().setAcceptCookie(false)
        return
    }
    val cookieManager = WebProfiles.cookieManagerFor(webView)
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, !prefs.getBoolean("block_third_party_cookies", true))
}

internal fun blobDownloadScript(url: String, filename: String, mimeType: String): String {
    val safeUrl = url.replace("\\", "\\\\").replace("'", "\\'")
    val safeFilename = filename.replace("\\", "\\\\").replace("'", "\\'")
    val safeMime = mimeType.replace("\\", "\\\\").replace("'", "\\'")
    return """
        (function(){
            fetch('$safeUrl')
                .then(function(r){return r.blob();})
                .then(function(blob){
                    var reader=new FileReader();
                    reader.onloadend=function(){
                        var b64=reader.result.split(',')[1];
                        BlobDownloadBridge.receiveBlob(b64,'$safeFilename',blob.type||'$safeMime');
                    };
                    reader.readAsDataURL(blob);
                })
                .catch(function(e){BlobDownloadBridge.onError(e.toString());});
        })();
    """.trimIndent()
}

internal fun MainActivity.installServiceWorkerMediaCapture() {
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_BASIC_USAGE) ||
        !WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_SHOULD_INTERCEPT_REQUEST)
    ) return
    ServiceWorkerControllerCompat.getInstance().setServiceWorkerClient(object : ServiceWorkerClientCompat() {
        override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? = onServiceWorkerRequest(request)
    })
}

private fun MainActivity.filterServiceWorkers(webView: ClintWebView) {
    WebProfiles.serviceWorkersOf(webView)?.setServiceWorkerClient(object : ServiceWorkerClient() {
        override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? = onServiceWorkerRequest(request)
    })
}

private fun MainActivity.onServiceWorkerRequest(request: WebResourceRequest): WebResourceResponse? {
    val tabId = runCatching { tabManager.activeTab?.id }.getOrNull()
    val pageUrl = tabId?.let { MediaCaptureStore.pageUrlFor(it) }
    if (prefs[MediaCapturePrefs.ENABLED] && tabId != null) {
        MediaCaptureDetector.onRequestObserved(tabId, pageUrl, request)
    }
    return QuiverGuardWebIntegration.shouldInterceptServiceWorkerRequest(applicationContext, request, pageUrl, tabId)
}

internal fun MainActivity.buildDesktopHeaders(): Map<String, String>? =
    if (desktopMode.enabled) desktopClientHints() else null

internal fun Context.desktopClientHints(): Map<String, String> {
    val defaultUA = WebSettings.getDefaultUserAgent(this)
    val majorVersion = Regex("Chrome/(\\d+)").find(defaultUA)?.groupValues?.get(1) ?: "134"
    val secChUa = "\"Chromium\";v=\"" + majorVersion + "\", \"Not-A.Brand\";v=\"24\", \"Google Chrome\";v=\"" + majorVersion + "\""
    return mapOf(
        "Sec-CH-UA" to secChUa,
        "Sec-CH-UA-Mobile" to "?0",
        "Sec-CH-UA-Platform" to "\"Windows\""
    )
}

internal fun MainActivity.loadDataSaverJs(filename: String): String =
    "(function(){try{var h=location.hostname;var a=location.ancestorOrigins;if(a&&a.length){h=new URL(a[a.length-1]).hostname;}if(window.ClintDataSaverBridge&&window.ClintDataSaverBridge.isExcepted(h)){return;}}catch(e){}\n" +
        loadJsAsset(filename) + "\n})();"

internal fun MainActivity.isSaveDataActive(url: String? = null): Boolean =
    DataSaverMode.isActive(prefs, DataSaverMode.SEND_HEADER) &&
        !DataSaverSiteException.isExceptedUrl(this, url)

internal fun MainActivity.applyDataSaverSiteState(tab: BrowserTab, url: String) {
    if (!url.startsWith("http://") && !url.startsWith("https://")) return
    val active = DataSaverMode.isActive(prefs) && !DataSaverSiteException.isExceptedUrl(this, url)
    tab.webView.settings.mediaPlaybackRequiresUserGesture = active && prefs[DataSaverMode.DISABLE_AUTOPLAY]
}

internal fun MainActivity.refreshDataSaverSiteState() {
    tabManager.tabs.forEach { tab -> tab.webView.url?.let { applyDataSaverSiteState(tab, it) } }
}

internal fun MainActivity.isDataSaverBlockActive(): Boolean =
    DataSaverMode.isActive(prefs, DataSaverMode.BLOCK_PRELOAD)

internal fun MainActivity.isDataSaverVideoBlockActive(): Boolean =
    DataSaverMode.isActive(prefs, DataSaverMode.BLOCK_VIDEO)

internal fun MainActivity.isDataSaverScriptBlockActive(): Boolean =
    DataSaverMode.isActive(prefs, DataSaverMode.BLOCK_SCRIPTS)

internal fun MainActivity.addDataSaverMediaScript(tab: BrowserTab) {
    removeDataSaverMediaScript(tab)
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    if (isDataSaverBlockActive()) {
        dataSaverMediaScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadDataSaverJs("data_saver_media.js"), setOf("*"))
    }
    if (isDataSaverVideoBlockActive()) {
        dataSaverVideoScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadDataSaverJs("block_video.js"), setOf("*"))
    }
    if (isDataSaverScriptBlockActive()) {
        dataSaverScriptBlockHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadDataSaverJs("block_scripts.js"), setOf("*"))
    }
}

internal fun MainActivity.removeDataSaverMediaScript(tab: BrowserTab) {
    dataSaverMediaScriptHandlers.remove(tab.id)?.remove()
    dataSaverVideoScriptHandlers.remove(tab.id)?.remove()
    dataSaverScriptBlockHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.isDoNotTrackActive(): Boolean =
    prefs.getBoolean("do_not_track", true)

internal fun MainActivity.buildRequestHeaders(url: String? = null): Map<String, String>? {
    val headers = LinkedHashMap<String, String>()
    buildDesktopHeaders()?.let { headers.putAll(it) }
    if (isSaveDataActive(url)) headers["Save-Data"] = "on"
    if (isDoNotTrackActive()) headers["DNT"] = "1"
    if (isGlobalPrivacyControlActive()) headers["Sec-GPC"] = "1"
    return if (headers.isEmpty()) null else headers
}

internal fun MainActivity.addDoNotTrackScript(tab: BrowserTab) {
    removeDoNotTrackScript(tab)
    addPrivacyScripts(tab)
    if (!isDoNotTrackActive()) return
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    doNotTrackScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadJsAsset("do_not_track.js"), setOf("*"))
}

internal fun MainActivity.removeDoNotTrackScript(tab: BrowserTab) {
    doNotTrackScriptHandlers.remove(tab.id)?.remove()
    removePrivacyScripts(tab)
}

internal fun MainActivity.reloadActiveTabWithHeaders() {
    val activeWebView = tabManager.activeTab?.webView
    val activeUrl = activeWebView?.url
    val reloadHeaders = buildRequestHeaders(activeUrl)
    if (activeWebView != null && reloadHeaders != null && activeUrl != null && activeUrl.startsWith("http")) {
        activeWebView.loadUrl(activeUrl, reloadHeaders)
    } else {
        activeWebView?.reload()
    }
}

internal fun MainActivity.applyDoNotTrackSettings() {
    tabManager.tabs.forEach { addDoNotTrackScript(it) }
    reloadActiveTabWithHeaders()
}

internal fun MainActivity.addSaveDataScript(tab: BrowserTab) {
    removeSaveDataScript(tab)
    if (!isSaveDataActive()) return
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    saveDataScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadDataSaverJs("save_data.js"), setOf("*"))
}

internal fun MainActivity.removeSaveDataScript(tab: BrowserTab) {
    saveDataScriptHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.buildUserAgent(): String = userAgentFor(desktopMode.enabled)

internal fun Context.userAgentFor(desktop: Boolean): String {
    val defaultUA = WebSettings.getDefaultUserAgent(this)
    val chromeVersion = Regex("Chrome/([\\d.]+)").find(defaultUA)?.groupValues?.get(1) ?: "134.0.0.0"
    return when {
        desktop ->
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chromeVersion + " Safari/537.36"
        PreferenceManager.getDefaultSharedPreferences(this).getBoolean("custom_user_agent", true) -> GenericUserAgent.mobile(defaultUA)
        else ->
            defaultUA
    }
}

internal fun MainActivity.applyWebAccessibilityToAllTabs() {
    WebAccessibility.applyAll(this, tabManager.tabs.map { it.webView })
}

internal fun MainActivity.applyWebDarkModeToAllTabs() {
    applyWebThemeToAllTabs()
    if (!WebAppearance.hasNativeDarkening()) {
        tabManager.activeTab?.webView?.reload()
    }
}

internal fun MainActivity.addAutoplayScript(tab: BrowserTab) {
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    removeAutoplayScript(tab)
    if (!DataSaverMode.isActive(prefs, DataSaverMode.DISABLE_AUTOPLAY)) return
    autoplayScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadDataSaverJs("disable_autoplay.js"), setOf("*"))
}

internal fun MainActivity.removeAutoplayScript(tab: BrowserTab) {
    autoplayScriptHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.applyDataSaverSettings() {
    val disableAutoplay = DataSaverMode.isActive(prefs, DataSaverMode.DISABLE_AUTOPLAY)
    tabManager.tabs.forEach { tab ->
        val excepted = DataSaverSiteException.isExceptedUrl(this, tab.webView.url)
        tab.webView.settings.mediaPlaybackRequiresUserGesture = disableAutoplay && !excepted
        addAutoplayScript(tab)
        addSaveDataScript(tab)
        addDataSaverMediaScript(tab)
    }
    reloadActiveTabWithHeaders()
}

internal fun MainActivity.applyJavaScript() {
    val enabled = prefs.getBoolean("javascript_enabled", true)
    tabManager.tabs.forEach { it.webView.settings.javaScriptEnabled = enabled }
    tabManager.activeTab?.webView?.reload()
}

internal fun MainActivity.applyCookiePolicy() {
    val blockThirdParty = prefs.getBoolean("block_third_party_cookies", true)
    tabManager.tabs.forEach { tab ->
        if (!tab.isIncognito || WebProfiles.isIsolated(tab.webView)) WebProfiles.cookieManagerFor(tab.webView).setAcceptThirdPartyCookies(tab.webView, !blockThirdParty)
    }
    tabManager.activeTab?.webView?.reload()
}

internal fun MainActivity.applyAutofillSettings() {
    val enabled = prefs.getBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, ClintAutofill.DEFAULT_AUTOFILL_ENABLED)
    tabManager.tabs.forEach { ClintAutofill.apply(it.webView, it.isIncognito, enabled) }
    ClintAutofill.cancel(this)
}

internal fun MainActivity.applyUserAgentMetadata(webView: WebView) = applyUserAgentMetadata(webView, desktopMode.enabled)

internal fun Context.applyUserAgentMetadata(webView: WebView, desktop: Boolean) {
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) return
    if (desktop) {
        val defaultUA = WebSettings.getDefaultUserAgent(this)
        val chromeVersion = Regex("Chrome/([\\d.]+)").find(defaultUA)?.groupValues?.get(1) ?: "134.0.0.0"
        val majorVersion = chromeVersion.substringBefore(".")
        val brands = listOf(
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Chromium").setMajorVersion(majorVersion).setFullVersion(chromeVersion).build(),
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Not-A.Brand").setMajorVersion("24").setFullVersion("24.0.0.0").build(),
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Google Chrome").setMajorVersion(majorVersion).setFullVersion(chromeVersion).build()
        )
        WebSettingsCompat.setUserAgentMetadata(
            webView.settings,
            UserAgentMetadata.Builder()
                .setBrandVersionList(brands)
                .setMobile(false)
                .setPlatform("Windows")
                .build()
        )
    } else if (PreferenceManager.getDefaultSharedPreferences(this).getBoolean("custom_user_agent", true)) {
        WebSettingsCompat.setUserAgentMetadata(
            webView.settings,
            GenericUserAgent.metadata(WebSettings.getDefaultUserAgent(this))
        )
    } else {
        WebSettingsCompat.setUserAgentMetadata(
            webView.settings,
            UserAgentMetadata.Builder().build()
        )
    }
}

internal fun MainActivity.applyUserAgent() {
    val ua = buildUserAgent()
    tabManager.tabs.forEach {
        it.webView.settings.userAgentString = it.webView.customUserAgent ?: ua
        applyUserAgentMetadata(it.webView)
    }
    tabManager.activeTab?.webView?.reload()
}

internal fun MainActivity.addDesktopScript(tab: BrowserTab) {
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    removeDesktopScript(tab)
    desktopScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, loadJsAsset("desktop_mode.js"), setOf("*"))
}

internal fun MainActivity.removeDesktopScript(tab: BrowserTab) {
    desktopScriptHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.applyDesktopModeToTabs() {
    val ua = buildUserAgent()
    tabManager.tabs.forEach { tab ->
        tab.webView.settings.userAgentString = tab.webView.customUserAgent ?: ua
        applyUserAgentMetadata(tab.webView)
        if (desktopMode.enabled) addDesktopScript(tab) else removeDesktopScript(tab)
    }
}

internal fun MainActivity.syncDesktopModeForUrl(url: String): Boolean {
    if (!desktopMode.settleFor(url, tabManager.activeTab?.isIncognito == true)) return false
    applyDesktopModeToTabs()
    return true
}

internal fun MainActivity.onDesktopPageStarted(url: String) {
    if (DesktopMode.webHostOf(url) == null || desktopMode.releaseReload(url)) return
    if (!syncDesktopModeForUrl(url)) return
    val wv = tabManager.activeTab?.webView ?: return
    val headers = buildDesktopHeaders()
    if (headers == null) {
        wv.reload()
        return
    }
    desktopMode.holdReload(url)
    wv.loadUrl(url, headers)
}

internal fun MainActivity.toggleDesktopMode() {
    val tab = tabManager.activeTab
    desktopMode.toggle(tab?.webView?.url, tab?.isIncognito == true)
    applyDesktopModeToTabs()
    reloadActiveTabWithHeaders()
}

internal fun MainActivity.addUserScripts(tab: BrowserTab, bundle: UserScriptBundle? = UserScriptEngine.bundle(this)) {
    if (!UserScriptEngine.isSupported()) return
    removeUserScripts(tab)
    if (bundle == null) return
    userScriptHandlers[tab.id] = bundle.scripts.map { WebViewCompat.addDocumentStartJavaScript(tab.webView, it, setOf("*")) }
}

internal fun MainActivity.removeUserScripts(tab: BrowserTab) {
    userScriptHandlers.remove(tab.id)?.forEach { it.remove() }
}

internal fun MainActivity.applyUserScripts(reloadActive: Boolean = true) {
    lifecycleScope.launch {
        val bundle = withContext(Dispatchers.IO) { UserScriptEngine.bundle(applicationContext) }
        tabManager.tabs.forEach { addUserScripts(it, bundle) }
        if (reloadActive) tabManager.activeTab?.webView?.reload()
    }
}

internal fun MainActivity.getHomepageUrl(incognito: Boolean = tabManager.activeTab?.isIncognito == true): String {
    val homepage = prefs.getString(PREF_HOMEPAGE, HOMEPAGE_CLINT)
    return when (homepage) {
        HOMEPAGE_SEARCH_ENGINE -> getSearchEngineHomeUrl(incognito)
        HOMEPAGE_CUSTOM -> normalizeCustomHomepageUrl(
            prefs.getString(PREF_HOMEPAGE_CUSTOM_URL, "") ?: ""
        ) ?: CLINT_HOME_URL
        else -> CLINT_HOME_URL
    }
}

internal fun MainActivity.getSearchEngineHomeUrl(incognito: Boolean = tabManager.activeTab?.isIncognito == true): String =
    searchHomeUrlFor(prefs, searchEngineFor(prefs, incognito))

internal fun MainActivity.getSearchQueryUrl(
    query: String,
    incognito: Boolean = tabManager.activeTab?.isIncognito == true,
    engine: String = searchEngineFor(prefs, incognito)
): String = searchQueryUrlFor(prefs, engine, Uri.encode(query))

internal fun MainActivity.prepareCacheForNavigation(tab: BrowserTab, url: String?) {
    DataSaverCacheMode.prepare(applicationContext, prefs, tab.webView, url, tab.isIncognito)
}
