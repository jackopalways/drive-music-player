package com.vbboard.player

import android.app.Application
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.vbboard.player.data.AuthStore
import com.vbboard.player.data.DriveLink
import com.vbboard.player.data.DriveRepository
import com.vbboard.player.data.DriveResult
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.data.LinkRepository
import com.vbboard.player.player.PlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executor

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

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var pendingTrack: DriveTrack? = null

    private val playerListener = object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            _state.value = _state.value.copy(
                playing = false,
                error = "Playback failed. Check that the file is shared " +
                    "\"Anyone with the link\" or that you are signed in to Drive."
            )
        }
    }

    init {
        _state.value = _state.value.copy(tracks = repo.loadSaved())

        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(playerListener)
                pendingTrack?.let { track ->
                    pendingTrack = null
                    playNow(track)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = "Could not connect to the playback service."
                )
            }
        }, Executor { it.run() })

        viewModelScope.launch {
            while (true) {
                refreshPosition()
                delay(500)
            }
        }
    }

    private fun refreshPosition() {
        val c = controller
        val duration = c?.duration ?: 0L
        _state.value = _state.value.copy(
            positionMs = (c?.currentPosition ?: 0L).coerceAtLeast(0L),
            durationMs = if (duration > 0) duration else 0L,
            playing = c?.isPlaying == true
        )
    }

    /* ---------- Google Sign-In ---------- */

    fun onSignedIn(refresh: Boolean = true) {
        _state.value = _state.value.copy(signedIn = true, error = null)
        if (refresh) loadDriveTracks()
    }

    fun onSignInFailed(message: String = "Google sign-in failed.") {
        _state.value = _state.value.copy(error = message)
    }

    fun loadDriveTracks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, notice = null)

            when (val result = driveRepo.listAudio()) {
                is DriveResult.NeedsPermission -> _state.value = _state.value.copy(
                    loading = false,
                    error = result.message
                )

                is DriveResult.Failed -> _state.value = _state.value.copy(
                    loading = false,
                    error = result.message
                )

                is DriveResult.Success -> {
                    val driveTracks = result.tracks

                    val existing = _state.value.tracks
                    val seen = existing.map { it.id }.toHashSet()
                    val added = driveTracks.filter { seen.add(it.id) }
                    val updated = existing + added
                    if (added.isNotEmpty()) repo.save(updated)

                    _state.value = _state.value.copy(
                        loading = false,
                        tracks = updated,
                        error = if (driveTracks.isEmpty())
                            "No audio files found in your Drive." else null,
                        notice = if (added.isNotEmpty())
                            "Linked ${added.size} Drive track(s)." else null
                    )
                }
            }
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

        val c = controller
        if (c == null) {
            pendingTrack = track
            return
        }

        if (track.needsAuth) {
            viewModelScope.launch {
                val token = driveRepo.getAccessToken()
                if (token == null) {
                    _state.value = _state.value.copy(
                        error = "Please sign in with Google to play this Drive file."
                    )
                } else {
                    AuthStore.token = token
                    playNow(track)
                }
            }
        } else {
            AuthStore.token = null
            playNow(track)
        }
    }

    private fun playNow(track: DriveTrack) {
        val c = controller ?: return
        val uri = if (track.needsAuth) DriveLink.authStreamUrl(track.id)
        else DriveLink.streamUrl(track.id)

        val item = MediaItem.Builder()
            .setUri(uri)
            .setMediaId(track.id)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.displayName)
                    .setArtist("Google Drive")
                    .build()
            )
            .build()

        c.setMediaItems(listOf(item), 0, 0)
        c.prepare()
        c.play()
    }

    fun togglePlay() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun seekTo(ms: Long) {
        controller?.seekTo(ms)
    }

    fun removeTrack(track: DriveTrack) {
        val updated = _state.value.tracks.filterNot { it.id == track.id }
        repo.save(updated)
        _state.value = _state.value.copy(tracks = updated)
    }

    override fun onCleared() {
        super.onCleared()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}
