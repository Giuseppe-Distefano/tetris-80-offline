# Technical Documentation — Tetris '80 Offline

## 1. Architecture Overview

Tetris '80 Offline is a lightweight, 100% offline native Android application built with **Kotlin**, **Jetpack Compose (`Canvas` 2D)**, **Room (SQLite)**, **DataStore Preferences**, and **Kotlinx Serialization**. It has no network permissions, no third-party game engine overhead, and no audio assets—keeping the R8-minified release APK around **1.2 MB**.

The codebase follows a **Clean Layered Architecture** with a strictly pure, deterministic Kotlin domain engine decoupled from Android framework APIs:

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose)"]
        Home["HomeScreen\n(Minimal Launch Hub, Best Score, Resume/New Dialog)"]
        Settings["SettingsScreen\n(Language, Start Level 0-19, Game Options)"]
        Tutorial["TutorialScreen\n(7-Step Interactive Sandbox & Skip)"]
        Learning["LearningScreen\n(7 Pro Strategies + Animated Demo Player)"]
        Game["GameScreen\n(Left HUD + Right 10x20 Canvas & Touch Gestures)"]
        History["HistoryScreen\n(Aggregate Stats, Match List, JSON Import/Export)"]
        I18n["AppStrings / AppLanguage\n(12 Languages + System Default / EN Fallback)"]
        Ctrl["GameSessionController"]
    end

    subgraph Engine["Pure Domain Engine (Zero Android Dependencies)"]
        GE["TetrisEngine\n(State Machine, Gravity Loop, Lock Delay, Active Timer)"]
        Board["Board (10 x 22 flat IntArray)"]
        Pieces["TetrominoType & Clockwise NRS + Edge Wall-Kick"]
        Rules["ClassicRules (1980s Scoring & NES Gravity Table)"]
        Rng["PieceGenerator (NES Anti-Repeat + Next 3 Queue)"]
    end

    subgraph Data["Data & Platform Layer"]
        Room["Room SQLite (TetrisDatabase / MatchDao / MatchEntity)"]
        Save["SavedGameRepository (Atomic JSON Snapshot)"]
        Prefs["SettingsRepository (DataStore Preferences)"]
        Backup["HistoryBackupManager (SAF JSON Codec + Deduplication)"]
        Haptic["HapticController (Android VibrationEffect)"]
    end

    Home --> Ctrl
    Settings --> Prefs
    Game --> Ctrl
    History --> Room
    History --> Backup
    Ctrl --> GE
    GE --> Board
    GE --> Pieces
    GE --> Rules
    GE --> Rng
    Ctrl --> Room
    Ctrl --> Save
    Game --> Haptic
    I18n -.-> Home
    I18n -.-> Settings
    I18n -.-> Tutorial
    I18n -.-> Learning
    I18n -.-> Game
    I18n -.-> History
```

### Project Layout

```text
app/src/
├── main/
│   ├── AndroidManifest.xml          # Portrait-locked, VIBRATE permission only
│   └── kotlin/com/tetris80/offline/
│       ├── MainActivity.kt          # Lifecycle ON_STOP auto-save hook + navigation
│       ├── engine/                  # Pure Kotlin deterministic 1980s Tetris engine
│       ├── data/
│       │   ├── db/                  # Room database for completed matches
│       │   ├── save/                # Atomic saved-game JSON repository
│       │   ├── settings/            # DataStore user preferences
│       │   └── backup/              # JSON history exporter & deduplicating importer
│       └── ui/
│           ├── theme/               # Modern Retro OLED palette & locale-aware formatters
│           ├── i18n/                # Type-safe Compose localization (12 languages + System/EN fallback)
│           ├── util/                # Calibrated Android haptic feedback controller
│           ├── home/                # Minimal Home screen & Resume/New modal
│           ├── settings/            # Dedicated Settings screen (Language, Start Level, Options)
│           ├── tutorial/            # Interactive 7-step sandbox tutorial (first-install & on-demand)
│           ├── learning/            # Pro Tetris Strategy Academy (7 lessons + animated Canvas player)
│           ├── game/                # Right-aligned BoardCanvas, gestures, Pause & Game Over
│           └── history/             # Extended stats, sorting & SAF JSON backup UI
└── test/                            # Pure JVM JUnit 4 unit & 50-game stress test suites
```

---

## 2. Classic 1980s Game Engine Specification (`engine`)

### 2.1 Board Matrix (`Board.kt`)
- Dimensions: **10 columns × 22 rows** (`rows 0..1` hidden spawn buffer, `rows 2..21` visible 20-row playfield).
- Storage: a single flat `IntArray(220)` (`index = row * 10 + col`) where `0` is empty and `1..7` identifies the locked `TetrominoType`. This avoids per-frame allocations during 60/120 Hz rendering.

### 2.2 Tetrominoes, Clockwise Rotation & Edge Wall-Kick (`TetrominoType.kt`)
- Implements all 7 classic tetrominoes (`I`, `O`, `T`, `S`, `Z`, `J`, `L`) with 4 clockwise orientations (`0° → 90° → 180° → 270°`) aligned with the 1989 Nintendo Rotation System (NRS).
- Horizontal-only micro wall-kick offsets (`[0, -1, +1]` for standard pieces; `[0, -1, +1, -2, +2]` for `I`) keep edge rotations ergonomic on touchscreens without allowing upward floor-kick exploits (`Δy = 0`).

### 2.3 Classic NES-Style Piece Generator (`PieceGenerator.kt`)
- Draws an integer in `0..7` (7 pieces + 1 reroll sentinel). If the roll is `7` or equals the previous piece, a single uniform reroll in `0..6` is performed.
- Maintains a lookahead queue of **3 upcoming pieces** (`nextThree`).

### 2.4 Gravity Table & Level Progression (`ClassicRules.kt`)
Starting level is selectable from **0 to 19**, and level advances automatically by `+1` every **10 cleared lines** (`currentLevel = startLevel + linesCleared / 10`).

| Level | NES Frames / Row | Drop Interval (`ms / row`) |
| :---: | :---: | :---: |
| `0` | 48 | `800 ms` |
| `1` | 43 | `717 ms` |
| `2` | 38 | `633 ms` |
| `3` | 33 | `550 ms` |
| `4` | 28 | `467 ms` |
| `5` | 23 | `383 ms` |
| `6` | 18 | `300 ms` |
| `7` | 13 | `217 ms` |
| `8` | 8 | `133 ms` |
| `9` | 6 | `100 ms` |
| `10 – 12` | 5 | `83 ms` |
| `13 – 15` | 4 | `67 ms` |
| `16 – 18` | 3 | `50 ms` |
| `19 – 28` | 2 | `33 ms` |
| `29+` | 1 | `17 ms` |

### 2.5 Classic 1980s Scoring Formula
Line clear points scale with `(currentLevel + 1)`:
- **1 Line (Single)**: `40 × (level + 1)`
- **2 Lines (Double)**: `100 × (level + 1)`
- **3 Lines (Triple)**: `300 × (level + 1)`
- **4 Lines (Tetris)**: `1200 × (level + 1)` *(also increments `tetrisCount`)*

Voluntary drop points:
- **Soft Drop**: `+1` point per row actively soft-dropped.
- **Optional Hard Drop**: `+1` point per row dropped instantaneously (kept at parity with classic Soft Drop scoring so scores remain comparable regardless of whether Hard Drop is enabled).

### 2.6 Lock Delay, Step-Reset & Active Gameplay Timer (`TetrisEngine.kt`)
- **Lock Delay & Blocked-Spawn Grace Window**: Once a piece touches the floor or stack (`isGrounded == true`), a **500 ms** lock window begins, allowing horizontal slides or clockwise rotations before locking. Similarly, when the top of the board is nearly full and a newly spawned piece overlaps existing blocks (`isSpawnBlocked == true`), the engine grants the same **500 ms** grace window to slide or rotate the piece into an open column before triggering *Game Over*.
- **Reset Cap & Step-Reset**: Valid adjustments while grounded reset the 500 ms timer up to `MAX_LOCK_RESETS = 8` times per lowest row reached, preventing infinite stalling. If the piece slides off a ledge to a strictly lower row, the reset counter refreshes for the new landing level.
- **Active Gameplay Timer (`activeElapsedMs`)**: Driven strictly by frame deltas (`dtMs`, capped at `100 ms` per frame) inside `TetrisEngine.tick(dtMs)` only while in `RUNNING` or `LINE_CLEAR` phases. Pauses, background suspension, and saved-state gaps never inflate gameplay duration.

---

## 3. In-Game Layout & Touch Gesture System (`ui/game`)

### 3.1 Screen Geometry (Portrait)
- **Right Side (~71% width)**:
  - **Top-Right**: Pause button (`⏸`), positioned above the board so it never obscures spawning pieces.
  - **Main Right Area**: `10 × 20` locked-aspect-ratio (`1:2`) `BoardCanvas` with subtle rounded modern bevel blocks and optional Ghost Piece outline.
- **Left Side (~29% width)**:
  - **Top-Left**: Tappable **Hold** card (starts empty; tapping swaps the active piece with the held piece once per lock cycle, persisted across save/resume).
  - **Upper-Left**: **Next 3** pieces preview card.
  - **Middle-Left**: Current Level, Lines Cleared, and live active timer (`MM:SS`).
  - **Bottom-Left**: Current **Score** and live **All-Time Best** score.

### 3.2 Touch Controls (`GameScreen.kt`)
- **Horizontal Swipe / Continuous Drag (Left / Right)**: Continuously shifts the piece column-by-column as the finger moves by one grid column width (`boardWidthPx / 10`), with a quick horizontal flick fallback for short rapid swipes.
- **Swipe / Drag Down (Progressive Soft Drop + Continuous Lateral Slide)**: Locks the downward gesture axis and scales **Soft Drop** speed smoothly from `160 ms/row` (gentle swipe) to `55 ms/row` (deep drag). While keeping the finger down, intentional horizontal motion still slides the piece left/right cell-by-cell (ignoring minor thumb tilt during straight downward drags), allowing seamless fine-tuning into gaps during the 500 ms lock delay without lifting the finger.
- **Swipe Up (Hard Drop)** *(enabled by default; toggleable in Settings)*: Triggered immediately upon a clear upward swipe (`>= 1.0` cell vertically, `TouchGestureClassifier`), with vertical axis locking so the rest of the touch is ignored until lifted and the next piece is unaffected.
- **Tap on Grid**: Rotates the active piece **90° clockwise**.

---

## 4. Persistence, Lifecycle & Offline Backup (`data`)

### 4.1 Completed Match History (`MatchEntity` / Room SQLite)
Only matches that reach **Game Over** are stored in the `matches` table. Abandoned games (saved or discarded) are never written to history.

Each record stores:
- `startedAtEpochMs`: exact match start date/time (preserved across save/resume sessions)
- `durationSeconds`: effective active gameplay duration in seconds (`activeElapsedMs / 1000`)
- `score`, `startLevel`, `reachedLevel`, `linesCleared`, `tetrisCount`

### 4.2 Atomic Saved-Game State & Emergency Background Auto-Save (`SavedGameRepository.kt`)
- Serializes the full `10 × 22` board, active piece state, held piece & per-turn hold flag, next 3 queue, score, lines, Tetris count, original `startedAtEpochMs`, and accumulated `activeElapsedMs` to `saved_game.json` via write-to-temp + atomic rename.
- **Emergency Auto-Save**: `MainActivity` observes `Lifecycle.Event.ON_STOP` and pauses + snapshots any active session (even if the Pause dialog was already open) so phone calls, screen locks, or OS process reclamation never lose progress.
- **Pause Menu Options**:
  1. **Resume** — continues the active game.
  2. **Abandon & Save** — writes `saved_game.json` and returns to Home; starting a game later prompts to either resume the saved match or start fresh.
  3. **Abandon Without Saving** — deletes `saved_game.json` (including any emergency auto-save) and returns to Home.

### 4.3 JSON History Export / Import (`HistoryBackupManager.kt`)
Uses Android's **Storage Access Framework** (`CreateDocument` / `OpenDocument`) with zero storage permissions required. Imported records are automatically deduplicated by `(startedAtEpochMs, durationSeconds, score)`.
