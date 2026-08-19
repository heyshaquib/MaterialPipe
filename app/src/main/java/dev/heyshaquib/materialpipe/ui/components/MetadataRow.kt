package dev.heyshaquib.materialpipe.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.heyshaquib.materialpipe.core.util.FormatUtils

/**
 * Metadata row showing channel name, view count, and upload date.
 * Format: "Channel Name • 1.2M views • 2 days ago"
 */
@Composable
fun MetadataRow(
    channelName: String,
    viewCount: Long = -1,
    uploadDate: String? = null,
    modifier: Modifier = Modifier,
) {
    val text = buildString {
        append(channelName)
        if (viewCount >= 0) {
            append(" • ")
            append(FormatUtils.formatViewCount(viewCount))
        }
        if (!uploadDate.isNullOrBlank()) {
            append(" • ")
            append(uploadDate)
        }
    }

    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = modifier,
    )
}
