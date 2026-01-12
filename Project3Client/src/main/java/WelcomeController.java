import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * WelcomeController manages the welcome screen where users
 * connect to the server.
 */
public class WelcomeController {
    
    @FXML
    private TextField ipField;
    
    @FXML
    private TextField portField;
    
    @FXML
    private Button connectButton;
    
    @FXML
    private Label statusLabel;
    
    private ClientApplication application;
    
    /**
     * Initialize method called by JavaFX after FXML loading.
     * Sets default values.
     */
    @FXML
    public void initialize() {
        ipField.setText("127.0.0.1");  // Default localhost
        portField.setText("5555");      // Default port
        statusLabel.setText("Ready to connect");
    }
    
    /**
     * Sets the reference to the main application.
     * 
     * @param application The ClientApplication instance
     */
    public void setApplication(ClientApplication application) {
        this.application = application;
    }
    
    /**
     * Handles the Connect button click.
     * Attempts to connect to the server.
     */
    @FXML
    public void handleConnect(ActionEvent event) {
        try {
            // Get and validate inputs
            String ip = ipField.getText().trim();
            String portText = portField.getText().trim();
            
            if (ip.isEmpty()) {
                showError("Connection Error", "Please enter an IP address");
                return;
            }
            
            if (portText.isEmpty()) {
                showError("Connection Error", "Please enter a port number");
                return;
            }
            
            int port = Integer.parseInt(portText);
            if (port < 1024 || port > 65535) {
                showError("Connection Error", "Port must be between 1024 and 65535");
                return;
            }
            
            // Update status
            statusLabel.setText("Connecting...");
            connectButton.setDisable(true);
            
            // Create and start network client
            NetworkClient networkClient = new NetworkClient(ip, port);
            networkClient.start();
            
            // Wait for connection with reasonable timeout
            if (networkClient.waitForConnection(5000)) {
                // Switch to gameplay scene
                application.showGamePlayScene(networkClient);
            } else {
                showError("Connection Failed", "Could not connect to server at " + ip + ":" + port);
                statusLabel.setText("Connection failed");
                connectButton.setDisable(false);
            }
            
        } catch (NumberFormatException e) {
            showError("Invalid Port", "Please enter a valid port number");
            statusLabel.setText("Invalid port number");
            connectButton.setDisable(false);
        } catch (Exception e) {
            showError("Connection Error", "Error: " + e.getMessage());
            statusLabel.setText("Error connecting");
            connectButton.setDisable(false);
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
