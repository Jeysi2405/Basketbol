package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdaterTest {

    @Test
    fun `isNewerVersion returns true for higher patch minor or major`() {
        assertTrue(isNewerVersion("v1.0.1", "1.0"))
        assertTrue(isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(isNewerVersion("v2.0", "1.9.9"))
    }

    @Test
    fun `isNewerVersion returns false for same or older version`() {
        assertFalse(isNewerVersion("v1.0", "1.0"))
        assertFalse(isNewerVersion("1.0.0", "1.0"))
        assertFalse(isNewerVersion("v0.9.5", "1.0"))
        assertFalse(isNewerVersion("1.2.0-rc1", "1.2.0"))
    }

    @Test
    fun `extractTagFromReleaseUrl extracts tag cleanly`() {
        assertEquals(
            "v1.3",
            extractTagFromReleaseUrl("https://github.com/Jeysi2405/Basketbol/releases/tag/v1.3")
        )
        assertEquals(
            "v1.3",
            extractTagFromReleaseUrl("https://github.com/Jeysi2405/Basketbol/releases/tag/v1.3?foo=bar")
        )
        assertNull(extractTagFromReleaseUrl("https://github.com/Jeysi2405/Basketbol/releases"))
    }

    @Test
    fun `extractApkPathFromExpandedAssets finds apk download href`() {
        val html = """
            <li><a href="/Jeysi2405/Basketbol/releases/download/v1.3/Basketbol-v1.3.apk">Basketbol-v1.3.apk</a></li>
        """.trimIndent()
        assertEquals(
            "/Jeysi2405/Basketbol/releases/download/v1.3/Basketbol-v1.3.apk",
            extractApkPathFromExpandedAssets(html)
        )
        assertNull(extractApkPathFromExpandedAssets("<div>no apk here</div>"))
    }

    @Test
    fun `extractReleaseNotesFromHtml formats list items and unescapes entities`() {
        val html = """
            <div class="markdown-body my-3"><ul>
            <li>Fixed GitHub 403 &amp; rate limit</li>
            <li>Live -&gt; Upcoming</li>
            </ul></div>
        """.trimIndent()
        assertEquals(
            "• Fixed GitHub 403 & rate limit\n• Live -> Upcoming",
            extractReleaseNotesFromHtml(html)
        )
        assertEquals("", extractReleaseNotesFromHtml("<div>no notes</div>"))
    }

    @Test
    fun `shouldNotifyUpdate deduplicates per version and respects enabled flag`() {
        assertTrue(shouldNotifyUpdate(enabled = true, remoteVersion = "2.1", lastNotifiedVersion = null))
        assertTrue(shouldNotifyUpdate(enabled = true, remoteVersion = "2.1", lastNotifiedVersion = "2.0"))
        assertFalse(shouldNotifyUpdate(enabled = true, remoteVersion = "2.1", lastNotifiedVersion = "2.1"))
        assertFalse(shouldNotifyUpdate(enabled = true, remoteVersion = "v2.1", lastNotifiedVersion = "2.1"))
        assertFalse(shouldNotifyUpdate(enabled = false, remoteVersion = "2.1", lastNotifiedVersion = null))
        assertFalse(shouldNotifyUpdate(enabled = true, remoteVersion = "  ", lastNotifiedVersion = null))
    }
}
