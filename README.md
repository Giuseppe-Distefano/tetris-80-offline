# Tetris '80 — Offline Android Edition

**Release Version:** `0.0.7`  
**Platform:** Android 8.0+ (API 26–35) • 100% Offline • Native Kotlin & Jetpack Compose

> [!IMPORTANT]
> **Disclaimer — Vibe Coding:**  
> All code, tests, architecture, and documentation in this repository were created entirely through **vibe coding** using **Gemini Carbon** and **Gemini Neon**.

---

## Overview

**Tetris '80** is a clean, lightweight, offline-only Android smartphone app built to faithfully recreate the gameplay dynamics and scoring rules of the classic 1980s Tetris (1989 Nintendo standard), paired with a modern, battery-friendly dark OLED interface and responsive touchscreen controls.

Designed for personal sideloading (`~1.2 MB` release APK), it requires no internet access, no Play Services, and contains no audio assets or heavyweight game-engine runtimes.

---

## Key Features

### Classic 1980s Gameplay & Scoring
- **Authentic 1980s Scoring:** `40 / 100 / 300 / 1200 × (level + 1)` for 1, 2, 3, and 4 simultaneous lines (*Tetris*), plus `+1` per cell soft-dropped.
- **Selectable Starting Speed (Level 0–19):** Start calmly at Level 0 (`800 ms/row`) or jump straight into high-speed play up to Level 19 (`33 ms/row`), advancing automatically every 10 cleared lines along the classic NES gravity curve.
- **Lock Delay & Spawn Grace Window:** A `500 ms` grace window upon landing—and also when a newly spawned piece overlaps a nearly full stack—lets you slide horizontally or rotate into an open spot before locking or triggering *Game Over* (with a move-reset cap to prevent infinite stalling).
- **Next 3 Preview:** Displays the next three upcoming tetrominoes in order.

### Ergonomic Portrait Layout & Touch Controls
- **Right Side:** Pause button at the top-right and the `10 × 20` game grid aligned on the right.
- **Left Side:** Tappable **Hold** box (empty at game start, swap once per dropped piece), Next 3 block queue, Level / Lines / Active Timer readout, and Current Score + All-Time Best anchored at the bottom-left.
- **Intuitive Gestures:**
  - **Swipe / drag left or right:** Move the falling piece horizontally (supports both single flicks and smooth column-by-column dragging).
  - **Swipe / drag down (Progressive Soft Drop):** Smoothly controls fall speed based on drag distance (`160 ms/row` gentle to `55 ms/row` brisk) and lets you slide left or right without lifting your finger to tuck the piece into a gap at the bottom.
  - **Tap on grid:** Rotate the piece 90° clockwise.
  - **Swipe up (Hard Drop):** Instantly snaps and locks the piece (enabled by default; toggleable in Settings).

### Offline Quality-of-Life Features
- **Pause Menu & Save/Resume:** Choose to *Resume*, *Abandon & Save State* (prompting to resume or start fresh next time), or *Abandon Without Saving*.
- **Emergency Background Auto-Save:** Automatically pauses and atomically snapshots an active game if a call arrives, the screen locks, or Android backgrounds the app.
- **Completed-Match History & Extended Stats:** Records only finished games (*Game Over*) in local SQLite (Room), tracking **start date/time**, **effective active gameplay duration in seconds** (excluding pauses and saved breaks), score, start/reached levels, lines cleared, and *Tetris* count/rate.
- **Local JSON Backup (Export / Import):** Export and re-import your match history with automatic duplicate detection—ideal for switching phones without cloud sync.
- **Calibrated Haptic Feedback & Optional Ghost Piece:** Toggleable from the dedicated **Settings** screen or the in-game Pause menu.
- **Minimal Home & Dedicated Settings Screen:** Home stays focused on Play, Best Score, History, and Settings; Language, Starting Level (`0–19`), and Game Options live in a clean Settings section.
- **Multi-Language Support (12 Languages):** Automatically follows the device language (falling back to English if unsupported) with instant in-app switching across English, Italiano, Español, Français, Deutsch, Português, 中文 (简体), 日本語, 한국어, العربية, हिन्दी, and Русский.
- **Interactive Hands-On Tutorial:** Automatically launches on first install and is always reachable from Home or the in-game **`(?)`** button (pausing any active match safely). Guides the player through 7 interactive practice steps (HUD, movement, rotation, progressive Soft Drop, Hold, Hard Drop, and a 4-line Tetris scoring demo) with an always-available Skip button.
- **Pro Learning / Strategy Academy:** Dedicated offline learning section accessible from Home featuring **7 competitive Tetris strategies** (*Right-Well Tetris Stacking, Flat Stacking & No Dependencies, Controlled Skimming, Tucks & Lock-Delay Slides, Next-3 + Hold Synergy, Downstacking & Digging Holes, High-Speed Center-High Contour*), each paired with a crisp interactive animated demo player (Play/Pause, Replay, Step-by-Step) and structured explanations in all 12 supported languages.

---

## Tech Stack

- **Kotlin 2.1** & **Jetpack Compose** (`Canvas` 2D hardware-accelerated rendering)
- **Room (SQLite)** with KSP for match history
- **Jetpack DataStore** for lightweight preferences
- **Kotlinx Serialization** for atomic saved-state snapshots and JSON history backups
- **JUnit 4 & Kotlinx Coroutines Test** for pure-JVM engine, persistence, and 50-game fuzz stress tests

---

## Documentation

- **Build, Test, Emulator & Sideloading Guide:** [DEVELOPMENT.md](DEVELOPMENT.md)
- **Technical Architecture & Engine Specification:** [docs/TECHNICAL_DOCS.md](docs/TECHNICAL_DOCS.md)
