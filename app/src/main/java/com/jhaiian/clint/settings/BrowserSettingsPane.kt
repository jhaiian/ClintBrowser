package com.jhaiian.clint.settings

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.preference.PreferenceManager
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.browser.BrowserSettingsScreen
import com.jhaiian.clint.settings.browser.BrowserSettingsUiState
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ConfirmDialogHost
import com.jhaiian.clint.blocker.WebsiteBlockerActivity
import com.jhaiian.clint.bookmarks.BookmarksActivity
import com.jhaiian.clint.browser.IncognitoSearchEngineKey
import com.jhaiian.clint.browser.IncognitoSearchSuggestionsApiKey
import com.jhaiian.clint.browser.delegates.PREF_OPEN_TABS_NEXT_TO_CURRENT
import com.jhaiian.clint.browser.delegates.PREF_REMEMBER_BROWSING_MODE
import com.jhaiian.clint.browser.incognitoSearchEngineSetting
import com.jhaiian.clint.browser.incognitoSearchSuggestionsApiSetting
import com.jhaiian.clint.browser.media.BackgroundPlayback
import com.jhaiian.clint.browser.migrateLegacyCustomEngines
import com.jhaiian.clint.profiles.ProfilesActivity
import com.jhaiian.clint.quiver.QuiverGuardActivity
import com.jhaiian.clint.settings.shortcutmanager.ShortcutManagerActivity
import com.jhaiian.clint.tabs.InactiveTabsPolicy
import com.jhaiian.clint.userscripts.UserScriptsActivity
import com.jhaiian.clint.browser.SearchEngineKey
import com.jhaiian.clint.browser.SearchSuggestionsApiKey
import com.jhaiian.clint.browser.searchEngineSetting
import com.jhaiian.clint.browser.searchSuggestionsApiSetting

@Composable
fun BrowserSettingsPane(activity: SettingsActivity, onTranslationsClick: () -> Unit, onFindInPageClick: () -> Unit, onHomepageClick: () -> Unit, onSuggestionsClick: () -> Unit, onVideoPlayerClick: () -> Unit) {
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity).also { migrateLegacyCustomEngines(it) } }
    val uiState = remember {
        BrowserSettingsUiState(
            initialDeleteInactiveTabs = InactiveTabsPolicy.normalize(prefs.getString(InactiveTabsPolicy.PREF_DELETE_INACTIVE_TABS, null)),
            initialSearchEngine = searchEngineSetting(prefs),
            initialSearchSuggestionsApi = searchSuggestionsApiSetting(prefs),
            initialIncognitoSearchEngine = incognitoSearchEngineSetting(prefs),
            initialIncognitoSearchSuggestionsApi = incognitoSearchSuggestionsApiSetting(prefs),
            initialJavascriptEnabled = prefs.getBoolean("javascript_enabled", true),
            initialBackgroundPlayback = BackgroundPlayback.isEnabled(prefs),
            initialIncognitoSearchHistory = prefs.getBoolean("incognito_search_history_enabled", false),
            initialCustomSelectMenus = prefs.getBoolean("custom_select_menus_enabled", true),
            initialCustomJsDialogs = prefs.getBoolean("custom_js_dialogs_enabled", true),
            initialCustomHttpAuth = prefs.getBoolean("custom_http_auth_enabled", true),
            initialCustomSslWarnings = prefs.getBoolean("custom_ssl_warnings_enabled", true),
            initialCustomDateTimePickers = prefs.getBoolean("custom_date_time_pickers_enabled", true),
            initialCustomColorPicker = prefs.getBoolean("custom_color_picker_enabled", true),
            initialRememberBrowsingMode = prefs.getBoolean(PREF_REMEMBER_BROWSING_MODE, false),
            initialOpenTabsNextToCurrent = prefs.getBoolean(PREF_OPEN_TABS_NEXT_TO_CURRENT, false)
        )
    }
    var confirmDialog by remember { mutableStateOf<ConfirmDialogConfig?>(null) }

    OnResume {
        uiState.searchEngine = searchEngineSetting(prefs)
        uiState.searchSuggestionsApi = searchSuggestionsApiSetting(prefs)
        uiState.incognitoSearchEngine = incognitoSearchEngineSetting(prefs)
        uiState.incognitoSearchSuggestionsApi = incognitoSearchSuggestionsApiSetting(prefs)
        uiState.javascriptEnabled = prefs.getBoolean("javascript_enabled", true)
        uiState.backgroundPlayback = BackgroundPlayback.isEnabled(prefs)
        uiState.incognitoSearchHistory = prefs.getBoolean("incognito_search_history_enabled", false)
        uiState.customSelectMenus = prefs.getBoolean("custom_select_menus_enabled", true)
        uiState.customJsDialogs = prefs.getBoolean("custom_js_dialogs_enabled", true)
        uiState.customHttpAuth = prefs.getBoolean("custom_http_auth_enabled", true)
        uiState.customSslWarnings = prefs.getBoolean("custom_ssl_warnings_enabled", true)
        uiState.customDateTimePickers = prefs.getBoolean("custom_date_time_pickers_enabled", true)
        uiState.customColorPicker = prefs.getBoolean("custom_color_picker_enabled", true)
        uiState.rememberBrowsingMode = prefs.getBoolean(PREF_REMEMBER_BROWSING_MODE, false)
        uiState.openTabsNextToCurrent = prefs.getBoolean(PREF_OPEN_TABS_NEXT_TO_CURRENT, false)
    }

    fun onDeleteInactiveTabsConfirmed(selected: String) {
        prefs.edit().putString(InactiveTabsPolicy.PREF_DELETE_INACTIVE_TABS, selected).apply()
        uiState.deleteInactiveTabs = selected
        uiState.deleteInactiveTabsDialogOpen = false
    }

    fun confirmEngine(engine: String) {
        prefs.edit().putString(SearchEngineKey, engine).apply()
        uiState.searchEngine = engine
    }

    fun onSearchEngineConfirmed(selected: String) {
        val current = uiState.searchEngine
        uiState.searchEngineDialogOpen = false
        if (selected == "google" && current != "google") {
            confirmDialog = ConfirmDialogConfig(
                title = activity.getString(R.string.google_warning_title),
                message = activity.getString(R.string.google_warning_message),
                positiveLabel = activity.getString(R.string.use_google_anyway),
                onPositive = { confirmEngine("google") },
                negativeLabel = activity.getString(R.string.choose_another)
            )
        } else {
            confirmEngine(selected)
        }
    }

    fun confirmSuggestionsApi(api: String) {
        prefs.edit().putString(SearchSuggestionsApiKey, api).apply()
        uiState.searchSuggestionsApi = api
    }

    fun onSearchSuggestionsApiConfirmed(selected: String) {
        val current = uiState.searchSuggestionsApi
        uiState.searchSuggestionsApiDialogOpen = false
        if (selected == "google" && current != "google") {
            confirmDialog = ConfirmDialogConfig(
                title = activity.getString(R.string.google_warning_title),
                message = activity.getString(R.string.suggestions_google_warning_message),
                positiveLabel = activity.getString(R.string.use_google_anyway),
                onPositive = { confirmSuggestionsApi("google") },
                negativeLabel = activity.getString(R.string.choose_another)
            )
        } else {
            confirmSuggestionsApi(selected)
        }
    }

    fun confirmIncognitoEngine(engine: String) {
        prefs.edit().putString(IncognitoSearchEngineKey, engine).apply()
        uiState.incognitoSearchEngine = engine
    }

    fun onIncognitoSearchEngineConfirmed(selected: String) {
        val current = uiState.incognitoSearchEngine
        uiState.incognitoSearchEngineDialogOpen = false
        if (selected == "google" && current != "google") {
            confirmDialog = ConfirmDialogConfig(
                title = activity.getString(R.string.google_warning_title),
                message = activity.getString(R.string.google_warning_message),
                positiveLabel = activity.getString(R.string.use_google_anyway),
                onPositive = { confirmIncognitoEngine("google") },
                negativeLabel = activity.getString(R.string.choose_another)
            )
        } else {
            confirmIncognitoEngine(selected)
        }
    }

    fun confirmIncognitoSuggestionsApi(api: String) {
        prefs.edit().putString(IncognitoSearchSuggestionsApiKey, api).apply()
        uiState.incognitoSearchSuggestionsApi = api
    }

    fun onIncognitoSearchSuggestionsApiConfirmed(selected: String) {
        val current = uiState.incognitoSearchSuggestionsApi
        uiState.incognitoSearchSuggestionsApiDialogOpen = false
        if (selected == "google" && current != "google") {
            confirmDialog = ConfirmDialogConfig(
                title = activity.getString(R.string.google_warning_title),
                message = activity.getString(R.string.suggestions_google_warning_message),
                positiveLabel = activity.getString(R.string.use_google_anyway),
                onPositive = { confirmIncognitoSuggestionsApi("google") },
                negativeLabel = activity.getString(R.string.choose_another)
            )
        } else {
            confirmIncognitoSuggestionsApi(selected)
        }
    }

    fun onJavascriptRowClicked() {
        val current = prefs.getBoolean("javascript_enabled", true)
        if (current) {
            confirmDialog = ConfirmDialogConfig(
                title = activity.getString(R.string.js_warning_title),
                message = activity.getString(R.string.js_warning_message),
                positiveLabel = activity.getString(R.string.action_turn_off_anyway),
                onPositive = {
                    prefs.edit().putBoolean("javascript_enabled", false).apply()
                    uiState.javascriptEnabled = false
                },
                negativeLabel = activity.getString(R.string.action_cancel)
            )
        } else {
            prefs.edit().putBoolean("javascript_enabled", true).apply()
            uiState.javascriptEnabled = true
        }
    }

    fun onBackgroundPlaybackRowClicked() {
        val newValue = !uiState.backgroundPlayback
        prefs.edit().putBoolean(BackgroundPlayback.PREF_ENABLED, newValue).apply()
        uiState.backgroundPlayback = newValue
    }

    fun onIncognitoSearchHistoryRowClicked() {
        val newValue = !uiState.incognitoSearchHistory
        prefs.edit().putBoolean("incognito_search_history_enabled", newValue).apply()
        uiState.incognitoSearchHistory = newValue
    }

    fun onCustomSelectMenusRowClicked() {
        val newValue = !uiState.customSelectMenus
        prefs.edit().putBoolean("custom_select_menus_enabled", newValue).apply()
        uiState.customSelectMenus = newValue
    }

    fun onCustomJsDialogsRowClicked() {
        val newValue = !uiState.customJsDialogs
        prefs.edit().putBoolean("custom_js_dialogs_enabled", newValue).apply()
        uiState.customJsDialogs = newValue
    }

    fun onCustomHttpAuthRowClicked() {
        val newValue = !uiState.customHttpAuth
        prefs.edit().putBoolean("custom_http_auth_enabled", newValue).apply()
        uiState.customHttpAuth = newValue
    }

    fun onCustomSslWarningsRowClicked() {
        val newValue = !uiState.customSslWarnings
        prefs.edit().putBoolean("custom_ssl_warnings_enabled", newValue).apply()
        uiState.customSslWarnings = newValue
    }

    fun onCustomDateTimePickersRowClicked() {
        val newValue = !uiState.customDateTimePickers
        prefs.edit().putBoolean("custom_date_time_pickers_enabled", newValue).apply()
        uiState.customDateTimePickers = newValue
    }

    fun onCustomColorPickerRowClicked() {
        val newValue = !uiState.customColorPicker
        prefs.edit().putBoolean("custom_color_picker_enabled", newValue).apply()
        uiState.customColorPicker = newValue
    }

    fun onRememberBrowsingModeRowClicked() {
        val newValue = !uiState.rememberBrowsingMode
        prefs.edit().putBoolean(PREF_REMEMBER_BROWSING_MODE, newValue).apply()
        uiState.rememberBrowsingMode = newValue
    }

    fun onOpenTabsNextToCurrentRowClicked() {
        val newValue = !uiState.openTabsNextToCurrent
        prefs.edit().putBoolean(PREF_OPEN_TABS_NEXT_TO_CURRENT, newValue).apply()
        uiState.openTabsNextToCurrent = newValue
    }

    BrowserSettingsScreen(
        state = uiState,
        onHomepageRowClicked = onHomepageClick,
        onSuggestionsRowClicked = onSuggestionsClick,
        onDeleteInactiveTabsConfirmed = ::onDeleteInactiveTabsConfirmed,
        onOpenTabsNextToCurrentRowClicked = ::onOpenTabsNextToCurrentRowClicked,
        onSearchEngineConfirmed = ::onSearchEngineConfirmed,
        onSearchSuggestionsApiConfirmed = ::onSearchSuggestionsApiConfirmed,
        onIncognitoSearchEngineConfirmed = ::onIncognitoSearchEngineConfirmed,
        onIncognitoSearchSuggestionsApiConfirmed = ::onIncognitoSearchSuggestionsApiConfirmed,
        onJavascriptRowClicked = ::onJavascriptRowClicked,
        onBackgroundPlaybackRowClicked = ::onBackgroundPlaybackRowClicked,
        onVideoPlayerRowClicked = onVideoPlayerClick,
        onShortcutManagerRowClicked = {
            activity.startActivity(Intent(activity, ShortcutManagerActivity::class.java))
        },
        onWebsiteBlockerRowClicked = {
            activity.startActivity(Intent(activity, WebsiteBlockerActivity::class.java))
        },
        onQuiverGuardRowClicked = {
            activity.startActivity(Intent(activity, QuiverGuardActivity::class.java))
        },
        onIncognitoSearchHistoryRowClicked = ::onIncognitoSearchHistoryRowClicked,
        onUserScriptsRowClicked = {
            activity.startActivity(Intent(activity, UserScriptsActivity::class.java))
        },
        onRememberBrowsingModeRowClicked = ::onRememberBrowsingModeRowClicked,
        onProfilesRowClicked = {
            activity.startActivity(Intent(activity, ProfilesActivity::class.java))
        },
        onCustomSelectMenusRowClicked = ::onCustomSelectMenusRowClicked,
        onCustomJsDialogsRowClicked = ::onCustomJsDialogsRowClicked,
        onCustomHttpAuthRowClicked = ::onCustomHttpAuthRowClicked,
        onCustomSslWarningsRowClicked = ::onCustomSslWarningsRowClicked,
        onCustomDateTimePickersRowClicked = ::onCustomDateTimePickersRowClicked,
        onCustomColorPickerRowClicked = ::onCustomColorPickerRowClicked,
        onTranslationsRowClicked = onTranslationsClick,
        onFindInPageRowClicked = onFindInPageClick,
        onBookmarksRowClicked = {
            activity.startActivity(Intent(activity, BookmarksActivity::class.java))
        }
    )
    ConfirmDialogHost(confirmDialog) { confirmDialog = null }
}
