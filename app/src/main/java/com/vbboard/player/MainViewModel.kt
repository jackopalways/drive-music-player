package com.vbboard.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.data.LinkRepository
import com.vbboard.player.player.PlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val loading: Boolean = false,
    val tracks: List<DriveTrack> = emptyList(),
    val current: DriveTrack? = null,
    val playing: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null,
    val notice: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LinkRepository(app)
    private val playerManager = PlayerManager(app)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        val saved = repo.loadSaved()
        _state.value = saved.let { _state.value.copy(tracks = it) }

        playerManager.player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                _state.value = _state.value.copy(
                    playing = false,
                    error = "Playback failed. Make sure the Drive item is shared " +
                        "\"Anyone with the link\" and is an audio file."
                )
            }
        })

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

    fun addLink(input: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, notice = null)
            val resolved = repo.resolve(input)

            val existing = _state.value.tracks
            val existingIds = existing.map { it.id }.toHashSet()
            val added = resolved.filter { existingIds.add(it.id) }
            val updated = existing + added
            if (added.isNotEmpty()) repo.save(updated)

            _state.value = _state.value.copy(
                loading = false,
                tracks = updated,
                error = if (resolved.isEmpty())
                    "Could not read that link. Paste a Google Drive file/folder link " +
                        "that is shared as \"Anyone with the link\"." else null,
                notice = if (added.isNotEmpty()) "Added ${added.size} track(s) from Drive." else null
            )

            if (added.isNotEmpty() && _state.value.current == null) {
                playTrack(added.first())
            }
        }
    }

    fun playTrack(track: DriveTrack) {
        _state.value = _state.value.copy(current = track, error = null, notice = null)
        playerManager.play(track.id)
    }

    fun togglePlay() = playerManager.toggle()

    fun seekTo(ms: Long) = playerManager.seekTo(ms)

    fun removeTrack(track: DriveTrack) {
        val updated = _state.value.tracks.filterNot { it.id == track.id }
        repo.save(updated)
        _state.value = _state.value.copy(tracks = updated)
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
