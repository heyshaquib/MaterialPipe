package dev.heyshaquib.materialpipe.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes for the app.
 */
sealed interface Route {
    @Serializable data object Onboarding : Route
    @Serializable data object Home : Route
    @Serializable data object Search : Route
    @Serializable data object Library : Route
    @Serializable data object Settings : Route
    @Serializable data class VideoPlayer(val videoUrl: String) : Route
    @Serializable data class Channel(val channelUrl: String) : Route
    @Serializable data class Playlist(val playlistUrl: String) : Route
    @Serializable data object SettingsGeneral : Route
    @Serializable data object SettingsAppearance : Route
    @Serializable data object SettingsIntegration : Route
    @Serializable data object SettingsPlayer : Route
    @Serializable data object SettingsAudioVideo : Route
    @Serializable data object SettingsHistory : Route
    @Serializable data object About : Route
}
