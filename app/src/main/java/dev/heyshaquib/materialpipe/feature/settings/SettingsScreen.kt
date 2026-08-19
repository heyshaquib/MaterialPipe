package dev.heyshaquib.materialpipe.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToGeneral: () -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToIntegration: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToAudioVideo: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAbout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        TopAppBar(
            title = {
                Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            }
        )

        ListItem(
            headlineContent = { Text("General") },
            supportingContent = { Text("General app settings") },
            leadingContent = { Icon(Icons.Default.Settings, null) },
            modifier = Modifier.clickable(onClick = onNavigateToGeneral),
        )

        ListItem(
            headlineContent = { Text("Appearance") },
            supportingContent = { Text("Adjust the app to your liking") },
            leadingContent = { Icon(Icons.Default.Palette, null) },
            modifier = Modifier.clickable(onClick = onNavigateToAppearance),
        )

        ListItem(
            headlineContent = { Text("Integration") },
            supportingContent = { Text("SponsorBlock, DeArrow, RYD") },
            leadingContent = { Icon(Icons.Default.Shield, null) },
            modifier = Modifier.clickable(onClick = onNavigateToIntegration),
        )

        ListItem(
            headlineContent = { Text("Player") },
            supportingContent = { Text("Defaults and behavior") },
            leadingContent = { Icon(Icons.Default.PlayCircle, null) },
            modifier = Modifier.clickable(onClick = onNavigateToPlayer),
        )

        ListItem(
            headlineContent = { Text("Audio and video") },
            supportingContent = { Text("Quality and format") },
            leadingContent = { Icon(Icons.Default.Movie, null) },
            modifier = Modifier.clickable(onClick = onNavigateToAudioVideo),
        )

        ListItem(
            headlineContent = { Text("History") },
            supportingContent = { Text("Watch and search history") },
            leadingContent = { Icon(Icons.Default.History, null) },
            modifier = Modifier.clickable(onClick = onNavigateToHistory),
        )

        ListItem(
            headlineContent = { Text("About") },
            supportingContent = { Text("Info and licenses") },
            leadingContent = { Icon(Icons.Default.Info, null) },
            modifier = Modifier.clickable(onClick = onNavigateToAbout),
        )
    }
}
