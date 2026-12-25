# MovieFlix — Jetpack Compose Video Streaming App

Modern dark-violet **Jetpack Compose** Android app inspired by MovieFlix UI, powered by your **Cloudflare Worker + Backblaze B2** video backend.

## Backend (Pre-Connected)
- **API Base URL:** `https://b2-video-hub.treeklyz.workers.dev`
- **Upload & Folder Dashboard:** https://b2-video-hub.treeklyz.workers.dev
- **Endpoints Used:**
  - `GET /health`
  - `GET /api/folders` (mapped to **Channels**)
  - `GET /api/videos` / `GET /api/videos?folder=...`
  - `GET /stream/<folder>/<file>` (HTTP 206 Range seeking)

## Features
- **Home:** Hero banner carousel (`WATCH NOW`), live Channels (Folders) row, Latest Videos 3-column grid, dynamic per-Channel rows
- **Channels:** 2-column rich folder grid with filter chips & dedicated Channel Detail view
- **Video Detail:** Backdrop header, metadata badges, expandable details, Watch Now / Resume / Download, Share, Favorite, Copy URL
- **ExoPlayer (Media3):** Custom controls, fullscreen landscape toggle, ±10s seek, playback speed (`0.5x–2x`), aspect resize, auto-saved watch progress
- **Search:** Live search across video titles & channel folders with popular search chips
- **Downloads:** Real resumable offline video downloader with Pause / Resume / Delete, offline playback, and storage meter
- **My Library:** Saved Favorites & Watch History tabs
- **Settings:** Change Cloudflare Worker API URL dynamically & clear thumbnail cache

## APK Build (GitHub Actions)
Every push to `main` runs `.github/workflows/build-apk.yml`, builds `MovieFlix-debug.apk`, uploads it as an Artifact, and updates the `latest` Release.
