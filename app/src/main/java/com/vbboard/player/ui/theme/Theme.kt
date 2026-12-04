package com.vbboard.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF8A2BE2)
val PurpleDeep = Color(0xFF6C5CE7)
val Bg = Color(0xFF0B0B10)
val BgTop = Color(0xFF140A26)
val Surface1 = Color(0xFF15131F)
val Surface2 = Color(0xFF1E1B2B)
val TextPrimary = Color(0xFFF3F0FF)
val TextSecondary = Color(0xFF9A94B8)
val AccentPink = Color(0xFFFF6BD6)

private val VibeColorScheme = darkColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    secondary = PurpleDeep,
    onSecondary = Color.White,
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary
)

@Composable
fun VibeBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VibeColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
