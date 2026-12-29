package com.jhaiian.clint.settings.browser

import com.jhaiian.clint.browser.BuiltInSearchEngine
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.ManageSearch
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDownCircle
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object BrowserSettings {
    val SEARCH_ENGINE = SettingSpec(R.string.search_engine, Icons.Filled.Search, keywords = BuiltInSearchEngine.entries.map { it.titleRes } + R.string.engine_custom)
    val SEARCH_SUGGESTIONS_API = SettingSpec(R.string.search_suggestions_api, Icons.AutoMirrored.Filled.ManageSearch)
    val SUGGESTIONS = SettingSpec(R.string.pref_category_suggestions, Icons.Filled.ViewAgenda, R.string.suggestions_settings_summary)
    val HOMEPAGE = SettingSpec(R.string.homepage_title, Icons.Filled.Home, R.string.homepage_settings_summary)
    val DELETE_INACTIVE_TABS = SettingSpec(R.string.delete_inactive_tabs_title, Icons.Filled.AutoDelete, keywords = listOf(R.string.delete_inactive_tabs_summary_never, R.string.delete_inactive_tabs_summary_1_day, R.string.delete_inactive_tabs_summary_1_week, R.string.delete_inactive_tabs_summary_1_month))
    val OPEN_TABS_NEXT_TO_CURRENT = SettingSpec(R.string.open_tabs_next_to_current_title, Icons.AutoMirrored.Filled.PlaylistAdd, R.string.open_tabs_next_to_current_summary)
    val JAVASCRIPT = SettingSpec(R.string.javascript_enabled, Icons.Filled.DesktopWindows, R.string.javascript_enabled_summary)
    val BACKGROUND_PLAYBACK = SettingSpec(R.string.background_playback_title, Icons.Filled.Headphones, R.string.background_playback_summary)
    val VIDEO_PLAYER = SettingSpec(R.string.video_player_title, Icons.Filled.SmartDisplay, R.string.video_player_summary)
    val TRANSLATIONS = SettingSpec(R.string.translation_settings_title, Icons.Filled.Translate, R.string.translation_settings_summary)
    val FIND_IN_PAGE = SettingSpec(R.string.find_settings_title, Icons.Filled.FindInPage, R.string.find_settings_summary)
    val USER_SCRIPTS = SettingSpec(R.string.user_scripts_title, Icons.Filled.Code, R.string.user_scripts_settings_summary)
    val BOOKMARKS = SettingSpec(R.string.bookmarks_title, Icons.Filled.Bookmark, R.string.bookmarks_settings_summary)
    val PROFILES = SettingSpec(R.string.profiles_title, Icons.Filled.AccountCircle, R.string.profiles_settings_summary)
    val SHORTCUT_MANAGER = SettingSpec(R.string.shortcut_manager_title, Icons.AutoMirrored.Filled.AddToHomeScreen, R.string.shortcut_manager_summary)
    val WEBSITE_BLOCKER = SettingSpec(R.string.website_blocker_title, Icons.Filled.Shield, R.string.website_blocker_settings_summary)
    val QUIVER_GUARD = SettingSpec(R.string.quiver_guard, Icons.Filled.Security, R.string.quiver_guard_description)
    val INCOGNITO_SEARCH_ENGINE = SettingSpec(R.string.incognito_search_engine_title, Icons.Filled.Search)
    val INCOGNITO_SEARCH_SUGGESTIONS_API = SettingSpec(R.string.incognito_search_suggestions_api_title, Icons.AutoMirrored.Filled.ManageSearch)
    val INCOGNITO_SEARCH_HISTORY = SettingSpec(R.string.incognito_search_history_title, Icons.Filled.VisibilityOff, R.string.incognito_search_history_summary)
    val REMEMBER_BROWSING_MODE = SettingSpec(R.string.remember_browsing_mode_title, Icons.Filled.Restore, R.string.remember_browsing_mode_summary)
    val CUSTOM_SELECT_MENUS = SettingSpec(R.string.custom_select_menus_title, Icons.Filled.ArrowDropDownCircle, R.string.custom_select_menus_summary)
    val CUSTOM_DATE_TIME_PICKERS = SettingSpec(R.string.custom_date_time_pickers_title, Icons.Filled.DateRange, R.string.custom_date_time_pickers_summary)
    val CUSTOM_COLOR_PICKER = SettingSpec(R.string.custom_color_picker_title, Icons.Filled.Palette, R.string.custom_color_picker_summary)
    val CUSTOM_JS_DIALOGS = SettingSpec(R.string.custom_js_dialogs_title, Icons.Filled.ChatBubble, R.string.custom_js_dialogs_summary)
    val CUSTOM_HTTP_AUTH = SettingSpec(R.string.custom_http_auth_title, Icons.Filled.Lock, R.string.custom_http_auth_summary)
    val CUSTOM_SSL_WARNINGS = SettingSpec(R.string.custom_ssl_warnings_title, Icons.Filled.Warning, R.string.custom_ssl_warnings_summary)

    val SEARCH = SettingsGroupSpec(R.string.pref_category_search, SEARCH_ENGINE, SEARCH_SUGGESTIONS_API, SUGGESTIONS)
    val HOMEPAGE_SECTION = SettingsGroupSpec(R.string.pref_category_homepage, HOMEPAGE)
    val TABS = SettingsGroupSpec(R.string.pref_category_tabs, DELETE_INACTIVE_TABS, OPEN_TABS_NEXT_TO_CURRENT)
    val WEB_CONTENT = SettingsGroupSpec(R.string.pref_category_web_content, JAVASCRIPT, BACKGROUND_PLAYBACK, VIDEO_PLAYER, TRANSLATIONS, FIND_IN_PAGE, USER_SCRIPTS)
    val TOOLS = SettingsGroupSpec(R.string.pref_category_tools, BOOKMARKS, PROFILES, SHORTCUT_MANAGER)
    val PROTECTION = SettingsGroupSpec(R.string.pref_category_protection, WEBSITE_BLOCKER, QUIVER_GUARD)
    val INCOGNITO = SettingsGroupSpec(R.string.pref_category_incognito, INCOGNITO_SEARCH_ENGINE, INCOGNITO_SEARCH_SUGGESTIONS_API, INCOGNITO_SEARCH_HISTORY, REMEMBER_BROWSING_MODE)
    val CUSTOM_PROMPTS = SettingsGroupSpec(R.string.pref_category_custom_prompts, CUSTOM_SELECT_MENUS, CUSTOM_DATE_TIME_PICKERS, CUSTOM_COLOR_PICKER, CUSTOM_JS_DIALOGS, CUSTOM_HTTP_AUTH, CUSTOM_SSL_WARNINGS)

    val groups = listOf(SEARCH, HOMEPAGE_SECTION, TABS, WEB_CONTENT, TOOLS, PROTECTION, INCOGNITO, CUSTOM_PROMPTS)
}
