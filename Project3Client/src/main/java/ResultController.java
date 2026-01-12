import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.application.Platform;

/**
 * ResultController manages the result screen that displays
 * the outcome of each hand and allows the player to continue or exit.
 */
public class ResultController {
    
    @FXML
    private Label resultLabel;
    
    @FXML
    private Label amountLabel;
    
    @FXML
    private TextArea detailsArea;
    
    @FXML
    private Label totalWinningsLabel;
    
    @FXML
    private Button playAgainButton;
    
    @FXML
    private Button exitButton;
    
    private ClientApplication application;
    private NetworkClient networkClient;
    
    /**
     * Initialize method called by JavaFX after FXML loading.
     */
    @FXML
    public void initialize() {
        // Will be populated by displayResult method
    }
    
    /**
     * Sets the reference to the main application.
     */
    public void setApplication(ClientApplication application) {
        this.application = application;
    }
    
    /**
     * Sets the network client reference.
     */
    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
    }
    
    /**
     * Displays the game result.
     * 
     * @param result The PokerInfo containing the game result
     */
    public void displayResult(PokerInfo result) {
        String gameResult = result.getGameResult();
        int winnings = result.getWinnings();
        int totalWinnings = result.getTotalWinnings();
        
        // Set main result text and style
        if (gameResult.equals("WIN")) {
            resultLabel.setText("🎉 YOU WIN! 🎉");
            resultLabel.setStyle("-fx-text-fill: #28A745; -fx-font-size: 36px; -fx-font-weight: bold;");
        } else if (gameResult.equals("LOSE")) {
            resultLabel.setText("😞 YOU LOSE");
            resultLabel.setStyle("-fx-text-fill: #DC3545; -fx-font-size: 36px; -fx-font-weight: bold;");
        } else if (gameResult.equals("FOLD")) {
            resultLabel.setText("FOLDED");
            resultLabel.setStyle("-fx-text-fill: #FFC107; -fx-font-size: 36px; -fx-font-weight: bold;");
        } else if (gameResult.equals("PUSH")) {
            resultLabel.setText("PUSH");
            resultLabel.setStyle("-fx-text-fill: #17A2B8; -fx-font-size: 36px; -fx-font-weight: bold;");
        } else if (gameResult.equals("TIE")) {
            resultLabel.setText("TIE");
            resultLabel.setStyle("-fx-text-fill: #6C757D; -fx-font-size: 36px; -fx-font-weight: bold;");
        }
        
        // Set amount won/lost
        String amountText;
        if (winnings > 0) {
            amountText = "Won: +$" + winnings;
            amountLabel.setStyle("-fx-text-fill: #28A745; -fx-font-size: 24px; -fx-font-weight: bold;");
        } else if (winnings < 0) {
            amountText = "Lost: $" + Math.abs(winnings);
            amountLabel.setStyle("-fx-text-fill: #DC3545; -fx-font-size: 24px; -fx-font-weight: bold;");
        } else {
            amountText = "No Change: $0";
            amountLabel.setStyle("-fx-text-fill: #6C757D; -fx-font-size: 24px;");
        }
        amountLabel.setText(amountText);
        
        // Set total winnings
        totalWinningsLabel.setText("Total Winnings: $" + totalWinnings);
        
        // Build details text
        StringBuilder details = new StringBuilder();
        details.append("═══════════════════════════════\n");
        details.append("HAND DETAILS\n");
        details.append("═══════════════════════════════\n\n");
        
        // Show hands
        details.append("Your Hand:\n");
        for (Card card : result.getPlayerHand()) {
            details.append("  ").append(card.toString()).append("\n");
        }
        details.append("\n");
        
        details.append("Dealer's Hand:\n");
        for (Card card : result.getDealerHand()) {
            details.append("  ").append(card.toString()).append("\n");
        }
        details.append("\n");
        
        // Show hand evaluations
        int playerRank = ThreeCardLogic.evalHand(result.getPlayerHand());
        int dealerRank = ThreeCardLogic.evalHand(result.getDealerHand());
        
        details.append("Your Hand: ").append(getHandRankName(playerRank)).append("\n");
        details.append("Dealer's Hand: ").append(getHandRankName(dealerRank)).append("\n\n");
        
        // Show result message from server
        if (result.getMessage() != null && !result.getMessage().isEmpty()) {
            details.append("═══════════════════════════════\n");
            details.append(result.getMessage()).append("\n");
            details.append("═══════════════════════════════\n");
        }
        
        detailsArea.setText(details.toString());
    }
    
    /**
     * Gets the name of a hand rank.
     */
    private String getHandRankName(int rank) {
        switch (rank) {
            case ThreeCardLogic.STRAIGHT_FLUSH:
                return "Straight Flush";
            case ThreeCardLogic.THREE_OF_A_KIND:
                return "Three of a Kind";
            case ThreeCardLogic.STRAIGHT:
                return "Straight";
            case ThreeCardLogic.FLUSH:
                return "Flush";
            case ThreeCardLogic.PAIR:
                return "Pair";
            default:
                return "High Card";
        }
    }
    
    /**
     * Handles Play Again button click.
     * Returns to gameplay screen for next hand.
     */
    @FXML
    public void handlePlayAgain(ActionEvent event) {
        // Send NEW_GAME message to server
        PokerInfo newGameInfo = new PokerInfo();
        newGameInfo.setMessageType(PokerInfo.NEW_GAME);
        networkClient.sendToServer(newGameInfo);
        
        // Return to gameplay scene
        application.showGamePlayScene(networkClient);
    }
    
    /**
     * Handles Exit button click.
     * Disconnects and closes application.
     */
    @FXML
    public void handleExit(ActionEvent event) {
        if (networkClient != null) {
            networkClient.disconnect();
        }
        Platform.exit();
        System.exit(0);
    }
}
