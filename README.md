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

1. Go to [console.cloud.google.com](https://console.cloud.google.com/) and create
   (or pick) a project.
2. **APIs & Services → Library** → enable **Google Drive API**.
3. **APIs & Services → OAuth consent screen**
   - User type: **External**, publishing status **Testing**.
   - Scope: add `https://www.googleapis.com/auth/drive.readonly`.
   - **Test users** → add *your own* Google account. Without this, Google blocks
     the consent screen with *"Access blocked: app hasn't been verified"*.
4. **APIs & Services → Credentials → Create credentials → OAuth client ID → Android**
   - Package name: `com.vbboard.player`
   - SHA‑1: **`6C:05:EC:ED:E5:CC:E5:12:CF:92:88:9E:85:B7:1A:BF:E6:90:D3:B2`**

   The same value is always printed on the **`latest` release page** (release
   body) and in the Actions run summary. The debug keystore is cached and
   synced between both locations Gradle uses, so it does **not** change between
   builds — register it once.
5. Rebuild, install, sign in.

> **If sign-in fails:** status `DEVELOPER_ERROR` (code 10) means the package
> name or SHA‑1 does not match a registered Android OAuth client. The app now
> prints the exact reason on screen instead of failing silently.


## Build the APK (GitHub Actions)
```bash
git push -u origin main
```
**Actions → Build APK**. On success a **Release** is created. Two links:

- Stable (always newest): `https://github.com/<you>/<repo>/releases/download/latest/app-debug.apk`
- This build: `https://github.com/<you>/<repo>/releases/download/build-<run>/app-debug.apk`

Both are also printed in the run **Summary**.

## Background playback
Playback runs in a foreground `MediaSessionService` (`player/PlaybackService.kt`),
so music keeps playing when you leave the app and a media notification with
play/pause/seek controls appears. Private Drive files are streamed with the
bearer token via `data/AuthStore.kt`.

## Limitations
- Link mode needs the item shared as "Anyone with the link".
- Folder support uses the public `embeddedfolderview` page (best effort).
- Next / Previous are not wired to a queue yet (single-track playback).

## Project structure
```
app/src/main/java/com/vbboard/player/
  MainActivity.kt
  MainViewModel.kt            # talks to MediaController
  data/DriveLink.kt           # link -> file id -> stream url
  data/LinkRepository.kt      # resolve links/folders + persist
  data/DriveRepository.kt     # sign-in: list Drive audio
  data/AuthStore.kt           # bearer token for the service
  data/DriveTrack.kt
  player/PlaybackService.kt   # MediaSessionService (background + notification)
  ui/VibeApp.kt               # navigation + Google Sign-In
  ui/HomeScreen.kt
  ui/LibraryScreen.kt
  ui/NowPlayingScreen.kt
  ui/Components.kt
  ui/theme/Theme.kt
```
