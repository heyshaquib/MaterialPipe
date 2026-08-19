package dev.heyshaquib.materialpipe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import coil3.compose.AsyncImage
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import dev.heyshaquib.materialpipe.ui.components.LocalDeArrowManager

/**
 * Standard video card composable used in feeds, search results, and related videos.
 * Shows thumbnail with duration badge, title, channel info, and metadata.
 */
@Composable
fun VideoCard(
    title: String,
    channelName: String,
    thumbnailUrl: String?,
    channelAvatarUrl: String? = null,
    duration: Long = 0,
    viewCount: Long = -1,
    uploadDate: String? = null,
    isShort: Boolean = false,
    videoId: String? = null,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val deArrowManager = LocalDeArrowManager.current
    val deArrowData by produceState<Pair<String?, String?>>(initialValue = Pair(null, null), videoId) {
        if (videoId != null) {
            value = deArrowManager.getBranding(videoId)
        }
    }
    val displayTitle = deArrowData.first ?: title
    val displayThumbnail = deArrowData.second ?: thumbnailUrl

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            shape = MaterialTheme.shapes.small,
        ) {
            Box {
                Column {
                    // Thumbnail with duration badge
                    Box {
                        ThumbnailImage(
                            url = displayThumbnail,
                            contentDescription = displayTitle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                        )
                        // Duration badge
                        if (duration > 0) {
                            Text(
                                text = FormatUtils.formatDuration(duration),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                                        MaterialTheme.shapes.extraSmall
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        if (isShort) {
                            Text(
                                text = "SHORT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onError,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .background(
                                        MaterialTheme.colorScheme.error,
                                        MaterialTheme.shapes.extraSmall
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }

                    // Info row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        // Channel avatar
                        if (channelAvatarUrl != null) {
                            AsyncImage(
                                model = channelAvatarUrl,
                                contentDescription = channelName,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            MetadataRow(
                                channelName = channelName,
                                viewCount = viewCount,
                                uploadDate = uploadDate,
                            )
                        }
                    }
                }
                
                if (onDeleteClick != null) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Remove",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
        }
    }
}

/**
 * Compact horizontal video card for lists (e.g., history, queue, related videos).
 */
@Composable
fun VideoCardCompact(
    title: String,
    channelName: String,
    thumbnailUrl: String?,
    duration: Long = 0,
    viewCount: Long = -1,
    uploadDate: String? = null,
    videoId: String? = null,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val deArrowManager = LocalDeArrowManager.current
    val deArrowData by produceState<Pair<String?, String?>>(initialValue = Pair(null, null), videoId) {
        if (videoId != null) {
            value = deArrowManager.getBranding(videoId)
        }
    }
    val displayTitle = deArrowData.first ?: title
    val displayThumbnail = deArrowData.second ?: thumbnailUrl

    Row(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Compact thumbnail
        Box {
            ThumbnailImage(
                url = displayThumbnail,
                contentDescription = displayTitle,
                modifier = Modifier
                    .width(160.dp)
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.small),
            )
            if (duration > 0) {
                Text(
                    text = FormatUtils.formatDuration(duration),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                            MaterialTheme.shapes.extraSmall
                        )
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = channelName,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (viewCount >= 0 || uploadDate != null) {
                Text(
                    text = buildString {
                        if (viewCount >= 0) append(FormatUtils.formatViewCount(viewCount))
                        if (viewCount >= 0 && uploadDate != null) append(" • ")
                        if (uploadDate != null) append(uploadDate)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
