package com.vbboard.player.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vbboard.player.MainViewModel

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val NOW_PLAYING = "now"
}

@Composable
fun VibeApp(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                state = state,
                onOpenLibrary = { nav.navigate(Routes.LIBRARY) },
                onOpenNow = { nav.navigate(Routes.NOW_PLAYING) },
                onPlayTrack = { vm.playTrack(it) },
                onToggle = { vm.togglePlay() },
                onAddLink = { vm.addLink(it) }
            )
        }
        composable(Routes.LIBRARY) {
            LibraryScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onPlay = { vm.playTrack(it) },
                onRemove = { vm.removeTrack(it) },
                onOpenNow = { nav.navigate(Routes.NOW_PLAYING) },
                onToggle = { vm.togglePlay() },
                onAddLink = { vm.addLink(it) }
            )
        }
        composable(Routes.NOW_PLAYING) {
            NowPlayingScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onToggle = { vm.togglePlay() },
                onSeek = { vm.seekTo(it) }
            )
        }
    }
}
