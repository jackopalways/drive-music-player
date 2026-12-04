# VibeBoard — AI Music Player (Google Drive link player)

A dark, purple (`#8A2BE2`) Jetpack Compose music player. Paste a Google Drive
share link and it plays immediately — **no OAuth, no API key, no Google Cloud setup**.
UI modelled on the `ui.png` design board.

## How it works
Paste a link like:
- `https://drive.google.com/file/d/<FILE_ID>/view?usp=sharing`
- `https://drive.google.com/open?id=<FILE_ID>`
- a public **folder** link: `https://drive.google.com/drive/folders/<FOLDER_ID>`
- or just a raw file ID

The app extracts the ID and streams via
`https://drive.usercontent.google.com/download?id=<ID>&export=download`.

> The item must be shared as **"Anyone with the link"**. Private files cannot
> be read without login/API keys, so they will fail to play.

## Features (v1)
- Paste-a-link add flow on Home and Library (single file, multiple links, or a public folder)
- Streaming playback with ExoPlayer (Media3), HTTP range seeking supported
- Now Playing screen with seek bar + controls + AI lyric panel
- Saved links persist locally between launches (SharedPreferences)
- Automatic APK build + public direct download link via GitHub Actions

## Build the APK (GitHub Actions)
```bash
cd drive-music-player
git init && git add . && git commit -m "Initial VibeBoard app"
git branch -M main
git remote add origin git@github.com:<you>/<repo>.git
git push -u origin main
```
Then in the repo: **Actions → Build APK**. When it finishes, a **Release** is
created and the run summary shows the direct link:
```
https://github.com/<you>/<repo>/releases/download/build-<run>/app-debug.apk
```
Keep the repo **Public** if you want the link to open without a GitHub login.

## Limitations
- Only publicly shared ("Anyone with the link") Drive items can be streamed.
- Folder support uses the public `embeddedfolderview` page (best effort). If it
  ever breaks, paste individual file links instead.
- Very large files may hit Google's virus-scan interstitial; audio files are
  usually fine.
- Background playback / media notification not implemented yet (foreground only).

## Project structure
```
app/src/main/java/com/vbboard/player/
  MainActivity.kt
  MainViewModel.kt
  data/DriveLink.kt        # link -> file id -> stream url
  data/LinkRepository.kt   # resolve links/folders + persist
  data/DriveTrack.kt
  player/PlayerManager.kt  # ExoPlayer, direct streaming
  ui/VibeApp.kt            # navigation
  ui/HomeScreen.kt
  ui/LibraryScreen.kt
  ui/NowPlayingScreen.kt
  ui/Components.kt
  ui/theme/Theme.kt
```

## Local build (optional)
```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
