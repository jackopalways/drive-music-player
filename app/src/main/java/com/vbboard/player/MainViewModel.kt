package com.vbboard.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vbboard.player.data.DriveRepository
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.player.PlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val signedIn: Boolean = false,
    val loading: Boolean = false,
    val tracks: List<DriveTrack> = emptyList(),
    val current: DriveTrack? = null,
    val playing: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = DriveRepository(app)
    private val playerManager = PlayerManager(app, repo)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                _state.value = _state.value.copy(
                    positionMs = playerManager.positionMs(),
                    durationMs = playerManager.durationMs(),
                    playing = playerManager.isPlaying()
                )
                delay(500)
            }
        }
    }

    fun onSignedIn(refresh: Boolean = true) {
        _state.value = _state.value.copy(signedIn = true, error = null)
        if (refresh) loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val tracks = repo.listAudio()
            _state.value = _state.value.copy(
                loading = false,
                tracks = tracks,
                error = if (tracks.isEmpty())
                    "No audio found in Drive (or your session expired)." else null
            )
        }
    }

    fun playTrack(track: DriveTrack) {
        viewModelScope.launch {
            val token = repo.getAccessToken()
            if (token == null) {
                _state.value = _state.value.copy(error = "Please sign in with Google first.")
                return@launch
            }
            _state.value = _state.value.copy(current = track, error = null)
            playerManager.play(track.id, token)
        }
    }

    fun togglePlay() = playerManager.toggle()

    fun seekTo(ms: Long) = playerManager.seekTo(ms)

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
