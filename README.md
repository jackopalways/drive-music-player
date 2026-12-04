# VibeBoard — AI Music Player for Google Drive

A dark, purple (`#8A2BE2`) Jetpack Compose music player that streams audio
directly from your personal Google Drive. UI modelled on the `ui.png` design board.

## Features (v1)
- Mood / AI-styled home screen (Energetic · Focused · Melancholy)
- Google Sign-In with `drive.readonly` scope
- Lists audio files from your Drive (`mp3`, `m4a`, `aac`, `wav`, `flac`, `ogg`)
- Streams private Drive files with ExoPlayer (Media3) using the bearer token
- Now Playing screen with seek bar, controls, AI lyric panel
- Built automatically as an APK by GitHub Actions

## One-time setup

### 1. Create a GitHub repo and push this project
```bash
cd drive-music-player
git init
git add .
git commit -m "Initial VibeBoard app"
git branch -M main
git remote add origin https://github.com/<your-username>/<repo>.git
git push -u origin main
```

### 2. Let Actions build your APK
Open the repo → **Actions** → **Build APK** → wait for the green run.
Download the `VibeBoard-debug-apk` artifact. It contains `app-debug.apk`.

> The debug keystore is cached between runs, so the app signature (SHA-1)
> stays stable. This is important for Google Sign-In.

### 3. Register the app SHA-1 in Google Cloud
Every Actions run prints the SHA-1 in the run **Summary**. Copy it.

Then, in <https://console.cloud.google.com>:
1. Create a project (or pick one).
2. **APIs & Services → Library →** enable **Google Drive API**.
3. **OAuth consent screen**:
   - User type: **External** (or Internal if Google Workspace)
   - Add scope: `https://www.googleapis.com/auth/drive.readonly`
   - While in "Testing", add your own Google account under **Test users**.
4. **APIs & Services → Credentials → Create credentials → OAuth client ID**:
   - Application type: **Android**
   - Package name: `com.vbboard.player`
   - SHA-1: the fingerprint printed by the Actions run
5. (No client-ID string is required in the app for Android sign-in.)

### 4. Install and use
- Copy the APK to your phone and install it (allow "Install unknown apps").
- Open the app → tap **Connect Drive** → sign in with the Google account that
  has the audio files → your tracks appear under **Personalized for You**.

## Google Drive notes
- The Drive query finds files whose MIME type contains `audio` **or** whose name
  ends in a supported extension.
- Audio is streamed (not downloaded), so playback needs internet.
- If sign-in fails with `ApiException: 10 / DEVELOPER_ERROR`, the package name or
  SHA-1 does not exactly match the Android OAuth client you registered.
- If you see `access_denied`, add your account to **Test users** on the consent
  screen (or publish the app).

## Project structure
```
app/src/main/java/com/vbboard/player/
  MainActivity.kt          # Compose entry point
  MainViewModel.kt         # state + polling of player position
  data/DriveRepository.kt  # Google Drive REST calls + token
  data/DriveTrack.kt
  player/PlayerManager.kt  # ExoPlayer + auth header injection
  ui/VibeApp.kt            # navigation + Google Sign-In
  ui/HomeScreen.kt
  ui/LibraryScreen.kt
  ui/NowPlayingScreen.kt
  ui/Components.kt
  ui/theme/Theme.kt
```

## Not done yet (good next steps)
- Background playback + media notification (MediaSessionService)
- "Next / Previous" buttons wired to the queue
- Real Inter font, real album art thumbnails from Drive
- Real AI mood/playlist logic (currently UI-only placeholders)
- Release build with your own signed keystore (recommended before sharing)

## Local build (optional, needs Android Studio or Android SDK)
```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
