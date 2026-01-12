# Networked 3 Card Poker

A fully-featured networked implementation of the popular casino game 3 Card Poker, built with JavaFX and Java Sockets. This project demonstrates event-driven programming, multi-threaded server architecture, and real-time client-server communication.

## 🎮 Game Features

- **Multi-player Support**: Up to 8 concurrent players
- **Real Casino Rules**: Implements authentic 3 Card Poker gameplay
- **Betting System**: Ante wager, Pair Plus bet, and Play wager
- **Live Gameplay**: Real-time card dealing and result calculation
- **Professional UI**: Modern JavaFX interface with FXML and CSS styling

## 🏗️ Architecture

This project consists of two Maven applications:

### Server (`projectThreeServer`)
- Multi-threaded server handling up to 8 simultaneous clients
- Each client runs on a separate thread
- Independent game state management per client
- Real-time game logic calculation and validation
- Comprehensive game logging and monitoring

### Client (`projectThreeClient`)
- JavaFX-based graphical interface
- Multiple scenes: Welcome, Gameplay, and Results
- Real-time server communication
- Customizable UI themes
- Player statistics tracking

## 🎲 How to Play

1. **Ante Wager**: Place your initial bet ($5-$25)
2. **Pair Plus** (Optional): Side bet that pays if you get a pair or better
3. **Deal**: Receive 3 cards (dealer gets 3 cards face down)
4. **Play or Fold**:
   - **Fold**: Lose ante and pair plus bets
   - **Play**: Match your ante wager to continue
5. **Showdown**: Dealer reveals cards (must have Queen high or better to qualify)
6. **Win**: Beat the dealer's hand to win 1:1 on ante and play wagers

### Hand Rankings (Best to Worst)
1. **Straight Flush** - Three cards in sequence, same suit
2. **Three of a Kind** - Three cards of the same rank
3. **Straight** - Three cards in sequence, mixed suits
4. **Flush** - Three cards of the same suit
5. **Pair** - Two cards of the same rank

### Pair Plus Payouts
- Straight Flush: 40 to 1
- Three of a Kind: 30 to 1
- Straight: 6 to 1
- Flush: 3 to 1
- Pair: 1 to 1

## 🚀 Getting Started

### Prerequisites
- Java JDK 11 or higher
- Maven 3.6.3 or higher
- JavaFX SDK

### Running the Server

```bash
cd projectThreeServer
mvn clean javafx:run
```

1. Enter a port number (e.g., 5555)
2. Click "Start Server"
3. Server will listen for client connections

### Running the Client

```bash
cd projectThreeClient
mvn clean javafx:run
```

1. Enter server IP (localhost for local testing)
2. Enter the same port number used by the server
3. Click "Connect"
4. Start playing!

## 🛠️ Technical Implementation

### Networking
- **Java Sockets**: TCP/IP communication between server and clients
- **Serialization**: `PokerInfo` class for data transfer
- **Thread Safety**: Synchronized game state management

### Server Architecture
- Main server thread listens for connections
- Separate thread spawned for each client
- Independent deck and game state per client
- Centralized game logic calculation

### Client Architecture
- Separate networking thread from JavaFX application thread
- FXML-based UI with controller classes
- CSS styling for customizable themes
- ListView for game history and information

### Game Logic
- `ThreeCardLogic` class handles all calculations
- Hand evaluation algorithm
- Pair Plus winnings calculation
- Hand comparison logic
- Comprehensive JUnit 5 test coverage

## 📁 Project Structure

```
3-Card-Poker/
├── projectThreeServer/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   ├── Server.java
│   │   │   │   ├── ThreeCardLogic.java
│   │   │   │   ├── Dealer.java
│   │   │   │   └── PokerInfo.java
│   │   │   └── resources/
│   │   │       ├── fxml/
│   │   │       └── styles/
│   │   └── test/
│   │       └── java/
│   └── pom.xml
├── projectThreeClient/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   ├── Client.java
│   │   │   │   ├── Player.java
│   │   │   │   └── PokerInfo.java
│   │   │   └── resources/
│   │   │       ├── fxml/
│   │   │       └── styles/
│   │   └── test/
│   └── pom.xml
└── README.md
```

## 🧪 Testing

JUnit 5 test cases are included for the game logic:

```bash
cd projectThreeServer
mvn test
```

Tests cover:
- Hand evaluation
- Pair Plus winnings calculation
- Hand comparison logic
- Edge cases and tie scenarios

## 🎨 UI Features

### Server GUI
- Port configuration
- Start/Stop server controls
- Real-time client connection monitoring
- Game results display (bets, winnings, losses)
- Client activity tracking

### Client GUI
- **Welcome Screen**: Connection setup with styled interface
- **Game Screen**: 
  - Card display area (player and dealer)
  - Betting controls (Ante, Pair Plus, Play)
  - Total winnings tracker
  - Game information log
  - Menu bar (Exit, Fresh Start, New Look)
- **Results Screen**: Win/loss announcement with option to continue

## 🎯 Key Features

- ✅ Multi-threaded server architecture
- ✅ Secure socket communication
- ✅ Real-time game state synchronization
- ✅ Comprehensive error handling
- ✅ FXML-based UI design
- ✅ CSS styling for themes
- ✅ JUnit test coverage
- ✅ Maven build system
- ✅ Graceful connection handling

## 📝 Development Notes

- All game calculations performed server-side for security
- Each client maintains independent game session
- Proper resource management and exception handling
- UI updates on JavaFX application thread
- Network operations on separate threads

## 🏆 Project Requirements Met

This project fulfills all CS 342 Project #3 requirements:
- ✅ Networked multi-client architecture (up to 8 players)
- ✅ Java Socket implementation
- ✅ Multi-threaded server design
- ✅ FXML and CSS-based UI
- ✅ Multiple JavaFX scenes
- ✅ Serializable PokerInfo class
- ✅ Server-side game logic
- ✅ JUnit 5 test coverage
- ✅ Maven project structure

## 👤 Author

Anthony - UIC CS 342 Fall 2025

## 📄 License

This project was created as part of CS 342 coursework at the University of Illinois Chicago.

---

**Note**: This project demonstrates understanding of networked application development, multi-threading, event-driven programming, and JavaFX UI design.