package dev.heyshaquib.materialpipe.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

/**
 * Thumbnail image with crossfade loading animation and placeholder/error states.
 */
@Composable
fun ThumbnailImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (url.isNullOrBlank()) {
        // Placeholder when no URL
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
        return
    }

    // Automatically attempt to upgrade hqdefault.jpg to hq720.jpg (stripping downscale params)
    val highResUrl = remember(url) {
        if (url != null && url.contains("hqdefault.jpg")) {
            val upgraded = url.substringBefore("?").replace("hqdefault.jpg", "hq720.jpg")
            android.util.Log.d("ThumbnailImage", "Upgraded $url -> $upgraded")
            upgraded
        } else {
            url
        }
    }

    var currentUrl by remember(url) { mutableStateOf(highResUrl) }

    AsyncImage(
        model = currentUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        onState = { state ->
            if (state is AsyncImagePainter.State.Error) {
                // If the high-res version 404s (e.g., very old video), fallback to the original URL
                if (currentUrl != url) {
                    currentUrl = url
                }
            }
        },
    )
}
