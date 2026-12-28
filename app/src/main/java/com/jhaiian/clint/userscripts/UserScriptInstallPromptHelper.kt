package com.jhaiian.clint.userscripts

import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.delegates.applyUserScripts
import com.jhaiian.clint.ui.showClintSnackbar

private const val USER_SCRIPT_INSTALL_PROMPT_PREFIX = "https://update.greasyfork.org/scripts/"

internal fun MainActivity.maybeShowUserScriptInstallPrompt(url: String): Boolean {
    if (!url.startsWith(USER_SCRIPT_INSTALL_PROMPT_PREFIX, ignoreCase = true)) return false
    if ((uiState.userScriptReviewSource as? UserScriptReviewSource.Link)?.url == url) return true
    tabManager.activeTab?.webView?.stopLoading()
    uiState.userScriptReviewSource = UserScriptReviewSource.Link(url)
    return true
}

internal fun MainActivity.dismissUserScriptReview() {
    uiState.userScriptReviewSource = null
    val webView = tabManager.activeTab?.webView
    if (webView?.canGoBack() == true) webView.goBack()
}

internal fun MainActivity.onUserScriptInstalled(name: String, updated: Boolean) {
    applyUserScripts(reloadActive = false)
    dismissUserScriptReview()
    showClintSnackbar(
        getString(if (updated) R.string.user_scripts_updated_message else R.string.user_scripts_installed_message, name)
    )
}
