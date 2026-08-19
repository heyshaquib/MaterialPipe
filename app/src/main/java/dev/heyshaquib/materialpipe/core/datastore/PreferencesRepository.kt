package dev.heyshaquib.materialpipe.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")

        val DEFAULT_RESOLUTION = stringPreferencesKey("default_resolution")
        val DEFAULT_VIDEO_QUALITY_WIFI = stringPreferencesKey("default_video_quality_wifi")
        val DEFAULT_VIDEO_QUALITY_MOBILE = stringPreferencesKey("default_video_quality_mobile")
        val DEFAULT_AUDIO_QUALITY = stringPreferencesKey("default_audio_quality")
        val AUTOPLAY_ENABLED = booleanPreferencesKey("autoplay_enabled")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val CAPTIONS_ENABLED = booleanPreferencesKey("captions_enabled")
        val REMEMBER_PLAYBACK_POSITION = booleanPreferencesKey("remember_playback_position")
        val SEEK_DURATION = intPreferencesKey("seek_duration")
        val DEFAULT_PLAYBACK_SPEED = floatPreferencesKey("default_playback_speed")
        val BACKGROUND_PLAYBACK = booleanPreferencesKey("background_playback")
        val MAX_CACHE_SIZE_MB = intPreferencesKey("max_cache_size_mb")

        val SPONSORBLOCK_ENABLED = booleanPreferencesKey("sponsorblock_enabled")
        val SB_SPONSOR = stringPreferencesKey("sb_sponsor")
        val SB_INTRO = stringPreferencesKey("sb_intro")
        val SB_OUTRO = stringPreferencesKey("sb_outro")
        val SB_INTERACTION = stringPreferencesKey("sb_interaction")
        val SB_SELFPROMO = stringPreferencesKey("sb_selfpromo")
        val SB_MUSIC_OFFTOPIC = stringPreferencesKey("sb_music_offtopic")
        val SB_PREVIEW = stringPreferencesKey("sb_preview")
        val SB_FILLER = stringPreferencesKey("sb_filler")
        val SB_SHOW_SKIP_TOAST = booleanPreferencesKey("sb_show_skip_toast")
        val SB_SHOW_SEGMENT_MARKERS = booleanPreferencesKey("sb_show_segment_markers")

        val RYD_ENABLED = booleanPreferencesKey("ryd_enabled")
        val DEARROW_TITLES = booleanPreferencesKey("dearrow_titles")
        val DEARROW_THUMBNAILS = booleanPreferencesKey("dearrow_thumbnails")
        val SHOW_AGE_RESTRICTED = booleanPreferencesKey("show_age_restricted")
        val CONTENT_LANGUAGE = stringPreferencesKey("content_language")
        val CONTENT_COUNTRY = stringPreferencesKey("content_country")

        val WATCH_HISTORY_ENABLED = booleanPreferencesKey("watch_history_enabled")
        val SEARCH_HISTORY_ENABLED = booleanPreferencesKey("search_history_enabled")

        val NOTIFICATION_ACTION_1 = stringPreferencesKey("notification_action_1")
        val NOTIFICATION_ACTION_2 = stringPreferencesKey("notification_action_2")
        val NOTIFICATION_ACTION_3 = stringPreferencesKey("notification_action_3")
        val EXTERNAL_DOWNLOADER = stringPreferencesKey("external_downloader")
        val CUSTOM_EXTERNAL_DOWNLOADER_PACKAGE = stringPreferencesKey("custom_external_downloader_package")
        val CUSTOM_EXTERNAL_DOWNLOADER_TITLE = stringPreferencesKey("custom_external_downloader_title")
        val CUSTOM_DOWNLOADERS = stringSetPreferencesKey("custom_downloaders")
        val DISABLED_DOWNLOADERS = stringSetPreferencesKey("disabled_downloaders")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val userPreferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { ThemeMode.valueOf(it) } ?: ThemeMode.SYSTEM,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: true,
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 1,
            defaultResolution = prefs[Keys.DEFAULT_RESOLUTION] ?: "720p",
            defaultVideoQualityWifi = prefs[Keys.DEFAULT_VIDEO_QUALITY_WIFI] ?: "720p",
            defaultVideoQualityMobile = prefs[Keys.DEFAULT_VIDEO_QUALITY_MOBILE] ?: "360p",
            defaultAudioQuality = prefs[Keys.DEFAULT_AUDIO_QUALITY] ?: "128kbps",
            autoplayEnabled = prefs[Keys.AUTOPLAY_ENABLED] ?: true,
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            captionsEnabled = prefs[Keys.CAPTIONS_ENABLED] ?: true,
            rememberPlaybackPosition = prefs[Keys.REMEMBER_PLAYBACK_POSITION] ?: true,
            seekDurationSeconds = prefs[Keys.SEEK_DURATION] ?: 10,
            defaultPlaybackSpeed = prefs[Keys.DEFAULT_PLAYBACK_SPEED] ?: 1.0f,
            backgroundPlaybackEnabled = prefs[Keys.BACKGROUND_PLAYBACK] ?: true,
            maxCacheSizeMb = prefs[Keys.MAX_CACHE_SIZE_MB] ?: 200,
            sponsorBlockEnabled = prefs[Keys.SPONSORBLOCK_ENABLED] ?: true,
            sbCategorySponsor = prefs[Keys.SB_SPONSOR]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.AUTO_SKIP,
            sbCategoryIntro = prefs[Keys.SB_INTRO]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.SHOW_BUTTON,
            sbCategoryOutro = prefs[Keys.SB_OUTRO]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.SHOW_BUTTON,
            sbCategoryInteraction = prefs[Keys.SB_INTERACTION]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.SHOW_BUTTON,
            sbCategorySelfPromo = prefs[Keys.SB_SELFPROMO]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.SHOW_BUTTON,
            sbCategoryMusicOfftopic = prefs[Keys.SB_MUSIC_OFFTOPIC]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.SHOW_BUTTON,
            sbCategoryPreview = prefs[Keys.SB_PREVIEW]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.DISABLED,
            sbCategoryFiller = prefs[Keys.SB_FILLER]?.let { SponsorBlockAction.valueOf(it) }
                ?: SponsorBlockAction.DISABLED,
            sbShowSkipToast = prefs[Keys.SB_SHOW_SKIP_TOAST] ?: true,
            sbShowSegmentMarkers = prefs[Keys.SB_SHOW_SEGMENT_MARKERS] ?: true,
            returnYouTubeDislikeEnabled = prefs[Keys.RYD_ENABLED] ?: true,
            deArrowTitlesEnabled = prefs[Keys.DEARROW_TITLES] ?: true,
            deArrowThumbnailsEnabled = prefs[Keys.DEARROW_THUMBNAILS] ?: true,
            showAgeRestrictedContent = prefs[Keys.SHOW_AGE_RESTRICTED] ?: false,
            contentLanguage = prefs[Keys.CONTENT_LANGUAGE] ?: "en",
            contentCountry = prefs[Keys.CONTENT_COUNTRY] ?: "US",

            watchHistoryEnabled = prefs[Keys.WATCH_HISTORY_ENABLED] ?: true,
            searchHistoryEnabled = prefs[Keys.SEARCH_HISTORY_ENABLED] ?: true,
            notificationAction1 = prefs[Keys.NOTIFICATION_ACTION_1] ?: "play_pause",
            notificationAction2 = prefs[Keys.NOTIFICATION_ACTION_2] ?: "next",
            notificationAction3 = prefs[Keys.NOTIFICATION_ACTION_3] ?: "previous",
            externalDownloaderPackage = prefs[Keys.EXTERNAL_DOWNLOADER] ?: "",
            customExternalDownloaderPackage = prefs[Keys.CUSTOM_EXTERNAL_DOWNLOADER_PACKAGE] ?: "",
            customExternalDownloaderTitle = prefs[Keys.CUSTOM_EXTERNAL_DOWNLOADER_TITLE] ?: "Custom",
            customDownloaders = prefs[Keys.CUSTOM_DOWNLOADERS] ?: emptySet(),
            disabledDownloaders = prefs[Keys.DISABLED_DOWNLOADERS] ?: emptySet(),
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
        )
    }

    // --- Setters (used by ViewModels) ---

    suspend fun setThemeMode(mode: ThemeMode) { dataStore.edit { it[Keys.THEME_MODE] = mode.name } }
    suspend fun setDynamicColor(enabled: Boolean) { dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled } }
    suspend fun setDefaultResolution(resolution: String) { dataStore.edit { it[Keys.DEFAULT_RESOLUTION] = resolution } }
    suspend fun setAutoplay(enabled: Boolean) { dataStore.edit { it[Keys.AUTOPLAY_ENABLED] = enabled } }
    suspend fun setCaptions(enabled: Boolean) { dataStore.edit { it[Keys.CAPTIONS_ENABLED] = enabled } }
    suspend fun setSponsorBlockEnabled(enabled: Boolean) { dataStore.edit { it[Keys.SPONSORBLOCK_ENABLED] = enabled } }
    suspend fun setReturnYouTubeDislikeEnabled(enabled: Boolean) { dataStore.edit { it[Keys.RYD_ENABLED] = enabled } }
    suspend fun setDeArrowTitlesEnabled(enabled: Boolean) { dataStore.edit { it[Keys.DEARROW_TITLES] = enabled } }
    suspend fun setDeArrowThumbnailsEnabled(enabled: Boolean) { dataStore.edit { it[Keys.DEARROW_THUMBNAILS] = enabled } }
    suspend fun setContentLanguage(language: String) { dataStore.edit { it[Keys.CONTENT_LANGUAGE] = language } }
    suspend fun setMaxCacheSizeMb(sizeMb: Int) { dataStore.edit { it[Keys.MAX_CACHE_SIZE_MB] = sizeMb } }
    suspend fun setContentCountry(country: String) { dataStore.edit { it[Keys.CONTENT_COUNTRY] = country } }

    suspend fun setWatchHistoryEnabled(enabled: Boolean) { dataStore.edit { it[Keys.WATCH_HISTORY_ENABLED] = enabled } }
    suspend fun setSearchHistoryEnabled(enabled: Boolean) { dataStore.edit { it[Keys.SEARCH_HISTORY_ENABLED] = enabled } }
    suspend fun setExternalDownloader(packageName: String) { dataStore.edit { it[Keys.EXTERNAL_DOWNLOADER] = packageName } }
    suspend fun setCustomExternalDownloaderPackage(packageName: String) { dataStore.edit { it[Keys.CUSTOM_EXTERNAL_DOWNLOADER_PACKAGE] = packageName } }
    suspend fun setCustomExternalDownloaderTitle(title: String) { dataStore.edit { it[Keys.CUSTOM_EXTERNAL_DOWNLOADER_TITLE] = title } }
    suspend fun setCustomDownloaders(downloaders: Set<String>) { dataStore.edit { it[Keys.CUSTOM_DOWNLOADERS] = downloaders } }
    suspend fun setDisabledDownloaders(downloaders: Set<String>) { dataStore.edit { it[Keys.DISABLED_DOWNLOADERS] = downloaders } }
    suspend fun setHasSeenOnboarding(hasSeen: Boolean) { dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = hasSeen } }
    // SponsorBlock category setters
    suspend fun setSbCategorySponsor(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_SPONSOR] = action.name } }
    suspend fun setSbCategoryIntro(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_INTRO] = action.name } }
    suspend fun setSbCategoryOutro(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_OUTRO] = action.name } }
    suspend fun setSbCategoryInteraction(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_INTERACTION] = action.name } }
    suspend fun setSbCategorySelfPromo(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_SELFPROMO] = action.name } }
    suspend fun setSbCategoryMusicOfftopic(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_MUSIC_OFFTOPIC] = action.name } }
    suspend fun setSbCategoryPreview(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_PREVIEW] = action.name } }
    suspend fun setSbCategoryFiller(action: SponsorBlockAction) { dataStore.edit { it[Keys.SB_FILLER] = action.name } }
    suspend fun setSbShowSkipToast(enabled: Boolean) { dataStore.edit { it[Keys.SB_SHOW_SKIP_TOAST] = enabled } }
    suspend fun setSbShowSegmentMarkers(enabled: Boolean) { dataStore.edit { it[Keys.SB_SHOW_SEGMENT_MARKERS] = enabled } }

    // Legacy update* aliases for backward compatibility
    suspend fun updateThemeMode(mode: ThemeMode) = setThemeMode(mode)
    suspend fun updateDynamicColor(enabled: Boolean) = setDynamicColor(enabled)
    suspend fun updateGridColumns(columns: Int) { dataStore.edit { it[Keys.GRID_COLUMNS] = columns } }
    suspend fun updateDefaultVideoQualityWifi(quality: String) { dataStore.edit { it[Keys.DEFAULT_VIDEO_QUALITY_WIFI] = quality } }
    suspend fun updateDefaultVideoQualityMobile(quality: String) { dataStore.edit { it[Keys.DEFAULT_VIDEO_QUALITY_MOBILE] = quality } }
    suspend fun updateSponsorBlockEnabled(enabled: Boolean) = setSponsorBlockEnabled(enabled)
    suspend fun updateRydEnabled(enabled: Boolean) = setReturnYouTubeDislikeEnabled(enabled)
    suspend fun updateDeArrowTitles(enabled: Boolean) = setDeArrowTitlesEnabled(enabled)
    suspend fun updateDeArrowThumbnails(enabled: Boolean) = setDeArrowThumbnailsEnabled(enabled)
}
