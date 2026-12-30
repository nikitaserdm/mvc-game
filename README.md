# NI-ADP MvcGame

A cannon shooting game written in Java and JavaFX, built as a semester project for the NI-ADP (design patterns) course at FIT CTU.

Shoot down all enemies to get to the next level. Ammo is limited, levels are endless, and the difficulty follows your accuracy.

## Features

- Endless levels with limited ammo
- Boss levels
- Dynamic difficulty based on your accuracy
- Six enemy types plus a boss, each with its own movement
- Enemy shields and armor, with a shield bar and armor icon
- Hit and kill effects
- Trajectory preview and missile trail
- Single and double shooting, three missile movement types
- Cannon aiming in a full circle, with power limits
- Undo of cannon actions
- Save and load of the whole game
- Game stats and controls panels
- On-screen notifications
- Game over and level restart
- Fullscreen window with a background image

## Requirements

- JDK 19
- Gradle wrapper (included), which downloads JavaFX 20 and the other libraries

## Run and test

```
./gradlew run
./gradlew test
```

If your default Java is older, set `JAVA_HOME` to JDK 19 first.

## Controls

| Key | Action |
|---|---|
| Up / Down | move the cannon |
| W / S | aim up / down |
| D / A | more / less power |
| Space | shoot |
| N | single / double shooting |
| M | change missile movement (realistic, simple, random) |
| Z | undo the last cannon action |
| Ctrl+S / X | save / load the game |
| P | switch panel (game info / controls) |
| R | restart the level |
| Esc | exit |

## Gameplay

- Each level gives a set amount of ammo. You lose when it runs out, or when all remaining enemies escape.
- Enemies move in different ways (static, straight, zigzag, vertical, wave, diagonal). Some have a shield that wears out, armor that halves every hit, or both.
- Every 5th level is a boss level. Every 4th level has less ammo.
- Accuracy of 60% or more makes the next level harder, 30% or less makes it easier.

## Project structure

Sources are in `src/main/java/cz/cvut/fit/niadp/mvcgame/`.

| Package | Content |
|---|---|
| `model` | game state and game objects |
| `view`, `visitor`, `bridge` | drawing |
| `controller`, `command` | input and undoable actions |
| `level` | level building and difficulty |
| `defense` | enemy shield and armor |
| `strategy`, `state` | movement and shooting modes |
| `factory` | object creation |
| `observer`, `memento`, `proxy` | events, saving, model access |
| `collision`, `sprite`, `config` | collisions, sprite sizes, constants |

## Design patterns

| Pattern | Where |
|---|---|
| MVC | `GameModel`, `GameView`, `GameController` |
| Builder | `LevelDirector`, `LevelBuilder`, `Level` |
| Chain of Responsibility | `DefenseHandler`, `ShieldHandler`, `ArmorHandler` |
| Decorator | `LevelBuilderDecorator`, `MoreEnemiesDecorator`, `AmmoScaleDecorator` |
| Strategy | missile and enemy movement |
| State | `SingleShootingMode`, `DoubleShootingMode` |
| Observer | `IObserver`, `IGameEventListener` |
| Command | `AbstractGameCommand` and its subclasses |
| Memento | `GameModel`, `CareTaker` |
| Prototype | `copy()` of enemies and missiles |
| Abstract Factory / Factory | `GameObjectsFactoryA`, `EnemyFactory`, `EffectFactory`, `PanelFactory` |
| Visitor | `GameDrawer` |
| Bridge | `IGameGraphics`, `JavaFxGraphics` |
| Proxy | `GameModelProxy` |
| Singleton | `CareTaker`, `JavaFxSpriteSizeProvider` |

## Tests

JUnit 4 and JMockit, including mock-based tests of the model and commands.
