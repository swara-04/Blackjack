# Blackjack

A fully functional Blackjack card game built in Java with a GUI using Java Swing.

## Features
- Real card images from a 6-deck shoe
- Full casino rules (Blackjack pays 3:2, dealer hits soft 17)
- Hit, Stand, Double Down, Split, Surrender, and Insurance
- Dealer AI with animated card reveals
- Bet validation with All In option
- Title screen with instructions

## How to Run
1. Navigate to the `src/` folder
2. Compile:
```
javac -d ../bin *.java
```
3. Run:
```
java -cp ../bin Main
```
## Technologies
- Java 17+
- Java Swing (GUI)
- Object-Oriented Programming

## Classes
- **Main** - Entry point
- **TitleScreen** - Title and instructions screen
- **BlackjackGame** - Main game window and logic
- **Dealer** - Dealer AI (hits soft 17)
- **Player** - Player state and chip management
- **Hand** - Hand logic and value calculation
- **Card** - Individual playing card
- **Shoe** - 6-deck shuffled card shoe
- **CardPanel** - Renders card images
- **HandPanel** - Displays a hand of cards
- **Rank** - Card rank enum (2–Ace)
- **Suit** - Card suit enum (clubs, diamonds, hearts, spades)
