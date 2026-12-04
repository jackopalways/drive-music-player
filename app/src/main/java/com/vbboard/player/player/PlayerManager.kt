package com.vbboard.player.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.vbboard.player.data.DriveRepository

/**
 * Thin wrapper around ExoPlayer that injects the Drive bearer token
 * into every media HTTP request so private Drive files can stream.
 */
@OptIn(UnstableApi::class)
class PlayerManager(context: Context, private val repo: DriveRepository) {

    private val httpFactory = DefaultHttpDataSource.Factory()
        .setConnectTimeoutMs(20_000)
        .setReadTimeoutMs(20_000)
        .setAllowCrossProtocolRedirects(true)

    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
        .build()

    fun play(trackId: String, token: String) {
        httpFactory.setDefaultRequestProperties(
            mapOf("Authorization" to "Bearer $token")
        )
        val item = MediaItem.fromUri(repo.streamUrl(trackId))
        player.setMediaItem(item)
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
