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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onToggle: () -> Unit,
    onAddLink: (String) -> Unit
) {
    var link by remember { mutableStateOf("") }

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
                Surface(
                    color = Purple.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.clickable { onOpenLibrary() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Cloud, null, tint = Purple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (state.tracks.isEmpty()) "No tracks" else "${state.tracks.size} tracks",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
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

            Spacer(Modifier.height(18.dp))

            // Paste Drive link
            AddLinkCard(
                value = link,
                onValueChange = { link = it },
                onAdd = {
                    onAddLink(link)
                    link = ""
                },
                loading = state.loading
            )

            if (state.error != null) {
                Spacer(Modifier.height(10.dp))
                Text(state.error, color = AccentPink, fontSize = 12.sp)
            } else if (state.notice != null) {
                Spacer(Modifier.height(10.dp))
                Text(state.notice, color = Purple, fontSize = 12.sp)
            }

            Spacer(Modifier.height(12.dp))
            SignInOption(signedIn = state.signedIn, onSignIn = onSignIn)

            Spacer(Modifier.height(26.dp))

            // Weekly mix
            SectionHeader(
                title = "AI Weekly Mix",
                action = "Library >",
                onAction = { onOpenLibrary() }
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
                            onClick = { onOpenLibrary() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Personalized
            SectionHeader(
                title = "Personalized for You",
                action = if (state.tracks.isNotEmpty()) "Library >" else null,
                onAction = { onOpenLibrary() }
            )
            Spacer(Modifier.height(12.dp))

            when {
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
                else -> InfoCard("Paste a Google Drive link above to add your music. No API key needed.")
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
