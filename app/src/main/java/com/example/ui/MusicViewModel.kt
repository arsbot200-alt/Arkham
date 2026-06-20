package com.example.ui

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MusicTrack
import com.example.data.YouTubeService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicViewModel : ViewModel() {
    private val TAG = "MusicViewModel"
    private var mediaPlayer: MediaPlayer? = null
    private var progressTrackerJob: Job? = null

    // State flows
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MusicTrack>>(YouTubeService.upNextTracks)
    val searchResults: StateFlow<List<MusicTrack>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _currentTrack = MutableStateFlow<MusicTrack>(YouTubeService.fallbackTracks[0])
    val currentTrack: StateFlow<MusicTrack> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _playbackPositionText = MutableStateFlow("0:00")
    val playbackPositionText: StateFlow<String> = _playbackPositionText.asStateFlow()

    private val _playbackDurationText = MutableStateFlow("3:35")
    val playbackDurationText: StateFlow<String> = _playbackDurationText.asStateFlow()

    private val _likedTracks = MutableStateFlow<Set<String>>(setOf("oNRTnJuM9D4", "oV5FGZmHFr4"))
    val likedTracks: StateFlow<Set<String>> = _likedTracks.asStateFlow()

    // Listening history & Stats for dashboard recap
    private val _history = MutableStateFlow<List<MusicTrack>>(YouTubeService.fallbackTracks)
    val history: StateFlow<List<MusicTrack>> = _history.asStateFlow()

    private val _weeklyMinutes = MutableStateFlow(4126)
    val weeklyMinutes: StateFlow<Int> = _weeklyMinutes.asStateFlow()

    private val _listeningStreak = MutableStateFlow(12)
    val listeningStreak: StateFlow<Int> = _listeningStreak.asStateFlow()

    private val _selectedTrackOptions = MutableStateFlow<MusicTrack?>(null)
    val selectedTrackOptions: StateFlow<MusicTrack?> = _selectedTrackOptions.asStateFlow()

    init {
        setupMediaPlayer()
    }

    fun showTrackOptions(track: MusicTrack) {
        _selectedTrackOptions.value = track
    }

    fun hideTrackOptions() {
        _selectedTrackOptions.value = null
    }

    private fun setupMediaPlayer() {
        Log.d(TAG, "Initializing media player")
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                Log.d(TAG, "Media player prepared, starting playback")
                mp.start()
                _isPlaying.value = true
                _playbackDurationText.value = formatMs(mp.duration)
                startProgressTracker()
            }
            setOnCompletionListener {
                Log.d(TAG, "Playback completed, skipping to next track")
                skipNext()
            }
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "MediaPlayer Error: what=$what, extra=$extra. Resetting...")
                _isPlaying.value = false
                stopProgressTracker()
                reset()
                true
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.trim().isEmpty()) {
            _searchResults.value = YouTubeService.fallbackTracks
            return
        }

        _isSearching.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val results = YouTubeService.searchTracks(query)
                _searchResults.value = results
            } catch (e: Exception) {
                Log.e(TAG, "Failed searching YouTube API online: ${e.message}")
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun playTrack(track: MusicTrack) {
        _currentTrack.value = track
        _playbackProgress.value = 0f
        _playbackPositionText.value = "0:00"
        
        // Add to history
        val updatedHistory = listOf(track) + _history.value.filter { it.id != track.id }
        _history.value = updatedHistory.take(15)

        // Increment minutes loaded
        _weeklyMinutes.value += 4

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val directUrl = YouTubeService.resolvePlaybackUrl(track.id)
                if (directUrl != null) {
                    viewModelScope.launch(Dispatchers.Main) {
                        try {
                            mediaPlayer?.apply {
                                stopProgressTracker()
                                reset()
                                // Re-apply attributes on reset
                                setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .build()
                                )
                                setDataSource(directUrl)
                                prepareAsync()
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error loading direct stream info: ${e.message}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed resolving stream URL: ${e.message}")
            }
        }
    }

    fun stopPlayback() {
        mediaPlayer?.run {
            if (isPlaying) pause()
            stop()
            reset()
        }
        _isPlaying.value = false
        _currentTrack.value = MusicTrack("", "", "", "")
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
            stopProgressTracker()
        } else {
            // If url is not set, play current track
            if (_playbackProgress.value == 0f) {
                playTrack(_currentTrack.value)
            } else {
                player.start()
                _isPlaying.value = true
                startProgressTracker()
            }
        }
    }

    fun toggleLike(trackId: String) {
        val currentSet = _likedTracks.value.toMutableSet()
        if (currentSet.contains(trackId)) {
            currentSet.remove(trackId)
        } else {
            currentSet.add(trackId)
        }
        _likedTracks.value = currentSet
    }

    fun skipNext() {
        val currentResults = _searchResults.value
        val currentIndex = currentResults.indexOfFirst { it.id == _currentTrack.value.id }
        if (currentIndex != -1 && currentIndex < currentResults.size - 1) {
            playTrack(currentResults[currentIndex + 1])
        } else if (currentResults.isNotEmpty()) {
            playTrack(currentResults[0])
        }
    }

    fun skipPrevious() {
        val currentResults = _searchResults.value
        val currentIndex = currentResults.indexOfFirst { it.id == _currentTrack.value.id }
        if (currentIndex > 0) {
            playTrack(currentResults[currentIndex - 1])
        } else if (currentResults.isNotEmpty()) {
            playTrack(currentResults.last())
        }
    }

    fun seekTo(progress: Float) {
        val player = mediaPlayer ?: return
        val pos = (progress * player.duration).toInt()
        player.seekTo(pos)
        _playbackProgress.value = progress
        _playbackPositionText.value = formatMs(pos)
    }

    private fun startProgressTracker() {
        progressTrackerJob?.cancel()
        progressTrackerJob = viewModelScope.launch {
            while (true) {
                mediaPlayer?.let { player ->
                    if (player.isPlaying && player.duration > 0) {
                        val pos = player.currentPosition
                        val dur = player.duration
                        _playbackProgress.value = pos.toFloat() / dur.toFloat()
                        _playbackPositionText.value = formatMs(pos)
                    }
                }
                delay(1000)
            }
        }
    }

    private fun stopProgressTracker() {
        progressTrackerJob?.cancel()
        progressTrackerJob = null
    }

    private fun formatMs(ms: Int): String {
        val totalSecs = ms / 1000
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        return String.format("%d:%02d", mins, secs)
    }

    override fun onCleared() {
        super.onCleared()
        stopProgressTracker()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
