package dev.heyshaquib.materialpipe.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun `default preferences have correct values`() {
        val defaults = UserPreferences()

        assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
        assertTrue(defaults.dynamicColorEnabled)
        assertEquals(1, defaults.gridColumns)
        assertEquals("720p", defaults.defaultResolution)
        assertTrue(defaults.autoplayEnabled)
        assertTrue(defaults.captionsEnabled)
        assertTrue(defaults.rememberPlaybackPosition)
        assertEquals(10, defaults.seekDurationSeconds)
        assertEquals(1.0f, defaults.defaultPlaybackSpeed)
        assertTrue(defaults.backgroundPlaybackEnabled)
    }

    @Test
    fun `default SponsorBlock settings are correct`() {
        val defaults = UserPreferences()

        assertTrue(defaults.sponsorBlockEnabled)
        assertEquals(SponsorBlockAction.AUTO_SKIP, defaults.sbCategorySponsor)
        assertEquals(SponsorBlockAction.SHOW_BUTTON, defaults.sbCategoryIntro)
        assertEquals(SponsorBlockAction.SHOW_BUTTON, defaults.sbCategoryOutro)
        assertEquals(SponsorBlockAction.SHOW_BUTTON, defaults.sbCategoryInteraction)
        assertEquals(SponsorBlockAction.SHOW_BUTTON, defaults.sbCategorySelfPromo)
        assertEquals(SponsorBlockAction.SHOW_BUTTON, defaults.sbCategoryMusicOfftopic)
        assertEquals(SponsorBlockAction.DISABLED, defaults.sbCategoryPreview)
        assertEquals(SponsorBlockAction.DISABLED, defaults.sbCategoryFiller)
        assertTrue(defaults.sbShowSkipToast)
        assertTrue(defaults.sbShowSegmentMarkers)
    }

    @Test
    fun `default content settings are correct`() {
        val defaults = UserPreferences()

        assertTrue(defaults.returnYouTubeDislikeEnabled)
        assertTrue(defaults.deArrowTitlesEnabled)
        assertTrue(defaults.deArrowThumbnailsEnabled)
        assertFalse(defaults.showAgeRestrictedContent)
        assertEquals("en", defaults.contentLanguage)
        assertEquals("US", defaults.contentCountry)
    }

    @Test
    fun `default external download settings are correct`() {
        val defaults = UserPreferences()

        assertEquals("", defaults.externalDownloaderPackage)
        assertEquals("", defaults.customExternalDownloaderPackage)
        assertEquals("Custom", defaults.customExternalDownloaderTitle)
        assertTrue(defaults.customDownloaders.isEmpty())
        assertTrue(defaults.disabledDownloaders.isEmpty())
    }

    @Test
    fun `default history settings are correct`() {
        val defaults = UserPreferences()

        assertTrue(defaults.watchHistoryEnabled)
        assertTrue(defaults.searchHistoryEnabled)
    }

    @Test
    fun `ThemeMode has all expected values`() {
        val modes = ThemeMode.entries
        assertEquals(4, modes.size)
        assertTrue(modes.contains(ThemeMode.SYSTEM))
        assertTrue(modes.contains(ThemeMode.LIGHT))
        assertTrue(modes.contains(ThemeMode.DARK))
        assertTrue(modes.contains(ThemeMode.AMOLED))
    }

    @Test
    fun `SponsorBlockAction has all expected values`() {
        val actions = SponsorBlockAction.entries
        assertEquals(3, actions.size)
        assertTrue(actions.contains(SponsorBlockAction.AUTO_SKIP))
        assertTrue(actions.contains(SponsorBlockAction.SHOW_BUTTON))
        assertTrue(actions.contains(SponsorBlockAction.DISABLED))
    }

    @Test
    fun `preferences copy works correctly`() {
        val original = UserPreferences()
        val modified = original.copy(themeMode = ThemeMode.DARK, dynamicColorEnabled = false)

        assertEquals(ThemeMode.DARK, modified.themeMode)
        assertFalse(modified.dynamicColorEnabled)
        // Other values should remain unchanged
        assertEquals(original.gridColumns, modified.gridColumns)
        assertEquals(original.sponsorBlockEnabled, modified.sponsorBlockEnabled)
    }
}
