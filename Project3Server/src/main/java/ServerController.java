import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * ServerController manages the intro screen for the server where
 * the user enters the port number and starts the server.
 */
public class ServerController {
    
    @FXML
    private TextField portField;
    
    @FXML
    private Button startButton;
    
    @FXML
    private Label statusLabel;
    
    private ServerApplication application;
    private PokerServer server;
    
    /**
     * Initialize method called by JavaFX after FXML loading.
     * Sets default port value.
     */
    @FXML
    public void initialize() {
        portField.setText("5555");  // Default port
    }
    
    /**
     * Sets the reference to the main application.
     * 
     * @param application The ServerApplication instance
     */
    public void setApplication(ServerApplication application) {
        this.application = application;
    }
    
    /**
     * Handles the Start Server button click.
     * Validates port number and starts the server.
     */
    @FXML
    public void handleStartServer(ActionEvent event) {
        try {
            // Get and validate port number
            String portText = portField.getText().trim();
            if (portText.isEmpty()) {
                showError("Port Error", "Please enter a port number");
                return;
            }
            
            int port = Integer.parseInt(portText);
            if (port < 1024 || port > 65535) {
                showError("Port Error", "Port number must be between 1024 and 65535");
                return;
            }
            
            // Create and start server
            server = new PokerServer(port, message -> {
                // This callback is not used in the intro screen
                // The game scene will handle logging
            });
            
            server.start();
            
            // Switch to game scene
            application.showGameScene(server);
            
        } catch (NumberFormatException e) {
            showError("Port Error", "Please enter a valid port number");
        } catch (Exception e) {
            showError("Server Error", "Failed to start server: " + e.getMessage());
        }
    }
    
    /**
     * Shows an error dialog.
     * 
     * @param title The dialog title
     * @param message The error message
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
