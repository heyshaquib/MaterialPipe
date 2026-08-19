package dev.heyshaquib.materialpipe.core.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton
import androidx.media3.common.MimeTypes
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.CacheDataSource
import dev.heyshaquib.materialpipe.feature.player.SubtitleOption
import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File


@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val preferencesRepository: PreferencesRepository
) : Player.Listener {

    private val simpleCache: SimpleCache by lazy {
        val maxCacheSizeMb = runBlocking {
            preferencesRepository.userPreferences.first().maxCacheSizeMb
        }
        val cacheSize = (maxCacheSizeMb * 1024 * 1024).toLong()
        val cacheDir = File(context.cacheDir, "exoplayer_media_cache")
        val databaseProvider = StandaloneDatabaseProvider(context)
        SimpleCache(cacheDir, LeastRecentlyUsedCacheEvictor(cacheSize), databaseProvider)
    }

    private val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            60000, // minBufferMs
            120000, // maxBufferMs
            1000,   // bufferForPlaybackMs
            1500   // bufferForPlaybackAfterRebufferMs
        )
        .setBackBuffer(30000, true)
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setHandleAudioBecomingNoisy(true)
        .setLoadControl(loadControl)
        .build()
        .apply {
            setSeekParameters(SeekParameters.NEXT_SYNC)
        }

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _totalDuration = MutableStateFlow(0L)
    val totalDuration: StateFlow<Long> = _totalDuration.asStateFlow()

    private val _isEnded = MutableStateFlow(false)
    val isEnded: StateFlow<Boolean> = _isEnded.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentCues = MutableStateFlow<List<CharSequence>>(emptyList())
    val currentCues: StateFlow<List<CharSequence>> = _currentCues.asStateFlow()

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    val actionNext = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val actionPrevious = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val playbackEnded = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private var lastVideoUrl: String? = null
    private var lastTitle: String = ""
    private var lastChannelName: String = ""
    private var lastThumbnailUrl: String = ""

    init {
        player.addListener(this)
    }

    fun playStreams(
        videoUrl: String?,
        audioUrl: String?,
        title: String = "",
        channelName: String = "",
        thumbnailUrl: String = "",
        startPositionMs: Long = 0,
        subtitles: List<SubtitleOption> = emptyList()
    ) {
        _error.value = null
        lastVideoUrl = videoUrl
        lastTitle = title
        lastChannelName = channelName
        lastThumbnailUrl = thumbnailUrl
        subtitlesList = subtitles

        val okHttpDataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent("Mozilla/5.0 (Windows NT 10.0; rv:128.0) Gecko/20100101 Firefox/128.0")

        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(simpleCache)
            .setUpstreamDataSourceFactory(okHttpDataSourceFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(cacheDataSourceFactory)

        val subtitleConfigs = subtitles.map { sub ->
            val mimeType = when {
                sub.format.contains("vtt", ignoreCase = true) || sub.url.contains("vtt", ignoreCase = true) -> androidx.media3.common.MimeTypes.TEXT_VTT
                sub.format.contains("ttml", ignoreCase = true) || sub.url.contains("ttml", ignoreCase = true) -> androidx.media3.common.MimeTypes.APPLICATION_TTML
                sub.format.contains("srv3", ignoreCase = true) || sub.url.contains("srv3", ignoreCase = true) -> androidx.media3.common.MimeTypes.APPLICATION_TTML
                else -> androidx.media3.common.MimeTypes.APPLICATION_SUBRIP
            }
            MediaItem.SubtitleConfiguration.Builder(android.net.Uri.parse(sub.url))
                .setMimeType(mimeType)
                .setLanguage(sub.languageCode)
                .setLabel(sub.name)
                .setRoleFlags(androidx.media3.common.C.ROLE_FLAG_SUBTITLE)
                .build()
        }

        val metadata = androidx.media3.common.MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(channelName)
            .setArtworkUri(if (thumbnailUrl.isNotBlank()) android.net.Uri.parse(thumbnailUrl) else null)
            .build()

        val mediaSource = when {
            videoUrl != null && audioUrl != null && videoUrl != audioUrl -> {
                // Combine separate video and audio streams
                val videoItem = MediaItem.Builder().setUri(videoUrl).setMediaMetadata(metadata).setSubtitleConfigurations(subtitleConfigs).build()
                val videoSource = mediaSourceFactory.createMediaSource(videoItem)
                val audioItem = MediaItem.Builder().setUri(audioUrl).setMediaMetadata(metadata).build()
                val audioSource = mediaSourceFactory.createMediaSource(audioItem)
                MergingMediaSource(videoSource, audioSource)
            }
            videoUrl != null -> {
                val videoItem = MediaItem.Builder().setUri(videoUrl).setMediaMetadata(metadata).setSubtitleConfigurations(subtitleConfigs).build()
                mediaSourceFactory.createMediaSource(videoItem)
            }
            audioUrl != null -> {
                val audioItem = MediaItem.Builder().setUri(audioUrl).setMediaMetadata(metadata).setSubtitleConfigurations(subtitleConfigs).build()
                mediaSourceFactory.createMediaSource(audioItem)
            }
            else -> {
                _error.value = "No valid stream URL found."
                return
            }
        }
        
        // Start the PlaybackService so MediaSession handles system notifications
        try {
            val intent = android.content.Intent(context, dev.heyshaquib.materialpipe.feature.player.PlaybackService::class.java)
            context.startService(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        player.setMediaSource(mediaSource)
        player.prepare()
        if (startPositionMs > 0) {
            player.seekTo(startPositionMs)
        }
        player.playWhenReady = true
    }

    fun changeAudioTrack(audioUrl: String) {
        val position = player.currentPosition
        val wasPlaying = player.isPlaying
        
        playStreams(
            videoUrl = lastVideoUrl,
            audioUrl = audioUrl,
            title = lastTitle,
            channelName = lastChannelName,
            thumbnailUrl = lastThumbnailUrl,
            startPositionMs = position,
            subtitles = subtitlesList
        )
        player.playWhenReady = wasPlaying
    }

    fun togglePlayPause() {
        if (player.playbackState == Player.STATE_ENDED) {
            player.seekTo(0)
            player.play()
        } else if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    fun setPlaybackSpeed(speed: Float) {
        player.setPlaybackSpeed(speed)
    }

    fun stop() {
        player.stop()
    }

    fun release() {
        stopProgressUpdate()
        player.removeListener(this)
        player.release()
    }

    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
        _error.value = "Playback error: ${error.message} (Code: ${error.errorCode})"
        _isPlaying.value = false
        _isLoading.value = false
    }

    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
        _currentCues.value = cueGroup.cues.mapNotNull { cue ->
            cue.text?.toString()?.split("\n")?.distinctBy { 
                it.replace("\\s+".toRegex(), "").lowercase() 
            }?.joinToString("\n")
        }.distinctBy { it.replace("\\s+".toRegex(), "").lowercase() }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _isPlaying.value = isPlaying
        if (isPlaying) {
            startProgressUpdate()
        } else {
            stopProgressUpdate()
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        _isLoading.value = playbackState == Player.STATE_BUFFERING
        if (playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_READY) {
            _isEnded.value = false
        }
        if (playbackState == Player.STATE_READY) {
            _totalDuration.value = player.duration.coerceAtLeast(0)
        }
        if (playbackState == Player.STATE_ENDED) {
            _isEnded.value = true
            playbackEnded.tryEmit(Unit)
        }
    }

    override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
        _totalDuration.value = player.duration.coerceAtLeast(0)
    }

    private fun startProgressUpdate() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                _currentPosition.value = player.currentPosition
                delay(500)
            }
        }
    }

    private fun stopProgressUpdate() {
        progressJob?.cancel()
    }

    fun enableSubtitles(url: String) {
        val languageCode = subtitlesList.find { it.url == url }?.languageCode
        
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_TEXT, false)
            .clearOverridesOfType(androidx.media3.common.C.TRACK_TYPE_TEXT)
            .setPreferredTextLanguage(languageCode)
            .setPreferredTextRoleFlags(androidx.media3.common.C.ROLE_FLAG_SUBTITLE)
            .setSelectUndeterminedTextLanguage(true)
            .build()
    }

    fun disableSubtitles() {
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(androidx.media3.common.C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_TEXT, true)
            .build()
    }
    
    private var subtitlesList: List<SubtitleOption> = emptyList()
}
