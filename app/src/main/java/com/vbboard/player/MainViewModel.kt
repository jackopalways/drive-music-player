package com.vbboard.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.vbboard.player.data.DriveRepository
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.data.LinkRepository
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
    val error: String? = null,
    val notice: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LinkRepository(app)
    private val driveRepo = DriveRepository(app)
    private val playerManager = PlayerManager(app)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        _state.value = _state.value.copy(tracks = repo.loadSaved())

        playerManager.player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                _state.value = _state.value.copy(
                    playing = false,
                    error = "Playback failed. Check that the file is shared " +
                        "\"Anyone with the link\" or that you are signed in to Drive."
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

    /* ---------- Google Sign-In ---------- */

    fun onSignedIn(refresh: Boolean = true) {
        _state.value = _state.value.copy(signedIn = true, error = null)
        if (refresh) loadDriveTracks()
    }

    fun onSignInFailed() {
        _state.value = _state.value.copy(
            error = "Google sign-in failed. Make sure the Drive API + OAuth client " +
                "are configured for package com.vbboard.player."
        )
    }

    fun loadDriveTracks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val driveTracks = driveRepo.listAudio()

            val existing = _state.value.tracks
            val seen = existing.map { it.id }.toHashSet()
            val added = driveTracks.filter { seen.add(it.id) }
            val updated = existing + added
            if (added.isNotEmpty()) repo.save(updated)

            _state.value = _state.value.copy(
                loading = false,
                tracks = updated,
                error = if (driveTracks.isEmpty())
                    "No audio files found in your Drive (or session expired)." else null,
                notice = if (added.isNotEmpty()) "Linked ${added.size} Drive track(s)." else null
            )
        }
    }

    /* ---------- Paste-a-link ---------- */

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

    /* ---------- Playback ---------- */

    fun playTrack(track: DriveTrack) {
        _state.value = _state.value.copy(current = track, error = null, notice = null)
        if (track.needsAuth) {
            viewModelScope.launch {
                val token = driveRepo.getAccessToken()
                if (token == null) {
                    _state.value = _state.value.copy(
                        error = "Please sign in with Google to play this Drive file."
                    )
                } else {
                    playerManager.play(track.id, token)
                }
            }
        } else {
            playerManager.play(track.id, null)
        }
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
