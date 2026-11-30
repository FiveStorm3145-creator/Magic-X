package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AuraAudioPlayer
import com.example.data.db.MusicDatabase
import com.example.data.model.AudioQuality
import com.example.data.model.EqualizerPreset
import com.example.data.model.PlaybackState
import com.example.data.model.Playlist
import com.example.data.model.RepeatMode
import com.example.data.model.TasteProfile
import com.example.data.model.Track
import com.example.data.repository.MusicRepository
import com.example.download.TrackDownloadManager
import com.example.engine.RecommendationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    EXTRACTOR,
    PLAYLISTS,
    DOWNLOADS,
    SOUND_LAB
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MusicDatabase.getInstance(application)
    val repository = MusicRepository(db.musicDao())
    val downloadManager = TrackDownloadManager(application, repository)
    val audioPlayer = AuraAudioPlayer(application)
    val recommendationEngine = RecommendationEngine()

    // Navigation & Screen State
    private val _currentTab = MutableStateFlow(MainTab.EXTRACTOR)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedPlaylistId = MutableStateFlow<String?>(null)
    val selectedPlaylistId: StateFlow<String?> = _selectedPlaylistId.asStateFlow()

    private val _isNowPlayingExpanded = MutableStateFlow(false)
    val isNowPlayingExpanded: StateFlow<Boolean> = _isNowPlayingExpanded.asStateFlow()

    private val _isLyricsViewActive = MutableStateFlow(false)
    val isLyricsViewActive: StateFlow<Boolean> = _isLyricsViewActive.asStateFlow()

    private val _isQueueSheetVisible = MutableStateFlow(false)
    val isQueueSheetVisible: StateFlow<Boolean> = _isQueueSheetVisible.asStateFlow()

    // Dialogs
    private val _isCreatePlaylistDialogOpen = MutableStateFlow(false)
    val isCreatePlaylistDialogOpen: StateFlow<Boolean> = _isCreatePlaylistDialogOpen.asStateFlow()

    private val _trackForPlaylistAdd = MutableStateFlow<Track?>(null)
    val trackForPlaylistAdd: StateFlow<Track?> = _trackForPlaylistAdd.asStateFlow()

    private val _isTuneTasteDialogOpen = MutableStateFlow(false)
    val isTuneTasteDialogOpen: StateFlow<Boolean> = _isTuneTasteDialogOpen.asStateFlow()

    private val _isEqualizerDialogOpen = MutableStateFlow(false)
    val isEqualizerDialogOpen: StateFlow<Boolean> = _isEqualizerDialogOpen.asStateFlow()

    private val _isSleepTimerDialogOpen = MutableStateFlow(false)
    val isSleepTimerDialogOpen: StateFlow<Boolean> = _isSleepTimerDialogOpen.asStateFlow()

    // User Taste Profile
    private val _tasteProfile = MutableStateFlow(TasteProfile())
    val tasteProfile: StateFlow<TasteProfile> = _tasteProfile.asStateFlow()

    private val _selectedMoodFilter = MutableStateFlow("All")
    val selectedMoodFilter: StateFlow<String> = _selectedMoodFilter.asStateFlow()

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchDownloadedOnly = MutableStateFlow(false)
    val searchDownloadedOnly: StateFlow<Boolean> = _searchDownloadedOnly.asStateFlow()

    private val _isOnlineSearchActive = MutableStateFlow(false)
    val isOnlineSearchActive: StateFlow<Boolean> = _isOnlineSearchActive.asStateFlow()

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    private val _onlineSearchResults = MutableStateFlow<List<Track>>(emptyList())
    val onlineSearchResults: StateFlow<List<Track>> = _onlineSearchResults.asStateFlow()

    // Queue & Playback
    private val _currentQueue = MutableStateFlow<List<Track>>(emptyList())
    val currentQueue: StateFlow<List<Track>> = _currentQueue.asStateFlow()

    private val _currentQueueIndex = MutableStateFlow(0)
    val currentQueueIndex: StateFlow<Int> = _currentQueueIndex.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    // Audio Player Passthroughs
    val currentTrack: StateFlow<Track?> = audioPlayer.currentTrack
    val playbackState: StateFlow<PlaybackState> = audioPlayer.playbackState
    val currentPositionMs: StateFlow<Long> = audioPlayer.currentPositionMs
    val totalDurationMs: StateFlow<Long> = audioPlayer.totalDurationMs
    val playbackSpeed: StateFlow<Float> = audioPlayer.playbackSpeed
    val activeEqualizerPreset: StateFlow<EqualizerPreset> = audioPlayer.activeEqualizerPreset
    val waveformBars: StateFlow<List<Float>> = audioPlayer.waveformBars
    val sleepTimerRemainingSeconds: StateFlow<Long?> = audioPlayer.sleepTimerRemainingSeconds
    val downloadProgress: StateFlow<Map<String, Float>> = downloadManager.downloadProgress

    // Repository Flows
    val allTracks: StateFlow<List<Track>> = repository.allTracks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteTracks: StateFlow<List<Track>> = repository.favoriteTracks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val downloadedTracks: StateFlow<List<Track>> = repository.downloadedTracks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val playlists: StateFlow<List<Playlist>> = repository.allPlaylists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Personalized Recommendations StateFlows
    val dailyMix: StateFlow<List<Track>> = combine(allTracks, tasteProfile) { tracks, profile ->
        recommendationEngine.getDailyMix(tracks, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discoveryRadar: StateFlow<List<Track>> = combine(allTracks, tasteProfile) { tracks, profile ->
        recommendationEngine.getDiscoveryRadar(tracks, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val moodMix: StateFlow<List<Track>> = combine(allTracks, selectedMoodFilter, tasteProfile) { tracks, mood, profile ->
        recommendationEngine.getMoodMix(tracks, mood, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureDefaultTracksLoaded()
            searchOnlineWithNewPipe("Trending Music")
        }

        audioPlayer.onTrackCompleted = {
            onTrackFinished()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun openPlaylist(playlistId: String) {
        _selectedPlaylistId.value = playlistId
    }

    fun closePlaylist() {
        _selectedPlaylistId.value = null
    }

    fun setNowPlayingExpanded(expanded: Boolean) {
        _isNowPlayingExpanded.value = expanded
    }

    fun toggleLyricsView() {
        _isLyricsViewActive.value = !_isLyricsViewActive.value
    }

    fun setQueueSheetVisible(visible: Boolean) {
        _isQueueSheetVisible.value = visible
    }

    fun playTrack(track: Track, newQueue: List<Track>? = null) {
        viewModelScope.launch {
            val queue = newQueue ?: _currentQueue.value.ifEmpty { _onlineSearchResults.value.ifEmpty { allTracks.value } }
            _currentQueue.value = queue
            val idx = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
            _currentQueueIndex.value = idx

            var playableTrack = track
            // If offline local file exists, play directly
            val localFile = track.localFilePath?.let { java.io.File(it) }
            if (localFile == null || !localFile.exists()) {
                val resolved = com.example.extractor.NewPipeExtractorManager.resolveDirectAudioUrl(track.streamUrl)
                playableTrack = track.copy(streamUrl = resolved)
            }

            audioPlayer.playTrack(playableTrack)
            repository.incrementPlayCount(playableTrack.id)
        }
    }

    fun searchOnlineWithNewPipe(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _isSearchingOnline.value = true
            _isOnlineSearchActive.value = true
            val results = com.example.extractor.NewPipeExtractorManager.searchOnlineTracks(query)
            _onlineSearchResults.value = results
            _isSearchingOnline.value = false
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun setOnlineSearchActive(active: Boolean) {
        _isOnlineSearchActive.value = active
    }

    fun togglePlayPause() {
        if (currentTrack.value == null && allTracks.value.isNotEmpty()) {
            playTrack(allTracks.value.first())
        } else {
            audioPlayer.togglePlayPause()
        }
    }

    fun playNext() {
        val queue = _currentQueue.value
        if (queue.isEmpty()) return

        val nextIndex = if (_isShuffle.value) {
            (0 until queue.size).random()
        } else {
            (_currentQueueIndex.value + 1) % queue.size
        }
        _currentQueueIndex.value = nextIndex
        playTrack(queue[nextIndex])
    }

    fun playPrevious() {
        val queue = _currentQueue.value
        if (queue.isEmpty()) return

        // If played more than 3 seconds, replay current song
        if (currentPositionMs.value > 3000) {
            audioPlayer.seekTo(0)
            return
        }

        val prevIndex = if (_currentQueueIndex.value - 1 < 0) {
            queue.size - 1
        } else {
            _currentQueueIndex.value - 1
        }
        _currentQueueIndex.value = prevIndex
        playTrack(queue[prevIndex])
    }

    private fun onTrackFinished() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> {
                currentTrack.value?.let { audioPlayer.playTrack(it) }
            }
            RepeatMode.ALL -> {
                playNext()
            }
            RepeatMode.NONE -> {
                if (_currentQueueIndex.value < _currentQueue.value.size - 1) {
                    playNext()
                } else {
                    audioPlayer.pause()
                }
            }
        }
    }

    fun seekTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.NONE -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.NONE
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            repository.toggleFavoriteTrack(track)
            _onlineSearchResults.value = _onlineSearchResults.value.map {
                if (it.id == track.id) it.copy(isFavorite = !it.isFavorite) else it
            }
        }
    }

    fun downloadTrack(track: Track) {
        viewModelScope.launch {
            var downloadTarget = track
            if (track.id.startsWith("np_") && track.streamUrl.contains("youtube.com")) {
                val resolved = com.example.extractor.NewPipeExtractorManager.resolveDirectAudioUrl(track.streamUrl)
                if (!resolved.isNullOrEmpty()) {
                    downloadTarget = track.copy(streamUrl = resolved)
                }
            }
            val ok = downloadManager.downloadTrack(downloadTarget)
            if (ok) {
                _onlineSearchResults.value = _onlineSearchResults.value.map {
                    if (it.id == track.id) it.copy(isDownloaded = true) else it
                }
            }
        }
    }

    fun removeDownload(track: Track) {
        viewModelScope.launch {
            downloadManager.removeDownload(track)
            _onlineSearchResults.value = _onlineSearchResults.value.map {
                if (it.id == track.id) it.copy(isDownloaded = false, localFilePath = null) else it
            }
        }
    }

    fun downloadPlaylist(playlist: Playlist) {
        viewModelScope.launch {
            downloadManager.downloadPlaylist(playlist)
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            downloadManager.clearAllDownloads(downloadedTracks.value)
        }
    }

    fun setMoodFilter(mood: String) {
        _selectedMoodFilter.value = mood
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchDownloadedOnly(downloadedOnly: Boolean) {
        _searchDownloadedOnly.value = downloadedOnly
    }

    // Playlist Management Actions
    fun openCreatePlaylistDialog() {
        _isCreatePlaylistDialogOpen.value = true
    }

    fun closeCreatePlaylistDialog() {
        _isCreatePlaylistDialogOpen.value = false
    }

    fun createPlaylist(name: String, description: String, startColor: Long, endColor: Long, iconName: String) {
        viewModelScope.launch {
            val id = repository.createPlaylist(name, description, startColor, endColor, iconName)
            _isCreatePlaylistDialogOpen.value = false
            openPlaylist(id)
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            if (_selectedPlaylistId.value == playlistId) {
                closePlaylist()
            }
        }
    }

    fun openAddToPlaylistDialog(track: Track) {
        _trackForPlaylistAdd.value = track
    }

    fun closeAddToPlaylistDialog() {
        _trackForPlaylistAdd.value = null
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, track)
            closeAddToPlaylistDialog()
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, track.id)
        }
    }

    // Audio & Taste Customization
    fun openTuneTasteDialog() {
        _isTuneTasteDialogOpen.value = true
    }

    fun closeTuneTasteDialog() {
        _isTuneTasteDialogOpen.value = false
    }

    fun updateTasteProfile(
        favoriteGenres: Set<String>,
        preferredMoods: Set<String>,
        energy: Float,
        valence: Float
    ) {
        _tasteProfile.value = _tasteProfile.value.copy(
            favoriteGenres = favoriteGenres,
            preferredMoods = preferredMoods,
            targetEnergy = energy,
            targetValence = valence
        )
        _isTuneTasteDialogOpen.value = false
    }

    fun setAudioQuality(quality: AudioQuality) {
        _tasteProfile.value = _tasteProfile.value.copy(preferredQuality = quality)
    }

    fun setOfflineOnlyMode(enabled: Boolean) {
        _tasteProfile.value = _tasteProfile.value.copy(offlineOnlyMode = enabled)
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setSpeed(speed)
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        audioPlayer.setEqualizerPreset(preset)
        _isEqualizerDialogOpen.value = false
    }

    fun openEqualizerDialog() {
        _isEqualizerDialogOpen.value = true
    }

    fun closeEqualizerDialog() {
        _isEqualizerDialogOpen.value = false
    }

    fun setSleepTimer(minutes: Int) {
        audioPlayer.setSleepTimer(minutes)
        _isSleepTimerDialogOpen.value = false
    }

    fun cancelSleepTimer() {
        audioPlayer.cancelSleepTimer()
        _isSleepTimerDialogOpen.value = false
    }

    fun openSleepTimerDialog() {
        _isSleepTimerDialogOpen.value = true
    }

    fun closeSleepTimerDialog() {
        _isSleepTimerDialogOpen.value = false
    }

    fun getTrackMatchScore(track: Track): Int {
        return recommendationEngine.calculateScore(track, _tasteProfile.value)
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
