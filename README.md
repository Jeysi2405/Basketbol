# Basketbol

A minimal, clean NBA live scores, box scores, standings, and teams app for Android built with Jetpack Compose.

## Download

- **Latest APK**: [Download from GitHub Releases](https://github.com/Jeysi2405/Basketbol/releases/latest) (`Basketbol-v1.6.apk`)
- **Requirements**: Android 7.0 (API 24) or higher
- **In-app Updates**: Once installed, open **Settings → Check for updates** to download and install newer GitHub releases directly inside the app.

## Features

- **Games**: Live, scheduled, and final NBA matchups with `All / Live / Final` filters, pull-to-refresh, favorite team pinning, and optional spoiler-free score hiding.
- **Box Score**: Flat, aligned `PLAYER | MIN | PTS | REB | AST` table with an Away/Home switcher, tap-to-sort stat columns, and starter/bench separation.
- **Standings**: Eastern and Western conference tables with `W-L`, `PCT`, `GB`, playoff/play-in cutoff lines, and favorite team highlighting.
- **Teams**: All 30 NBA teams with instant search by name, city, or abbreviation.
- **Profile**: Local on-device profile (display name and favorite team) with `.json` backup export and import so you can restore your profile and settings anytime after reinstalling or switching devices.
- **Settings**: System / Light / Dark theme override, configurable live score polling (`15s`, `20s`, `60s`, `Off`), default start tab, spoiler-free mode, and multi-connection GitHub Releases APK updater.

## Tech Stack

- **UI**: Kotlin, Jetpack Compose, Material 3 (adaptive monochrome Light & Dark theme)
- **Architecture**: MVVM (`AndroidViewModel`, `StateFlow`)
- **Networking & Images**: Retrofit 3, OkHttp 4 (4-chunk parallel ranged APK downloader), Gson, Coil
- **Persistence & Backup**: `SharedPreferences` + Storage Access Framework (`.json` export/import)

## Build from Source

### Prerequisites

- Android Studio (JDK 11+)
- Android SDK (`compileSdk 37`, `minSdk 24`)

### Commands

```powershell
# Build debug APK
.\gradlew.bat :app:assembleDebug

# Run unit tests
.\gradlew.bat :app:testDebugUnitTest
```

### Configuration

- **In-app Updates**: `GITHUB_REPO` in `app/build.gradle.kts` defaults to `"Jeysi2405/Basketbol"`.

## Versioning & Releases

Each release follows a consistent naming convention so the in-app GitHub Releases updater detects and installs updates cleanly:

- **`versionName`**: `<major>.<minor>` (e.g. `1.6`, next release `1.7`)
- **`versionCode`**: Increment by `1` for every release (`1` → `2` → `3` → `4` → `5` → `6` → `7`)
- **GitHub Tag**: `v<versionName>` (e.g. `v1.6`)
- **APK Asset Name**: `Basketbol-v<versionName>.apk` (e.g. `Basketbol-v1.6.apk`)

## Data Source & Disclaimer

Matchups, standings, team rosters, and box scores are fetched from ESPN's public API. Basketbol is an unofficial, independent project and is not affiliated with or endorsed by the NBA or ESPN.

## License

Licensed under the [MIT License](LICENSE).
