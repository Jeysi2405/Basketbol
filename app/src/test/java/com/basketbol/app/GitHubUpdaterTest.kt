package com.basketbol.app

import org.junit.Assert.assertFalse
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
}
