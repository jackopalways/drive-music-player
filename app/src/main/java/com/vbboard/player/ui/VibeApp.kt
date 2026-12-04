package com.vbboard.player.ui

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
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

/** Maps Google Sign-In status codes to something the user can act on. */
private fun describeSignInError(code: Int): String = when (code) {
    4 -> "Google sign-in is required on this device."
    5 -> "That Google account is not usable on this device."
    7 -> "Network error during Google sign-in. Check your connection."
    8 -> "Internal error from Google Play services."
    10 -> "DEVELOPER_ERROR: package com.vbboard.player + this APK's SHA-1 are not " +
        "registered as an Android OAuth client in Google Cloud Console."
    12500 -> "Google sign-in failed (SIGN_IN_FAILED): the OAuth client is not " +
        "configured for this app."
    12501 -> "Google sign-in was cancelled."
    12502 -> "Google sign-in is already in progress."
    else -> "Google sign-in failed (status code $code)."
}

@Composable
fun VibeApp(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val context = LocalContext.current

    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> {
                try {
                    GoogleSignIn.getSignedInAccountFromIntent(result.data)
                        .getResult(ApiException::class.java)
                    vm.onSignedIn()
                } catch (e: ApiException) {
                    Log.e("VibeApp", "Google sign-in failed code=${e.statusCode}", e)
                    vm.onSignInFailed(describeSignInError(e.statusCode))
                } catch (e: Exception) {
                    Log.e("VibeApp", "Google sign-in failed", e)
                    vm.onSignInFailed(
                        "Google sign-in failed: ${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }

            Activity.RESULT_CANCELED ->
                vm.onSignInFailed("Google sign-in was cancelled. Nothing was changed.")

            else ->
                vm.onSignInFailed(
                    "Google sign-in failed (activity result code ${result.resultCode})."
                )
        }
    }

    val signIn: () -> Unit = {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DRIVE_SCOPE))
            .build()
        signInLauncher.launch(GoogleSignIn.getClient(context, options).signInIntent)
    }

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                state = state,
                onSignIn = signIn,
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
                onSignIn = signIn,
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
