# Hide & Seek — Game Theory & Linear Programming

A JavaFX desktop application that models **Hide & Seek** as a two-player zero-sum matrix game and computes an optimal mixed strategy for the computer opponent using **Linear Programming (Simplex method)**.

## Features

- **1D & 2D Worlds**: Generate a line of `N` cells or an `N × N` grid (`N = 1..20`) with randomized cell difficulties:
  - `EASY`: escape `+2`, caught `-1`
  - `NEUTRAL`: escape `+1`, caught `-1`
  - `HARD`: escape `+1`, caught `-3`
- **Optional Proximity Penalty**: Scales the hider's escape payoff when the seeker is close (`0.5×` at distance 1, `0.75×` at distance 2, `1.0×` at distance 3+), using absolute distance in 1D and Manhattan distance in 2D.
- **LP-Optimal AI Opponent**: Shifts the payoff matrix for positivity, formulates the game as a Linear Program, solves it with `StandardSimplexSolver` (one-phase) or `TwoPhaseAdaptor` (two-phase) from `LP-Solver`, and recovers the equilibrium game value and mixed-strategy probability distribution.
- **Playable Roles & Modes**:
  - Play as either **Hider** or **Seeker**.
  - **Interactive mode**: Pick cells round by round with visual highlights, payoff breakdown popups, and live score tracking.
  - **Simulation mode**: Run 100 automated rounds comparing a uniformly random player against the LP-optimal computer, then continue playing interactively.
- **Built-in Game Theory Views**: Inspect the generated payoff matrix alongside tabbed **Player's LP** and **Computer's LP** formulations, optimal value (`λ`), and strategy probabilities.

## Tech Stack

- **Java 23** (JPMS modules)
- **JavaFX 25** (`javafx-controls`, `javafx-fxml`) & **ControlsFX 11.2.1**
- **Maven** (with Maven Wrapper)
- **Custom Dependency**: `com.example:LP-Solver:1.0-SNAPSHOT` (`com.example.lpsolver`)

## Project Structure

```text
src/main/java/com/example/hideseek/
├── HelloApplication.java       # JavaFX entry point
├── controller/
│   └── GameController.java     # Game flow, round resolution, 100-round simulation
├── model/
│   ├── GameWorld.java          # 1D/2D world generation, distances, payoff matrix
│   └── GameTheoryLP.java       # Payoff shifting, LP formulation, Simplex integration
└── ui/
    ├── SetupView.java          # World size, role, mode, and bonus configuration
    ├── GameView.java           # Main workspace (grid, payoff matrix, LP tabs, overlay)
    ├── OneDimensionalWorld.java / TwoDimensionalWorld.java
    ├── PayoffMatrix.java
    ├── LPView.java / LPSolutionView.java
    ├── ResultView.java / RoundResultPopup.java
    ├── LP/                     # LP display model (LP, Constraint, enums)
    └── config/                 # InputConfiguration, PlayerRole, GameMode, CellDifficulty
```

## Getting Started

### Prerequisites

- **JDK 23+**
- **Maven 3.9+** (or the included `./mvnw` wrapper)
- `com.example:LP-Solver:1.0-SNAPSHOT` installed in your local Maven repository (`~/.m2`)

### Run

```bash
./mvnw clean javafx:run
```

## How the LP Solver Works

1. `GameWorld` builds an `m × m` hider payoff matrix (`m = N` in 1D, `m = N²` in 2D).
2. `GameTheoryLP` shifts every entry by `|min| + 1` (when `min ≤ 0`) so all matrix coefficients are strictly positive.
3. Depending on the human's role, it solves the corresponding linear program:
   - **Human = Hider (Computer = Seeker)**: `LEQ` constraints solved via **one-phase Simplex**.
   - **Human = Seeker (Computer = Hider)**: `GEQ` constraints solved via **two-phase Simplex**.
4. The solution vector is normalized into a probability distribution over cells, and the equilibrium game value is recovered via `(1 / sum) - shift`.
