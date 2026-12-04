package com.vbboard.player.data

data class DriveTrack(
    val id: String,
    val name: String,
    val mimeType: String,
    val size: Long
) {
    val displayName: String
        get() = name.substringBeforeLast('.')
}
