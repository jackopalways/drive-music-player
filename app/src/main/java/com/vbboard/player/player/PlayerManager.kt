package com.vbboard.player.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.vbboard.player.data.DriveLink

/**
 * ExoPlayer wrapper that can stream
 *  - public Google Drive links (no auth), and
 *  - private Drive files when a bearer token is supplied.
 */
@OptIn(UnstableApi::class)
class PlayerManager(context: Context) {

    private val httpFactory = DefaultHttpDataSource.Factory()
        .setConnectTimeoutMs(20_000)
        .setReadTimeoutMs(20_000)
        .setAllowCrossProtocolRedirects(true)
        .setUserAgent("Mozilla/5.0 (Linux; Android) VibeBoard")

    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
        .build()

    /**
     * @param token null -> public share-link streaming (no auth header)
     *              non-null -> private Drive file streamed with Bearer token
     */
    fun play(trackId: String, token: String? = null) {
        httpFactory.setDefaultRequestProperties(
            if (token != null) mapOf("Authorization" to "Bearer $token") else emptyMap()
        )
        val url = if (token != null) DriveLink.authStreamUrl(trackId) else DriveLink.streamUrl(trackId)
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
    }

    fun toggle() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    fun positionMs(): Long = player.currentPosition.coerceAtLeast(0L)

    fun durationMs(): Long {
        val d = player.duration
        return if (d > 0) d else 0L
    }

    fun isPlaying(): Boolean = player.isPlaying

    fun release() {
        player.release()
    }
}
