package dev.heyshaquib.materialpipe

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.core.datastore.ThemeMode
import dev.heyshaquib.materialpipe.core.theme.MaterialPipeTheme
import dev.heyshaquib.materialpipe.feature.player.PlayerScreen
import dev.heyshaquib.materialpipe.feature.player.PlayerViewModel
import dev.heyshaquib.materialpipe.ui.navigation.MaterialPipeScaffold
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.CompositionLocalProvider
import dagger.hilt.android.AndroidEntryPoint
import dev.heyshaquib.materialpipe.core.repository.DeArrowManager
import dev.heyshaquib.materialpipe.ui.components.LocalDeArrowManager
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val playerViewModel: PlayerViewModel by viewModels()

    @Inject
    lateinit var deArrowManager: DeArrowManager

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        splashScreen.setKeepOnScreenCondition {
            !playerViewModel.isPreferencesLoaded.value
        }
        
        enableEdgeToEdge()

        setContent {
            val isLoaded by playerViewModel.isPreferencesLoaded.collectAsState()
            if (!isLoaded) return@setContent
            
            val activity = this@MainActivity
            val playerState by playerViewModel.uiState.collectAsState()
            val preferences by playerViewModel.preferences.collectAsState()

            var showFullPlayer by remember { mutableStateOf(false) }
            val navController = androidx.navigation.compose.rememberNavController()
            val startDestination = if (preferences.hasSeenOnboarding) dev.heyshaquib.materialpipe.ui.navigation.Route.Home else dev.heyshaquib.materialpipe.ui.navigation.Route.Onboarding

            MaterialPipeTheme(
                themeMode = preferences.themeMode,
                dynamicColor = preferences.dynamicColorEnabled,
            ) {
                CompositionLocalProvider(
                    LocalDeArrowManager provides deArrowManager
                ) {
                    if (showFullPlayer) {
                        BackHandler {
                            showFullPlayer = false
                        }
                        PlayerScreen(
                            viewModel = playerViewModel,
                            onNavigateBack = { showFullPlayer = false },
                            onChannelClick = { channelUrl ->
                                showFullPlayer = false
                                navController.navigate(dev.heyshaquib.materialpipe.ui.navigation.Route.Channel(channelUrl))
                            },
                        )
                    } else {
                        MaterialPipeScaffold(
                            navController = navController,
                            currentVideoUrl = playerState.currentVideoUrl,
                            currentVideoTitle = playerState.title,
                            currentVideoChannel = playerState.channelName,
                            currentVideoThumbnail = playerState.thumbnailUrl,
                            isPlaying = playerState.isPlaying,
                            onPlayPause = { playerViewModel.togglePlayPause() },
                            onMiniPlayerClick = { showFullPlayer = true },
                            onMiniPlayerClose = { playerViewModel.stop() },
                            onVideoClick = { url, context ->
                                playerViewModel.setPlaylistContext(context)
                                playerViewModel.loadVideo(url)
                                showFullPlayer = true
                            },
                            startDestination = startDestination,
                        )
                    }
                }
            }
        }
    }
}
