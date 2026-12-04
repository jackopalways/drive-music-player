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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onSignIn: () -> Unit,
    onBack: () -> Unit,
    onPlay: (DriveTrack) -> Unit,
    onRemove: (DriveTrack) -> Unit,
    onOpenNow: () -> Unit,
    onToggle: () -> Unit,
    onAddLink: (String) -> Unit
) {
    var link by remember { mutableStateOf("") }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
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
                        if (state.tracks.isNotEmpty()) "${state.tracks.size} tracks added"
                        else "Add tracks from a share link",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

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
                Spacer(Modifier.height(8.dp))
                Text(state.error, color = Purple, fontSize = 12.sp)
            }

            Spacer(Modifier.height(10.dp))
            SignInOption(signedIn = state.signedIn, onSignIn = onSignIn)

            Spacer(Modifier.height(12.dp))

            if (state.tracks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.MusicOff, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("No tracks yet", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Paste a Google Drive link above to add music.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.tracks, key = { it.id }) { track ->
                        TrackRow(
                            track = track,
                            active = state.current?.id == track.id,
                            playing = state.playing,
                            onClick = { onPlay(track) },
                            onRemove = { onRemove(track) }
                        )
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
