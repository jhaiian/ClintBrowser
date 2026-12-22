package com.jhaiian.clint.browser.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomepageLogoActionTest {
    @Test
    fun defaultAndUnknownActionsLeaveTheLogoInactive() {
        assertNull(HomepageLayout().logoActionKey(isIncognito = false))
        assertNull(HomepageLayout(logoAction = "removed").logoActionKey(isIncognito = false))
    }

    @Test
    fun logoCanUseAnActionEvenWhenTheQuickActionRowIsEmptyAndHidden() {
        val layout = HomepageLayout(showQuickActions = false, quickActions = emptyList())
        for (style in listOf(HOMEPAGE_HERO_FULL, HOMEPAGE_HERO_LOGO)) {
            for (action in HOMEPAGE_ALL_ACTIONS) {
                val custom = layout.copy(heroStyle = style, logoAction = action)
                assertEquals(action, custom.logoActionKey(isIncognito = false))
                assertNull(custom.logoActionKey(isIncognito = true))
            }
        }
    }

    @Test
    fun hidingTheLogoPreservesTheShortcutForWhenItReturns() {
        val layout = HomepageLayout(logoAction = HOMEPAGE_ACTION_BOOKMARKS)
        for (style in listOf(HOMEPAGE_HERO_TEXT, HOMEPAGE_HERO_NONE)) {
            val hidden = layout.copy(heroStyle = style)
            assertNull(hidden.logoActionKey(isIncognito = false))
            val restored = hidden.copy(heroStyle = HOMEPAGE_HERO_LOGO)
            assertEquals(HOMEPAGE_ACTION_BOOKMARKS, restored.logoActionKey(isIncognito = false))
        }
    }
}
