import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

/**
 * ClientHandler manages a single client's connection to the server.
 * Each client runs on its own thread and maintains its own game state.
 * This class handles all game logic for one player.
 */
public class ClientHandler extends Thread {
    
    private Socket clientSocket;
    private ObjectInputStream objectIn;
    private ObjectOutputStream objectOut;
    private int clientId;
    private PokerServer server;
    
    // Game state for this client
    private Deck deck;
    private ArrayList<Card> playerHand;
    private ArrayList<Card> dealerHand;
    private int totalWinnings;
    private int anteWager;
    private int pairPlusWager;
    private int playWager;
    
    /**
     * Constructor for ClientHandler.
     * 
     * @param socket The client's socket connection
     * @param clientId Unique identifier for this client
     * @param server Reference to the main server
     */
    public ClientHandler(Socket socket, int clientId, PokerServer server) {
        this.clientSocket = socket;
        this.clientId = clientId;
        this.server = server;
        this.deck = new Deck();
        this.playerHand = new ArrayList<>();
        this.dealerHand = new ArrayList<>();
        this.totalWinnings = 0;
    }
    
    /**
     * Main run method for the client handler thread.
     * Manages the game loop and processes client requests.
     */
    @Override
    public void run() {
        try {
            // Initialize streams
            objectOut = new ObjectOutputStream(clientSocket.getOutputStream());
            objectIn = new ObjectInputStream(clientSocket.getInputStream());
            
            server.logToServer("Client #" + clientId + " connected and ready");
            
            // Main game loop
            while (true) {
                try {
                    // Receive PokerInfo from client
                    PokerInfo info = (PokerInfo) objectIn.readObject();
                    
                    // Process based on message type
                    if (info.getMessageType().equals(PokerInfo.PLACE_BET)) {
                        handleBetting(info);
                    } else if (info.getMessageType().equals(PokerInfo.PLAY)) {
                        handlePlay(info);
                    } else if (info.getMessageType().equals(PokerInfo.FOLD)) {
                        handleFold(info);
                    } else if (info.getMessageType().equals(PokerInfo.NEW_GAME)) {
                        handleNewGame();
                    }
                    
                } catch (Exception e) {
                    break;  // Client disconnected
                }
            }
            
        } catch (Exception e) {
            server.logToServer("Error with client #" + clientId + ": " + e.getMessage());
        } finally {
            closeConnection();
        }
    }
    
    /**
     * Handles betting phase - receives bets and deals cards.
     */
    private void handleBetting(PokerInfo info) {
        try {
            anteWager = info.getAnteWager();
            pairPlusWager = info.getPairPlusWager();
            playWager = 0;
            
            server.logToServer("Client #" + clientId + " bet - Ante: $" + anteWager + 
                             ", Pair Plus: $" + pairPlusWager);
            
            // Reset game state
            playerHand = new ArrayList<>();
            dealerHand = new ArrayList<>();
            
            // Create and shuffle a new deck
            deck = new Deck();  // Create a brand new deck instance
            deck.shuffle();
            
            // Log the first few cards for debugging
            if (deck.size() >= 6) {
                server.logToServer("First 6 cards in deck: " + 
                    deck.toString().substring(0, Math.min(100, deck.toString().length())));
            }
            
            // Log deck size before dealing
            server.logToServer("Deck size before dealing: " + deck.size());
            
            // Deal 3 cards to player and dealer
            playerHand.clear();
            dealerHand.clear();
            
            for (int i = 0; i < 3; i++) {
                Card playerCard = deck.dealCard();
                Card dealerCard = deck.dealCard();
                playerHand.add(playerCard);
                dealerHand.add(dealerCard);
                server.logToServer(String.format("Dealt - Player: %s, Dealer: %s", 
                    playerCard.toString(), dealerCard.toString()));
            }
            
            // Send cards to client
            PokerInfo response = new PokerInfo();
            response.setMessageType(PokerInfo.DEAL);
            response.setPlayerHand(playerHand);
            response.setDealerHand(dealerHand);  // Dealer cards sent but client shouldn't show them yet
            response.setAnteWager(anteWager);
            response.setPairPlusWager(pairPlusWager);
            response.setTotalWinnings(totalWinnings);
            
            objectOut.writeObject(response);
            objectOut.flush();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Handles play decision - evaluates hands and calculates winnings.
     */
    private void handlePlay(PokerInfo info) {
        try {
            playWager = info.getPlayWager();
            
            server.logToServer("Client #" + clientId + " chose to PLAY with wager: $" + playWager);
            
            // Evaluate the hand
            PokerInfo result = evaluateHand();
            
            objectOut.writeObject(result);
            objectOut.flush();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Handles fold decision - player loses ante and pair plus bets.
     */
    private void handleFold(PokerInfo info) {
        try {
            server.logToServer("Client #" + clientId + " chose to FOLD");
            
            // Player loses ante and pair plus
            int losses = anteWager + pairPlusWager;
            totalWinnings -= losses;
            
            PokerInfo result = new PokerInfo();
            result.setMessageType(PokerInfo.RESULT);
            result.setGameResult("FOLD");
            result.setWinnings(-losses);
            result.setTotalWinnings(totalWinnings);
            result.setPlayerHand(playerHand);
            result.setDealerHand(dealerHand);
            result.setMessage("You folded. Lost $" + losses);
            
            server.logToServer("Client #" + clientId + " folded and lost $" + losses);
            
            objectOut.writeObject(result);
            objectOut.flush();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Evaluates the complete hand including dealer qualification
     * and calculates all winnings.
     */
    private PokerInfo evaluateHand() {
        PokerInfo result = new PokerInfo();
        result.setMessageType(PokerInfo.RESULT);
        result.setPlayerHand(playerHand);
        result.setDealerHand(dealerHand);
        
        int handWinnings = 0;
        StringBuilder message = new StringBuilder();
        
        // Evaluate Pair Plus first (independent of dealer)
        int ppWinnings = ThreeCardLogic.evalPPWinnings(playerHand, pairPlusWager);
        if (pairPlusWager > 0) {
            if (ppWinnings > 0) {
                handWinnings += ppWinnings;
                message.append("Pair Plus won $").append(ppWinnings).append(". ");
            } else {
                handWinnings -= pairPlusWager;
                message.append("Pair Plus lost $").append(pairPlusWager).append(". ");
            }
        }
        result.setPairPlusWinnings(ppWinnings);
        
        // Check if dealer qualifies
        boolean dealerQualifies = ThreeCardLogic.isQueenHighOrBetter(dealerHand);
        
        if (!dealerQualifies) {
            // Dealer doesn't qualify - play wager returned, ante is pushed
            message.append("Dealer does not qualify (no Queen high). Play wager returned. ");
            result.setGameResult("PUSH");
        } else {
            // Dealer qualifies - compare hands
            int comparison = ThreeCardLogic.compareHands(dealerHand, playerHand);
            
            if (comparison == 2) {
                // Player wins
                int antePlayWin = (anteWager + playWager) * 2;  // 1:1 payout
                handWinnings += antePlayWin;
                message.append("You beat the dealer! Won $").append(antePlayWin).append(". ");
                result.setGameResult("WIN");
            } else if (comparison == 1) {
                // Dealer wins
                int antePlayLoss = anteWager + playWager;
                handWinnings -= antePlayLoss;
                message.append("Dealer wins. Lost $").append(antePlayLoss).append(". ");
                result.setGameResult("LOSE");
            } else {
                // Tie - very rare
                message.append("Tie with dealer. Bets returned. ");
                result.setGameResult("TIE");
            }
        }
        
        totalWinnings += handWinnings;
        
        result.setWinnings(handWinnings);
        result.setTotalWinnings(totalWinnings);
        result.setMessage(message.toString());
        
        server.logToServer("Client #" + clientId + " hand result: " + 
                         result.getGameResult() + ", won/lost $" + handWinnings + 
                         ", total: $" + totalWinnings);
        
        return result;
    }
    
    /**
     * Handles new game request - resets for next hand.
     */
    private void handleNewGame() {
        server.logToServer("Client #" + clientId + " started a new hand");
        // Game state is reset when new bets are placed
    }
    
    /**
     * Closes the connection and removes this client from the server.
     */
    public void closeConnection() {
        try {
            if (objectIn != null) objectIn.close();
            if (objectOut != null) objectOut.close();
            if (clientSocket != null) clientSocket.close();
            server.removeClient(this);
            server.logToServer("Client #" + clientId + " disconnected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Gets this client's ID.
     * 
     * @return The client ID
     */
    public int getClientId() {
        return clientId;
    }
}
