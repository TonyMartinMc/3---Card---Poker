import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.application.Platform;
import java.util.ArrayList;

/**
 * GamePlayController manages the main game play screen where users
 * place bets, view cards, and make play/fold decisions.
 */
public class GamePlayController {
    
    // Card displays
    @FXML private Label playerCard1;
    @FXML private Label playerCard2;
    @FXML private Label playerCard3;
    @FXML private Label dealerCard1;
    @FXML private Label dealerCard2;
    @FXML private Label dealerCard3;
    
    // Betting controls
    @FXML private TextField anteField;
    @FXML private TextField pairPlusField;
    @FXML private Button dealButton;
    
    // Action buttons
    @FXML private Button playButton;
    @FXML private Button foldButton;
    
    // Display labels
    @FXML private Label anteLabel;
    @FXML private Label pairPlusLabel;
    @FXML private Label playLabel;
    @FXML private Label totalWinningsLabel;
    @FXML private TextArea gameInfoArea;
    
    // Menu items
    @FXML private MenuItem exitMenuItem;
    @FXML private MenuItem freshStartMenuItem;
    @FXML private MenuItem newLookMenuItem;
    
    private ClientApplication application;
    private NetworkClient networkClient;
    private int totalWinnings = 0;
    private int currentAnte = 0;
    private int currentPairPlus = 0;
    
    /**
     * Initialize method called by JavaFX after FXML loading.
     */
    @FXML
    public void initialize() {
        // Set default values
        anteField.setText("5");
        pairPlusField.setText("0");
        
        // Initial state - only deal button enabled
        enableBetting(true);
        enableActions(false);
        
        // Initialize labels
        updateBetLabels(0, 0, 0);
        totalWinningsLabel.setText("Total Winnings: $0");
        
        addGameInfo("Welcome to 3 Card Poker!");
        addGameInfo("Place your bets and click Deal to start.");
    }
    
    /**
     * Sets the reference to the main application.
     */
    public void setApplication(ClientApplication application) {
        this.application = application;
    }
    
    /**
     * Sets the network client and sets up response handler.
     */
    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
        
        // Set up handler for server responses
        networkClient.setResponseHandler(info -> {
            handleServerResponse(info);
        });
    }
    
    /**
     * Handles the Deal button click.
     * Validates bets and sends them to the server.
     */
    @FXML
    public void handleDeal(ActionEvent event) {
        try {
            // Get and validate bets
            int ante = Integer.parseInt(anteField.getText().trim());
            int pairPlus = 0;
            
            String ppText = pairPlusField.getText().trim();
            if (!ppText.isEmpty()) {
                pairPlus = Integer.parseInt(ppText);
            }
            
            // Validate ante
            if (ante < 5 || ante > 25) {
                showError("Invalid Ante", "Ante must be between $5 and $25");
                return;
            }
            
            // Validate pair plus
            if (pairPlus != 0 && (pairPlus < 5 || pairPlus > 25)) {
                showError("Invalid Pair Plus", "Pair Plus must be $0 or between $5 and $25");
                return;
            }
            
            // Store current bets
            currentAnte = ante;
            currentPairPlus = pairPlus;
            
            // Send bets to server
            PokerInfo betInfo = new PokerInfo();
            betInfo.setMessageType(PokerInfo.PLACE_BET);
            betInfo.setAnteWager(ante);
            betInfo.setPairPlusWager(pairPlus);
            
            networkClient.sendToServer(betInfo);
            
            // Update UI
            updateBetLabels(ante, pairPlus, 0);
            addGameInfo("Bets placed: Ante $" + ante + ", Pair Plus $" + pairPlus);
            addGameInfo("Dealing cards...");
            
            // Disable betting until next hand
            enableBetting(false);
            
        } catch (NumberFormatException e) {
            showError("Invalid Input", "Please enter valid numbers for bets");
        }
    }
    
    /**
     * Handles the Play button click.
     * Sends play decision to server.
     */
    @FXML
    public void handlePlay(ActionEvent event) {
        // Play wager must equal ante
        PokerInfo playInfo = new PokerInfo();
        playInfo.setMessageType(PokerInfo.PLAY);
        playInfo.setPlayWager(currentAnte);
        
        networkClient.sendToServer(playInfo);
        
        updateBetLabels(currentAnte, currentPairPlus, currentAnte);
        addGameInfo("You chose to PLAY with wager $" + currentAnte);
        addGameInfo("Revealing dealer's hand...");
        
        // Disable actions
        enableActions(false);
    }
    
    /**
     * Handles the Fold button click.
     * Sends fold decision to server.
     */
    @FXML
    public void handleFold(ActionEvent event) {
        PokerInfo foldInfo = new PokerInfo();
        foldInfo.setMessageType(PokerInfo.FOLD);
        
        networkClient.sendToServer(foldInfo);
        
        addGameInfo("You chose to FOLD");
        
        // Disable actions
        enableActions(false);
    }
    
    /**
     * Handles responses from the server.
     */
    private void handleServerResponse(PokerInfo info) {
        String messageType = info.getMessageType();
        
        if (messageType.equals(PokerInfo.DEAL)) {
            handleDealResponse(info);
        } else if (messageType.equals(PokerInfo.RESULT)) {
            handleResultResponse(info);
        }
    }
    
    /**
     * Handles the DEAL response - displays cards.
     */
    private void handleDealResponse(PokerInfo info) {
        // Display player cards
        ArrayList<Card> playerHand = info.getPlayerHand();
        displayPlayerCards(playerHand);
        
        // Show dealer cards as face down
        displayDealerCards(null, false);
        
        addGameInfo("Cards dealt! Make your decision.");
        
        // Enable play/fold buttons
        enableActions(true);
    }
    
    /**
     * Handles the RESULT response - shows outcome.
     */
    private void handleResultResponse(PokerInfo info) {
        // Reveal dealer cards
        ArrayList<Card> dealerHand = info.getDealerHand();
        displayDealerCards(dealerHand, true);
        
        // Update total winnings
        totalWinnings = info.getTotalWinnings();
        totalWinningsLabel.setText("Total Winnings: $" + totalWinnings);
        
        // Wait a moment for user to see cards, then show result
        Thread delayThread = new Thread(() -> {
            try {
                Thread.sleep(2000);  // 2 second delay
                Platform.runLater(() -> {
                    application.showResultScene(info);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        delayThread.start();
    }
    
    /**
     * Displays player cards.
     */
    private void displayPlayerCards(ArrayList<Card> cards) {
        if (cards != null && cards.size() == 3) {
            playerCard1.setText(cards.get(0).toShortString());
            playerCard2.setText(cards.get(1).toShortString());
            playerCard3.setText(cards.get(2).toShortString());
            
            playerCard1.getStyleClass().removeAll("card-back");
            playerCard2.getStyleClass().removeAll("card-back");
            playerCard3.getStyleClass().removeAll("card-back");
            playerCard1.getStyleClass().add("card-face");
            playerCard2.getStyleClass().add("card-face");
            playerCard3.getStyleClass().add("card-face");
        } else {
            // Clear card displays
            playerCard1.setText("");
            playerCard2.setText("");
            playerCard3.setText("");
            
            playerCard1.getStyleClass().removeAll("card-face");
            playerCard2.getStyleClass().removeAll("card-face");
            playerCard3.getStyleClass().removeAll("card-face");
            playerCard1.getStyleClass().add("card-back");
            playerCard2.getStyleClass().add("card-back");
            playerCard3.getStyleClass().add("card-back");
        }
    }
    
    /**
     * Displays dealer cards (face up or face down).
     */
    private void displayDealerCards(ArrayList<Card> cards, boolean faceUp) {
        if (!faceUp || cards == null) {
            // Show card backs
            dealerCard1.setText("🂠");
            dealerCard2.setText("🂠");
            dealerCard3.setText("🂠");
            
            dealerCard1.getStyleClass().removeAll("card-face");
            dealerCard2.getStyleClass().removeAll("card-face");
            dealerCard3.getStyleClass().removeAll("card-face");
            dealerCard1.getStyleClass().add("card-back");
            dealerCard2.getStyleClass().add("card-back");
            dealerCard3.getStyleClass().add("card-back");
        } else {
            // Show actual cards
            dealerCard1.setText(cards.get(0).toShortString());
            dealerCard2.setText(cards.get(1).toShortString());
            dealerCard3.setText(cards.get(2).toShortString());
            
            dealerCard1.getStyleClass().removeAll("card-back");
            dealerCard2.getStyleClass().removeAll("card-back");
            dealerCard3.getStyleClass().removeAll("card-back");
            dealerCard1.getStyleClass().add("card-face");
            dealerCard2.getStyleClass().add("card-face");
            dealerCard3.getStyleClass().add("card-face");
        }
    }
    
    /**
     * Updates the bet display labels.
     */
    private void updateBetLabels(int ante, int pairPlus, int play) {
        anteLabel.setText("Ante: $" + ante);
        pairPlusLabel.setText("Pair+: $" + pairPlus);
        playLabel.setText("Play: $" + play);
    }
    
    /**
     * Adds a message to the game info area.
     */
    private void addGameInfo(String message) {
        gameInfoArea.appendText(message + "\n");
    }
    
    /**
     * Enables or disables betting controls.
     */
    private void enableBetting(boolean enable) {
        anteField.setDisable(!enable);
        pairPlusField.setDisable(!enable);
        dealButton.setDisable(!enable);
    }
    
    /**
     * Enables or disables action buttons.
     */
    private void enableActions(boolean enable) {
        playButton.setDisable(!enable);
        foldButton.setDisable(!enable);
    }
    
    /**
     * Handles Exit menu item.
     */
    @FXML
    public void handleExit(ActionEvent event) {
        if (networkClient != null) {
            networkClient.disconnect();
        }
        Platform.exit();
        System.exit(0);
    }
    
    /**
     * Handles Fresh Start menu item.
     */
    @FXML
    public void handleFreshStart(ActionEvent event) {
        totalWinnings = 0;
        totalWinningsLabel.setText("Total Winnings: $0");
        updateBetLabels(0, 0, 0);
        gameInfoArea.clear();
        addGameInfo("Fresh start! Place your bets.");
        enableBetting(true);
        enableActions(false);
        
        // Clear cards
        displayPlayerCards(null);
        displayDealerCards(null, false);
    }
    
    /**
     * Handles New Look menu item.
     */
    @FXML
    public void handleNewLook(ActionEvent event) {
        application.switchTheme();
    }
    
    /**
     * Shows an error dialog.
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
