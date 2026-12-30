package com.jhaiian.clint.browser.delegates

import android.net.Uri
import android.print.PrintManager
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.dialogs.SavePageRequest
import com.jhaiian.clint.browser.webview.ClintWebView
import com.jhaiian.clint.downloads.ClintDownloadManager
import com.jhaiian.clint.downloads.DownloadBlobStore
import com.jhaiian.clint.downloads.DownloadFileHelper
import com.jhaiian.clint.ui.showClintSnackbar
import java.io.File

internal fun MainActivity.openSavePage() {
    val webView = tabManager.activeTab?.webView ?: return
    uiState.savePageRequest = SavePageRequest(
        onPdf = { savePageAsPdf(webView) },
        onWebPage = { savePageAsWebArchive(webView) }
    )
}

private fun MainActivity.savePageAsPdf(webView: ClintWebView) {
    val name = savePageName(webView)
    val printManager = getSystemService(PrintManager::class.java)
    if (printManager == null) {
        showClintSnackbar(getString(R.string.download_page_failed))
        return
    }
    printManager.print(name, webView.createPrintDocumentAdapter(name), null)
}

private fun MainActivity.savePageAsWebArchive(webView: ClintWebView) {
    val filename = "${savePageName(webView)}.mht"
    val temp = File(cacheDir, "save_page_${System.nanoTime()}.mht")
    showClintSnackbar(getString(R.string.download_page_preparing))
    webView.saveWebArchive(temp.absolutePath, false) { path -> finishWebArchive(path, temp, filename) }
}

private fun MainActivity.finishWebArchive(path: String?, temp: File, filename: String) {
    val appContext = applicationContext
    val mime = "multipart/related"
    Thread {
        val blob = path?.let { temp.inputStream().use { DownloadBlobStore.fromStream(appContext, it) } }
        temp.delete()
        runOnUiThread {
            when {
                blob == null -> showClintSnackbar(getString(R.string.download_page_failed))
                isFinishing || isDestroyed -> ClintDownloadManager.enqueueBlob(appContext, blob, filename, mime)
                else -> showDownloadDialogForBlob(blob, filename, mime)
            }
        }
    }.start()
}

private fun savePageName(webView: ClintWebView): String {
    val title = webView.title?.trim().orEmpty().ifEmpty { Uri.parse(webView.url.orEmpty()).host.orEmpty() }
    return DownloadFileHelper.sanitizeFileName(title.replace('/', '-').replace('\\', '-')).take(100)
}
