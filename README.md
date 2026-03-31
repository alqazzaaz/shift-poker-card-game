# Shift Poker
 
A digital implementation of the Shift Poker card game, supporting 2–4 players in hotseat mode on a single device.
 
## About the Game
 
Shift Poker is a poker-based card game where each player has two hand cards and three open cards. A shared flop of three cards is placed in the middle of the table. On each turn, a player gets two actions and can choose from the following:
 
- **Swap One** – swap one of your open cards with a card at the same position in the flop
- **Swap All** – swap all three of your open cards with the flop
- **Shift Left** – shift the flop one position to the left
- **Shift Right** – shift the flop one position to the right
- **Skip** – pass without doing anything
 
After all players have completed their turns, a new round begins. The game ends after the chosen number of rounds and players are ranked based on their best poker hand.
 
## Features
 
- 2 to 4 players on a single device (hotseat mode)
- 2 to 7 configurable rounds
- Full graphical user interface
- Player switch screen between turns to hide cards
- Action log tracking all moves
- Final ranking screen with draw handling
 
## How to Run
 
### Option 1: Download Distribution
1. Download `distribution.zip` from the `public` folder
2. Extract the zip
3. Navigate to the `/bin` folder
4. Run `projekt1.bat` (Windows) or `projekt1` (macOS/Linux) from the terminal
 
### Option 2: Run from Source
1. Clone the repository
2. Open the project in IntelliJ IDEA
3. Run the `ShiftPokerApplication` class
 
## Project Structure
 
```
src/
├── entity/        # Data classes (Card, Player, ShiftPoker, ...)
├── service/       # Game logic (GameService, PlayerActionService, ...)
└── gui/           # User interface (scenes, card image loader, ...)
```
 
## Built With
 
- Kotlin
- [BoardGameWork (BGW)](https://tudo-aqua.github.io/bgw/) – UI framework for board games
