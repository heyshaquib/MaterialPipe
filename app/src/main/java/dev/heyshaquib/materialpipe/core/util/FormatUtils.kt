package dev.heyshaquib.materialpipe.core.util

import org.schabi.newpipe.extractor.Image
import java.text.DecimalFormat
import java.time.Duration
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Utility functions for formatting display data.
 */
object FormatUtils {

    private val compactFormat = DecimalFormat("#.#")

    /**
     * Formats a view count into a compact string like "1.2M views".
     */
    fun formatViewCount(count: Long): String {
        if (count < 0) return ""
        return when {
            count >= 1_000_000_000 -> "${compactFormat.format(count / 1_000_000_000.0)}B views"
            count >= 1_000_000 -> "${compactFormat.format(count / 1_000_000.0)}M views"
            count >= 1_000 -> "${compactFormat.format(count / 1_000.0)}K views"
            else -> "$count views"
        }
    }

    /**
     * Formats a count (like/dislike/subscribers) into compact form.
     */
    fun formatCount(count: Long): String {
        if (count < 0) return ""
        return when {
            count >= 1_000_000_000 -> "${compactFormat.format(count / 1_000_000_000.0)}B"
            count >= 1_000_000 -> "${compactFormat.format(count / 1_000_000.0)}M"
            count >= 1_000 -> "${compactFormat.format(count / 1_000.0)}K"
            else -> "$count"
        }
    }

    /**
     * Formats duration in seconds to "H:MM:SS" or "M:SS".
     */
    fun formatDuration(seconds: Long): String {
        if (seconds < 0) return "LIVE"
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%d:%02d", minutes, secs)
        }
    }

    /**
     * Formats a duration in milliseconds for the player display.
     */
    fun formatPlayerTime(millis: Long): String {
        val totalSeconds = millis / 1000
        return formatDuration(totalSeconds)
    }

    /**
     * Formats a relative time string like "2 days ago".
     */
    fun formatRelativeTime(dateTime: OffsetDateTime?): String {
        if (dateTime == null) return ""
        val now = OffsetDateTime.now()
        val minutes = ChronoUnit.MINUTES.between(dateTime, now)
        return when {
            minutes < 1 -> "Just now"
            minutes == 1L -> "1 minute ago"
            minutes < 60 -> "$minutes minutes ago"
            minutes < 120 -> "1 hour ago"
            minutes < 1440 -> "${minutes / 60} hours ago"
            minutes < 2880 -> "1 day ago"
            minutes < 10080 -> "${minutes / 1440} days ago"
            minutes < 20160 -> "1 week ago"
            minutes < 43200 -> "${minutes / 10080} weeks ago"
            minutes < 86400 -> "1 month ago"
            minutes < 525600 -> "${minutes / 43200} months ago"
            minutes < 1051200 -> "1 year ago"
            else -> "${minutes / 525600} years ago"
        }
    }

    /**
     * Attempts to parse an ISO-8601 date string and format it as relative time.
     * Returns the original string if parsing fails.
     */
    fun formatRelativeDateString(dateString: String?): String {
        if (dateString.isNullOrEmpty()) return ""
        return try {
            val dateTime = OffsetDateTime.parse(dateString)
            formatRelativeTime(dateTime)
        } catch (e: Exception) {
            // Some extractors might not return ISO-8601, just return the string
            dateString
        }
    }

    /**
     * Formats a file size in bytes to human-readable string.
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1_073_741_824 -> "${compactFormat.format(bytes / 1_073_741_824.0)} GB"
            bytes >= 1_048_576 -> "${compactFormat.format(bytes / 1_048_576.0)} MB"
            bytes >= 1_024 -> "${compactFormat.format(bytes / 1_024.0)} KB"
            else -> "$bytes B"
        }
    }

    /**
     * Gets the best thumbnail URL from a list of Image objects.
     * Prefers medium resolution for list items.
     */
    fun getBestThumbnailUrl(images: List<Image>?): String? {
        if (images.isNullOrEmpty()) return null
        
        // Pick the largest image based on dimensions
        val bestImage = images.maxByOrNull { it.width * it.height }
        
        var finalUrl: String? = null
        if (bestImage != null && bestImage.width > 0 && bestImage.height > 0) {
            // hq720 and maxresdefault don't have black bars, so we can strip the sqp downscaling parameter 
            // to get the crisp, original 1280x720 image instead of the downscaled one.
            if (bestImage.url.contains("hq720.jpg") || bestImage.url.contains("maxresdefault.jpg")) {
                finalUrl = bestImage.url.substringBefore("?")
            } else {
                finalUrl = bestImage.url
            }
        }
        
        // Fallback: use lastOrNull since YouTube usually returns thumbnails in ascending order of size
        if (finalUrl == null) {
            finalUrl = images.lastOrNull { it.url.contains("maxresdefault") }?.url
                ?: images.lastOrNull { it.url.contains("sddefault") }?.url
                ?: images.lastOrNull { it.url.contains("hq720") }?.url
                ?: images.lastOrNull { it.url.contains("hqdefault") }?.url
                ?: images.lastOrNull { it.estimatedResolutionLevel == Image.ResolutionLevel.HIGH }?.url
                ?: images.lastOrNull { it.estimatedResolutionLevel == Image.ResolutionLevel.MEDIUM }?.url
                ?: images.lastOrNull()?.url
        }
        
        finalUrl?.let {
            android.util.Log.d("ThumbnailConfig", "Final Selected URL: $it")
        }
        
        return finalUrl
    }

    /**
     * Gets the highest resolution image URL.
     */
    fun getHighResThumbnailUrl(images: List<Image>?): String? {
        if (images.isNullOrEmpty()) return null
        return images.firstOrNull { it.estimatedResolutionLevel == Image.ResolutionLevel.HIGH }?.url
            ?: images.firstOrNull()?.url
    }

    /**
     * Extracts the video ID from a YouTube URL.
     */
    fun extractVideoId(url: String): String? {
        val patterns = listOf(
            Regex("(?:youtube\\.com/watch\\?v=|youtu\\.be/)([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/embed/([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})")
        )
        for (pattern in patterns) {
            val match = pattern.find(url)
            if (match != null) return match.groupValues[1]
        }
        // If the string itself is 11 chars, it might be a video ID
        return if (url.length == 11 && url.matches(Regex("[a-zA-Z0-9_-]+"))) url else null
    }
}
