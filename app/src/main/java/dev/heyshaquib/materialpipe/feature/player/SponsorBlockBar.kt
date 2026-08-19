package dev.heyshaquib.materialpipe.feature.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.heyshaquib.materialpipe.core.network.SponsorSegment

/**
 * Maps SponsorBlock segment categories to their display colors.
 */
fun getSponsorBlockColor(category: String): Color {
    return when (category) {
        "sponsor" -> Color(0xFFFFFF00)       // Yellow
        "intro" -> Color(0xFF00FFFF)          // Cyan
        "outro" -> Color(0xFF0000FF)          // Blue
        "interaction" -> Color(0xFFFF00FF)    // Magenta
        "selfpromo" -> Color(0xFFFFA500)      // Orange
        "music_offtopic" -> Color(0xFF00FF00) // Green
        "preview" -> Color(0xFF8B008B)        // Purple
        "filler" -> Color(0xFF008080)         // Teal
        else -> Color.Gray
    }
}

/**
 * SponsorBlock seek bar overlay — draws colored segment stripes on top of a seek bar.
 */
@Composable
fun SponsorBlockBar(
    segments: List<SponsorSegment>,
    videoDuration: Float, // in seconds
    modifier: Modifier = Modifier,
) {
    if (segments.isEmpty() || videoDuration <= 0f) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
    ) {
        val width = size.width
        val height = size.height

        segments.forEach { segment ->
            val startFraction = (segment.startTime / videoDuration).coerceIn(0f, 1f)
            val endFraction = (segment.endTime / videoDuration).coerceIn(0f, 1f)
            val startX = startFraction * width
            val segmentWidth = (endFraction - startFraction) * width

            drawRect(
                color = getSponsorBlockColor(segment.category),
                topLeft = Offset(startX, 0f),
                size = Size(segmentWidth.coerceAtLeast(2f), height)
            )
        }
    }
}
