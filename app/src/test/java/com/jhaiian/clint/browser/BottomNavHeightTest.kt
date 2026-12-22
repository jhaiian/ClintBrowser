package com.jhaiian.clint.browser

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class BottomNavHeightTest {
    @Test
    fun systemNavigationDoesNotConsumeTheButtonRow() {
        for (inset in listOf(0.dp, 24.dp, 48.dp, 64.dp)) {
            assertEquals(52.dp, bottomNavHeight(false, 0.dp, inset) - inset)
            assertEquals(48.dp, bottomNavHeight(true, 0.dp, inset) - inset)
        }
    }

    @Test
    fun labelsHaveRoomAtLargerFontScales() {
        val inset = 48.dp
        assertEquals(64.dp, bottomNavHeight(false, 12.dp, inset) - inset)
        assertEquals(72.dp, bottomNavHeight(true, 24.dp, inset) - inset)
    }

    @Test
    fun bottomToolbarAlreadyIncludesTheSystemInset() {
        val parentInset = 48.dp
        assertEquals(100.dp, parentInset + bottomNavHeight(false, 0.dp, 0.dp))
        assertEquals(108.dp, parentInset + bottomNavHeight(true, 12.dp, 0.dp))
    }
}
