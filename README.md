# VibeBoard — AI Music Player (Google Drive)

A dark, purple (`#8A2BE2`) Jetpack Compose music player. You can add music in
**two ways**, no API key is typed into the app:

1. **Paste a Google Drive share link** — works instantly, zero setup.
2. **Sign in with Google** — lists all audio files from your own Drive
   (needs a one-time Google Cloud setup, see below).

## 1) Paste-a-link mode (no setup at all)
Paste a link like:
- `https://drive.google.com/file/d/<FILE_ID>/view?usp=sharing`
- `https://drive.google.com/open?id=<FILE_ID>`
- a public **folder** link: `https://drive.google.com/drive/folders/<FOLDER_ID>`
- or just a raw file ID

The item must be shared as **"Anyone with the link"**.

## 2) Sign-in mode (optional, one-time setup)
Tap **Sign in with Google to list Drive music**. Requires a Google Cloud project:

1. Enable the **Google Drive API**.
2. **OAuth consent screen** → add scope
   `https://www.googleapis.com/auth/drive.readonly`
   (while in *Testing*, add your Google account under **Test users**).
3. **Credentials → Create → OAuth client ID → Android**
   - Package name: `com.vbboard.player`
   - SHA‑1: copy from the GitHub Actions run summary (the debug keystore is
     cached, so it stays stable across builds).
4. Rebuild, install, sign in.

> Sign-in lists private files with the `drive.readonly` scope; the app streams
> them with a bearer token. If sign-in errors, the package name or SHA‑1 does
> not match the registered OAuth client.

## Build the APK (GitHub Actions)
```bash
git push -u origin main
```
**Actions → Build APK**. When it finishes, a **Release** is created and the run
summary shows the direct link:
```
https://github.com/<you>/<repo>/releases/download/build-<run>/app-debug.apk
```

## Limitations
- Link mode needs the item shared as "Anyone with the link".
- Folder support uses the public `embeddedfolderview` page (best effort).
- Background playback / media notification not implemented (foreground only).

## Project structure
```
app/src/main/java/com/vbboard/player/
  MainActivity.kt
  MainViewModel.kt
  data/DriveLink.kt          # link -> file id -> stream url
  data/LinkRepository.kt     # resolve links/folders + persist
  data/DriveRepository.kt    # sign-in: list Drive audio
  data/DriveTrack.kt
  player/PlayerManager.kt    # ExoPlayer (public + token streaming)
  ui/VibeApp.kt              # navigation + Google Sign-In
  ui/HomeScreen.kt
  ui/LibraryScreen.kt
  ui/NowPlayingScreen.kt
  ui/Components.kt
  ui/theme/Theme.kt
```
