package com.jhaiian.clint.bookmarks

import org.junit.Assert.assertEquals
import org.junit.Test

class BookmarksHtmlFormatTest {
    private val folders = mutableListOf<BookmarkFolder>()
    private val bookmarks = mutableListOf<Bookmark>()

    private fun import(html: String, root: Long? = null) =
        BookmarksHtmlFormat.importEntries(
            html, root, folders,
            createFolder = { name, parent ->
                val id = (folders.maxOfOrNull { it.id } ?: 0L) + 1
                folders.add(BookmarkFolder(id, name, parent))
                id
            },
            addBookmark = { bookmarks.add(it) }
        )

    @Test
    fun reusesNestedFoldersAcrossRepeatedImports() {
        val html = """
            <DL><p>
                <DT><H3 ADD_DATE="123">Arts &amp; Crafts</H3>
                <DL><p>
                    <DT><H3>Paper</H3>
                    <DL><p>
                        <DT><A HREF="https://example.org/paper">Origami</A>
                    </DL><p>
                </DL><p>
            </DL><p>
        """.trimIndent()

        repeat(2) { assertEquals(1, import(html)) }

        assertEquals(listOf(BookmarkFolder(1, "Arts & Crafts", null), BookmarkFolder(2, "Paper", 1)), folders)
        assertEquals(listOf(2L, 2L), bookmarks.map { it.folderId })
    }

    @Test
    fun mergesRepeatedSiblingsInTheSameFileUnderTheSelectedFolder() {
        folders.add(BookmarkFolder(1, "Links", null))
        folders.add(BookmarkFolder(2, "Work", null))
        val html = """
            <DT><H3>Links</H3>
            <DL><p>
                <DT><A HREF="https://example.org/one">One</A>
            </DL><p>
            <DT><H3>Links</H3>
            <DL><p>
                <DT><A HREF="https://example.org/two">Two</A>
            </DL><p>
            <DT><A HREF="https://example.org/root">Root</A>
        """.trimIndent()

        assertEquals(3, import(html, root = 2))

        assertEquals(3, folders.size)
        assertEquals(BookmarkFolder(3, "Links", 2), folders.last())
        assertEquals(listOf(3L, 3L, 2L), bookmarks.map { it.folderId })
    }

    @Test(expected = IllegalStateException::class)
    fun stopsBeforeFilingBookmarksUnderAFailedInsert() {
        BookmarksHtmlFormat.importEntries(
            """
                <DT><H3>New folder</H3>
                <DL><p>
                    <DT><A HREF="https://example.org">Example</A>
                </DL><p>
            """.trimIndent(),
            null, emptyList(),
            createFolder = { _, _ -> -1L },
            addBookmark = { throw AssertionError("invalid folder id") }
        )
    }

    @Test
    fun usesTheLowestMatchingIdWithoutCombiningExistingDuplicatesOrCaseVariants() {
        folders.add(BookmarkFolder(7, "Travel", null))
        folders.add(BookmarkFolder(3, "Travel", null))
        folders.add(BookmarkFolder(1, "travel", null))
        import("""
            <DT><H3>Travel</H3>
            <DL><p>
                <DT><A HREF="https://example.org">Trips</A>
            </DL><p>
        """.trimIndent())

        assertEquals(3, folders.size)
        assertEquals(3L, bookmarks.single().folderId)
    }
}
