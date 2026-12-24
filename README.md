# HyperGallery

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Android SDK](https://img.shields.io/badge/Android-API%2026%2B%20(8.0%2B)-3DDC84.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg)](https://kotlinlang.org/)

HyperGallery is a fast, private, offline-first Android gallery application built with Kotlin and Jetpack Compose for local photo and video management.

---

## Features

* **Editorial & Darkroom UI:** Custom light, dark, AMOLED black, monochrome, and Android 12+ Material You themes with a configurable **Floating** (default) or **Flat** navigation bar.
* **Smart Timeline Filtering:** Instant one-tap filtering directly on the main photo timeline (`All`, `Photos`, `Videos`, `Screenshots`, `RAW`, `GIF`) alongside fast file search.
* **Albums & Folder Browser:** Custom album sorting, pinned albums, custom covers, excluded folders, and direct storage folder browsing.
* **Local Archive & Tools Hub:** At-a-glance storage and media breakdown with quick access to **Locked Vault** (PIN / biometric), **Trash**, **Duplicate Detector**, and **Memories** (with home screen widget and notifications).
* **Built-in Photo & EXIF Editor:** Crop, adjust, and edit image metadata directly on-device without uploading anything to the cloud.
* **In-App Self-Updater:** Automatically checks GitHub Releases on launch, downloads the signed APK with live progress, requests install permission if needed, and launches the Android installer.
* **Rich Media Support:** Smooth Media3 (ExoPlayer) video playback, GIF and AVIF decoding, zoom/rotate gestures, filmstrip scrubbing, and technical format/resolution badges.

---

## Tech Stack

* **Platform:** Android (`minSdk 26`, `compileSdk 35`, `targetSdk 35`)
* **Language & UI:** Kotlin, Jetpack Compose, Material 3
* **Media & Storage:** Android MediaStore, Scoped Storage, Coil 3 (Compose + GIF), Media3 ExoPlayer, AndroidX ExifInterface, libavif (`org.aomedia.avif.android`)
* **Privacy:** All media stays 100% local on-device — network access is used solely for optional GitHub Releases update checks and APK downloads.

---

## Project Structure

```text
hypergallery/
├── app/
│   └── src/main/
│       ├── java/com/nicemensclub/hypergallery/
│       │   ├── data/       # MediaStore, Album, Trash, Vault, DuplicateDetector, Preferences
│       │   ├── decoder/    # AVIF Coil decoder
│       │   └── ui/         # Compose screens, theme, chrome, motion, editor, video player
│       └── res/            # Layouts, drawables, widget resources, localized strings
├── gradle/                 # Gradle wrapper
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                 # GNU General Public License v3.0
└── README.md
```

---

## Build

```bash
./gradlew :app:assembleDebug
```

---

## License

This project is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for full terms and conditions.
