package com.materialpipe.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.materialpipe.app.feature.channel.ChannelScreen
import com.materialpipe.app.feature.home.HomeScreen
import com.materialpipe.app.feature.library.LibraryScreen
import com.materialpipe.app.feature.playlist.PlaylistScreen
import com.materialpipe.app.feature.search.SearchScreen
import com.materialpipe.app.feature.settings.AboutScreen
import com.materialpipe.app.feature.settings.AppearanceSettingsScreen
import com.materialpipe.app.feature.settings.AudioVideoSettingsScreen
import com.materialpipe.app.feature.settings.GeneralSettingsScreen
import com.materialpipe.app.feature.settings.HistorySettingsScreen
import com.materialpipe.app.feature.settings.IntegrationSettingsScreen
import com.materialpipe.app.feature.settings.PlayerSettingsScreen
import com.materialpipe.app.feature.settings.SettingsScreen

@Composable
fun MaterialPipeNavGraph(
    navController: NavHostController,
    startDestination: Any = Route.Home,
    onVideoClick: (String, com.materialpipe.app.feature.player.PlaylistContext?) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(300)
            )
        },
        exitTransition = {
            fadeOut(tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(tween(300)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(300)
            )
        },
        popExitTransition = {
            fadeOut(tween(300)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(300)
            )
        },
    ) {
        composable<Route.Onboarding> {
            com.materialpipe.app.feature.onboarding.OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Onboarding) { inclusive = true }
                    }
                }
            )
        }

        composable<Route.Home> {
            HomeScreen(
                onVideoClick = { onVideoClick(it, null) },
                onChannelClick = { navController.navigate(Route.Channel(it)) },
                onSettingsClick = { navController.navigate(Route.Settings) },
            )
        }

        composable<Route.Search> {
            SearchScreen(
                onVideoClick = { onVideoClick(it, null) },
                onChannelClick = { navController.navigate(Route.Channel(it)) },
                onPlaylistClick = { navController.navigate(Route.Playlist(it)) },
            )
        }

        composable<Route.Library> {
            LibraryScreen(
                onVideoClick = { onVideoClick(it, null) },
                onChannelClick = { navController.navigate(Route.Channel(it)) },
                onPlaylistClick = { navController.navigate(Route.Playlist(it)) },
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGeneral = { navController.navigate(Route.SettingsGeneral) },
                onNavigateToAppearance = { navController.navigate(Route.SettingsAppearance) },
                onNavigateToIntegration = { navController.navigate(Route.SettingsIntegration) },
                onNavigateToPlayer = { navController.navigate(Route.SettingsPlayer) },
                onNavigateToAudioVideo = { navController.navigate(Route.SettingsAudioVideo) },
                onNavigateToHistory = { navController.navigate(Route.SettingsHistory) },
                onNavigateToAbout = { navController.navigate(Route.About) },
            )
        }

        composable<Route.Channel> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Channel>()
            ChannelScreen(
                channelUrl = route.channelUrl,
                onVideoClick = { onVideoClick(it, null) },
                onPlaylistClick = { navController.navigate(Route.Playlist(it)) },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Route.Playlist> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Playlist>()
            PlaylistScreen(
                playlistUrl = route.playlistUrl,
                onVideoClick = onVideoClick,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Route.SettingsGeneral> {
            GeneralSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.SettingsAppearance> {
            AppearanceSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.SettingsIntegration> {
            IntegrationSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.SettingsPlayer> {
            PlayerSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.SettingsAudioVideo> {
            AudioVideoSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.SettingsHistory> {
            HistorySettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        composable<Route.About> {
            AboutScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
