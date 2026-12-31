# TaskPulse by Vivek Sharma

**Android Only** · Native Kotlin · Jetpack Compose · Material 3 · Jetpack Glance

> 📲 **Download the Android App:** [**Open the `download/` folder to get `TaskPulse-by-Vivek-Sharma.apk`**](https://github.com/Codester06/Task-Pulse-App-by-Vivek-Sharma/tree/main/download)  
> Direct file: [`download/TaskPulse-by-Vivek-Sharma.apk`](https://github.com/Codester06/Task-Pulse-App-by-Vivek-Sharma/blob/main/download/TaskPulse-by-Vivek-Sharma.apk) *(Android 8.0+ / Min SDK 26)*

TaskPulse is a native Android productivity app designed and created by **Vivek Sharma**. It combines daily compulsory tasks, flexible & fixed-window focus timers, a full-screen Work Log with 3,400 breathable micro-dots, a unified Reading Library & Quick Notes editor, categorized performance analytics, shareable social Story Cards, custom OLED ongoing notifications, Google Assistant App Actions, and rounded home screen widgets synced live with the app.

## What's New & Core Features

- **5 Progressive Rank App Layouts (`Settings → App Layout`):**
  - `Classic Hero · E-Rank` (default)
  - `Neon Pulse · C-Rank` (compact inline rank badge pills)
  - `Cyber Grid · B-Rank` (progress bar telemetry headers)
  - `Quantum Flow · A-Rank` (2-column telemetry strips & accent borders)
  - `Flashy Flare · S-Rank` (Command Center with 3-column telemetry strips & 4H focus goal deck)
  - Applied consistently across **Home**, **Daily**, **Work Log**, **Library**, **Schedule**, and **Stats**.
- **Work Log with 3,400 Breathable Micro-Dots & Exact Seconds:**
  - Full-screen overlay accessible from the Dashboard header icon.
  - Exact `50 × 68 = 3,400` micro-dot field that stays completely still when idle and breathes smoothly when logged ON.
  - 5 calm modes (**Breeze**, **Glow**, **Tide**, **Drift**, **Calm**), auto-bound to the active layout tier, plus 7 live effect color swatches.
  - Exact second-level precision across KPIs and session logs.
- **Unified Library & Notes Tab:**
  - Single **Library** bottom-nav tab with a sleek **Library | Notes** top switcher and matching bottom-right `+` floating action button.
  - **Library:** Auto Title Case formatting, live reading session timer, reading speed (`pg/h`), and per-book analytics.
  - **Quick Notes:** Search, category filters, pin/unpin, and a spacious **full-screen OLED writing canvas**.
- **Customizable Dashboard 3×2 Shortcuts Grid:**
  - Quick one-tap jumps (default: **Daily**, **Library**, **Notes**, **Schedule**, **Stats**, **Completion**) with smooth direct page scrolling.
  - Fully customizable in `Settings → Navigation`.
- **Mandatory Missed Task Reason Tracking:**
  - Prompts for a reason on launch for any incomplete past one-time task (quick chips like `No Time`, `Low Energy`, `Forgot`, `Health`, `Unplanned Work`, or custom text) and displays the saved reason right on the task card.
- **Performance Analytics & Branded Share Story Cards (`Stats`):**
  - Dedicated clickable sub-pages for **Completion Rate**, **Screen Time**, **Work Log** (7-day graph + exact seconds), and **Library Reading** (overall progress bar + vertical book completion bar graph + remaining pages).
  - Individual Share cards (`1080×1350`) and a top-right **Master Share** overview card (`1080×1920`) combining Completion, Screen Time, Work Log, Library Reading, Best Peak, and mini 7-day charts.
  - Cards dynamically match your active **App Font**, **Theme Preset**, **App Logo**, **Flex Name**, real name, and centered *"Designed & Created by Vivek Sharma"* credit.
- **Customization & Branding:**
  - **8 Theme Color Palettes** with dynamic light/dark high-contrast polarity.
  - **17 Offline Bundled Static Fonts** (`Settings → Font Style`).
  - **6 Selectable Organic Metaball Logos** (`Settings → App Logo`) with the **Quad Pulse** launcher icon.
  - **Profile Onboarding & Draft-until-Save Settings:** One-time name prompt on launch, editable **Your Name** & **Flex Name** in `Settings → Profile`, and changes only apply when tapping **Save & Back**.
- **Reminders, Notifications & Home Screen Widgets:**
  - Customizable daily incomplete-task reminder intervals (default every 2 hours) and custom ringtones.
  - Custom OLED ongoing notification layout with live `%` pill, accent-tinted progress bar, and task preview lines.
  - Android rounded home screen widget with live ticking chronometer and one-tap `↻` manual refresh button.
- **Google Assistant App Actions & App Shortcuts:**
  - Registered via `shortcuts.xml` for quick access to remaining tasks and adding tasks by long-pressing the app icon or opening via Assistant.
- **Complete Local JSON Backup & Restore:**
  - Exports and restores tasks, books, notes, work sessions, performance history, profile, shortcuts, logo, and reminder settings outside app storage.

## Tech Stack

- **Platform:** Android Only (Min SDK 26 / Android 8.0+, Target / Compile SDK 35)
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Widgets:** Jetpack Glance (`androidx.glance`)
- **Storage:** `SharedPreferences` + JSON (`org.json`) + `StateFlow` + Storage Access Framework (SAF)

## Build from Source

```bash
./gradlew assembleRelease
```

The release APK is generated at `app/build/outputs/apk/release/app-release.apk`.

---

### Download APK (Android Only)

- **Download Folder:** [`https://github.com/Codester06/Task-Pulse-App-by-Vivek-Sharma/tree/main/download`](https://github.com/Codester06/Task-Pulse-App-by-Vivek-Sharma/tree/main/download)
- **Direct APK File:** [`download/TaskPulse-by-Vivek-Sharma.apk`](https://github.com/Codester06/Task-Pulse-App-by-Vivek-Sharma/blob/main/download/TaskPulse-by-Vivek-Sharma.apk)

*Designed & Created by **Vivek Sharma***
