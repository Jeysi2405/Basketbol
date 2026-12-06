# Basketbol

A minimal, clean NBA live scores, box scores, standings, and teams app for Android built with Jetpack Compose.

## Download

- **Latest APK**: [Download from GitHub Releases](https://github.com/Jeysi2405/Basketbol/releases/latest) (`Basketbol-v2.1.apk`)
- **Requirements**: Android 7.0 (API 24) or higher
- **In-app Updates**: Once installed, open **Settings → Check for updates** to download and install newer GitHub releases directly inside the app.

## Features

- **Games**: Live, scheduled, and final NBA matchups with live-day polling, pull-to-refresh, date browsing, game odds, win probability, injuries, starters, bench players, and expandable player box scores.
- **Box Scores**: Away/Home team switcher, sorted stat columns, starter/bench separation, player avatars, highlight badges, and full player game stats.
- **Standings**: Eastern and Western conference tables, playoff/play-in cutoffs, NBA Cup standings, Play-In/Playoffs brackets, and clickable teams with historical season stats.
- **Teams**: All 30 NBA teams with instant search, live rosters, franchise achievements, logo history, and current, alternate, classic, and era jerseys.
- **Profile**: Local on-device profile with a display name, favorite team, favorite player, game-day and live-player notifications, and `.json` backup import/export.
- **Updates**: Automatic update checks, update reminders, an update notification badge, Settings tab badge, release notes, and in-app GitHub Releases APK downloads.
- **Settings**: System / Light / Dark themes, configurable live score polling, default start tab, update controls, credits, and legal information.

## What's New in v2.1

- App update reminder notifications that open directly to the Updates section in Settings.
- Update reminders toggle and a Settings tab badge dot when an update is ready.
- A Jerseys tab for every NBA team with Association, Icon, Statement, City, Classic, classic alternate, and historical era jersey previews.
- Prominent in-app update controls and automatic update checks on app launch.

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

- **`versionName`**: `<major>.<minor>` (current release: `2.1`)
- **`versionCode`**: Increment by `1` for every release (current: `12`)
- **GitHub Tag**: `v<versionName>` (current: `v2.1`)
- **APK Asset Name**: `Basketbol-v<versionName>.apk` (current: `Basketbol-v2.1.apk`)

## Data Source & Disclaimer

Matchups, standings, team rosters, and box scores are fetched from ESPN's public API. Basketbol is an unofficial, independent project and is not affiliated with or endorsed by the NBA or ESPN.

## License

Licensed under the [MIT License](LICENSE).
