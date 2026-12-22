package com.jhaiian.clint.browser.menu

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// WebView knows the scale limits of the current document. A rejected step
// disables that direction until a step the other way actually moves the page.
internal class PageZoom(
    private val isCurrentPage: () -> Boolean,
    private val zoomIn: () -> Boolean,
    private val zoomOut: () -> Boolean
) {
    var canIncrease by mutableStateOf(true)
        private set
    var canDecrease by mutableStateOf(true)
        private set

    // False means the controls belong to a page that is no longer active.
    fun increase(): Boolean {
        if (!isCurrentPage()) return false
        if (canIncrease) {
            canIncrease = zoomIn()
            if (canIncrease) canDecrease = true
        }
        return true
    }

    fun decrease(): Boolean {
        if (!isCurrentPage()) return false
        if (canDecrease) {
            canDecrease = zoomOut()
            if (canDecrease) canIncrease = true
        }
        return true
    }
}
