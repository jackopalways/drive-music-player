package com.vbboard.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vbboard.player.UiState
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.ui.theme.AccentPink
import com.vbboard.player.ui.theme.Purple
import com.vbboard.player.ui.theme.PurpleDeep
import com.vbboard.player.ui.theme.Surface1
import com.vbboard.player.ui.theme.Surface2
import com.vbboard.player.ui.theme.TextPrimary
import com.vbboard.player.ui.theme.TextSecondary

private data class Sample(val title: String, val subtitle: String)

private val samples = listOf(
    Sample("Lofi Sanctuary", "AI Generated"),
    Sample("Focus Beat AI", "Deep work"),
    Sample("Ethereal Echoes", "Luna & The AI Ensemble"),
    Sample("Rainy Afternoon", "Adaptive mix")
)

@Composable
fun HomeScreen(
    state: UiState,
    onSignIn: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenNow: () -> Unit,
    onPlayTrack: (DriveTrack) -> Unit,
    onToggle: () -> Unit
) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 48.dp, bottom = 24.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("VB BOARD", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("AI Music", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                DriveChip(signedIn = state.signedIn, onClick = onSignIn)
            }

            Spacer(Modifier.height(24.dp))

            // Greeting
            Text("Hi, Subhankar", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Discover & mood", color = TextSecondary, fontSize = 14.sp)

            Spacer(Modifier.height(18.dp))

            // Mood detector card
            Surface(
                color = Surface1,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = Purple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mood Detector", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "How are you feeling today?\nLet AI match your vibe.",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MoodChip("Energetic", AccentPink)
                        MoodChip("Focused", Purple)
                        MoodChip("Melancholy", Color(0xFF5AA9FF))
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Weekly mix
            SectionHeader(
                title = "AI Weekly Mix",
                action = if (state.signedIn) "Library >" else "Connect >",
                onAction = { if (state.signedIn) onOpenLibrary() else onSignIn() }
            )
            Spacer(Modifier.height(12.dp))

            if (state.tracks.isNotEmpty()) {
                HorizontalTrackStrip(tracks = state.tracks.take(10), onPlay = onPlayTrack)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    samples.take(2).forEach { s ->
                        ArtTile(
                            title = s.title,
                            subtitle = s.subtitle,
                            accent = Purple,
                            onClick = { if (state.signedIn) onOpenLibrary() else onSignIn() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Personalized
            SectionHeader(
                title = "Personalized for You",
                action = if (state.signedIn) "Library >" else null,
                onAction = { onOpenLibrary() }
            )
            Spacer(Modifier.height(12.dp))

            when {
                state.loading -> InfoCard("Connecting to Google Drive...")
                state.tracks.isNotEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.tracks.take(6).forEach { track ->
                            TrackRow(
                                track = track,
                                active = state.current?.id == track.id,
                                playing = state.playing,
                                onClick = { onPlayTrack(track) }
                            )
                        }
                    }
                }
                state.signedIn -> InfoCard(state.error ?: "No audio files found in your Drive.")
                else -> ConnectCard(onSignIn = onSignIn)
            }

            Spacer(Modifier.height(26.dp))

            // AI Insights teaser
            Surface(
                color = Surface1,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Purple, PurpleDeep))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.GraphicEq, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Playlists & Insights", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Vibe map, acoustic personality & smart mixes", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (state.current != null) {
                MiniPlayer(
                    title = state.current.displayName,
                    playing = state.playing,
                    onClick = onOpenNow,
                    onToggle = onToggle
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DriveChip(signedIn: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (signedIn) Purple.copy(alpha = 0.18f) else Surface2,
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Cloud,
                null,
                tint = if (signedIn) Purple else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (signedIn) "Drive linked" else "Connect Drive",
                color = if (signedIn) TextPrimary else TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun InfoCard(text: String) {
    Surface(color = Surface1, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text,
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun ConnectCard(onSignIn: () -> Unit) {
    Surface(color = Surface1, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Cloud, null, tint = Purple, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Connect your Google Drive", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Sign in to stream your own music straight from Drive. Files stay in your account.",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onSignIn,
                colors = ButtonDefaults.buttonColors(containerColor = Purple),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Search, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign in with Google")
            }
        }
    }
}
