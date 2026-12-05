package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileBackupTest {

    @Test
    fun `serialize and deserialize backup preserves profile and settings`() {
        val profile = UserProfile(
            displayName = "Jeysi",
            favoriteTeamId = "13",
            favoriteTeamName = "Los Angeles Lakers",
            favoriteTeamAbbr = "LAL",
            favoriteTeamLogo = "https://example.com/lal.png"
        )
        val settings = AppSettings(
            theme = ThemePreference.DARK,
            refreshInterval = RefreshInterval.FIFTEEN_SEC,
            defaultStartTab = StartTabOption.STANDINGS
        )

        val json = serializeProfileBackup(profile, settings, exportedAtMillis = 123456L)
        val restored = deserializeProfileBackup(json).getOrThrow()

        assertEquals(profile, restored.profile)
        assertEquals(settings, restored.settings)
        assertEquals(123456L, restored.exportedAtMillis)
        assertEquals(RefreshInterval.FIVE_SEC, AppSettings().refreshInterval)
    }

    @Test
    fun `deserialize rejects invalid or empty backup`() {
        assertTrue(deserializeProfileBackup("{not valid json").isFailure)
        assertTrue(deserializeProfileBackup("{\"profile\":{\"displayName\":\"   \"}}").isFailure)
    }
}
