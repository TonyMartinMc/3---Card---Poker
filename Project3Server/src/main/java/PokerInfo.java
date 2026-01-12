import java.io.Serializable;
import java.util.ArrayList;

/**
 * PokerInfo is the data transfer object used for ALL communication
 * between the server and clients. It contains all information needed
 * for each stage of the game.
 * 
 * This class MUST be identical in both the server and client projects.
 */
public class PokerInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Message type constants
    public static final String PLACE_BET = "PLACE_BET";
    public static final String DEAL = "DEAL";
    public static final String PLAY = "PLAY";
    public static final String FOLD = "FOLD";
    public static final String RESULT = "RESULT";
    public static final String NEW_GAME = "NEW_GAME";
    
    // Communication type
    private String messageType;
    
    // Wager amounts
    private int anteWager;
    private int pairPlusWager;
    private int playWager;
    
    // Card data
    private ArrayList<Card> playerHand;
    private ArrayList<Card> dealerHand;
    
    // Results
    private String gameResult;      // "WIN", "LOSE", "FOLD", "PUSH"
    private int winnings;           // Amount won/lost this hand
    private int totalWinnings;      // Total winnings for session
    private int pairPlusWinnings;   // Pair Plus winnings this hand
    
    // Messages
    private String message;
    
    /**
     * Default constructor
     */
    public PokerInfo() {
        this.playerHand = new ArrayList<>();
        this.dealerHand = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
    
    public int getAnteWager() {
        return anteWager;
    }
    
    public void setAnteWager(int anteWager) {
        this.anteWager = anteWager;
    }
    
    public int getPairPlusWager() {
        return pairPlusWager;
    }
    
    public void setPairPlusWager(int pairPlusWager) {
        this.pairPlusWager = pairPlusWager;
    }
    
    public int getPlayWager() {
        return playWager;
    }
    
    public void setPlayWager(int playWager) {
        this.playWager = playWager;
    }
    
    public ArrayList<Card> getPlayerHand() {
        return playerHand;
    }
    
    public void setPlayerHand(ArrayList<Card> playerHand) {
        this.playerHand = playerHand;
    }
    
    public ArrayList<Card> getDealerHand() {
        return dealerHand;
    }
    
    public void setDealerHand(ArrayList<Card> dealerHand) {
        this.dealerHand = dealerHand;
    }
    
    public String getGameResult() {
        return gameResult;
    }
    
    public void setGameResult(String gameResult) {
        this.gameResult = gameResult;
    }
    
    public int getWinnings() {
        return winnings;
    }
    
    public void setWinnings(int winnings) {
        this.winnings = winnings;
    }
    
    public int getTotalWinnings() {
        return totalWinnings;
    }
    
    public void setTotalWinnings(int totalWinnings) {
        this.totalWinnings = totalWinnings;
    }
    
    public int getPairPlusWinnings() {
        return pairPlusWinnings;
    }
    
    public void setPairPlusWinnings(int pairPlusWinnings) {
        this.pairPlusWinnings = pairPlusWinnings;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
