package dev.heyshaquib.materialpipe.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsState()
    var showCacheSizeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        TopAppBar(
            title = {
                Text("Player", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            }
        )
        
        SettingSectionHeader("Defaults and behavior")

        ListItem(
            headlineContent = { Text("Autoplay next video") },
            supportingContent = { Text("Play next video automatically") },
            leadingContent = { Icon(Icons.Default.PlayCircle, null) },
            trailingContent = {
                Switch(
                    checked = prefs.autoplayEnabled,
                    onCheckedChange = { viewModel.toggleAutoplay() },
                )
            },
        )

        ListItem(
            headlineContent = { Text("Video Cache Size") },
            supportingContent = { Text("${prefs.maxCacheSizeMb} MB") },
            leadingContent = { Icon(Icons.Default.Cached, null) },
            modifier = Modifier.clickable { showCacheSizeDialog = true },
        )

        ListItem(
            headlineContent = { Text("Captions") },
            supportingContent = { Text(if (prefs.captionsEnabled) "Shown when available" else "Disabled") },
            leadingContent = { Icon(Icons.Default.Subtitles, null) },
            trailingContent = {
                Switch(
                    checked = prefs.captionsEnabled,
                    onCheckedChange = { viewModel.toggleCaptions() },
                )
            },
        )
    }

    if (showCacheSizeDialog) {
        val cacheSizes = listOf(100, 200, 500, 1024, 2048)
        Dialog(onDismissRequest = { showCacheSizeDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp)) {
                    Text(
                        text = "Video Cache Size",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    cacheSizes.forEach { size ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setMaxCacheSizeMb(size)
                                    showCacheSizeDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.maxCacheSizeMb == size, onClick = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            val label = if (size == 200) "$size MB (Default)" else "$size MB"
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
