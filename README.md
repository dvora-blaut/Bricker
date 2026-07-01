# Bricker

An Arkanoid-style brick-breaking game built in Java, featuring a modular strategy system and multiple special brick behaviors.

![Java](https://img.shields.io/badge/Java-17-orange) ![OOP](https://img.shields.io/badge/Design-OOP-blue) ![Patterns](https://img.shields.io/badge/Patterns-Strategy%20%7C%20Decorator%20%7C%20Factory-purple)

![Gameplay](gameplay.png)

---

## Features

- **Extra Balls** — spawns two smaller pucks with random upward trajectories
- **Extra Paddle** — a second controllable paddle that disappears after 4 hits
- **Exploding Brick** — triggers a chain reaction on orthogonally adjacent bricks
- **Falling Heart** — drops a collectible life, only catchable by the main paddle
- **Double Behavior** — bricks can combine up to two special behaviors (3 max total)
- **Animated lives display** — color-coded numeric counter (green → yellow → red)

---

## Design Patterns

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `CollisionStrategy` interface per brick | New brick types can be added without touching existing code — Open/Closed Principle |
| **Decorator** | `AdvancedStrategyDecorator` wraps `BasicCollisionStrategy` | Special effects compose dynamically without creating a class for every combination |
| **Factory** | `StrategyFactory` centralizes all strategy creation | Single place to change creation logic; `BrickerGameManager` stays clean |
| **Null Object** | `NoOpCollisionStrategy` | Prevents duplicate brick removal in double strategies without conditional checks |

### Strategy Hierarchy

```
CollisionStrategy (interface)
├── BasicCollisionStrategy
└── AdvancedStrategyDecorator (abstract)
    ├── ExtraBallStrategy
    ├── ExtraPaddleStrategy
    ├── ExplodingBrickStrategy
    └── LifeStrategy
```

---

## Project Structure

```
bricker/
├── main/
│   └── BrickerGameManager.java
├── gameobjects/
│   ├── Ball.java
│   ├── Brick.java
│   ├── Paddle.java
│   ├── ExtraPaddle.java
│   ├── Puck.java
│   ├── FallingHeart.java
│   └── Lives.java
└── brick_strategies/
    ├── CollisionStrategy.java
    ├── BasicCollisionStrategy.java
    ├── AdvancedStrategyDecorator.java
    ├── StrategyFactory.java
    ├── StrategyType.java
    ├── DoubleStrategy.java
    ├── ExtraBallStrategy.java
    ├── ExtraPaddleStrategy.java
    ├── ExplodingBrickStrategy.java
    ├── LifeStrategy.java
    └── NoOpCollisionStrategy.java
```

---

## How to Run

1. Clone the repository
2. This project depends on the **DanoGameLab** library, which is not included in this repository (external course library). Download it separately and place it inside the project root before building.
3. Open in IntelliJ IDEA
4. Set the working directory to the project root (where `assets/` is located)
5. Run `BrickerGameManager.main()`

**Controls:** `←` `→` arrow keys to move the paddle

---

