import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

/**
 * GameServerController manages the main server display that shows
 * all connected clients and the game event log.
 */
public class GameServerController {
    
    @FXML
    private ListView<String> gameLogListView;
    
    @FXML
    private Label clientCountLabel;
    
    @FXML
    private Button stopServerButton;
    
    private PokerServer server;
    
    /**
     * Initialize method called by JavaFX after FXML loading.
     */
    @FXML
    public void initialize() {
        clientCountLabel.setText("Clients Connected: 0");
    }
    
    /**
     * Sets the server reference and sets up logging callback.
     * 
     * @param server The PokerServer instance
     */
    public void setServer(PokerServer server) {
        this.server = server;
        
        // Add initial message
        addGameLog("Server is running and waiting for clients...");
        addGameLog("Maximum 8 clients can connect");
        
        // Start a thread to update client count periodically
        Thread updateThread = new Thread(() -> {
            while (server.isRunning()) {
                try {
                    Platform.runLater(() -> {
                        int count = server.getClientCount();
                        clientCountLabel.setText("Clients Connected: " + count);
                    });
                    Thread.sleep(1000);  // Update every second
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }
    
    /**
     * Adds a message to the game log ListView.
     * This method is thread-safe (can be called from any thread).
     * 
     * @param message The message to add to the log
     */
    public void addGameLog(String message) {
        Platform.runLater(() -> {
            String timestamp = java.time.LocalTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            gameLogListView.getItems().add("[" + timestamp + "] " + message);
            
            // Auto-scroll to bottom
            gameLogListView.scrollTo(gameLogListView.getItems().size() - 1);
        });
    }
    
    /**
     * Handles the Stop Server button click.
     * Stops the server and shuts down the application.
     */
    @FXML
    public void handleStopServer(ActionEvent event) {
        if (server != null) {
            addGameLog("Stopping server...");
            server.stopServer();
        }
        
        // Give a moment for cleanup, then exit
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                Platform.exit();
                System.exit(0);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
