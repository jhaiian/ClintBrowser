package com.jhaiian.clint.profiles

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.CookieManager
import android.webkit.ServiceWorkerController
import android.webkit.WebView
import androidx.preference.PreferenceManager
import androidx.webkit.Profile
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.jhaiian.clint.browser.webview.ClintWebView
import com.jhaiian.clint.util.ignoreErrors
import java.util.concurrent.ConcurrentHashMap

enum class ProfileDeleteResult { DELETED, IN_USE }

@SuppressLint("RequiresFeature")
object WebProfiles {

    const val DEFAULT_ID = "default"
    const val PROFILE_HEADER = "X-Clint-Profile"
    private const val PREF_UNFINISHED_DELETIONS = "unfinished_profile_deletions"
    private const val INCOGNITO_PREFIX = "incognito_"

    private val tabProfiles = ConcurrentHashMap<String, String>()
    private val incognitoTabs = ConcurrentHashMap<String, String>()
    private val cookieManagers = ConcurrentHashMap<String, CookieManager>()
    private var incognitoProfile: String? = null

    fun isSupported(): Boolean =
        runCatching { WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE) }.getOrDefault(false)

    fun resolve(context: Context, requestedId: String?): String {
        if (requestedId.isNullOrEmpty() || requestedId == DEFAULT_ID) return DEFAULT_ID
        if (!isSupported()) return DEFAULT_ID
        return if (ProfileRepository.get(context, requestedId) != null) requestedId else DEFAULT_ID
    }

    fun bind(webView: WebView, profileId: String) {
        if (profileId == DEFAULT_ID || !isSupported()) return
        ignoreErrors {
            val profile = ProfileStore.getInstance().getOrCreateProfile(profileId)
            cookieManagers[profileId] = profile.cookieManager
            WebViewCompat.setProfile(webView, profileId)
        }
    }

    fun bindIncognito(context: Context, webView: WebView): Boolean {
        if (!isSupported()) return false
        val profileId = incognitoProfile ?: (INCOGNITO_PREFIX + System.currentTimeMillis()).also {
            incognitoProfile = it
            setUnfinishedDeletions(context, unfinishedDeletions(context) + it)
        }
        bind(webView, profileId)
        return isIsolated(webView)
    }

    fun isIsolated(webView: WebView): Boolean = profileOf(webView) != DEFAULT_ID

    fun serviceWorkersOf(webView: WebView): ServiceWorkerController? {
        if (!isIsolated(webView)) return null
        return runCatching { WebViewCompat.getProfile(webView).serviceWorkerController }.getOrNull()
    }

    fun tabProfileOf(webView: ClintWebView): String = if (webView.incognitoTab) DEFAULT_ID else profileOf(webView)

    fun profileOf(webView: WebView): String {
        if (!isSupported()) return DEFAULT_ID
        return runCatching {
            val name = WebViewCompat.getProfile(webView).name
            if (name == Profile.DEFAULT_PROFILE_NAME) DEFAULT_ID else name
        }.getOrDefault(DEFAULT_ID)
    }

    fun registerTab(tabId: String, profileId: String) {
        if (profileId == DEFAULT_ID) tabProfiles.remove(tabId) else tabProfiles[tabId] = profileId
    }

    fun registerIncognitoTab(tabId: String, webView: WebView) {
        incognitoTabs[tabId] = profileOf(webView)
    }

    fun unregisterTab(tabId: String) {
        tabProfiles.remove(tabId)
        val closed = incognitoTabs.remove(tabId) ?: return
        if (incognitoTabs.containsValue(closed)) return
        if (incognitoProfile == closed) incognitoProfile = null
        clearData(closed)
    }

    fun storageOfTab(tabId: String): String = incognitoTabs[tabId] ?: profileOfTab(tabId)

    fun profileOfTab(tabId: String): String = tabProfiles[tabId] ?: DEFAULT_ID

    fun cookieManager(profileId: String?): CookieManager? =
        if (profileId.isNullOrEmpty() || profileId == DEFAULT_ID) CookieManager.getInstance() else cookieManagers[profileId]

    fun cookieManagerFor(webView: WebView): CookieManager =
        cookieManager(profileOf(webView)) ?: CookieManager.getInstance()

    fun cookieFor(profileId: String?, url: String): String =
        runCatching { cookieManager(profileId)?.getCookie(url) }.getOrNull().orEmpty()

    fun cookieForHeaders(headers: Map<String, String>?, url: String): String =
        cookieFor(headers?.get(PROFILE_HEADER), url)

    fun withMarker(headers: Map<String, String>?, profileId: String): Map<String, String> {
        val base = headers.orEmpty()
        return if (profileId == DEFAULT_ID) base else base + (PROFILE_HEADER to profileId)
    }

    fun flushAll() {
        cookieManagers.values.forEach { ignoreErrors { it.flush() } }
    }

    fun clearData(profileId: String) {
        if (!isSupported() || profileId == DEFAULT_ID) return
        ignoreErrors {
            val profile = ProfileStore.getInstance().getOrCreateProfile(profileId)
            profile.cookieManager.removeAllCookies(null)
            profile.cookieManager.flush()
            profile.webStorage.deleteAllData()
        }
    }

    fun deleteProfileData(context: Context, profileId: String): ProfileDeleteResult {
        if (!isSupported()) return ProfileDeleteResult.DELETED
        if (tabProfiles.containsValue(profileId)) return ProfileDeleteResult.IN_USE
        if (!eraseData(profileId)) setUnfinishedDeletions(context, unfinishedDeletions(context) + profileId)
        return ProfileDeleteResult.DELETED
    }

    fun eraseData(profileId: String): Boolean {
        if (!isSupported() || profileId == DEFAULT_ID) return true
        if (removeProfile(profileId)) return true
        clearData(profileId)
        return false
    }

    fun finishDeletions(context: Context) {
        val unfinished = unfinishedDeletions(context)
        if (unfinished.isEmpty() || !isSupported()) return
        setUnfinishedDeletions(context, unfinished.filterNot(::removeProfile).toSet())
    }

    private fun removeProfile(profileId: String): Boolean = try {
        ProfileStore.getInstance().deleteProfile(profileId)
        cookieManagers.remove(profileId)
        true
    } catch (_: IllegalStateException) {
        false
    }

    private fun unfinishedDeletions(context: Context): Set<String> =
        PreferenceManager.getDefaultSharedPreferences(context).getStringSet(PREF_UNFINISHED_DELETIONS, null).orEmpty()

    private fun setUnfinishedDeletions(context: Context, profileIds: Set<String>) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putStringSet(PREF_UNFINISHED_DELETIONS, profileIds).apply()
    }
}
