package dev.heyshaquib.materialpipe.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel
import dev.heyshaquib.materialpipe.core.datastore.SponsorBlockAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrationSettingsScreen(
    onNavigateBack: () -> Unit,
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    sbViewModel: SponsorBlockSettingsViewModel = hiltViewModel(),
) {
    val prefs by settingsViewModel.preferences.collectAsState()
    var showCategoryDialogFor by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        TopAppBar(
            title = {
                Text("Integration", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
        )
        
        SettingSectionHeader("SponsorBlock")

        ListItem(
            headlineContent = { Text("Enable SponsorBlock") },
            supportingContent = { Text("Auto-skip sponsored segments") },
            leadingContent = { Icon(Icons.Default.Shield, null) },
            trailingContent = {
                Switch(
                    checked = prefs.sponsorBlockEnabled,
                    onCheckedChange = { sbViewModel.toggleEnabled() },
                )
            },
        )

        if (prefs.sponsorBlockEnabled) {
            ListItem(
                headlineContent = { Text("Show skip count toast") },
                supportingContent = { Text("Notify on auto-skip") },
                leadingContent = { Icon(Icons.AutoMirrored.Filled.Message, null) },
                trailingContent = {
                    Switch(
                        checked = prefs.sbShowSkipToast,
                        onCheckedChange = { sbViewModel.toggleSkipToast() },
                    )
                },
            )

            ListItem(
                headlineContent = { Text("Show segment markers") },
                supportingContent = { Text("Colored bars on the seek bar") },
                leadingContent = { Icon(Icons.Default.LinearScale, null) },
                trailingContent = {
                    Switch(
                        checked = prefs.sbShowSegmentMarkers,
                        onCheckedChange = { sbViewModel.toggleSegmentMarkers() },
                    )
                },
            )



            SponsorBlockCategoryItem("Sponsor", "Paid promotions", Icons.Default.AttachMoney, prefs.sbCategorySponsor) {
                showCategoryDialogFor = "Sponsor"
            }
            SponsorBlockCategoryItem("Intro", "Opening animation/intro", Icons.Default.PlayArrow, prefs.sbCategoryIntro) {
                showCategoryDialogFor = "Intro"
            }
            SponsorBlockCategoryItem("Outro", "End credits/outros", Icons.Default.SkipNext, prefs.sbCategoryOutro) {
                showCategoryDialogFor = "Outro"
            }
            SponsorBlockCategoryItem("Interaction", "Engagement reminders", Icons.Default.Notifications, prefs.sbCategoryInteraction) {
                showCategoryDialogFor = "Interaction"
            }
            SponsorBlockCategoryItem("Self-Promotion", "Merch/channel promos", Icons.Default.Campaign, prefs.sbCategorySelfPromo) {
                showCategoryDialogFor = "Self-Promotion"
            }
            SponsorBlockCategoryItem("Music (Non-Music)", "Non-music sections", Icons.Default.MusicOff, prefs.sbCategoryMusicOfftopic) {
                showCategoryDialogFor = "Music (Non-Music)"
            }
            SponsorBlockCategoryItem("Preview", "Recaps or previews", Icons.Default.FastForward, prefs.sbCategoryPreview) {
                showCategoryDialogFor = "Preview"
            }
            SponsorBlockCategoryItem("Filler", "Tangents or unrelated content", Icons.Default.MoreHoriz, prefs.sbCategoryFiller) {
                showCategoryDialogFor = "Filler"
            }


        }

        SettingSectionHeader("DeArrow")

        ListItem(
            headlineContent = { Text("DeArrow titles") },
            supportingContent = { Text("Replace clickbait titles") },
            leadingContent = { Icon(Icons.Default.ThumbUp, null) },
            trailingContent = {
                Switch(
                    checked = prefs.deArrowTitlesEnabled,
                    onCheckedChange = { settingsViewModel.toggleDeArrowTitles() },
                )
            },
        )

        ListItem(
            headlineContent = { Text("DeArrow thumbnails") },
            supportingContent = { Text("Replace clickbait thumbnails") },
            leadingContent = { Icon(Icons.Default.ThumbUp, null) },
            trailingContent = {
                Switch(
                    checked = prefs.deArrowThumbnailsEnabled,
                    onCheckedChange = { settingsViewModel.toggleDeArrowThumbnails() },
                )
            },
        )

        SettingSectionHeader("Return YouTube Dislike")

        ListItem(
            headlineContent = { Text("Return YouTube Dislike") },
            supportingContent = { Text("Show crowdsourced dislike counts") },
            leadingContent = { Icon(Icons.Default.ThumbDown, null) },
            trailingContent = {
                Switch(
                    checked = prefs.returnYouTubeDislikeEnabled,
                    onCheckedChange = { settingsViewModel.toggleRyd() },
                )
            },
        )

        Spacer(modifier = Modifier.height(32.dp))
        
        if (showCategoryDialogFor != null) {
            val category = showCategoryDialogFor
            val currentAction = when (category) {
                "Sponsor" -> prefs.sbCategorySponsor
                "Intro" -> prefs.sbCategoryIntro
                "Outro" -> prefs.sbCategoryOutro
                "Interaction" -> prefs.sbCategoryInteraction
                "Self-Promotion" -> prefs.sbCategorySelfPromo
                "Music (Non-Music)" -> prefs.sbCategoryMusicOfftopic
                "Preview" -> prefs.sbCategoryPreview
                "Filler" -> prefs.sbCategoryFiller
                else -> SponsorBlockAction.AUTO_SKIP
            }

            Dialog(onDismissRequest = { showCategoryDialogFor = null }) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 24.dp)) {
                        Text(
                            text = category ?: "",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                        )
                        SponsorBlockAction.entries.forEach { action ->
                            val actionName = when (action) {
                                SponsorBlockAction.AUTO_SKIP -> "Auto-skip"
                                SponsorBlockAction.SHOW_BUTTON -> "Show button"
                                SponsorBlockAction.DISABLED -> "Disabled"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        when (category) {
                                            "Sponsor" -> sbViewModel.setSponsor(action)
                                            "Intro" -> sbViewModel.setIntro(action)
                                            "Outro" -> sbViewModel.setOutro(action)
                                            "Interaction" -> sbViewModel.setInteraction(action)
                                            "Self-Promotion" -> sbViewModel.setSelfPromo(action)
                                            "Music (Non-Music)" -> sbViewModel.setMusicOfftopic(action)
                                            "Preview" -> sbViewModel.setPreview(action)
                                            "Filler" -> sbViewModel.setFiller(action)
                                        }
                                        showCategoryDialogFor = null
                                    }
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = currentAction == action, onClick = null)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(actionName, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SponsorBlockCategoryItem(
    title: String,
    description: String,
    icon: ImageVector,
    action: SponsorBlockAction,
    onClick: () -> Unit,
) {
    val actionText = when (action) {
        SponsorBlockAction.AUTO_SKIP -> "Auto-skip"
        SponsorBlockAction.SHOW_BUTTON -> "Show button"
        SponsorBlockAction.DISABLED -> "Disabled"
    }
    val actionColor = when (action) {
        SponsorBlockAction.AUTO_SKIP -> MaterialTheme.colorScheme.primary
        SponsorBlockAction.SHOW_BUTTON -> MaterialTheme.colorScheme.tertiary
        SponsorBlockAction.DISABLED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = { Icon(icon, null) },
        trailingContent = {
            Text(actionText, style = MaterialTheme.typography.labelMedium, color = actionColor)
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
