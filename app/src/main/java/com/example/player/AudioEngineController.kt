package com.example.player

import android.content.ComponentName
import android.content.Context
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.LocalMediaRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.AudioToolPreferences
import com.example.data.model.ThemePreferences
import com.example.data.model.Track
import com.example.ui.theme.buildExtendedColors
import com.example.widget.WidgetSyncManager
import androidx.compose.ui.graphics.toArgb
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val sleepTimerRemainingSec: Int? = null,
    val stopAfterCurrentTrack: Boolean = false,
)

class AudioEngineController(
    private val context: Context,
    private val localMediaRepository: LocalMediaRepository,
    private val preferencesRepository: PreferencesRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private var equalizer: Equalizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var latestAudioPrefs = AudioToolPreferences()
    private var latestThemePrefs = ThemePreferences()
    private var latestFavoriteIds: Set<String> = emptySet()

    private val trackLookup = mutableMapOf<String, Track>()
    private var lastRecordedTrackId: String? = null
    private var accumulatedListenMs: Long = 0L
    private var widgetTickCounter: Int = 0

    private var sleepTimerJob: Job? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init {
        connectController()
        observeAudioSession()
        observeThemeAndFavorites()
        startProgressTicker()
    }

    private fun connectController() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    syncFromController(controller)
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun observeAudioSession() {
        scope.launch {
            PlaybackService.audioSessionId.collect { sessionId ->
                if (sessionId > 0) {
                    attachAudioEffects(sessionId)
                }
            }
        }
    }

    private fun observeThemeAndFavorites() {
        scope.launch {
            preferencesRepository.themePreferences.collect { prefs ->
                latestThemePrefs = prefs
                refreshWidgetsNow()
            }
        }
        scope.launch {
            localMediaRepository.favoriteTrackIds.collect { ids ->
                latestFavoriteIds = ids
                refreshWidgetsNow()
            }
        }
    }

    fun refreshWidgetsNow() {
        val current = _state.value
        val colors = buildExtendedColors(latestThemePrefs)
        val isFav = current.currentTrack?.id?.let { it in latestFavoriteIds } ?: false
        WidgetSyncManager.publishState(
            context = context,
            track = current.currentTrack,
            isPlaying = current.isPlaying,
            positionMs = current.positionMs,
            durationMs = current.durationMs,
            isFavorite = isFav,
            primaryColor = colors.primaryAccent.toArgb(),
            secondaryColor = colors.secondaryAccent.toArgb(),
            textColor = colors.textColor.toArgb(),
            progressColor = colors.progressColor.toArgb(),
            discStyle = latestThemePrefs.discStyle,
        )
    }

    private fun attachAudioEffects(sessionId: Int) {
        runCatching {
            equalizer?.release()
            equalizer = Equalizer(0, sessionId).apply {
                enabled = latestAudioPrefs.eqEnabled
            }
        }
        runCatching {
            loudnessEnhancer?.release()
            loudnessEnhancer = LoudnessEnhancer(sessionId).apply {
                enabled = latestAudioPrefs.volumeBoostMb > 0
                setTargetGain(latestAudioPrefs.volumeBoostMb)
            }
        }
        applyAudioPreferences(latestAudioPrefs)
    }

    fun applyAudioPreferences(prefs: AudioToolPreferences) {
        latestAudioPrefs = prefs
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = prefs.eqEnabled
                val bands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLvl = range[0].toInt()
                val maxLvl = range[1].toInt()
                val levels = if (prefs.eqPreset.name == "CUSTOM") {
                    prefs.customBandLevels
                } else {
                    prefs.eqPreset.bandLevelsMb
                }
                for (i in 0 until minOf(bands, levels.size)) {
                    val clamped = levels[i].coerceIn(minLvl, maxLvl).toShort()
                    eq.setBandLevel(i.toShort(), clamped)
                }
            }
        }
        runCatching {
            loudnessEnhancer?.let { enhancer ->
                enhancer.enabled = prefs.volumeBoostMb > 0
                enhancer.setTargetGain(prefs.volumeBoostMb)
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            mediaController?.let { syncFromController(it) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (_state.value.stopAfterCurrentTrack && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                mediaController?.pause()
                _state.update { it.copy(stopAfterCurrentTrack = false) }
            }
            flushAccumulatedPlayStats()
            mediaController?.let { syncFromController(it) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED && _state.value.stopAfterCurrentTrack) {
                _state.update { it.copy(stopAfterCurrentTrack = false) }
            }
            mediaController?.let { syncFromController(it) }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _state.update { it.copy(repeatMode = repeatMode) }
        }
    }

    private fun startProgressTicker() {
        scope.launch {
            while (isActive) {
                delay(500L)
                val controller = mediaController ?: continue
                if (controller.isPlaying) {
                    accumulatedListenMs += 500L
                    _state.update {
                        it.copy(
                            positionMs = controller.currentPosition.coerceAtLeast(0L),
                            durationMs = controller.duration.takeIf { d -> d > 0 }
                                ?: (it.currentTrack?.durationMs ?: 0L),
                            isPlaying = true,
                        )
                    }
                    widgetTickCounter++
                    if (widgetTickCounter % 2 == 0) {
                        refreshWidgetsNow()
                    }
                }
            }
        }
    }

    private fun syncFromController(controller: MediaController) {
        val currentId = controller.currentMediaItem?.mediaId
        val resolvedTrack = currentId?.let { trackLookup[it] } ?: _state.value.currentTrack
        if (resolvedTrack != null && resolvedTrack.id != lastRecordedTrackId) {
            lastRecordedTrackId = resolvedTrack.id
            scope.launch {
                localMediaRepository.recordPlay(resolvedTrack, 0L)
            }
        }
        _state.update {
            it.copy(
                currentTrack = resolvedTrack,
                currentIndex = controller.currentMediaItemIndex.coerceAtLeast(0),
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = controller.duration.takeIf { d -> d > 0 }
                    ?: (resolvedTrack?.durationMs ?: 0L),
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = controller.repeatMode,
            )
        }
        refreshWidgetsNow()
    }

    private fun flushAccumulatedPlayStats() {
        val track = _state.value.currentTrack
        val delta = accumulatedListenMs
        accumulatedListenMs = 0L
        if (track != null && delta >= 3000L) {
            scope.launch {
                localMediaRepository.recordPlay(track, delta)
            }
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        val controller = mediaController ?: return
        tracks.forEach { trackLookup[it.id] = it }

        val items = tracks.map { it.toMediaItem() }
        val safeIndex = startIndex.coerceIn(0, items.lastIndex)
        controller.shuffleModeEnabled = shuffle
        controller.setMediaItems(items, safeIndex, 0L)
        controller.prepare()
        controller.play()

        _state.update {
            it.copy(
                queue = tracks,
                currentIndex = safeIndex,
                currentTrack = tracks[safeIndex],
                shuffleEnabled = shuffle,
                isPlaying = true,
            )
        }
    }

    fun playSingle(track: Track) {
        val currentQueue = _state.value.queue
        val existingIdx = currentQueue.indexOfFirst { it.id == track.id }
        if (existingIdx >= 0) {
            mediaController?.seekToDefaultPosition(existingIdx)
            mediaController?.play()
        } else {
            playQueue(listOf(track) + currentQueue, 0, _state.value.shuffleEnabled)
        }
    }

    fun addNextInQueue(track: Track) {
        trackLookup[track.id] = track
        val controller = mediaController ?: return
        val currentQueue = _state.value.queue.toMutableList()
        if (currentQueue.isEmpty()) {
            playQueue(listOf(track))
            return
        }
        val insertIdx = (controller.currentMediaItemIndex + 1).coerceIn(0, currentQueue.size)
        currentQueue.add(insertIdx, track)
        controller.addMediaItem(insertIdx, track.toMediaItem())
        _state.update { it.copy(queue = currentQueue) }
    }

    fun removeFromQueue(index: Int) {
        val controller = mediaController ?: return
        val currentQueue = _state.value.queue.toMutableList()
        if (index !in currentQueue.indices) return
        currentQueue.removeAt(index)
        controller.removeMediaItem(index)
        _state.update {
            it.copy(
                queue = currentQueue,
                currentIndex = controller.currentMediaItemIndex.coerceAtLeast(0),
                currentTrack = currentQueue.getOrNull(controller.currentMediaItemIndex),
            )
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            flushAccumulatedPlayStats()
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && _state.value.queue.isNotEmpty()) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun pause() {
        flushAccumulatedPlayStats()
        mediaController?.pause()
    }

    fun skipToNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (_state.value.queue.isNotEmpty()) {
            controller.seekToDefaultPosition(0)
        }
        controller.play()
    }

    fun skipToPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3500L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
        controller.play()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun skipToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index in _state.value.queue.indices) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null, stopAfterCurrentTrack = false) }
            return
        }
        _state.update { it.copy(stopAfterCurrentTrack = false) }
        sleepTimerJob = scope.launch {
            var remaining = minutes * 60
            while (remaining > 0 && isActive) {
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                delay(1000L)
                remaining--
            }
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            pause()
        }
    }

    fun setStopAfterCurrentTrack(enabled: Boolean) {
        sleepTimerJob?.cancel()
        _state.update {
            it.copy(
                sleepTimerRemainingSec = null,
                stopAfterCurrentTrack = enabled,
            )
        }
    }

    fun syncUpdatedTrack(updated: Track) {
        trackLookup[updated.id] = updated
        _state.update { st ->
            val updatedQueue = st.queue.map { if (it.id == updated.id) updated else it }
            val updatedCurrent = if (st.currentTrack?.id == updated.id) updated else st.currentTrack
            st.copy(
                currentTrack = updatedCurrent,
                queue = updatedQueue,
            )
        }
        refreshWidgetsNow()
    }

    fun removeTrackById(trackId: String) {
        trackLookup.remove(trackId)
        val idx = _state.value.queue.indexOfFirst { it.id == trackId }
        if (idx >= 0) {
            removeFromQueue(idx)
        }
    }

    private fun Track.toMediaItem(): MediaItem {
        val extras = Bundle().apply {
            putString("track_id", id)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artworkUri?.let { Uri.parse(it) })
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse(uriString))
            .setMediaMetadata(metadata)
            .build()
    }
}
