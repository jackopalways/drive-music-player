package com.vbboard.player.data

/**
 * Holds the current Google OAuth bearer token so the playback service's
 * data source can attach it to private Drive file requests.
 * Single process, so a simple shared object is enough.
 */
object AuthStore {
    @Volatile
    var token: String? = null
}
