# Maze Chase

A maze-chase arcade game written in **Java Swing**: clear every pellet, dodge the hunters, and
survive as the levels get harder. **Get caught, and you must answer an Object-Oriented
Programming question to save your life.**

It was built as the final project for the **Object-Oriented Programming** course in Year 3, and
later refactored into a clean, layered OOP codebase.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![GUI](https://img.shields.io/badge/GUI-Swing%20%2F%20Java2D-blue)
![Dependencies](https://img.shields.io/badge/dependencies-none-brightgreen)

<p align="center">
  <img src="docs/screenshots/main-menu.png" width="32%" alt="Main menu">
  <img src="docs/screenshots/gameplay.png" width="32%" alt="Gameplay">
  <img src="docs/screenshots/game-over.png" width="32%" alt="Game over">
</p>

---

## Table of contents

- [Features](#features)
- [Getting started](#getting-started)
- [How to play](#how-to-play)
- [Project structure](#project-structure)
- [Architecture](#architecture)
- [OOP concepts applied](#oop-concepts-applied)
- [How the game works](#how-the-game-works)
- [Project progress](#project-progress)
- [What we learned](#what-we-learned)
- [Roadmap](#roadmap)
- [Author](#author)

---

## Features

- **OOP quiz**: when a hunter catches you, you must answer a multiple-choice question about
  Object-Oriented Programming. A right answer saves your life (+50 points); a wrong answer costs a
  life and shows the correct answer with an explanation. There are 26 questions, and none repeats
  until all have been asked.
- **Three difficulties**, each with its own maze, number of lives, hunter speed and hunter intelligence
- **Three hunter personalities**: *Chaser* comes straight for you, *Ambusher* cuts you off, *Wanderer* roams
- **Endless levels**: clear the maze and the next level starts with smarter hunters
- **Responsive controls**: press a turn early and it is remembered until the turn is possible
- **Wrap-around tunnels** on the edges of the maze
- **Pause** at any time, plus a get-ready countdown at the start of every round
- **Best score saved per difficulty** between sessions
- **Retro sound effects** generated in code, with an on/off setting that is remembered
- **No asset files**: every character, wall and sound is produced by Java code, so nothing can go missing
- **Scales to any screen**: the window shrinks on small displays and can be resized freely
- **Full keyboard navigation** in every menu

---

## Getting started

### Requirements

- **JDK 17 or newer** (developed and tested with JDK 23). Check with `javac -version`.
- No other libraries are needed.

### Run it

**Windows**: double-click `run.bat`, or from a terminal:

```bat
run.bat
```

**macOS / Linux**:

```sh
chmod +x run.sh
./run.sh
```

**VS Code / Eclipse / IntelliJ**: open the folder, then run `src/mazechase/MazeChaseApp.java`.

### Build manually

```sh
javac --release 17 -encoding UTF-8 --source-path src -d out src/mazechase/MazeChaseApp.java
java -cp out mazechase.MazeChaseApp
```

### Package as a runnable JAR

```sh
jar --create --file MazeChase.jar --main-class mazechase.MazeChaseApp -C out .
java -jar MazeChase.jar
```

---

## How to play

Eat every pellet to clear the level. Each pellet is worth **10 points**.

If a hunter catches you, the game stops and asks you an **OOP question**:

| Your answer | Result |
| --- | --- |
| Right | You keep your life and get **+50 points** |
| Wrong | You lose a life, and the right answer is shown with an explanation |

<p align="center">
  <img src="docs/screenshots/quiz-question.png" width="40%" alt="OOP question">
  <img src="docs/screenshots/quiz-answer.png" width="40%" alt="Answer with explanation">
</p>

| Key | Action |
| --- | --- |
| Arrow keys / `W` `A` `S` `D` | Move |
| `P` or `Space` | Pause / resume |
| `Esc` | Pause, then press again to return to the menu |
| `M` | Sound on / off |
| `1` – `4` | Answer a question directly |
| `Up` / `Down` + `Enter` | Choose an answer, or navigate menus |
| Mouse | Click an answer |
| `Enter` / `Space` | Continue after an answer; skip the game-over pause |

| Difficulty | Lives | Hunter speed | Hunters | How often they hunt you* |
| --- | --- | --- | --- | --- |
| Easy | 5 | half your speed | 2 | 15 % |
| Medium | 3 | your speed | 4 | 35 % |
| Hard | 2 | your speed | 4 | 60 % |

\* the chance that a hunter follows its personality at a junction instead of turning at random.
This goes up by 5 % every level, to a maximum of 90 %.

<p align="center">
  <img src="docs/screenshots/difficulty.png" width="32%" alt="Difficulty selection">
  <img src="docs/screenshots/how-to-play.png" width="32%" alt="How to play">
  <img src="docs/screenshots/paused.png" width="32%" alt="Paused">
</p>

---

## Project structure

The code is split into packages by responsibility. Each class has a single, clearly named job.

```
src/mazechase/
├── MazeChaseApp.java          Entry point: opens the window on the Swing thread
│
├── game/                      Game rules (no Swing code here)
│   ├── GameWorld.java         Score, lives, levels, collisions, quiz, state machine
│   ├── GameState.java         READY, PLAYING, PAUSED, CAUGHT, QUESTION, ANSWERED, ...
│   ├── Difficulty.java        All per-difficulty settings in one enum
│   ├── GameListener.java      Observer interface for game events
│   └── GameResult.java        Final score record for the game-over screen
│
├── entity/                    Things that move through the maze
│   ├── Entity.java            Abstract base class: grid movement, tunnels, drawing
│   ├── Player.java            Buffered keyboard steering
│   ├── Enemy.java             Junction decisions driven by a behaviour
│   ├── EnemyType.java         Chaser / Ambusher / Wanderer: symbol, colour, behaviour
│   ├── Direction.java         UP, DOWN, LEFT, RIGHT, NONE
│   └── ai/                    Strategy pattern for enemy "brains"
│       ├── EnemyBehavior.java
│       ├── ChaseBehavior.java
│       ├── AmbushBehavior.java
│       └── WanderBehavior.java
│
├── maze/
│   ├── Maze.java              Parses a layout: walls, pellets, spawns, rendering
│   ├── MazeLayouts.java       The three maze designs as text
│   ├── TilePosition.java      (column, row) record
│   └── SpawnPoint.java        Where an enemy starts
│
├── quiz/                      The OOP questions asked when you are caught
│   ├── Question.java          Record: text, 4 choices, right answer, explanation
│   ├── QuestionBank.java      Shuffled deck: no repeats until every question is used
│   └── OopQuestions.java      The 26 questions (add more here)
│
├── ui/                        Everything the player sees
│   ├── GameWindow.java        The single JFrame; switches screens
│   ├── ScreenNavigator.java   Interface the screens use to move between each other
│   ├── MenuScreen.java        Abstract base for menu screens (layout, background, keyboard)
│   ├── MainMenuScreen.java
│   ├── DifficultyScreen.java
│   ├── HowToPlayScreen.java
│   ├── GameOverScreen.java
│   ├── GamePanel.java         In-game view: game loop, key bindings, HUD, overlays
│   ├── QuizOverlay.java       Draws the question card and finds the answer under the mouse
│   ├── RoundedButton.java     Custom-painted button with hover, press and focus states
│   └── Theme.java             Shared colours and fonts
│
├── audio/
│   └── SoundEffects.java      Synthesised sound effects
│
└── storage/
    └── HighScoreStore.java    Best score per difficulty (Java Preferences API)
```

Other files: `run.bat` / `run.sh` (build and run), `docs/screenshots/` (images for this README).

---

## Architecture

The game follows a **model / view separation**:

- `GameWorld` (the model) holds the rules and knows nothing about Swing.
- `GamePanel` (the view and controller) runs the timer, reads the keyboard and draws whatever
  state the world is in.
- Because the rules don't depend on Swing, the game logic can be tested without opening a window.

```mermaid
classDiagram
    direction LR

    class Entity {
        <<abstract>>
        +update(Maze)
        #chooseDirectionAtTile(Maze)* Direction
        +draw(Graphics2D, long)*
    }
    class Player
    class Enemy
    class EnemyType {
        <<enumeration>>
        CHASER
        AMBUSHER
        WANDERER
    }
    class EnemyBehavior {
        <<interface>>
        +chooseTarget(Enemy, Player) Optional~TilePosition~
    }

    Entity <|-- Player
    Entity <|-- Enemy
    Enemy --> EnemyType
    EnemyType --> EnemyBehavior
    EnemyBehavior <|.. ChaseBehavior
    EnemyBehavior <|.. AmbushBehavior
    EnemyBehavior <|.. WanderBehavior

    class GameWorld
    class GameListener {
        <<interface>>
    }
    GameWorld --> Maze
    GameWorld --> Player
    GameWorld "1" o-- "*" Enemy
    GameWorld --> GameListener

    class ScreenNavigator {
        <<interface>>
    }
    class MenuScreen {
        <<abstract>>
    }
    GameWindow ..|> ScreenNavigator
    MenuScreen <|-- MainMenuScreen
    MenuScreen <|-- DifficultyScreen
    MenuScreen <|-- HowToPlayScreen
    MenuScreen <|-- GameOverScreen
    GamePanel --> GameWorld
    GamePanel --> QuizOverlay

    class Question {
        <<record>>
    }
    GameWorld --> QuestionBank
    QuestionBank "1" o-- "*" Question
```

### Design patterns used

| Pattern | Where | Why |
| --- | --- | --- |
| **Template Method** | `Entity.update()` calls the abstract `chooseDirectionAtTile()` | Movement, wrap-around and alignment are written once; subclasses only decide *where* to go |
| **Strategy** | `EnemyBehavior` + `ChaseBehavior` / `AmbushBehavior` / `WanderBehavior` | New enemy personalities can be added without changing `Enemy` |
| **Observer** | `GameListener` | The world announces events (pellet eaten, life lost, ...) without knowing about sound or UI |
| **State machine** | `GameState` in `GameWorld.update()` | Each phase of a round has clear, testable rules |
| **Dependency inversion** | Screens depend on the `ScreenNavigator` interface, not on `GameWindow` | Screens stay loosely coupled and reusable |

---

## OOP concepts applied

| Concept | Where to find it in the code |
| --- | --- |
| **Classes and objects** | Every maze, player, enemy and screen is an object with its own state |
| **Encapsulation** | Fields are `private`; state changes through methods with clear names, such as `Maze.eatPelletAt()` and `GameWorld.togglePause()`, never through public setters |
| **Inheritance** | `Player` and `Enemy` extend `Entity`; every menu extends `MenuScreen`; `RoundedButton` extends `JButton` |
| **Abstraction** | `Entity` and `MenuScreen` are abstract: they define *what* subclasses must provide |
| **Polymorphism** | `GameWorld` calls `update()` and `draw()` on any entity; each subclass behaves differently |
| **Interfaces** | `EnemyBehavior`, `GameListener`, `ScreenNavigator` |
| **Enums with behaviour** | `Direction.opposite()`, `Difficulty` (settings), `EnemyType.fromMazeSymbol()` |
| **Records (immutable data)** | `TilePosition`, `SpawnPoint`, `GameResult`, `Question` (with validation in its constructor) |
| **Nested and inner classes** | `GamePanel.WorldEvents`, `MainMenuScreen.MascotBanner` |
| **Collections and generics** | `List<Enemy>`, `EnumMap<Sound, Clip>`, `ArrayDeque` for the flood fill |
| **Exception handling** | `Maze` validates its layout; `SoundEffects` falls back to silence if there is no audio device |
| **Lambdas and functional interfaces** | Button actions, key bindings, `Comparator` in the enemy AI |

---

## How the game works

**Game loop.** A Swing `Timer` ticks every 25 ms (40 updates per second). Each tick calls
`GameWorld.update()` and then `repaint()`.

**Grid movement.** Speeds (2 or 4 px per tick) divide the 32 px tile exactly, so every entity
lands precisely on each tile. Direction can only change on a tile, which means nothing can ever
end up inside a wall.

**Buffered input.** A key press is stored as the *queued* direction. On the next tile where that
direction is open, the player turns. Reversing works at any moment.

**Enemy AI.** At each junction an enemy lists the open directions (never straight back, unless
it's a dead end). With a probability equal to its *aggression*, it asks its behaviour for a
target tile and picks the direction that gets closest. Otherwise it turns at random.

**Collisions.** A hunter catches the player when their centres are closer than 60 % of a tile.

**Tunnels.** The maze wraps horizontally. An entity leaving one edge re-enters from the other,
and it is drawn on both sides while it passes through.

**OOP quiz.** When a hunter catches the player, the world moves through three states:
`CAUGHT` (a short freeze while the player blinks), then `QUESTION` (waits for an answer), then
`ANSWERED` (shows the result until the player continues). `QuestionBank` deals questions like a
shuffled deck, so none repeats until all have been asked, and the four choices are shuffled every
time so you can't just memorise "the answer is always 2". Each question is an immutable
`Question` record that checks itself when it is created: exactly four choices and a valid
answer index.

**Fair mazes.** When a maze loads, a flood fill from the player's start removes any pellet the
player could never reach, so every level can always be finished.

**Rendering.** Walls are drawn once into a cached `BufferedImage`. Each frame, pellets, entities
and overlays are drawn on top. Everything is drawn at a fixed logical size and scaled to fit
the window.

---

## Project progress

### Version history

| Version | What changed |
| --- | --- |
| **v0.1**: prototype | A single `PacMan` panel: one maze, image sprites, keyboard movement, score and lives |
| **v1.0**: course submission (Jan 2025) | Start menu with custom rounded buttons, Easy / Medium / Hard with separate maps, game-over screen with *Continue* and *Back to menu* |
| **v2.0**: clean-code refactor (Dec 2026) | Rebuilt as a layered OOP project with an original name, characters and mazes (see below) |
| **v2.1**: OOP quiz (Dec 2026) | Getting caught now asks an OOP question: a right answer saves your life, a wrong one costs it. 26 questions with explanations, keyboard and mouse answers, quiz score on the game-over screen |

### v1 → v2: problems fixed

| v1 problem | v2 solution |
| --- | --- |
| Did not compile: `RoundedButton` was declared twice | One `RoundedButton` class in the `ui` package |
| Crashed at start: sprite images were missing from the project | All graphics drawn in code with Java2D |
| The **SOUND** button closed the game | Real sound effects with an on/off toggle that is remembered |
| The game window was sized before layout, so it opened at 0 × 0 | One window, `pack()`ed, centred and shrunk to fit the screen |
| Every screen opened a new `JFrame`; old ones stayed alive but hidden | One window swaps screens; game timers stop automatically when a screen is removed |
| Movement happened on key *release* and turns needed pixel-perfect timing | Key *press* with buffered turns |
| All difficulties had the same enemy speed | Speed, lives, maze and AI aggression differ per difficulty |
| Enemies moved `speed ×` but stepped back `1 ×` on hitting a wall, so they could get stuck in walls | Grid movement makes entering a wall impossible |
| *Continue* always reset to 3 lives, whatever the difficulty | *Play again* uses the chosen difficulty's lives |
| Clearing the maze silently restarted it | Level-clear banner, level counter and smarter enemies each level |
| Tunnel tiles on the maze edges did not wrap | Working wrap-around tunnels |
| Some pellets could be unreachable, so a level could never be finished | Flood fill removes unreachable pellets |
| No way to pause | Pause with `P`, `Space` or `Esc` |
| Score text was drawn on top of the walls | Separate HUD bar and footer |
| A 1,100-line class with 400 lines of commented-out code and 60 unused getters and setters | 35 focused source files in 9 packages, each with a single responsibility |
| No high scores | Best score saved per difficulty |

---

## What we learned

Building this project covered most of the OOP course and a good part of practical Java:

1. **OOP fundamentals**: designing classes around responsibilities, then using encapsulation,
   inheritance, abstraction and polymorphism to keep them small and reusable.
2. **Interfaces and design patterns**: Strategy, Observer and Template Method appear naturally
   once you separate *what changes* from *what stays the same*.
3. **Event-driven GUI programming**: Swing components, layout managers, custom painting with
   `Graphics2D`, action listeners and key bindings.
4. **Game programming basics**: a fixed-step game loop, tile maps, collision detection, a simple
   state machine and simple AI.
5. **Algorithms in practice**: breadth/depth-first flood fill to validate mazes, and greedy
   distance-based pathfinding for the enemies.
6. **Clean code**: meaningful names, small methods, no dead code, constants instead of magic
   numbers, and refactoring an existing project without changing what it does.
7. **Working with the Java platform**: packages, the Preferences API for saving data,
   `javax.sound` for audio, and building and packaging a runnable JAR.

---

## Roadmap

- [ ] Power-up pellets that let the player turn the tables for a few seconds
- [ ] Bonus fruit / collectibles and a combo multiplier
- [ ] Several mazes per difficulty that rotate as the levels go up
- [ ] Load quiz questions from a text file, so teachers can add their own without changing code
- [ ] Harder questions on higher difficulties
- [ ] JUnit tests for `Maze`, `GameWorld` and `QuestionBank`
- [ ] Maven or Gradle build and a GitHub Actions workflow
- [ ] Settings screen (volume, key remapping)

---

## Author

**Chheang Kakda**: Year 3 (I3-GICA), Institute of Technology of Cambodia, academic year 2024–2025.
Built as a project for the *Object-Oriented Programming* course.

<!-- Add teammates here, e.g.  **Name**: role -->

Inspired by the classic maze-chase arcade games of the 1980s. All names, characters, mazes,
graphics and sounds in this project are original.
