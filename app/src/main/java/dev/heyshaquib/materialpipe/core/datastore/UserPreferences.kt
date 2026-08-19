package dev.heyshaquib.materialpipe.core.datastore

import kotlinx.serialization.Serializable

/**
 * Represents all user preferences stored in Preferences DataStore.
 * This data class is the single source of truth for app settings.
 */
@Serializable
data class UserPreferences(
    // Appearance
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val gridColumns: Int = 1,

    // Player
    val defaultResolution: String = "720p",
    val defaultVideoQualityWifi: String = "720p",
    val defaultVideoQualityMobile: String = "360p",
    val defaultAudioQuality: String = "128kbps",
    val autoplayEnabled: Boolean = true,
    val autoPlayNext: Boolean = true,
    val captionsEnabled: Boolean = true,
    val rememberPlaybackPosition: Boolean = true,
    val seekDurationSeconds: Int = 10,
    val defaultPlaybackSpeed: Float = 1.0f,
    val backgroundPlaybackEnabled: Boolean = true,
    val maxCacheSizeMb: Int = 200,

    // SponsorBlock
    val sponsorBlockEnabled: Boolean = true,
    val sbCategorySponsor: SponsorBlockAction = SponsorBlockAction.AUTO_SKIP,
    val sbCategoryIntro: SponsorBlockAction = SponsorBlockAction.SHOW_BUTTON,
    val sbCategoryOutro: SponsorBlockAction = SponsorBlockAction.SHOW_BUTTON,
    val sbCategoryInteraction: SponsorBlockAction = SponsorBlockAction.SHOW_BUTTON,
    val sbCategorySelfPromo: SponsorBlockAction = SponsorBlockAction.SHOW_BUTTON,
    val sbCategoryMusicOfftopic: SponsorBlockAction = SponsorBlockAction.SHOW_BUTTON,
    val sbCategoryPreview: SponsorBlockAction = SponsorBlockAction.DISABLED,
    val sbCategoryFiller: SponsorBlockAction = SponsorBlockAction.DISABLED,
    val sbShowSkipToast: Boolean = true,
    val sbShowSegmentMarkers: Boolean = true,

    // Content
    val returnYouTubeDislikeEnabled: Boolean = true,
    val deArrowTitlesEnabled: Boolean = true,
    val deArrowThumbnailsEnabled: Boolean = true,
    val showAgeRestrictedContent: Boolean = false,
    val contentLanguage: String = "en",
    val contentCountry: String = "US",



    // History & Privacy
    val watchHistoryEnabled: Boolean = true,
    val searchHistoryEnabled: Boolean = true,

    // Notification
    val notificationAction1: String = "play_pause",
    val notificationAction2: String = "next",
    val notificationAction3: String = "previous",
    val externalDownloaderPackage: String = "",
    val customExternalDownloaderPackage: String = "",
    val customExternalDownloaderTitle: String = "Custom",
    val customDownloaders: Set<String> = emptySet(),
    val disabledDownloaders: Set<String> = emptySet(),
    
    // Onboarding
    val hasSeenOnboarding: Boolean = false,
)

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

@Serializable
enum class SponsorBlockAction {
    AUTO_SKIP,
    SHOW_BUTTON,
    DISABLED
}
