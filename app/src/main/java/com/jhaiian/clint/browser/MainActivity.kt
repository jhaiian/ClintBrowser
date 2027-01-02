package com.jhaiian.clint.browser
import com.jhaiian.clint.bookmarks.BookmarkTabsRequest
import com.jhaiian.clint.browser.network.NetworkSwitchMonitor
import com.jhaiian.clint.settings.datasaver.DataSaverMode
import com.jhaiian.clint.browser.delegates.*
import com.jhaiian.clint.browser.find.*
import com.jhaiian.clint.browser.sheets.*
import com.jhaiian.clint.browser.suggestions.*
import com.jhaiian.clint.browser.webview.*
import com.jhaiian.clint.browser.desktop.DesktopMode
import com.jhaiian.clint.browser.desktop.SitePermissionDesktopChoices
import com.jhaiian.clint.browser.glass.PageCopy

import android.Manifest
import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.WebChromeClient
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.jhaiian.clint.downloads.torrent.TorrentLinks
import com.jhaiian.clint.util.ignoreErrors
import kotlin.math.abs
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.preference.PreferenceManager
import com.jhaiian.clint.base.ClintActivity
import com.jhaiian.clint.customtheme.ThemeChrome
import androidx.core.graphics.ColorUtils
import com.jhaiian.clint.R
import com.jhaiian.clint.BuildConfig
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.tabs.TabManager
import com.jhaiian.clint.ui.ClintSnackbarHost
import com.jhaiian.clint.ui.ConfirmDialogHostActivity
import com.jhaiian.clint.ui.OverlayHostActivity
import com.jhaiian.clint.ui.SnackbarHostActivity
import com.jhaiian.clint.ui.SystemBars
import com.jhaiian.clint.ui.showClintSnackbar
import com.jhaiian.clint.ui.theme.ClintComposeTheme
import com.jhaiian.clint.update.UpdateChecker
import androidx.webkit.ScriptHandler
import android.animation.ValueAnimator
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Uri
import android.os.HandlerThread
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebView
import com.jhaiian.clint.browser.dialogs.SelectPickerOption
import com.jhaiian.clint.browser.dialogs.SelectPickerRequest
import com.jhaiian.clint.browser.media.BackgroundPlayback
import com.jhaiian.clint.browser.media.BackgroundPlaybackTracker
import com.jhaiian.clint.browser.toolbar.ToolbarCustomizationStore
import com.jhaiian.clint.browser.toolbar.ToolbarPrefs
import com.jhaiian.clint.browser.webview.ClintAutofill
import com.jhaiian.clint.browser.webview.WebAppearance
import com.jhaiian.clint.privacy.BrowsingDataCleaner
import com.jhaiian.clint.privacy.IncognitoNotification
import com.jhaiian.clint.devtools.DevToolsPrefs
import com.jhaiian.clint.privacy.PrivacyPrefs
import com.jhaiian.clint.profiles.ActiveProfile
import com.jhaiian.clint.profiles.ProfileWiper
import com.jhaiian.clint.profiles.WebProfiles
import com.jhaiian.clint.settings.accessibility.AccessibilityPrefs
import com.jhaiian.clint.settings.sitepermissions.SitePermissionDatabase
import com.jhaiian.clint.settings.sitepermissions.SitePermissionManager
import com.jhaiian.clint.setup.SetupActivity
import com.jhaiian.clint.shortcuts.ShortcutPinner
import com.jhaiian.clint.shortcuts.ShortcutStore
import com.jhaiian.clint.shortcuts.ShortcutSurfaces
import com.jhaiian.clint.shortcuts.ShortcutTabSessionManager
import com.jhaiian.clint.tabs.TabBarPlacement
import com.jhaiian.clint.tabs.TabGroupPrefs
import com.jhaiian.clint.tabs.TabStripPrefs
import com.jhaiian.clint.translation.PREF_TRANSLATION_SHOW_BUTTON
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.userscripts.UserScriptEngine
import com.jhaiian.clint.userscripts.UserScriptState
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.jhaiian.clint.util.PREF_STRIP_URL_SCHEME
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.set
import java.lang.ref.WeakReference
import kotlinx.coroutines.Job
import org.json.JSONArray
import org.json.JSONException
import com.jhaiian.clint.mediacapture.MediaCapturePrefs
import com.jhaiian.clint.browser.refreshlink.RefreshLinkSession
import com.jhaiian.clint.browser.refreshlink.RefreshLinkTarget

open class MainActivity : ClintActivity(), OverlayHostActivity, SnackbarHostActivity, ConfirmDialogHostActivity, DownloadFolderPickerHost {

    companion object {
        const val EXTRA_SHORTCUT_ID = "extra_shortcut_id"
        const val EXTRA_SHORTCUT_TARGET_URL = "extra_shortcut_target_url"
        const val ACTION_NEW_TAB = "com.jhaiian.clint.action.NEW_TAB"
        const val ACTION_NEW_INCOGNITO_TAB = "com.jhaiian.clint.action.NEW_INCOGNITO_TAB"
        const val ACTION_SEARCH = "com.jhaiian.clint.action.SEARCH"
        const val ACTION_VOICE_SEARCH = "com.jhaiian.clint.action.VOICE_SEARCH"
        private const val WIDGET_ACTION_SCHEME = "glance-action"
        const val EXTRA_ENGINE_RESTART = "extra_engine_restart"
        const val EXTRA_ENGINE_RESTART_REQUEST = "extra_engine_restart_request"
    }

    internal open val webAppShortcutId: String? get() = null

    internal open val isWebApp: Boolean get() = false

    internal var refreshLinkSession: RefreshLinkSession? = null

    internal val desktopMode = DesktopMode(SitePermissionDesktopChoices(this))
    internal val uiState = MainUiState(desktopMode)

    override val systemBars: SystemBars
        get() = SystemBars(uiState.hideStatusBar, uiState.hideSystemNavigation)

    override var confirmDialogConfig: ConfirmDialogConfig?
        get() = uiState.confirmDialogConfig
        set(value) { uiState.confirmDialogConfig = value }

    override var overlayContent by mutableStateOf<(@Composable () -> Unit)?>(null)

    override val snackbarHostState = SnackbarHostState()

    internal val glassPage = PageCopy(this)

    internal lateinit var webContainer: FrameLayout
    internal lateinit var swipeRefreshView: ClintSwipeRefreshLayout
    internal lateinit var fullscreenContainerView: FrameLayout

    internal lateinit var prefs: SharedPreferences
    internal val tabManager = TabManager()
    internal val desktopScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val autoplayScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val saveDataScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val doNotTrackScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val devToolsScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val dataSaverMediaScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val dataSaverVideoScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val dataSaverScriptBlockHandlers = mutableMapOf<String, ScriptHandler>()
    internal val userScriptHandlers = mutableMapOf<String, List<ScriptHandler>>()
    internal val backgroundPlaybackScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal val videoTakeoverScriptHandlers = mutableMapOf<String, ScriptHandler>()
    internal var appliedVideoTakeoverKey: String? = null
    internal var videoPipReceiver: BroadcastReceiver? = null
    internal var fullscreenWebView: WebView? = null
    internal val backgroundPlaybackTracker = BackgroundPlaybackTracker()
    private var lastUserScriptsDataVersion = 0L
    private var appliedWebAppearance = ""
    internal var webThemeSessionFollow: Boolean? = null
    internal val incognitoWebThemeOverrides = mutableMapOf<String, Boolean>()
    internal val quiverGuardJobs = mutableMapOf<String, Job>()

    internal var barAnimator: ValueAnimator? = null
    internal var hasWebBottomNav: Boolean = false
    internal var nestedScrollActive = false
    internal var canvasTouchActive = false
    internal var swipeGuardBlocked = false
    private var swipeGuardInitX = 0f
    private var swipeGuardInitY = 0f

    internal var fullscreenView: View? = null
    internal var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    internal var suggestionFetcher: SuggestionFetcher? = null
    internal var suggestionsBgThread: HandlerThread? = null
    internal var suggestionsBgHandler: Handler? = null
    internal var lastOnlineSuggestions: List<String> = emptyList()

    private var backPressedOnce = false
    private val backPressHandler = Handler(Looper.getMainLooper())

    internal var filePathCallback: ValueCallback<Array<Uri>>? = null
    internal var cameraImageUri: Uri? = null

    internal var downloadDialogFolderPickerCallback: ((Uri) -> Unit)? = null

    override fun pickDownloadFolder(onPicked: (Uri) -> Unit) {
        downloadDialogFolderPickerCallback = onPicked
        launchDownloadDialogFolderPicker()
    }

    internal val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val forFind = uiState.find.voicePending
        uiState.find.voicePending = false
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            matches?.firstOrNull()?.takeIf { it.isNotBlank() }?.let { if (forFind) openFind(it.trim()) else onSearchSubmitted(it) }
        }
    }

    internal val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            when {
                data?.clipData != null -> {
                    val clip = data.clipData!!
                    Array(clip.itemCount) { clip.getItemAt(it).uri }
                }
                data?.data != null -> arrayOf(data.data!!)
                cameraImageUri != null -> arrayOf(cameraImageUri!!)
                else -> null
            }
        } else {
            null
        }
        cameraImageUri?.takeIf { uris?.contains(it) != true }?.let { ignoreErrors { contentResolver.delete(it, null, null) } }
        filePathCallback?.onReceiveValue(uris)
        filePathCallback = null
        cameraImageUri = null
    }

    internal val downloadDialogFolderPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@registerForActivityResult
            downloadDialogFolderPickerCallback?.invoke(uri)
        }
        downloadDialogFolderPickerCallback = null
    }

    internal var pendingShortcutIconCallback: ((Bitmap?) -> Unit)? = null

    internal val shortcutIconPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val callback = pendingShortcutIconCallback
        pendingShortcutIconCallback = null
        val bitmap = uri?.let { picked ->
            runCatching { contentResolver.openInputStream(picked)?.use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
        callback?.invoke(bitmap)
    }

    private val closeIncognitoTabsHandler: () -> Unit = { closeAllIncognitoTabs() }

    private val keyboardRestorer by lazy { KeyboardRestorer(window) }

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "javascript_enabled" -> applyJavaScript()
            "block_third_party_cookies" -> applyCookiePolicy()
            "do_not_track", PrivacyPrefs.GLOBAL_PRIVACY_CONTROL,
            PrivacyPrefs.WEBRTC_PROTECTION -> applyDoNotTrackSettings()
            ClintAutofill.PREF_AUTOFILL_ENABLED -> applyAutofillSettings()
            "custom_user_agent" -> applyUserAgent()
            "quiver_guard_enabled" -> onQuiverGuardEnabled(prefs.getBoolean("quiver_guard_enabled", false))
            MediaCapturePrefs.ENABLED.key -> updateMediaCaptureEnabledState()
            DevToolsPrefs.ENABLED.key -> applyDevToolsSettings()
            "show_home_button", "home_button_right" -> updateHomeButtonState()
            PREF_STRIP_URL_SCHEME -> updateStripUrlSchemeState()
            TabGroupPrefs.PREF_SHOW_GROUP_BAR, TabStripPrefs.PREF_SHOW_TAB_STRIP -> updateTabCount()
            TabGroupPrefs.PREF_TAB_GROUPS_ENABLED -> applyTabGroupsSetting()
            TabBarPlacement.PREF_TAB_STRIP_POSITION, TabBarPlacement.PREF_TAB_GROUP_BAR_POSITION -> updateTabBarPositions()
            "user_scripts_enabled" -> applyUserScripts()
            AccessibilityPrefs.PREF_AUTO_FONT_SIZE,
            AccessibilityPrefs.PREF_FONT_SIZE_PERCENT,
            AccessibilityPrefs.PREF_FORCE_ZOOM,
            AccessibilityPrefs.PREF_COLOR_FILTER,
            AccessibilityPrefs.PREF_COLOR_FILTER_KEEP_IMAGES -> applyWebAccessibilityToAllTabs()
            PREF_TRANSLATION_SHOW_BUTTON -> onTranslationPrefChanged(key)
            BackgroundPlayback.PREF_ENABLED -> applyBackgroundPlaybackSetting()
            in DataSaverMode.PAGE_KEYS -> applyDataSaverSettings()
            ToolbarPrefs.SCROLL_HIDE_MODE.key, ToolbarPrefs.ADDRESS_BAR_POSITION.key -> showBars(animated = false)
        }
        if (ToolbarCustomizationStore.isLayoutKey(key)) updateToolbarLayout()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        webContainer = FrameLayout(this)
        swipeRefreshView = ClintSwipeRefreshLayout(this).apply {
            addView(webContainer, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        }
        fullscreenContainerView = FrameLayout(this)

        prefs = PreferenceManager.getDefaultSharedPreferences(this)
        tabManager.activeProfileId = ActiveProfile.id(this)
        if (!prefs.getBoolean("setup_complete", false)) {
            startActivity(Intent(this, SetupActivity::class.java))
            finish()
            return
        }
        if (isWebApp && webAppShortcutId?.let { ShortcutStore.get(this, it) }?.opensAsApp != true) {
            finishAndRemoveTask()
            return
        }
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        appliedWebAppearance = WebAppearance.signature(prefs)
        BrowserHosts.register(this)
        if (!isWebApp) consumeEngineRestartIntent(intent)
        attachBackgroundPlayback()
        updateMediaCaptureEnabledState()
        updateHomeButtonState()
        updateStripUrlSchemeState()
        uiState.toolbarLayout = ToolbarCustomizationStore.read(prefs)
        updateTabBarPositions()
        setupTranslations()
        tabManager.framelessShortcutIds = ShortcutStore.framelessIds(this)
        ShortcutPinner.migrateLaunchIntents(this)
        ShortcutSurfaces.refresh(this)
        lastUserScriptsDataVersion = UserScriptState.getDataVersion(this)
        lifecycleScope.launch(Dispatchers.IO) { UserScriptEngine.bundle(applicationContext) }
        applySystemUiVisibility()

        setContent {
            ClintComposeTheme {
                MainScreen(activity = this, state = uiState)
                overlayContent?.invoke()
                ClintSnackbarHost(hostState = snackbarHostState)
            }
        }

        ClintDownloadManager.createNotificationChannel(this)
        ClintDownloadManager.init(this)
        initializeQuiverGuardEngine()
        initializeWebsiteBlockerEngine()
        installServiceWorkerMediaCapture()
        observeQuiverGuardCounter()
        createWebNotificationChannel()
        if (!isWebApp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !prefs.getBoolean(SetupActivity.PREF_NOTIFICATIONS_ASKED, false) &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
        ) {
            requestSystemPermission(Manifest.permission.POST_NOTIFICATIONS) {}
        }
        if (!isWebApp && !BuildConfig.IS_FOSS && prefs.getBoolean("check_update_on_launch", true)) {
            val skipOnMetered = prefs.getBoolean("skip_update_on_metered", true)
            val isBeta = prefs.getBoolean("beta_channel", false)
            if (!skipOnMetered || !isNetworkMetered()) {
                UpdateChecker.check(this, isBeta, silent = true)
            }
        }
        migrateScrollHideMode()
        migrateLegacyTabMenuStyle()
        setupSwipeRefresh()
        setupAddressBar()
        applyAddressBarPosition()
        val webAppId = webAppShortcutId
        if (webAppId != null) {
            applyShortcutFrameless(webAppId)
            val launched = savedInstanceState == null
            openOrResumeShortcutTab(webAppId, null, intent.getStringExtra(EXTRA_SHORTCUT_TARGET_URL)?.takeIf { launched }, launched)
            setupBackPressedDispatcher()
            return
        }
        val isEngineRestart = intent.getBooleanExtra(EXTRA_ENGINE_RESTART, false)
        if (savedInstanceState == null && !isEngineRestart && PrivacyPrefs.closesTabsOnExit(prefs)) discardSavedTabs()
        IncognitoNotification.closeTabsHandler = closeIncognitoTabsHandler
        if (savedInstanceState == null && !isEngineRestart) ProfileWiper.purgeTemporary(this, synchronous = true)
        else WebProfiles.finishDeletions(this)
        val refreshLinkTarget = RefreshLinkTarget.from(intent)
        val shortcutId = intent.getStringExtra(EXTRA_SHORTCUT_ID)
        val searchAction = searchActionFrom(intent)
        applyShortcutFrameless(shortcutId)
        if (refreshLinkTarget != null) {
            setIntent(Intent())
            restoreTabs()
            startRefreshLinkSession(refreshLinkTarget)
        } else if (shortcutId != null) {
            val fallbackUrl = getUrlFromIntent(intent)
            val targetUrl = intent.getStringExtra(EXTRA_SHORTCUT_TARGET_URL)
            setIntent(Intent())
            restoreTabs()
            openOrResumeShortcutTab(shortcutId, fallbackUrl, targetUrl)
        } else {
            val intentUrl = getUrlFromIntent(intent)
            val newTabIncognito = newTabModeFrom(intent)
            val bookmarkTabs = BookmarkTabsRequest.take(intent)
            setIntent(Intent())
            if (bookmarkTabs != null) {
                restoreTabs()
                openBookmarkTabs(bookmarkTabs)
            } else if (newTabIncognito != null) {
                restoreTabs()
                openNewTab(isIncognito = newTabIncognito)
            } else if (!intentUrl.isNullOrEmpty()) {
                restoreTabs()
                openNewTab(isIncognito = false, url = intentUrl, openedExternally = true)
            } else {
                val restored = restoreTabs()
                if (shouldReopenInIncognito()) {
                    openNewTab(isIncognito = true, url = getHomepageUrl(true))
                } else if (!restored) {
                    openNewTab(isIncognito = false, url = getHomepageUrl(false))
                }
            }
        }
        searchAction?.let(::runSearchAction)
        setupBackPressedDispatcher()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        webAppShortcutId?.let { webAppId ->
            openOrResumeShortcutTab(webAppId, null, intent.getStringExtra(EXTRA_SHORTCUT_TARGET_URL))
            return
        }
        if (consumeEngineRestartIntent(intent)) {
            setIntent(Intent())
            return
        }
        syncFramelessShortcuts()
        val refreshLinkTarget = RefreshLinkTarget.from(intent)
        val shortcutId = intent.getStringExtra(EXTRA_SHORTCUT_ID)
        val wasShortcutFrameless = uiState.isShortcutFrameless
        applyShortcutFrameless(shortcutId)
        if (refreshLinkTarget != null) {
            setIntent(Intent())
            startRefreshLinkSession(refreshLinkTarget)
            return
        }
        if (shortcutId != null) {
            val fallbackUrl = getUrlFromIntent(intent)
            val targetUrl = intent.getStringExtra(EXTRA_SHORTCUT_TARGET_URL)
            setIntent(Intent())
            openOrResumeShortcutTab(shortcutId, fallbackUrl, targetUrl)
            return
        }
        val url = getUrlFromIntent(intent)
        val newTabIncognito = newTabModeFrom(intent)
        val searchAction = searchActionFrom(intent)
        val bookmarkTabs = BookmarkTabsRequest.take(intent)
        setIntent(Intent())
        if (wasShortcutFrameless) {
            exitShortcutFramelessToNormal()
        }
        if (bookmarkTabs != null) {
            openBookmarkTabs(bookmarkTabs)
        } else if (newTabIncognito != null) {
            openNewTab(isIncognito = newTabIncognito)
        } else if (!url.isNullOrEmpty()) {
            openNewTab(isIncognito = false, url = url, openedExternally = true)
        } else if (searchAction != null) {
            runSearchAction(searchAction)
        }
    }

    private fun searchActionFrom(intent: Intent): String? =
        intent.action?.takeIf { it == ACTION_SEARCH || it == ACTION_VOICE_SEARCH }

    private fun runSearchAction(action: String) {
        window.decorView.post {
            if (action == ACTION_VOICE_SEARCH) {
                handleVoiceSearchTap()
            } else {
                openSearchOverlay(isBottom = uiState.addressBarPosition == AddressBarPosition.BOTTOM)
            }
        }
    }

    private fun newTabModeFrom(intent: Intent): Boolean? = when (intent.action) {
        ACTION_NEW_TAB -> false
        ACTION_NEW_INCOGNITO_TAB -> true
        else -> null
    }

    private fun recreateIfWebAppearanceChanged(): Boolean {
        if (!::prefs.isInitialized || isFinishing) return false
        val current = WebAppearance.signature(prefs)
        if (current == appliedWebAppearance) return false
        appliedWebAppearance = current
        window.setWindowAnimations(0)
        recreate()
        return true
    }

    override fun onSystemUiModeChanged() {
        if (!recreateIfWebAppearanceChanged() && ::prefs.isInitialized) applyWebThemeToAllTabs()
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        if (recreateIfWebAppearanceChanged()) return
        BrowserHosts.bringToFront(this)
        refreshActiveShortcut()
        installServiceWorkerMediaCapture()
        tabManager.activeTab?.let { applyWebTheme(it) }
        applyWebAccessibilityToAllTabs()
        ClintDownloadManager.resumeTimeoutPaused(this)
        refreshBackgroundPlaybackVisibility()
        applyVideoTakeoverSettings()
        syncFramelessShortcuts()
        if (!isWebApp) resumeBrowserTabs()
        updateTabCount()
        if (::swipeRefreshView.isInitialized) updateSwipeRefreshColors(uiState.isIncognito)
        resetBars()
        uiState.homepageRefresh++
        uiState.profileRevision++
        val currentUserScriptsVersion = UserScriptState.getDataVersion(this)
        if (currentUserScriptsVersion != lastUserScriptsDataVersion) {
            lastUserScriptsDataVersion = currentUserScriptsVersion
            applyUserScripts()
        }
    }

    private fun resumeBrowserTabs() {
        val storedProfile = ActiveProfile.id(this)
        if (storedProfile != tabManager.activeProfileId) switchProfile(storedProfile)
        closeInactiveTabs()
        performPendingEngineRestart()
        if (BrowsingDataCleaner.consumeCloseAllTabsRequest()) {
            val ids = tabManager.previews().map { it.id }
            if (ids.isNotEmpty()) {
                ids.forEach(::onTabClosed)
                onTabGroupsChanged()
                showClintSnackbar(resources.getQuantityString(R.plurals.tab_menu_closed_tabs, ids.size, ids.size))
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        keyboardRestorer.onFocusChanged(hasFocus)
        if (hasFocus) applySystemUiVisibility()
    }

    override fun onPause() {
        keyboardRestorer.onLeaving()
        super.onPause()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        onVideoUserLeaveHint()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        onVideoPipModeChanged(isInPictureInPictureMode)
    }

    override fun onStop() {
        super.onStop()
        keyboardRestorer.onStop()
        if (isInPictureInPictureMode || uiState.video.inPip) scheduleVideoPipDismissCheck()
        recordBrowsingMode()
        refreshBackgroundPlaybackVisibility()
        if (isFinishing && !NetworkSwitchMonitor.engineRestarting && PrivacyPrefs.closesTabsOnExit(prefs)) {
            discardSavedTabsAsync()
        } else {
            saveTabs()
        }
    }

    override fun adjustWindowChrome(chrome: ThemeChrome): ThemeChrome {
        val color = uiState.framelessThemeColor ?: return chrome
        val light = ColorUtils.calculateLuminance(color) > 0.5
        return chrome.copy(statusBar = color, navigationBar = color, lightStatusBar = light, lightNavigationBar = light)
    }

    override fun onSystemThemeChanged() {
        applyWebDarkModeToAllTabs()
        if (::swipeRefreshView.isInitialized) updateSwipeRefreshColors(uiState.isIncognito)
    }

    override fun onDestroy() {
        if (isFinishing && !isWebApp && !NetworkSwitchMonitor.engineRestarting) ProfileWiper.purgeTemporary(this, synchronous = false)
        releaseVideoPipReceiver()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        detachNetworkSwitchMonitor()
        detachBackgroundPlayback()
        BrowserHosts.unregister(this)
        ShortcutRuntime.release(this)
        endRefreshLinkSession()
        if (IncognitoNotification.closeTabsHandler === closeIncognitoTabsHandler) {
            IncognitoNotification.closeTabsHandler = null
        }
        uiState.popupAlertRequest?.let { it.onDeny(false) }
        tabManager.destroyAll()
        if (!isWebApp) IncognitoNotification.sync(this, false)
        suggestionFetcher?.cancel()
        suggestionsBgThread?.quitSafely()
        quiverGuardJobs.clear()
        super.onDestroy()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                swipeGuardInitX = ev.x
                swipeGuardInitY = ev.y
                swipeGuardBlocked = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (!swipeGuardBlocked) {
                    swipeGuardBlocked = true
                    swipeRefreshView.isEnabled = false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (!swipeGuardBlocked) {
                    val dx = abs(ev.x - swipeGuardInitX)
                    val dy = abs(ev.y - swipeGuardInitY)
                    if (dx > slop && dx >= dy) {
                        swipeGuardBlocked = true
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (swipeGuardBlocked) {
                    swipeGuardBlocked = false
                    updateMainContentInsets()
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && handleFindShortcut(event)) return true
        return super.dispatchKeyEvent(event)
    }

    private fun setupBackPressedDispatcher() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (uiState.websiteBlockedRequest != null) {
                    dismissWebsiteBlockedOverlay()
                    return
                }
                if (uiState.quiverGuardBlockedRequest != null) {
                    dismissQuiverGuardBlockedOverlay()
                    return
                }
                if (isVideoFullscreen()) {
                    exitFullscreen()
                    return
                }
                if (uiState.find.open && !uiState.searchOverlayOpen) {
                    if (uiState.find.listOpen) uiState.find.listOpen = false else closeFind()
                    return
                }
                if (uiState.searchOverlayOpen) {
                    closeSearchOverlay()
                    return
                }
                val activeTab = tabManager.activeTab
                val wv = activeTab?.webView
                if (wv?.canGoBack() == true) {
                    wv.goBack()
                    return
                }
                if (activeTab != null && closeTabOnBack(activeTab)) {
                    return
                }
                if (activeTab != null && returnHomeOnBack(activeTab)) {
                    return
                }
                handleExitConfirmation()
            }
        })
    }

    private fun handleExitConfirmation() {
        if (isWebApp) {
            moveTaskToBack(true)
            return
        }
        val mode = prefs.getString("exit_confirmation", "toast") ?: "toast"
        when (mode) {
            "off" -> finish()
            "dialog" -> showExitDialog()
            else -> handleToastExit()
        }
    }

    private fun handleToastExit() {
        if (backPressedOnce) {
            backPressHandler.removeCallbacksAndMessages(null)
            finish()
            return
        }
        backPressedOnce = true
        Toast.makeText(this, getString(R.string.exit_tap_again), Toast.LENGTH_SHORT).show()
        backPressHandler.postDelayed({ backPressedOnce = false }, 2000L)
    }

    private fun showExitDialog() {
        uiState.confirmDialogConfig = ConfirmDialogConfig(
            title = getString(R.string.exit_dialog_title),
            message = getString(R.string.exit_dialog_message),
            cancelable = false,
            positiveLabel = getString(R.string.exit_dialog_confirm),
            onPositive = { finish() },
            negativeLabel = getString(R.string.action_cancel)
        )
    }

    fun onTabSelected(index: Int) { captureActiveTabThumbnail(); activateTab(index) }
    fun onSwipeTabChange(direction: Int): Boolean {
        val visibleIndices = tabManager.tabs.indices.filter { !tabManager.isGhostTab(tabManager.tabs[it]) }
        val currentPos = visibleIndices.indexOf(tabManager.activeIndex)
        if (currentPos == -1) return false
        val newPos = currentPos - direction
        if (newPos !in visibleIndices.indices) return false
        onTabSelected(visibleIndices[newPos])
        return true
    }
    fun releaseShortcutGroupTabs(ids: List<String>) {
        discardTabs(ids.mapNotNull { tabManager.find(it) })
    }

    fun onTabClosed(tabId: String) {
        val tab = tabManager.find(tabId) ?: return
        val wasActive = tab === tabManager.activeTab
        discardTab(tab)
        if (isWebApp) {
            when {
                tabManager.tabs.isEmpty() -> {
                    webAppShortcutId?.let { ShortcutTabSessionManager.clear(this, it) }
                    finishAndRemoveTask()
                }
                wasActive -> attachActiveWebView()
                else -> updateTabCount()
            }
            return
        }
        if (tabManager.previews().isEmpty()) {
            openNewTab(false, profileId = WebProfiles.DEFAULT_ID)
            return
        }
        val activeTab = tabManager.activeTab
        if (activeTab != null && tabManager.isGhostTab(activeTab)) {
            if (!activateTab(tabManager.tabs.indexOfFirst { !tabManager.isGhostTab(it) })) openNewTab(false, profileId = WebProfiles.DEFAULT_ID)
        } else if (wasActive) attachActiveWebView()
        else updateTabCount()
    }
    fun onNewTab() { openNewTab(false) }
    fun onNewTabInProfile(profileId: String) { openNewTab(isIncognito = false, profileId = profileId) }
    fun onSwitchProfile(profileId: String) { switchProfile(profileId) }
    fun onNewIncognitoTab() { openNewTab(true) }

    inner class NestedScrollBridge {
        @JavascriptInterface
        fun onNestedScroll(active: Boolean) {
            runOnUiThread { nestedScrollActive = active }
        }
    }

    inner class CanvasTouchBridge {
        @JavascriptInterface
        fun onCanvasTouch(active: Boolean) {
            runOnUiThread { canvasTouchActive = active }
        }
    }

    inner class BottomNavBridge {
        @JavascriptInterface
        fun onBottomNavDetected(detected: Boolean) {
            runOnUiThread {
                if (detected && !hasWebBottomNav) {
                    hasWebBottomNav = true
                }
            }
        }
    }

    inner class NotificationBridge(private val webView: WebView) {
        @JavascriptInterface
        fun getPermissionState(origin: String): String {
            val tab = tabManager.tabs.find { it.webView == webView }
            if (tab?.isIncognito == true) return "denied"
            val rawOrigin = origin.trim()
            return when (SitePermissionManager.getState(
                this@MainActivity, rawOrigin,
                SitePermissionDatabase.TYPE_NOTIFICATION
            )) {
                SitePermissionDatabase.STATE_ALLOW -> "granted"
                SitePermissionDatabase.STATE_DENY -> "denied"
                else -> "default"
            }
        }

        @JavascriptInterface
        fun requestPermission(callbackId: String) {
            runOnUiThread {
                val isIncognito = tabManager.tabs.find { it.webView == webView }?.isIncognito == true
                onWebNotificationRequest(webView.url.orEmpty(), isIncognito) { granted -> webView.resolveBridgePermission(callbackId, granted) }
            }
        }

        @JavascriptInterface
        fun postNotification(title: String, body: String, tag: String) {
            runOnUiThread {
                if (tabManager.tabs.find { it.webView == webView }?.isIncognito == true) return@runOnUiThread
                val host = siteHost(webView.url.orEmpty())
                val stored = SitePermissionManager.getState(this@MainActivity, host, SitePermissionDatabase.TYPE_NOTIFICATION)
                if (stored == SitePermissionDatabase.STATE_ALLOW) postWebNotification(title, body, tag, host)
            }
        }
    }

    inner class ClipboardBridge(private val webView: WebView) {
        @JavascriptInterface
        fun readText(callbackId: String) {
            runOnUiThread {
                val isIncognito = tabManager.tabs.find { it.webView == webView }?.isIncognito == true
                onWebClipboardRequest(webView.url.orEmpty(), isIncognito) { granted ->
                    webView.resolveBridgePermission(callbackId, granted, if (granted) primaryClipText() else null)
                }
            }
        }

        @JavascriptInterface
        fun writeClipboardText(text: String) {
            runOnUiThread {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("", text))
            }
        }
    }

    private fun primaryClipText(): String {
        val clip = (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.primaryClip
        if (clip == null || clip.itemCount == 0) return ""
        return clip.getItemAt(0).coerceToText(this)?.toString().orEmpty()
    }

    inner class SelectPickerBridge(private val webView: WebView) {
        @JavascriptInterface
        fun isEnabled(): Boolean = prefs.getBoolean("custom_select_menus_enabled", true)

        @JavascriptInterface
        fun onSelectOpen(id: String, optionsJson: String, multiple: Boolean, title: String) {
            runOnUiThread {
                if (tabManager.activeTab?.webView !== webView) return@runOnUiThread
                val options = parseSelectPickerOptions(optionsJson)
                if (options.isEmpty()) return@runOnUiThread
                uiState.selectPickerRequest = SelectPickerRequest(
                    id, title, options, multiple, WeakReference(webView)
                )
            }
        }
    }

    private fun parseSelectPickerOptions(json: String): List<SelectPickerOption> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SelectPickerOption(
                value = o.optString("value"),
                label = o.optString("label"),
                selected = o.optBoolean("selected", false),
                disabled = o.optBoolean("disabled", false),
                group = if (o.isNull("group")) null else o.optString("group")
            )
        }
    } catch (e: JSONException) {
        emptyList()
    }

    inner class BlobDownloadBridge {
        @JavascriptInterface
        fun receiveBlob(base64: String, filename: String, mimeType: String) {
            downloadBase64Blob(base64, filename, mimeType)
        }

        @JavascriptInterface
        fun onError(error: String) {
            runOnUiThread {
                Toast.makeText(this@MainActivity, R.string.download_response_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    internal open fun tabIntent(tabId: String): Intent? = null

    internal fun isNetworkMetered(): Boolean {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return false
        return cm.isActiveNetworkMetered
    }

    private fun migrateScrollHideMode() {
        when (prefs[ToolbarPrefs.SCROLL_HIDE_MODE]) {
            "top_only" -> prefs[ToolbarPrefs.SCROLL_HIDE_MODE] = "search_bar"
            "bottom_only" -> prefs[ToolbarPrefs.SCROLL_HIDE_MODE] =
                if (prefs[ToolbarPrefs.ADDRESS_BAR_POSITION] == "bottom") "search_bar" else "navigation_bar"
        }
    }

    private fun migrateLegacyTabMenuStyle() {
        if (prefs.contains("tab_menu_style")) {
            prefs.edit().remove("tab_menu_style").apply()
        }
    }

    fun onImageOpenInNewTab(imageUrl: String) { handleLinkOpenInNewTab(imageUrl) }
    fun onImageOpenIncognito(imageUrl: String) { handleLinkOpenIncognito(imageUrl) }
    fun onImageOpenInNormalTab(imageUrl: String) { handleLinkOpenInNormalTab(imageUrl) }
    fun onImageOpenInCurrentTab(imageUrl: String) { dismissContentPreview(); loadUrl(imageUrl) }
    fun onImagePreview(imageUrl: String) { handleImagePreview(imageUrl) }
    fun onImageCopy(imageUrl: String) { handleImageCopy(imageUrl) }
    fun onImageDownload(imageUrl: String, altText: String) { handleImageDownload(imageUrl, altText) }
    fun onImageShare(imageUrl: String) { handleImageShare(imageUrl) }

    fun onLinkOpenInNewTab(url: String) { handleLinkOpenInNewTab(url) }
    fun onLinkOpenIncognito(url: String) { handleLinkOpenIncognito(url) }
    fun onLinkOpenInNormalTab(url: String) { handleLinkOpenInNormalTab(url) }
    fun onLinkOpenNewTabBackground(url: String) { handleLinkOpenNewTabBackground(url) }
    fun onLinkOpenInNewTabInGroup(url: String) { handleLinkOpenInNewTabInGroup(url) }
    fun isIncognitoActive(): Boolean = tabManager.activeTab?.isIncognito == true
    fun isTabGroupsEnabled(): Boolean = TabGroupPrefs.isEnabled(prefs)
    fun onLinkPreviewPage(url: String) { handleLinkPreviewPage(url) }
    fun onLinkCopyAddress(url: String) { handleLinkCopyAddress(url) }
    fun onLinkCopyText(url: String, text: String) { handleLinkCopyText(text) }
    fun onLinkShare(url: String) { handleLinkShare(url) }
    fun onLinkPlayWithLucky(url: String, title: String) { handleLinkPlayWithLucky(url, title) }

    fun onPreviewOpenInNewTab(url: String) { handleLinkOpenInNewTab(url) }

    fun onPreviewLinkOpenInNewTab(url: String) { dismissContentPreview(); handleLinkOpenInNewTab(url) }
    fun onPreviewLinkOpenIncognito(url: String) { dismissContentPreview(); handleLinkOpenIncognito(url) }
    fun onPreviewLinkOpenInNormalTab(url: String) { dismissContentPreview(); handleLinkOpenInNormalTab(url) }
    fun onPreviewLinkOpenInCurrentTab(url: String) { dismissContentPreview(); loadUrl(url) }
    fun onPreviewLinkCopyAddress(url: String) { handleLinkCopyAddress(url) }
    fun onPreviewLinkCopyText(url: String, text: String) { handleLinkCopyText(text) }
    fun onPreviewLinkShare(url: String) { handleLinkShare(url) }

    private fun dismissContentPreview() {
        uiState.contentPreviewRequest = null
    }

    private fun getUrlFromIntent(intent: Intent?): String? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)?.let { TorrentLinks.findMagnet(it)?.link ?: it }
            else -> intent.data?.takeUnless { it.scheme == WIDGET_ACTION_SCHEME }?.toString()
        }
    }
}
