package com.jhaiian.clint.browser.webview

import android.content.Intent
import android.webkit.MimeTypeMap
import android.webkit.WebChromeClient

private fun WebChromeClient.FileChooserParams.pickerMimeTypes(): Array<String> {
    val types = acceptTypes.orEmpty().flatMap { it.split(',') }.mapNotNull { token ->
        val value = token.trim().lowercase()
        when {
            value.isEmpty() -> null
            value.startsWith(".") -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(value.removePrefix(".")) ?: "*/*"
            value.contains('/') -> value
            else -> "*/*"
        }
    }.distinct()
    return if (types.isEmpty() || "*/*" in types) arrayOf("*/*") else types.toTypedArray()
}

fun WebChromeClient.FileChooserParams.accepts(family: String): Boolean =
    pickerMimeTypes().any { it == "*/*" || it.startsWith("$family/") }

fun WebChromeClient.FileChooserParams.contentIntent(): Intent {
    val mimeTypes = pickerMimeTypes()
    val allowMultiple = mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
    return Intent(Intent.ACTION_GET_CONTENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = mimeTypes.singleOrNull()
            ?: mimeTypes.map { it.substringBefore('/') }.distinct().singleOrNull()?.let { "$it/*" }
            ?: "*/*"
        if (mimeTypes.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        if (allowMultiple) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }
}
