package com.jhaiian.clint.settings

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.preference.PreferenceManager
import com.jhaiian.clint.R
import com.jhaiian.clint.history.HistoryActivity
import com.jhaiian.clint.settings.privacy.PrivacySettingsScreen
import com.jhaiian.clint.settings.privacy.PrivacySettingsUiState
import android.widget.Toast
import androidx.lifecycle.compose.LifecycleEventEffect
import com.jhaiian.clint.backup.BackupAuthGate
import com.jhaiian.clint.browser.webview.ClintAutofill
import com.jhaiian.clint.parental.ParentalControls
import com.jhaiian.clint.parental.ParentalGateHost
import com.jhaiian.clint.parental.ParentalGateRequest
import com.jhaiian.clint.privacy.DeleteBrowsingDataActivity
import com.jhaiian.clint.privacy.PrivacyGuard
import com.jhaiian.clint.privacy.PrivacyPrefs

private const val PREF_DO_NOT_TRACK = "do_not_track"
private const val DEFAULT_DO_NOT_TRACK = true

private const val PREF_BLOCK_THIRD_PARTY_COOKIES = "block_third_party_cookies"
private const val PREF_CUSTOM_USER_AGENT = "custom_user_agent"
private const val PREF_HTTPS_ONLY = "https_only"
private const val DEFAULT_BLOCK_THIRD_PARTY_COOKIES = true
private const val DEFAULT_CUSTOM_USER_AGENT = true
private const val DEFAULT_HTTPS_ONLY = true

@Composable
fun PrivacySettingsPane(activity: SettingsActivity) {
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    val uiState = remember {
        PrivacySettingsUiState(
            initialBlockThirdPartyCookies = prefs.getBoolean(PREF_BLOCK_THIRD_PARTY_COOKIES, DEFAULT_BLOCK_THIRD_PARTY_COOKIES),
            initialCustomUserAgent = prefs.getBoolean(PREF_CUSTOM_USER_AGENT, DEFAULT_CUSTOM_USER_AGENT),
            initialHttpsOnly = prefs.getBoolean(PREF_HTTPS_ONLY, DEFAULT_HTTPS_ONLY),
            initialDoNotTrack = prefs.getBoolean(PREF_DO_NOT_TRACK, DEFAULT_DO_NOT_TRACK),
            initialStripTrackingParams = prefs.getBoolean(PrivacyPrefs.STRIP_TRACKING_PARAMS, PrivacyPrefs.DEFAULT_STRIP_TRACKING_PARAMS),
            initialGlobalPrivacyControl = prefs.getBoolean(PrivacyPrefs.GLOBAL_PRIVACY_CONTROL, PrivacyPrefs.DEFAULT_GLOBAL_PRIVACY_CONTROL),
            initialWebRtcProtection = prefs.getBoolean(PrivacyPrefs.WEBRTC_PROTECTION, PrivacyPrefs.DEFAULT_WEBRTC_PROTECTION),
            initialClearOnExit = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT),
            initialClearHistory = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT_HISTORY, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT_HISTORY),
            initialClearCookies = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT_COOKIES, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT_COOKIES),
            initialClearCache = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT_CACHE, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT_CACHE),
            initialClearTabs = prefs.getBoolean(PrivacyPrefs.CLEAR_ON_EXIT_TABS, PrivacyPrefs.DEFAULT_CLEAR_ON_EXIT_TABS),
            initialAppLock = prefs.getBoolean(PrivacyPrefs.APP_LOCK, PrivacyPrefs.DEFAULT_APP_LOCK),
            initialAppLockTimeout = prefs.getInt(PrivacyPrefs.APP_LOCK_TIMEOUT, PrivacyPrefs.DEFAULT_APP_LOCK_TIMEOUT),
            initialScreenshotBlocking = prefs.getBoolean(PrivacyPrefs.SCREENSHOT_BLOCKING, PrivacyPrefs.DEFAULT_SCREENSHOT_BLOCKING),
            initialIncognitoKeyboard = prefs.getBoolean(PrivacyPrefs.INCOGNITO_KEYBOARD, PrivacyPrefs.DEFAULT_INCOGNITO_KEYBOARD),
            initialClipboardClearSeconds = prefs.getInt(PrivacyPrefs.CLIPBOARD_CLEAR_SECONDS, PrivacyPrefs.DEFAULT_CLIPBOARD_CLEAR_SECONDS),
            initialAutofillEnabled = prefs.getBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, ClintAutofill.DEFAULT_AUTOFILL_ENABLED),
            initialAutofillServiceActive = ClintAutofill.hasService(activity),
            autofillSupported = ClintAutofill.isSupported(activity)
        )
    }

    var parentalGate by remember { mutableStateOf<ParentalGateRequest?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        uiState.autofillServiceActive = ClintAutofill.hasService(activity)
    }

    fun gateHistoryExit(action: () -> Unit) {
        ParentalControls.gate(
            context = activity,
            area = ParentalControls.AREA_HISTORY,
            title = activity.getString(R.string.parental_history_title),
            message = activity.getString(R.string.parental_history_exit_message),
            positiveLabel = activity.getString(R.string.restore_action_continue),
            show = { parentalGate = it },
            action = action
        )
    }

    fun toggle(prefKey: String, current: Boolean, apply: (Boolean) -> Unit) {
        val newValue = !current
        prefs.edit().putBoolean(prefKey, newValue).apply()
        apply(newValue)
    }

    PrivacySettingsScreen(
        state = uiState,
        onBlockThirdPartyCookiesClick = { toggle(PREF_BLOCK_THIRD_PARTY_COOKIES, uiState.blockThirdPartyCookies) { uiState.blockThirdPartyCookies = it } },
        onCustomUserAgentClick = { toggle(PREF_CUSTOM_USER_AGENT, uiState.customUserAgent) { uiState.customUserAgent = it } },
        onHttpsOnlyClick = { toggle(PREF_HTTPS_ONLY, uiState.httpsOnly) { uiState.httpsOnly = it } },
        onDoNotTrackClick = { toggle(PREF_DO_NOT_TRACK, uiState.doNotTrack) { uiState.doNotTrack = it } },
        onStripTrackingParamsClick = { toggle(PrivacyPrefs.STRIP_TRACKING_PARAMS, uiState.stripTrackingParams) { uiState.stripTrackingParams = it } },
        onGlobalPrivacyControlClick = { toggle(PrivacyPrefs.GLOBAL_PRIVACY_CONTROL, uiState.globalPrivacyControl) { uiState.globalPrivacyControl = it } },
        onWebRtcProtectionClick = { toggle(PrivacyPrefs.WEBRTC_PROTECTION, uiState.webRtcProtection) { uiState.webRtcProtection = it } },
        onClearOnExitClick = {
            val applyToggle = { toggle(PrivacyPrefs.CLEAR_ON_EXIT, uiState.clearOnExit) { uiState.clearOnExit = it } }
            if (!uiState.clearOnExit && uiState.clearHistory) gateHistoryExit(applyToggle) else applyToggle()
        },
        onClearOnExitConfirmed = { history, cookies, cache, tabs ->
            val applyChoices = {
                prefs.edit()
                    .putBoolean(PrivacyPrefs.CLEAR_ON_EXIT_HISTORY, history)
                    .putBoolean(PrivacyPrefs.CLEAR_ON_EXIT_COOKIES, cookies)
                    .putBoolean(PrivacyPrefs.CLEAR_ON_EXIT_CACHE, cache)
                    .putBoolean(PrivacyPrefs.CLEAR_ON_EXIT_TABS, tabs)
                    .apply()
                uiState.clearHistory = history
                uiState.clearCookies = cookies
                uiState.clearCache = cache
                uiState.clearTabs = tabs
                uiState.clearOnExitDialogOpen = false
            }
            if (history && !uiState.clearHistory && uiState.clearOnExit) gateHistoryExit(applyChoices) else applyChoices()
        },
        onAppLockClick = {
            if (!uiState.appLock && !BackupAuthGate.isAuthenticationAvailable(activity)) {
                Toast.makeText(activity, R.string.app_lock_unavailable, Toast.LENGTH_LONG).show()
            } else {
                toggle(PrivacyPrefs.APP_LOCK, uiState.appLock) { uiState.appLock = it }
            }
        },
        onAppLockTimeoutConfirmed = { seconds ->
            prefs.edit().putInt(PrivacyPrefs.APP_LOCK_TIMEOUT, seconds).apply()
            uiState.appLockTimeout = seconds
            uiState.appLockTimeoutDialogOpen = false
        },
        onScreenshotBlockingClick = {
            toggle(PrivacyPrefs.SCREENSHOT_BLOCKING, uiState.screenshotBlocking) { uiState.screenshotBlocking = it }
            PrivacyGuard.refreshScreenGuard(activity)
        },
        onIncognitoKeyboardClick = { toggle(PrivacyPrefs.INCOGNITO_KEYBOARD, uiState.incognitoKeyboard) { uiState.incognitoKeyboard = it } },
        onClipboardClearConfirmed = { seconds ->
            prefs.edit().putInt(PrivacyPrefs.CLIPBOARD_CLEAR_SECONDS, seconds).apply()
            uiState.clipboardClearSeconds = seconds
            uiState.clipboardDialogOpen = false
        },
        onAutofillClick = { toggle(ClintAutofill.PREF_AUTOFILL_ENABLED, uiState.autofillEnabled) { uiState.autofillEnabled = it } },
        onAutofillServiceClick = {
            if (!ClintAutofill.openServicePicker(activity)) {
                Toast.makeText(activity, R.string.autofill_service_open_failed, Toast.LENGTH_LONG).show()
            }
        },
        onHistoryClick = { activity.startActivity(Intent(activity, HistoryActivity::class.java)) },
        onDeleteBrowsingDataClick = { activity.startActivity(Intent(activity, DeleteBrowsingDataActivity::class.java)) }
    )
    ParentalGateHost(parentalGate) { parentalGate = null }
}
