import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * ServerApplication is the main entry point for the server program.
 * It sets up the JavaFX application and loads the initial FXML scene.
 */
public class ServerApplication extends Application {
    
    private Stage primaryStage;
    
    /**
     * Main method - launches the JavaFX application.
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * Start method - initializes the JavaFX stage and loads the intro scene.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("3 Card Poker - Server");
        
        // Load the intro scene where port number is entered
        showIntroScene();
        
        primaryStage.show();
    }
    
    /**
     * Loads and displays the intro scene (port selection).
     */
    private void showIntroScene() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/server-intro.fxml"));
            Parent root = loader.load();
            
            // Get controller and set stage reference
            ServerController controller = loader.getController();
            controller.setApplication(this);
            
            Scene scene = new Scene(root, 600, 400);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Switches to the game server scene (showing client connections and game log).
     * 
     * @param server The PokerServer instance to pass to the controller
     */
    public void showGameScene(PokerServer server) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/server-game.fxml"));
            Parent root = loader.load();
            
            // Get controller and set up server connection
            GameServerController controller = loader.getController();
            
            // Set up the logging callback to connect server messages to the UI
            server.setLogCallback(controller::addGameLog);
            controller.setServer(server);
            
            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Gets the primary stage.
     * 
     * @return The primary stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
