package app.nova.tv.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecentPackageSelectionTest {
    @Test
    fun selectsMostRecentInstalledAndVisiblePackage() {
        val result = selectRecentPackage(
            recentPackages = listOf("gone.app", "hidden.app", "visible.app", "older.app"),
            installedPackages = setOf("hidden.app", "visible.app", "older.app"),
            hiddenPackages = setOf("hidden.app")
        )
        assertEquals("visible.app", result)
    }

    @Test
    fun returnsNullWhenNoRecentPackageIsUsable() {
        assertNull(
            selectRecentPackage(
                recentPackages = listOf("gone.app", "hidden.app"),
                installedPackages = setOf("hidden.app"),
                hiddenPackages = setOf("hidden.app")
            )
        )
    }

    @Test
    fun ignoresBlankPackageNames() {
        assertEquals(
            "valid.app",
            selectRecentPackage(
                recentPackages = listOf("", "   ", "valid.app"),
                installedPackages = setOf("", "   ", "valid.app"),
                hiddenPackages = emptySet()
            )
        )
    }

    @Test
    fun preservesHistoryOrderInsteadOfAlphabeticalOrder() {
        assertEquals(
            "z.last",
            selectRecentPackage(
                recentPackages = listOf("z.last", "a.first"),
                installedPackages = setOf("a.first", "z.last"),
                hiddenPackages = emptySet()
            )
        )
    }
}
