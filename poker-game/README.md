# ♠ Texas Hold'em Poker

A full-featured Texas Hold'em Poker game built with **Java 17** backend and **JavaFX 21** UI.

---

## Features

| Category | Details |
|---|---|
| **Game Mode** | Single player vs. 1–5 AI opponents |
| **Rules** | Full Texas Hold'em: Pre-Flop → Flop → Turn → River → Showdown |
| **Hand Evaluation** | All hands: Royal Flush → High Card, best 5-of-7 |
| **AI Personalities** | Conservative · Balanced · Aggressive — unique betting strategies |
| **UI** | Dark luxury casino aesthetic, animated card deals, seat highlights |
| **Betting** | Fold · Check · Call · Raise (slider) · All-In |

---

## Project Structure

```
poker-game/
├── pom.xml
├── run.sh                          # Linux/macOS launcher
├── run.bat                         # Windows launcher
└── src/main/java/
    ├── module-info.java
    └── com/poker/
        ├── PokerApp.java           # JavaFX Application entry point
        ├── model/
        │   ├── Card.java           # Card with Suit + Rank enums
        │   ├── Deck.java           # 52-card shuffled deck
        │   └── Player.java         # Player state (chips, cards, status)
        ├── engine/
        │   ├── GameEngine.java     # Texas Hold'em state machine
        │   ├── HandEvaluator.java  # Best-hand evaluator (7→5 cards)
        │   └── AIEngine.java       # AI decision engine
        └── ui/
            ├── SetupScreen.java    # Welcome/config screen
            ├── GameTable.java      # Main poker table scene
            └── components/
                ├── CardView.java        # Animated playing card
                └── PlayerSeatView.java  # Player seat widget
```

---

## Requirements

- **Java 17** or higher
- **Maven 3.8+**

---

## Running the Game

### Linux / macOS
```bash
chmod +x run.sh
./run.sh
```

### Windows
```bat
run.bat
```

### Manual Maven command
```bash
mvn clean javafx:run
```

---

## How to Play

1. **Setup Screen** — Choose 1–5 AI opponents, then click **"Deal Me In"**
2. **Pre-Flop** — Your 2 hole cards are dealt. Blinds are posted automatically.
3. **Betting Rounds** — Use the action buttons:
   - **Fold** — Give up your hand
   - **Check / Call** — Match the current bet or check if no bet
   - **Raise** — Use the slider to set your raise amount
   - **All In** — Push all your chips in
4. **Community Cards** — Flop (3), Turn (1), River (1) are revealed
5. **Showdown** — Best hand wins the pot
6. **New Hand** — Click **"Deal New Hand"** to continue

---

## Architecture Notes

### GameEngine (State Machine)
The `GameEngine` drives the game through discrete states:
`WAITING → PRE_FLOP → FLOP → TURN → RIVER → SHOWDOWN → HAND_OVER`

It uses the **Observer pattern** via `GameEventListener` — the UI registers as a listener and receives callbacks for all state changes, player actions, and pot updates.

### Hand Evaluator
Generates all C(7,5) = 21 combinations of 7 cards, evaluates each as a 5-card hand, and returns the best `HandResult` with rank and tiebreaker list.

### AI Engine
Each AI player has a `personality` (Tight/Balanced/Aggressive) affecting:
- **Bluff frequency** — how often they bet with weak hands
- **Thresholds** — minimum hand strength needed to call or raise
- **Raise sizing** — how large their bets are relative to pot

---

## Extending the Project

- **Multiplayer** — Add Java sockets or RMI for networked play
- **Persistence** — Save/load game state with Jackson JSON or Java serialization
- **Tournaments** — Add multi-table tournament logic
- **Sounds** — JavaFX `AudioClip` for chip sounds and card flips
- **Themes** — CSS stylesheets via `scene.getStylesheets()`
