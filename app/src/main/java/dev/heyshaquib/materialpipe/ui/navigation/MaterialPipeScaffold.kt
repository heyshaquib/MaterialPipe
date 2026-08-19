package dev.heyshaquib.materialpipe.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.heyshaquib.materialpipe.feature.player.MiniPlayerBar

data class NavigationItem(
    val route: Route,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val navigationItems = listOf(
    NavigationItem(Route.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavigationItem(Route.Search, "Search", Icons.Filled.Search, Icons.Outlined.Search),
    NavigationItem(Route.Library, "Library", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
)

@Composable
fun MaterialPipeScaffold(
    navController: androidx.navigation.NavHostController,
    currentVideoUrl: String?,
    currentVideoTitle: String?,
    currentVideoChannel: String?,
    currentVideoThumbnail: String?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onMiniPlayerClick: () -> Unit,
    onMiniPlayerClose: () -> Unit,
    onVideoClick: (String, dev.heyshaquib.materialpipe.feature.player.PlaylistContext?) -> Unit,
    startDestination: Any = Route.Home,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    // Determine if we should show the bottom bar (hide on detail screens)
    val showBottomBar = navigationItems.any { item ->
        navBackStackEntry?.destination?.hasRoute(item.route::class) == true
    }

    val isSettingsRoute = navBackStackEntry?.destination?.hasRoute(Route.Settings::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsGeneral::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsAppearance::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsIntegration::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsPlayer::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsAudioVideo::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.SettingsHistory::class) == true ||
                          navBackStackEntry?.destination?.hasRoute(Route.About::class) == true

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                NavigationBar {
                    navigationItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hasRoute(item.route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (currentVideoUrl != null && !isSettingsRoute) 64.dp else 0.dp)
            ) {
                MaterialPipeNavGraph(
                    navController = navController,
                    startDestination = startDestination,
                    onVideoClick = onVideoClick,
                )
            }

            // Mini player bar at the bottom
            if (currentVideoUrl != null && !isSettingsRoute) {
                MiniPlayerBar(
                    title = currentVideoTitle ?: "",
                    channelName = currentVideoChannel ?: "",
                    thumbnailUrl = currentVideoThumbnail,
                    isPlaying = isPlaying,
                    onPlayPause = onPlayPause,
                    onClick = onMiniPlayerClick,
                    onClose = onMiniPlayerClose,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
