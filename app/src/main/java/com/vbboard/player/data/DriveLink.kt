package com.vbboard.player.data

/**
 * Helpers to turn a Google Drive share link into a streamable URL.
 * Works only for items shared as "Anyone with the link".
 * No OAuth, no API key required.
 */
object DriveLink {

    private val idPatterns = listOf(
        Regex("/file/d/([A-Za-z0-9_-]{20,})"),
        Regex("[?&]id=([A-Za-z0-9_-]{20,})"),
        Regex("/folders/([A-Za-z0-9_-]{20,})"),
        Regex("/d/([A-Za-z0-9_-]{20,})")
    )

    private val rawId = Regex("^[A-Za-z0-9_-]{20,}$")

    fun extractId(url: String): String? {
        val trimmed = url.trim()
        for (pattern in idPatterns) {
            pattern.find(trimmed)?.let { return it.groupValues[1] }
        }
        return if (rawId.matches(trimmed)) trimmed else null
    }

    fun isFolder(url: String): Boolean = url.contains("/folders/")

    fun streamUrl(id: String): String =
        "https://drive.usercontent.google.com/download?id=$id&export=download&confirm=t"

    /** Streams a private Drive file using the OAuth bearer token. */
    fun authStreamUrl(id: String): String =
        "https://www.googleapis.com/drive/v3/files/$id?alt=media"
}
