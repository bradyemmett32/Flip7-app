# Flip 7 Scorekeeper

A native Android scorekeeper app for the card game **Flip 7**, built with Kotlin and Jetpack Compose.

---

## Features

- **Player Profiles** — Persistent player roster with soft-delete support
- **Game Sessions** — Track multiple rounds, per-player scores, and Flip 7 bonuses
- **Auto-end at 200** — Game ends automatically when a player reaches 200 points
- **Undo** — Reverse the most recently submitted round with one tap
- **Early End** — Gracefully end a game early with correct winner determination
- **Game History** — Full per-player game history with placements and dates
- **Dark Mode** — Card-game themed UI that looks great in both dark and light mode

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Local DB | Room (SQLite) |
| Architecture | MVVM (ViewModel + StateFlow) |
| Navigation | Jetpack Navigation Compose |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle with Version Catalogs |
| DI | Manual (Application-scoped singletons) |

**Min SDK:** API 26 (Android 8.0)
**Target SDK:** API 34

---

## Project Structure

```
app/src/main/
├── java/com/flip7/scorekeeper/
│   ├── data/
│   │   ├── db/
│   │   │   ├── entities/       # Room @Entity classes
│   │   │   │   ├── Player.kt
│   │   │   │   ├── Game.kt
│   │   │   │   ├── GamePlayer.kt
│   │   │   │   └── RoundEntry.kt
│   │   │   ├── dao/            # Room @Dao interfaces
│   │   │   │   ├── PlayerDao.kt
│   │   │   │   ├── GameDao.kt
│   │   │   │   ├── GamePlayerDao.kt
│   │   │   │   └── RoundEntryDao.kt
│   │   │   ├── Converters.kt
│   │   │   └── Flip7Database.kt
│   │   └── repository/
│   │       ├── PlayerRepository.kt
│   │       └── GameRepository.kt
│   ├── ui/
│   │   ├── theme/              # Color, Type, Theme
│   │   ├── navigation/         # NavGraph.kt
│   │   ├── home/               # HomeScreen + HomeViewModel
│   │   ├── setup/              # GameSetupScreen + GameSetupViewModel
│   │   ├── game/               # ActiveGameScreen + ActiveGameViewModel
│   │   ├── end/                # GameEndScreen + GameEndViewModel
│   │   ├── stats/              # PlayerStatsScreen + PlayerStatsViewModel
│   │   └── detail/             # PlayerDetailScreen + PlayerDetailViewModel
│   ├── Flip7Application.kt     # Application class (DI root)
│   └── MainActivity.kt
└── res/
    ├── values/strings.xml
    └── values/themes.xml
```

---

## Architecture

The app follows **MVVM** with unidirectional data flow:

```
UI (Composable screens)
    ↕ StateFlow / events
ViewModel (business logic + state)
    ↕ suspend funs / Flow
Repository (single source of truth)
    ↕
Room DAOs (SQLite)
```

**Dependency injection** is handled manually via `Flip7Application`, which lazily initialises the Room database and both repositories. ViewModels receive repositories through companion-object factory functions — no external DI framework required.

---

## Setup

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11+
- Android SDK 34 installed

### Build & Run

1. Clone the repository:
   ```bash
   git clone <repo-url>
   cd Flip7-app
   ```
2. Open in Android Studio: **File → Open** and select the `Flip7-app` folder.
3. Let Gradle sync complete (dependencies download automatically).
4. Run on an emulator or physical device (Android 8.0+):
   **Run → Run 'app'** or press **Shift+F10**.

### Database Schema

Room schema files are exported to `app/schemas/` for version tracking. Migrations are scaffolded inside `Flip7Database.kt` — add `addMigrations(...)` calls there when the schema evolves in future versions.

---

## Game Rules (implemented)

- Players take turns flipping cards and earn points each round.
- **Win condition:** First player to reach **200 points** ends the game immediately.
- **Early end:** The player with the most points at time of ending wins.
- **Tiebreaker:** Equal scores are broken by selection order (player chosen first during setup wins). Displayed clearly on the Game End screen.
- **Flip 7 Bonus:** Marked per-player per-round; tracked for display and history. The user enters the full points earned — no automatic modifier is applied.
- **Undo:** Reverses the most recently submitted round for all players (one level only).

---

## Screens

| Screen | Route | Description |
|---|---|---|
| Home | `home` | Entry point; shows last game summary |
| New Game Setup | `game_setup` | Select/add players; start game |
| Active Game | `active_game/{gameId}` | Live scoreboard, round entry, Flip 7 toggle, undo |
| Game End | `game_end/{gameId}` | Winner announcement + final standings |
| Player Stats | `player_stats` | Roster with win stats; soft-delete players |
| Player Detail | `player_detail/{playerId}` | Full stats + game history; rename player |
