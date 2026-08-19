package dev.heyshaquib.materialpipe.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        TopAppBar(
            title = {
                Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            }
        )
        
        SettingSectionHeader("Watch and search history")

        ListItem(
            headlineContent = { Text("Enable watch history") },
            supportingContent = { Text("Keep track of videos you watch") },
            leadingContent = { Icon(Icons.Default.History, null) },
            trailingContent = {
                Switch(
                    checked = prefs.watchHistoryEnabled,
                    onCheckedChange = { viewModel.toggleWatchHistory() },
                )
            },
        )

        ListItem(
            headlineContent = { Text("Enable search history") },
            supportingContent = { Text("Keep track of your search queries") },
            leadingContent = { Icon(Icons.Default.Search, null) },
            trailingContent = {
                Switch(
                    checked = prefs.searchHistoryEnabled,
                    onCheckedChange = { viewModel.toggleSearchHistory() },
                )
            },
        )
    }
}
