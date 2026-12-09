package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.JoshMusicApp
import com.example.data.local.LocalMediaRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.AudioToolPreferences
import com.example.data.model.BackgroundStyle
import com.example.data.model.DiscStyle
import com.example.data.model.EqPreset
import com.example.data.model.ListeningStats
import com.example.data.model.Playlist
import com.example.data.model.SortOrder
import com.example.data.model.ThemeAccent
import com.example.data.model.ThemePreferences
import com.example.data.model.Track
import com.example.data.model.UserProfile
import com.example.data.remote.StreamingRepository
import com.example.player.AudioEngineController
import com.example.player.PlayerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JoshMusicViewModel(
    application: Application,
    private val preferencesRepository: PreferencesRepository,
    private val localMediaRepository: LocalMediaRepository,
    private val streamingRepository: StreamingRepository,
    private val audioEngineController: AudioEngineController,
) : AndroidViewModel(application) {

    val playerState: StateFlow<PlayerUiState> = audioEngineController.state

    val themePreferences: StateFlow<ThemePreferences> = preferencesRepository.themePreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreferences())

    val audioToolPreferences: StateFlow<AudioToolPreferences> = preferencesRepository.audioToolPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AudioToolPreferences())

    val userProfile: StateFlow<UserProfile> = preferencesRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val stats: StateFlow<ListeningStats> = localMediaRepository.observeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListeningStats())

    val playlists: StateFlow<List<Playlist>> = localMediaRepository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTracks: StateFlow<List<Track>> = localMediaRepository.recentTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _librarySearchQuery = MutableStateFlow("")
    val librarySearchQuery: StateFlow<String> = _librarySearchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.RECENT)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val libraryTracks: StateFlow<List<Track>> = combine(
        localMediaRepository.allLibraryTracks,
        _librarySearchQuery,
        _sortOrder,
    ) { tracks, query, sort ->
        val filtered = if (query.isBlank()) {
            tracks
        } else {
            val q = query.trim().lowercase()
            tracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
        when (sort) {
            SortOrder.TITLE -> filtered.sortedBy { it.title.lowercase() }
            SortOrder.ARTIST -> filtered.sortedBy { it.artist.lowercase() }
            SortOrder.DURATION -> filtered.sortedByDescending { it.durationMs }
            SortOrder.RECENT -> filtered.sortedByDescending { it.dateAddedSec }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRawTracks: StateFlow<List<Track>> = localMediaRepository.allLibraryTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Streaming states
    private val _streamSearchQuery = MutableStateFlow("")
    val streamSearchQuery: StateFlow<String> = _streamSearchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow("Todo")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _streamingTracks = MutableStateFlow<List<Track>>(emptyList())
    val streamingTracks: StateFlow<List<Track>> = _streamingTracks.asStateFlow()

    private val _streamingLoading = MutableStateFlow(false)
    val streamingLoading: StateFlow<Boolean> = _streamingLoading.asStateFlow()

    private val _streamingError = MutableStateFlow<String?>(null)
    val streamingError: StateFlow<String?> = _streamingError.asStateFlow()

    val downloadProgress: StateFlow<Map<String, Int>> = streamingRepository.downloadProgress

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.audioToolPreferences.collect { prefs ->
                audioEngineController.applyAudioPreferences(prefs)
            }
        }
        viewModelScope.launch {
            localMediaRepository.scanDeviceAudio()
        }
        loadTrendingStreams()
    }

    fun refreshDeviceAudio() {
        viewModelScope.launch {
            localMediaRepository.scanDeviceAudio()
        }
    }

    fun importAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val count = localMediaRepository.importAudioUris(uris)
            _statusBanner.value = "$count pista(s) importada(s) a tu biblioteca"
        }
    }

    fun setLibrarySearch(query: String) {
        _librarySearchQuery.value = query
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0, shuffle: Boolean = false) {
        audioEngineController.playQueue(tracks, startIndex, shuffle)
    }

    fun playTrack(track: Track) {
        audioEngineController.playSingle(track)
    }

    fun addNextInQueue(track: Track) {
        audioEngineController.addNextInQueue(track)
        _statusBanner.value = "Añadido a continuación: ${track.title}"
    }

    fun togglePlayPause() = audioEngineController.togglePlayPause()
    fun skipNext() = audioEngineController.skipToNext()
    fun skipPrevious() = audioEngineController.skipToPrevious()
    fun seekTo(ms: Long) = audioEngineController.seekTo(ms)
    fun skipToQueueIndex(index: Int) = audioEngineController.skipToQueueIndex(index)
    fun toggleShuffle() = audioEngineController.toggleShuffle()
    fun cycleRepeatMode() = audioEngineController.cycleRepeatMode()
    fun setSleepTimerMinutes(minutes: Int?) = audioEngineController.setSleepTimerMinutes(minutes)
    fun setStopAfterCurrentTrack(enabled: Boolean) = audioEngineController.setStopAfterCurrentTrack(enabled)

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            localMediaRepository.createPlaylist(name)
            _statusBanner.value = "Playlist \"$name\" creada"
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            localMediaRepository.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            localMediaRepository.addTrackToPlaylist(playlistId, trackId)
            _statusBanner.value = "Canción añadida a la playlist"
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            localMediaRepository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun removeSavedTrack(track: Track) {
        viewModelScope.launch {
            localMediaRepository.removeSavedTrack(track)
            _statusBanner.value = "Eliminado de descargas/importados"
        }
    }

    // Streaming actions
    fun setStreamQuery(query: String) {
        _streamSearchQuery.value = query
    }

    fun loadTrendingStreams(genre: String = _selectedGenre.value) {
        _selectedGenre.value = genre
        viewModelScope.launch {
            _streamingLoading.value = true
            _streamingError.value = null
            streamingRepository.getTrending(genre)
                .onSuccess { _streamingTracks.value = it }
                .onFailure { _streamingError.value = "Sin conexión al catálogo de streaming" }
            _streamingLoading.value = false
        }
    }

    fun searchStreams(query: String = _streamSearchQuery.value) {
        viewModelScope.launch {
            _streamingLoading.value = true
            _streamingError.value = null
            streamingRepository.search(query)
                .onSuccess { _streamingTracks.value = it }
                .onFailure { _streamingError.value = "No se pudo completar la búsqueda" }
            _streamingLoading.value = false
        }
    }

    fun downloadTrack(track: Track) {
        viewModelScope.launch {
            streamingRepository.downloadTrackToLocal(track)
                .onSuccess { _statusBanner.value = "Descargado sin conexión: ${track.title}" }
                .onFailure { _statusBanner.value = "Error al descargar: ${it.localizedMessage}" }
        }
    }

    // Personalization & Audio Tools
    fun setThemeAccent(accent: ThemeAccent) {
        viewModelScope.launch { preferencesRepository.setThemeAccent(accent) }
    }

    fun setBackgroundStyle(style: BackgroundStyle) {
        viewModelScope.launch { preferencesRepository.setBackgroundStyle(style) }
    }

    fun setCustomBackgroundUri(uri: Uri?) {
        viewModelScope.launch { preferencesRepository.setCustomBackgroundUri(uri?.toString()) }
    }

    fun setDiscStyle(style: DiscStyle) {
        viewModelScope.launch { preferencesRepository.setDiscStyle(style) }
    }

    fun setEqEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEqEnabled(enabled) }
    }

    fun setEqPreset(preset: EqPreset) {
        viewModelScope.launch { preferencesRepository.setEqPreset(preset) }
    }

    fun updateEqBand(index: Int, levelMb: Int) {
        viewModelScope.launch {
            val current = audioToolPreferences.value.let {
                if (it.eqPreset == EqPreset.CUSTOM) it.customBandLevels else it.eqPreset.bandLevelsMb
            }.toMutableList()
            if (index in current.indices) {
                current[index] = levelMb.coerceIn(-1500, 1500)
                preferencesRepository.setCustomEqBands(current)
            }
        }
    }

    fun setVolumeBoostMb(boostMb: Int) {
        viewModelScope.launch { preferencesRepository.setVolumeBoostMb(boostMb) }
    }

    fun updateProfile(name: String, status: String, avatarUri: String?) {
        viewModelScope.launch {
            preferencesRepository.updateProfile(name, status, avatarUri)
            _statusBanner.value = "Perfil actualizado"
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as JoshMusicApp)
                val c = app.container
                JoshMusicViewModel(
                    application = app,
                    preferencesRepository = c.preferencesRepository,
                    localMediaRepository = c.localMediaRepository,
                    streamingRepository = c.streamingRepository,
                    audioEngineController = c.audioEngineController,
                )
            }
        }
    }
}
