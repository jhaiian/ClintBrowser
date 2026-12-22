package com.jhaiian.clint.browser.toolbar

import android.content.SharedPreferences
import com.jhaiian.clint.browser.delegates.canOpenTranslation
import com.jhaiian.clint.browser.home.CLINT_HOME_URL
import java.lang.reflect.Proxy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomBarActionTest {
    private fun layout(actions: String?, holds: String? = null): ToolbarLayout {
        val values = mapOf("bottom_bar_actions" to actions, "bottom_bar_long_press" to holds)
        val prefs = Proxy.newProxyInstance(
            javaClass.classLoader, arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            when (method.name) {
                "getString" -> values[args[0] as String] ?: args[1]
                "getBoolean" -> args[1]
                else -> error("Unexpected preference read: ${method.name}")
            }
        } as SharedPreferences
        return ToolbarCustomizationStore.read(prefs)
    }

    @Test
    fun newActionsDoNotReplaceAnExistingBookmarkButton() {
        val original = listOf("back", "forward", "home", "reload", "bookmark")
        assertEquals(original, layout(null).bottomActions.map { it.id })
        val customized = layout("bookmark,history,home", "bookmark:new_tab")
        assertEquals(listOf("bookmark", "history", "home"), customized.bottomActions.map { it.id })
        assertEquals(BottomBarAction.NEW_TAB, customized.longPress[BottomBarAction.BOOKMARK])
    }

    @Test
    fun bookmarkAndLibraryCoexistAndBothNewActionsCanBeLongPressTargets() {
        val saved = layout("bookmarks,bookmark,translate,home", "bookmark:bookmarks,home:translate")
        assertEquals(
            listOf("bookmarks", "bookmark", "translate", "home"),
            saved.bottomActions.map { it.id }
        )
        assertEquals(BottomBarAction.BOOKMARKS, saved.longPress[BottomBarAction.BOOKMARK])
        assertEquals(BottomBarAction.TRANSLATE, saved.longPress[BottomBarAction.HOME])
    }

    @Test
    fun translationOnlyOpensForWebPages() {
        assertTrue(canOpenTranslation("https://example.org"))
        assertTrue(canOpenTranslation("http://example.org/path"))
        val localPages = listOf(
            "", "about:blank", CLINT_HOME_URL, "$CLINT_HOME_URL?from=tab#start",
            "file:///page.html", "content://documents/1", "data:text/plain,hi"
        )
        for (url in localPages) {
            assertFalse(url, canOpenTranslation(url))
        }
    }
}
