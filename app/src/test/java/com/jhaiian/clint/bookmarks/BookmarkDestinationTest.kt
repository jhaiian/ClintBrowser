package com.jhaiian.clint.bookmarks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookmarkDestinationTest {
    private val tree = buildFolderTree(listOf(
        BookmarkFolder(1, "Art", null),
        BookmarkFolder(2, "Links", 1),
        BookmarkFolder(3, "Travel", null),
        BookmarkFolder(4, "Trains", 3),
        BookmarkFolder(5, "Tickets", 4),
        BookmarkFolder(6, "Work", null)
    ))

    @Test
    fun createsAtRootEvenWhenAChildHasTheSameName() {
        val updated = prepareBookmarkDestination(tree, "  Links  ") { name ->
            assertEquals("Links", name)
            7
        }!!
        assertEquals(FolderTreeEntry(BookmarkFolder(7, "Links", null), 0), updated.first())
        assertEquals(tree, updated.drop(1))
        val again = prepareBookmarkDestination(updated, "Links") { error("duplicate insert") }
        assertEquals(updated, again)
    }

    @Test
    fun reusesExistingRootWithItsDescendants() {
        val updated = prepareBookmarkDestination(tree, "Travel") { error("duplicate insert") }!!
        assertEquals(listOf(3L, 4L, 5L, 1L, 2L, 6L), updated.map { it.folder.id })
        assertEquals(listOf(0, 1, 2, 0, 1, 0), updated.map { it.depth })
    }

    @Test
    fun doesNotOfferABlankOrFailedDestination() {
        assertNull(prepareBookmarkDestination(tree, "   ") { error("blank insert") })
        assertNull(prepareBookmarkDestination(tree, "New") { -1 })
        assertEquals(6, tree.size)
    }
}
