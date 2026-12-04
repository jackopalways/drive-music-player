package com.vbboard.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vbboard.player.UiState
import com.vbboard.player.data.DriveTrack
import com.vbboard.player.ui.theme.Purple
import com.vbboard.player.ui.theme.TextPrimary
import com.vbboard.player.ui.theme.TextSecondary

@Composable
fun LibraryScreen(
    state: UiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSignIn: () -> Unit,
    onPlay: (DriveTrack) -> Unit,
    onOpenNow: () -> Unit,
    onToggle: () -> Unit
) {
    GradientBackground {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(44.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, null, tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("My Drive Library", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (state.tracks.isNotEmpty()) "${state.tracks.size} tracks found"
                        else "Google Drive",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, null, tint = Purple)
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                !state.signedIn -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.CloudOff, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Drive not connected", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Sign in to list your Drive audio files.", color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onSignIn,
                            colors = ButtonDefaults.buttonColors(containerColor = Purple),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Sign in with Google") }
                    }
                }
                state.loading -> {
                    Text("Loading from Drive...", color = TextSecondary, modifier = Modifier.padding(top = 40.dp))
                }
                state.tracks.isEmpty() -> {
                    Text(
                        state.error ?: "No audio files found in your Drive.",
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 40.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.tracks, key = { it.id }) { track ->
                            TrackRow(
                                track = track,
                                active = state.current?.id == track.id,
                                playing = state.playing,
                                onClick = { onPlay(track) }
                            )
                        }
                    }
                }
            }

            if (state.current != null) {
                Spacer(Modifier.height(10.dp))
                MiniPlayer(
                    title = state.current.displayName,
                    playing = state.playing,
                    onClick = onOpenNow,
                    onToggle = onToggle
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}
