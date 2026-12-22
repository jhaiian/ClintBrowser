package com.jhaiian.clint.browser.menu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageZoomTest {
    @Test
    fun aStepAwayFromEitherLimitReenablesTheOtherDirection() {
        var level = 1
        var attempts = 0
        val zoom = PageZoom(
            isCurrentPage = { true },
            zoomIn = { attempts++; if (level == 2) false else { level++; true } },
            zoomOut = { attempts++; if (level == 0) false else { level--; true } }
        )
        repeat(3) { assertTrue(zoom.increase()) }
        assertEquals(2, level)
        assertEquals(2, attempts)
        assertFalse(zoom.canIncrease)
        repeat(3) { assertTrue(zoom.decrease()) }
        assertEquals(0, level)
        assertTrue(zoom.canIncrease)
        assertFalse(zoom.canDecrease)
        assertTrue(zoom.increase())
        assertTrue(zoom.canDecrease)
        assertEquals(1, level)
    }

    @Test
    fun fixedScaleDoesNotLeakIntoAnotherPage() {
        val fixed = PageZoom({ true }, { false }, { false })
        fixed.increase()
        fixed.decrease()
        assertFalse(fixed.canIncrease)
        assertFalse(fixed.canDecrease)
        val next = PageZoom({ true }, { true }, { true })
        assertTrue(next.canIncrease)
        assertTrue(next.canDecrease)
    }

    @Test
    fun staleControlsDismissWithoutActingOnEitherView() {
        val old = PageZoom({ false }, { error("zoomed in") }, { error("zoomed out") })
        assertFalse(old.increase())
        assertFalse(old.decrease())
    }

    @Test
    fun zoomCanBeMovedOrHiddenInACustomMenu() {
        val item = CustomizableMenuItem.PAGE_ZOOM
        assertEquals(item, CustomizableMenuItem.fromId("page_zoom"))
        assertEquals(MenuSection.LIST, item.defaultSection)
        val layout = BrowserMenuLayout(
            order = CustomizableMenuItem.DEFAULT_ORDER,
            sections = mapOf(item to MenuSection.HIDDEN),
            gridColumns = 4,
            compact = false,
            showHeader = true,
            gridLabels = true,
            navSlots = MenuNavSlot.DEFAULT
        )
        assertFalse(item in layout.itemsIn(MenuSection.LIST))
        assertTrue(item in layout.itemsIn(MenuSection.HIDDEN))
        assertTrue(item in layout.copy(sections = mapOf(item to MenuSection.GRID)).itemsIn(MenuSection.GRID))
    }
}
