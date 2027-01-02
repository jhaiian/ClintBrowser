package com.jhaiian.clint.browser.webview
import com.jhaiian.clint.browser.home.serveClintHome
import com.jhaiian.clint.browser.home.CLINT_HOME_HOST

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.webkit.HttpAuthHandler
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.dialogs.HttpAuthRequest
import com.jhaiian.clint.browser.dialogs.HttpsOnlyRequest
import com.jhaiian.clint.browser.dialogs.SslWarningRequest
import com.jhaiian.clint.blocker.WebsiteBlocker
import com.jhaiian.clint.downloads.torrent.TorrentLinks
import com.jhaiian.clint.mediacapture.MediaCaptureDetector
import com.jhaiian.clint.mediacapture.MediaCaptureStore
import com.jhaiian.clint.quiver.engine.QuiverGuardWebIntegration
import com.jhaiian.clint.settings.sitepermissions.SitePermissionActivity
import com.jhaiian.clint.settings.sitepermissions.SitePermissionDatabase
import com.jhaiian.clint.settings.sitepermissions.SitePermissionManager
import com.jhaiian.clint.ui.findActivity
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.webkit.CookieManager
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.privacy.PrivacyPrefs
import com.jhaiian.clint.privacy.TrackingParams
import com.jhaiian.clint.profiles.WebProfiles
import java.io.ByteArrayInputStream
import java.util.concurrent.ConcurrentHashMap
import com.jhaiian.clint.devtools.DevToolsPrefs
import com.jhaiian.clint.downloads.torrent.TorrentEngine
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.ignoreErrors
import com.jhaiian.clint.mediacapture.MediaCapturePrefs

class ClintWebViewClient(
    private val prefs: SharedPreferences,
    private val isActive: () -> Boolean = { true },
    private val onPageStartedCallback: (String) -> Unit = {},
    private val onPageFinishedCallback: (String) -> Unit = {},
    private val onTabUrlUpdatedCallback: (WebView, String) -> Unit = { _, _ -> },
    private val onWebsiteBlockedCallback: (String) -> Unit = {},
    private val getDesktopHeaders: () -> Map<String, String>? = { null },
    private val getTabId: () -> String = { "" },
    private val isCustomHttpAuthEnabled: () -> Boolean = { false },
    private val onHttpAuthRequest: (HttpAuthRequest) -> Unit = {},
    private val isCustomSslWarningEnabled: () -> Boolean = { false },
    private val onSslWarning: (SslWarningRequest) -> Unit = {},
    private val isIncognito: () -> Boolean = { false },
    private val onHttpsOnlyBlocked: (HttpsOnlyRequest) -> Unit = {},
    private val onQuiverGuardDocumentBlocked: (String) -> Unit = {},
    private val onLeaveLinkScope: (String) -> Boolean = { false },
    private val bypassWebsiteBlocker: () -> Boolean = { false },
    private val onMagnetLink: (String) -> Unit = {}
) : WebViewClient() {

    private val allowedSslErrors = mutableSetOf<String>()

    fun hasSslException(host: String): Boolean =
        allowedSslErrors.any { it.substringBefore('|').equals(host, ignoreCase = true) }

    @Volatile private var cachedPageUrl: String? = null

    private val cooldownDomains = mutableMapOf<String, Long>()
    private var pendingHeaderLoad: String? = null
    private var loadStartedByUser = true
    private val allowedHttpHosts: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val upgradedHostOrigins = ConcurrentHashMap<String, String>()
    private val ipv4Regex = Regex("""^(\d{1,3}\.){3}\d{1,3}$""")

    @Volatile private var quiverGuardPageUrl: String? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile private var exceptionCache: Pair<String, Boolean>? = null

    companion object {
        private const val COOLDOWN_MS = 4000L
        private val internalSchemes = setOf("about", "blob", "data", "javascript", "file", "content", "filesystem")
        private const val BROWSER_PACKAGES_TTL_MS = 60_000L
        @Volatile private var browserPackagesCache: Set<String>? = null
        @Volatile private var browserPackagesCachedAt = 0L
    }

    private fun isQuiverGuardExcepted(context: Context, pageHost: String): Boolean {
        if (QuiverGuardWebIntegration.isOverrideSite(pageHost)) return true
        exceptionCache?.let { (host, state) -> if (host == pageHost) return state }
        val state = QuiverGuardWebIntegration.isExcepted(context, pageHost)
        exceptionCache = pageHost to state
        return state
    }

    private fun quiverGuardCookieManager(): CookieManager? {
        val storage = WebProfiles.storageOfTab(getTabId())
        return if (isIncognito() && storage == WebProfiles.DEFAULT_ID) null else WebProfiles.cookieManager(storage)
    }

    private fun quiverGuardRewrite(view: WebView, url: String): String? {
        if (!prefs.getBoolean(QuiverGuardWebIntegration.PREF_ENABLED, false)) return null
        return QuiverGuardWebIntegration.mainFrameRewrite(view.context.applicationContext, url)
    }

    fun upgradeForHttpsOnly(url: String): String {
        val uri = Uri.parse(url)
        if (!uri.scheme.equals("http", ignoreCase = true)) return url
        if (!prefs.getBoolean("https_only", true)) return url
        val hostKey = uri.host?.lowercase() ?: return url
        if (hostKey in allowedHttpHosts || hostKey == "localhost" || hostKey.contains(':') || ipv4Regex.matches(hostKey)) return url
        val builder = uri.buildUpon().scheme("https")
        if (uri.port == 80) builder.encodedAuthority(uri.encodedAuthority?.removeSuffix(":80"))
        upgradedHostOrigins[hostKey] = url
        return builder.build().toString()
    }

    private fun registeredDomain(host: String): String =
        "https://$host".toHttpUrlOrNull()?.topPrivateDomain() ?: host

    private fun isInCooldown(host: String): Boolean {
        val domain = registeredDomain(host)
        val timestamp = cooldownDomains[domain] ?: return false
        if (System.currentTimeMillis() - timestamp >= COOLDOWN_MS) {
            cooldownDomains.remove(domain)
            return false
        }
        return true
    }

    private fun startCooldown(host: String) {
        cooldownDomains[registeredDomain(host)] = System.currentTimeMillis()
    }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        cachedPageUrl = url
        quiverGuardPageUrl = url
        MediaCaptureStore.updatePageUrl(getTabId(), url)
        pendingHeaderLoad = null

        exceptionCache = null
        MediaCaptureStore.clearForTab(getTabId())
        (view as? ClintWebView)?.let {
            it.pageState.onStarted()
            it.syncHistoryState()
            it.translator.onPageStarted(url)
        }
        if (isActive()) onPageStartedCallback(url)
    }

    override fun onPageFinished(view: WebView, url: String) {
        if (url.startsWith("https://", ignoreCase = true)) Uri.parse(url).host?.lowercase()?.let { upgradedHostOrigins.remove(it) }
        super.onPageFinished(view, url)
        cachedPageUrl = url
        DataSaverCacheMode.reset(view, isIncognito())
        MediaCaptureStore.updatePageUrl(getTabId(), url)
        onTabUrlUpdatedCallback(view, url)
        (view as? ClintWebView)?.let {
            it.onBackHistoryPageFinished()
            it.pageState.onFinished()
            it.syncHistoryState()
            it.reapplyAudioMute()
            it.translator.onPageFinished(url)
            it.detectManifest(url)
        }
        if (isActive()) onPageFinishedCallback(url) else view.evaluateJavascript(TabMediaControl.PAUSE_SCRIPT, null)
    }

    override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
        super.doUpdateVisitedHistory(view, url, isReload)
        view.settings.javaScriptCanOpenWindowsAutomatically = !isIncognito() && SitePermissionManager.isPopupsAllowed(view.context, url)
        val changed = cachedPageUrl?.substringBefore('#') != url.substringBefore('#')
        cachedPageUrl = url
        quiverGuardPageUrl = url
        MediaCaptureStore.updatePageUrl(getTabId(), url)
        if (changed) MediaCaptureStore.clearForTab(getTabId())
        (view as? ClintWebView)?.let {
            it.onBackHistoryUpdated()
            it.syncHistoryState()
        }
        onTabUrlUpdatedCallback(view, url)
    }

    fun onAppLoad() {
        loadStartedByUser = true
    }

    fun handleMagnet(view: WebView, uri: Uri, startedByUser: Boolean): Boolean {
        val link = uri.toString()
        if (!TorrentLinks.isMagnet(link)) return false
        if (!TorrentLinks.opensInClint(view.context)) return handleCustomScheme(view, uri)
        if (startedByUser) onMagnetLink(link)
        return true
    }

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        val startedByUser = if (request.isRedirect) loadStartedByUser else request.hasGesture()
        val overridden = handleMagnet(view, request.url, startedByUser) || overridesLoad(view, request)
        if (request.isForMainFrame) loadStartedByUser = startedByUser
        return overridden
    }

    private fun overridesLoad(view: WebView, request: WebResourceRequest): Boolean {
        val uri = request.url
        val scheme = uri.scheme?.lowercase() ?: return true

        if (scheme == "intent") {
            return handleIntentScheme(view, uri.toString())
        }

        if (scheme != "http" && scheme != "https") {
            return handleCustomScheme(view, uri)
        }

        if (request.isForMainFrame && !request.isRedirect && request.hasGesture() && onLeaveLinkScope(uri.toString())) return true

        if (request.isForMainFrame && request.method.equals("GET", ignoreCase = true)) {
            DataSaverCacheMode.prepare(view.context.applicationContext, prefs, view, uri.toString(), isIncognito())
        }

        if (scheme == "http" && request.isForMainFrame) {
            val original = uri.toString()
            val upgraded = upgradeForHttpsOnly(original)
            if (upgraded != original) {
                val headers = getDesktopHeaders()
                if (headers != null) view.loadUrl(upgraded, headers) else view.loadUrl(upgraded)
                return true
            }
        }

        if (request.isForMainFrame && request.method.equals("GET", ignoreCase = true) &&
            prefs.getBoolean(PrivacyPrefs.STRIP_TRACKING_PARAMS, PrivacyPrefs.DEFAULT_STRIP_TRACKING_PARAMS)
        ) {
            val original = uri.toString()
            val cleaned = TrackingParams.strip(original)
            if (cleaned != original) {
                val headers = getDesktopHeaders()
                if (headers != null) view.loadUrl(cleaned, headers) else view.loadUrl(cleaned)
                return true
            }
        }

        if (request.isForMainFrame && request.method.equals("GET", ignoreCase = true)) {
            val rewritten = quiverGuardRewrite(view, uri.toString())
            if (rewritten != null) {
                val headers = getDesktopHeaders()
                if (headers != null) view.loadUrl(rewritten, headers) else view.loadUrl(rewritten)
                return true
            }
        }

        if (request.isForMainFrame && tryOpenInApp(view, uri)) return true

        if (request.isForMainFrame) {
            val uriStr = uri.toString()
            if (pendingHeaderLoad == uriStr) {
                pendingHeaderLoad = null
                return false
            }
            val headers = getDesktopHeaders()
            if (headers != null) {
                pendingHeaderLoad = uriStr
                view.loadUrl(uriStr, headers)
                return true
            }
        }

        return false
    }

    private fun resolveOpenInAppMode(context: Context, host: String?): String {
        if (isIncognito()) return SitePermissionActivity.PREF_VALUE_ASK
        if (!host.isNullOrEmpty()) {
            val stored = SitePermissionManager.getState(context, host, SitePermissionDatabase.TYPE_OPEN_IN_APP)
            if (stored == SitePermissionDatabase.STATE_STAY || stored == SitePermissionDatabase.STATE_OPEN || stored == SitePermissionDatabase.STATE_ASK) return stored
        }
        return prefs.getString("site_perm_default_${SitePermissionDatabase.TYPE_OPEN_IN_APP}", SitePermissionActivity.PREF_VALUE_ASK)
            ?: SitePermissionActivity.PREF_VALUE_ASK
    }

    private fun rememberOpenInApp(context: Context, host: String?, state: String) {
        if (isIncognito() || host.isNullOrEmpty()) return
        SitePermissionManager.setState(context, host, SitePermissionDatabase.TYPE_OPEN_IN_APP, state)
    }

    private fun launchOrPromptExternalApp(
        view: WebView,
        activity: Activity,
        intent: Intent,
        resolveInfo: ResolveInfo,
        sourceHost: String,
        pageHost: String?
    ) {
        val open: () -> Unit = { ignoreErrors { activity.startActivity(intent) } }
        when (resolveOpenInAppMode(activity, pageHost)) {
            SitePermissionDatabase.STATE_OPEN -> activity.runOnUiThread { open() }
            SitePermissionDatabase.STATE_STAY -> Unit
            else -> {
                val pm = activity.packageManager
                val appName = resolveInfo.loadLabel(pm).toString()
                val appIcon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull()
                activity.runOnUiThread {
                    view.pauseTimers()
                    val mainActivity = activity as? MainActivity
                    if (mainActivity == null) {
                        open()
                        view.resumeTimers()
                    } else {
                        mainActivity.uiState.openInAppRequest = OpenInAppRequest(
                            host = sourceHost,
                            matches = listOf(OpenInAppMatch(appName, appIcon, resolveInfo.activityInfo.packageName)),
                            showRemember = !isIncognito() && !pageHost.isNullOrEmpty(),
                            onStayHere = { remember ->
                                view.resumeTimers()
                                if (remember) rememberOpenInApp(activity, pageHost, SitePermissionDatabase.STATE_STAY)
                            },
                            onOpenApp = { _, remember ->
                                view.resumeTimers()
                                if (remember) rememberOpenInApp(activity, pageHost, SitePermissionDatabase.STATE_OPEN)
                                open()
                            }
                        )
                    }
                }
            }
        }
    }

    fun openPopupInApp(view: WebView, uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase() ?: return false
        return when {
            scheme == "http" || scheme == "https" -> tryOpenInApp(view, uri)
            scheme == "intent" -> handleIntentScheme(view, uri.toString())
            scheme in internalSchemes || TorrentLinks.isMagnet(uri.toString()) -> false
            else -> handleCustomScheme(view, uri)
        }
    }

    private fun handleIntentScheme(view: WebView, uriString: String): Boolean {
        return try {
            val intent = Intent.parseUri(uriString, Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pm = view.context.packageManager
            val resolveInfo = resolveActivityCompat(pm, intent)
            val activity = view.context.findActivity()

            if (resolveInfo != null && activity != null) {
                val pageHost = pageHost(view)
                val sourceHost = pageHost ?: activity.getString(R.string.open_in_app_dialog_source_fallback)
                launchOrPromptExternalApp(view, activity, intent, resolveInfo, sourceHost, pageHost)
            } else {
                val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                if (!fallbackUrl.isNullOrEmpty()) view.loadUrl(fallbackUrl)
            }
            true
        } catch (_: Exception) {
            true
        }
    }

    fun handleCustomScheme(view: WebView, uri: Uri): Boolean {
        val context = view.context
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val resolveInfo = resolveActivityCompat(pm, intent)
        val activity = context.findActivity()

        if (resolveInfo != null && activity != null) {
            val pageHost = pageHost(view)
            val sourceHost = pageHost
                ?: uri.scheme
                ?: activity.getString(R.string.open_in_app_dialog_source_fallback)
            launchOrPromptExternalApp(view, activity, intent, resolveInfo, sourceHost, pageHost)
            return true
        }

        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            if (!TorrentEngine.isSupported && TorrentLinks.isMagnet(uri.toString())) {
                Toast.makeText(context, R.string.torrent_error_android_version, Toast.LENGTH_LONG).show()
            }
            true
        }
    }

    private fun pageHost(view: WebView): String? = view.url?.let { runCatching { Uri.parse(it).host }.getOrNull() }

    @Suppress("DEPRECATION")
    private fun resolveActivityCompat(pm: PackageManager, intent: Intent): ResolveInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            pm.resolveActivity(intent, 0)
        }
    }

    @Suppress("DEPRECATION")
    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            pm.queryIntentActivities(intent, 0)
        }
    }

    private fun cachedBrowserPackages(pm: PackageManager): Set<String> {
        val now = SystemClock.elapsedRealtime()
        val cached = browserPackagesCache
        if (cached != null && now - browserPackagesCachedAt < BROWSER_PACKAGES_TTL_MS) return cached
        val packages = (
            queryActivities(pm, Intent(Intent.ACTION_VIEW).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                data = Uri.parse("http://example.com/")
            }) +
            queryActivities(pm, Intent(Intent.ACTION_VIEW).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                data = Uri.parse("https://example.com/")
            })
        ).map { it.activityInfo.packageName }.toSet()
        browserPackagesCache = packages
        browserPackagesCachedAt = now
        return packages
    }

    fun resolveAppMatches(uri: Uri, context: Context): List<ResolveInfo> {
        val pm = context.packageManager
        val browserPackages = cachedBrowserPackages(pm)

        return queryActivities(pm, Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addCategory(Intent.CATEGORY_DEFAULT)
        }).filter { ri ->
            val pkg = ri.activityInfo.packageName
            pkg != context.packageName && pkg !in browserPackages
        }
    }

    fun tryOpenInApp(view: WebView, uri: Uri, force: Boolean = false): Boolean {
        val uriStr = uri.toString()
        val host = uri.host ?: uriStr

        if (!force && isInCooldown(host)) return false

        val context = view.context
        val mode = if (force) SitePermissionActivity.PREF_VALUE_ASK else resolveOpenInAppMode(context, uri.host)
        if (mode == SitePermissionDatabase.STATE_STAY) return false

        val appMatches = resolveAppMatches(uri, context)
        if (appMatches.isEmpty()) return false

        val activity = context.findActivity() as? MainActivity ?: return false

        if (mode == SitePermissionDatabase.STATE_OPEN && appMatches.size == 1) {
            activity.runOnUiThread { openInPackage(context, uri, appMatches[0].activityInfo.packageName) }
            return true
        }

        val canRemember = !force && !isIncognito() && mode == SitePermissionDatabase.STATE_ASK && !uri.host.isNullOrEmpty()

        activity.runOnUiThread {
            val pm = context.packageManager
            val matches = appMatches.map { ri ->
                OpenInAppMatch(
                    label = ri.loadLabel(pm).toString(),
                    icon = runCatching { ri.loadIcon(pm) }.getOrNull(),
                    packageName = ri.activityInfo.packageName
                )
            }
            activity.uiState.openInAppRequest = OpenInAppRequest(
                host = host,
                matches = matches,
                showRemember = canRemember,
                onStayHere = { remember ->
                    if (remember) rememberOpenInApp(context, uri.host, SitePermissionDatabase.STATE_STAY)
                    startCooldown(host)
                    val h = getDesktopHeaders()
                    if (h != null) view.loadUrl(uriStr, h) else view.loadUrl(uriStr)
                },
                onOpenApp = { packageName, remember ->
                    if (remember) rememberOpenInApp(context, uri.host, SitePermissionDatabase.STATE_OPEN)
                    openInPackage(context, uri, packageName)
                }
            )
        }
        return true
    }

    private fun openInPackage(context: Context, uri: Uri, packageName: String) {
        val intent = Intent(Intent.ACTION_VIEW, uri).setPackage(packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) {}
    }

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest
    ): WebResourceResponse? {
        if (request.url.host == null) return super.shouldInterceptRequest(view, request)

        if (request.url.host == CLINT_HOME_HOST) return serveClintHome(view.context.applicationContext, request.url)

        if (prefs[DevToolsPrefs.ENABLED]) {
            (view as? ClintWebView)?.devToolsRequests?.record(request.url.toString(), request.method, request.requestHeaders)
        }

        if (request.isForMainFrame && request.url.scheme.equals("http", ignoreCase = true)) {
            val original = request.url.toString()
            val upgraded = upgradeForHttpsOnly(original)
            if (upgraded != original) {
                view.post {
                    val headers = getDesktopHeaders()
                    if (headers != null) view.loadUrl(upgraded, headers) else view.loadUrl(upgraded)
                }
                return WebResourceResponse("text/html", "utf-8", ByteArrayInputStream(ByteArray(0)))
            }
        }

        if (prefs[MediaCapturePrefs.ENABLED]) {
            MediaCaptureDetector.onRequestObserved(getTabId(), cachedPageUrl, request)
        }

        DataSaverRequestFilter.intercept(view.context.applicationContext, prefs, request, cachedPageUrl)?.let { return it }

        if (request.isForMainFrame && !bypassWebsiteBlocker() && WebsiteBlocker.shouldBlock(prefs, request.url.host)) {
            onWebsiteBlockedCallback(request.url.toString())
            return WebResourceResponse("text/html", "utf-8", ByteArrayInputStream(ByteArray(0)))
        }

        val quiverGuardEnabled = prefs.getBoolean(QuiverGuardWebIntegration.PREF_ENABLED, false)
        if (quiverGuardEnabled) {
            val pageUrl = if (request.isForMainFrame) request.url.toString() else quiverGuardPageUrl
            if (request.isForMainFrame) quiverGuardPageUrl = pageUrl
            val pageHost = pageUrl?.let {
                runCatching { Uri.parse(it).host }.getOrNull()
            }
            val isExcepted = pageHost != null && isQuiverGuardExcepted(view.context.applicationContext, pageHost)
            if (!isExcepted) {
                val blocked = QuiverGuardWebIntegration.shouldInterceptRequest(
                    context = view.context.applicationContext,
                    request = request,
                    pageUrl = pageUrl,
                    tabId = getTabId(),
                    cookieManager = quiverGuardCookieManager(),
                    onMainFrameRewrite = { rewritten ->
                        mainHandler.post {
                            val headers = getDesktopHeaders()
                            if (headers != null) view.loadUrl(rewritten, headers) else view.loadUrl(rewritten)
                        }
                    },
                    onDocumentBlocked = { blockedUrl -> mainHandler.post { onQuiverGuardDocumentBlocked(blockedUrl) } }
                )
                if (blocked != null) return blocked
            }
        }

        if (request.isForMainFrame) mainHandler.post { askForLocalNetwork(view, request.url) }
        return super.shouldInterceptRequest(view, request)
    }

    private fun askForLocalNetwork(view: WebView, uri: Uri) {
        if (!isActive()) return
        LocalNetworkAccess.askForPage(view.context, uri) {
            val headers = getDesktopHeaders()
            if (headers != null) view.loadUrl(uri.toString(), headers) else view.loadUrl(uri.toString())
        }
    }

    override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, host: String, realm: String?) {
        if (!isCustomHttpAuthEnabled() || !isActive()) {
            handler.cancel()
            return
        }
        val isSecure = view.url?.startsWith("http://", ignoreCase = true) != true
        onHttpAuthRequest(
            HttpAuthRequest(
                host = host,
                realm = realm.orEmpty(),
                isSecure = isSecure,
                onSignIn = { username, password -> handler.proceed(username, password) },
                onCancel = { handler.cancel() }
            )
        )
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        super.onReceivedError(view, request, error)
        if (!request.isForMainFrame) return
        val hostKey = request.url.host?.lowercase() ?: return
        val origin = upgradedHostOrigins.remove(hostKey) ?: return
        if (error.errorCode == WebViewClient.ERROR_HOST_LOOKUP) return
        onHttpsOnlyBlocked(
            HttpsOnlyRequest(
                host = hostKey,
                onProceed = {
                    allowedHttpHosts.add(hostKey)
                    val headers = getDesktopHeaders()
                    if (headers != null) view.loadUrl(origin, headers) else view.loadUrl(origin)
                },
                onCancel = {}
            )
        )
    }

    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
        val host = hostOf(error.url).orEmpty()
        upgradedHostOrigins.remove(host.lowercase())
        val key = "$host|${error.primaryError}"
        if (key in allowedSslErrors) {
            handler.proceed()
            return
        }
        if (!isCustomSslWarningEnabled() || !isActive() || !isMainFrameHost(view, host)) {
            handler.cancel()
            return
        }
        onSslWarning(
            SslWarningRequest(
                host = host,
                errorType = error.primaryError,
                onProceed = {
                    allowedSslErrors.add(key)
                    handler.proceed()
                },
                onCancel = { handler.cancel() }
            )
        )
    }

    private fun hostOf(url: String?): String? =
        url?.let { runCatching { Uri.parse(it).host }.getOrNull() }

    private fun isMainFrameHost(view: WebView, host: String): Boolean {
        if (host.isEmpty()) return false
        return listOf(cachedPageUrl, view.url, view.originalUrl).any { hostOf(it).equals(host, ignoreCase = true) }
    }
}
