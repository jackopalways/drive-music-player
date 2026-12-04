package com.vbboard.player.ui

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.vbboard.player.MainViewModel

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val NOW_PLAYING = "now"
}

private const val DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.readonly"

@Composable
fun VibeApp(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val nav = rememberNavController()

    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    .getResult(ApiException::class.java)
                vm.onSignedIn()
            } catch (e: Exception) {
                Log.e("VibeApp", "Google sign-in failed", e)
            }
        }
    }

    val signIn: () -> Unit = {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DRIVE_SCOPE))
            .build()
        signInLauncher.launch(GoogleSignIn.getClient(context, options).signInIntent)
    }

    LaunchedEffect(Unit) {
        val last = GoogleSignIn.getLastSignedInAccount(context)
        if (last != null) vm.onSignedIn(refresh = true)
    }

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                state = state,
                onSignIn = signIn,
                onOpenLibrary = { nav.navigate(Routes.LIBRARY) },
                onOpenNow = { nav.navigate(Routes.NOW_PLAYING) },
                onPlayTrack = { vm.playTrack(it) },
                onToggle = { vm.togglePlay() }
            )
        }
        composable(Routes.LIBRARY) {
            LibraryScreen(
                state = state,
                onBack = { nav.popBackStack() },
                onRefresh = { vm.loadTracks() },
                onSignIn = signIn,
                onPlay = { vm.playTrack(it) },
                onOpenNow = { nav.navigate(Routes.NOW_PLAYING) },
                onToggle = { vm.togglePlay() }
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
