# TaskPulse — Android Task & Productivity App

**Made by Vivek Sharma**

TaskPulse is a native Kotlin Android productivity app built with **Jetpack Compose**, **Material 3**, and **Jetpack Glance**. It combines daily compulsory tasks, flexible & fixed-window focus timers, a reading library with per-book analytics, categorized performance charts, live Screen Time tracking, 8 unique theme geometries, 5 structural Home layouts, 5 custom bottom navigation bars, and 8 interactive home screen widget styles.

## Features

- **Daily Compulsory Tasks:** Auto-reset every day with completion state and timer tracking kept separate from one-time tasks.
- **Duration & Time-Slot Timers:**
  - *Flexible Duration Mode:* Start, pause, resume anytime, and continue in overtime.
  - *Fixed Time-Slot Mode:* Enforces on-time starts with a 5-minute grace period and supports overtime.
- **5 Structural App Layouts** (`Settings → App Layout`):
  - Classic Hero, Bento Grid, Focus List, Spotlight Deck, and Day Timeline.
- **8 Theme Color Palettes** (`Settings → Theme Colors`):
  - Each theme applies its own unique card corner radius, border style, checkbox shape, and accent styling.
- **11 Offline Bundled Fonts** (`Settings → Font Style`):
  - Static TTF weights with live animated in-place preview (no app restart).
- **5 Unique Bottom Navigation Bars & 4 Animated Icon Packs** (`Settings → Navigation`):
  - Floating Pill, Split Action `+`, Orbit Bubbles, Neon Beam, and Pop Badge, plus Classic, Minimal, Geo Cyber, and Studio icon packs.
- **Reading Library & Per-Book Analytics:**
  - Auto Title Case formatting for titles and authors, default clean book icon, live reading session timer, reading speed (pg/h), 7-day Pages Read & Time Reading charts.
- **Categorized Performance Analytics (`Stats`):**
  - *Completion Graph:* 7D–Year timeframes with 8 chart styles (`Curve`, `Bars`, `Glow`, `Wave`, `Step`, `Dots`, `Meters`, `Rings`) and zigzag peak entry sweep.
  - *Screen Time:* Live `UsageStatsManager` 7-day usage, benchmarks with Peak Day date & year, and 30-day rolling trend.
  - *Period Breakdown:* Hybrid trend graph, Peak/Avg/Lowest KPIs, and 12-segment pill-meter matrix.
- **8 Home Screen Widget Styles:**
  - Default **Smoked Glass Dark**, Norfolk Week Strip, Minimal Paper Dots, Minimal Checklist, Compact Stats, Time Slots, Focus Timer, and Midnight Framed — synced live with the app and including one-tap Pin/Add support.
- **Local JSON Backup & Restore** (`Settings → Backup & Restore`):
  - Export all tasks, books, reading logs, performance history, and settings to a persistent `.json` file outside app storage (survives uninstalls), restore anytime, or wipe with **Clear Old Data**.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Widgets:** Jetpack Glance (`androidx.glance`)
- **Storage:** `SharedPreferences` + JSON serialization (`org.json`) + `StateFlow` + Storage Access Framework (SAF)
- **Min SDK:** 26 (Android 8.0) | **Target / Compile SDK:** 35

## Build

```bash
./gradlew assembleRelease
```

The release APK is generated at `app/build/outputs/apk/release/app-release.apk`.
