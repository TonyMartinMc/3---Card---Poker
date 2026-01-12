import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * ClientApplication is the main entry point for the client program.
 * It manages the three scenes: Welcome, GamePlay, and Result.
 */
public class ClientApplication extends Application {
    
    private Stage primaryStage;
    private NetworkClient networkClient;
    private String currentStylesheet = "/css/client-styles.css";
    
    /**
     * Main method - launches the JavaFX application.
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * Start method - initializes the JavaFX stage and loads the welcome scene.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("3 Card Poker - Client");
        
        // Show welcome scene
        showWelcomeScene();
        
        // Handle window close
        primaryStage.setOnCloseRequest(event -> {
            if (networkClient != null) {
                networkClient.disconnect();
            }
            System.exit(0);
        });
        
        primaryStage.show();
    }
    
    /**
     * Loads and displays the welcome/connection scene.
     */
    public void showWelcomeScene() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/welcome.fxml"));
            Parent root = loader.load();
            
            WelcomeController controller = loader.getController();
            controller.setApplication(this);
            
            Scene scene = new Scene(root, 600, 500);
            scene.getStylesheets().add(getClass().getResource(currentStylesheet).toExternalForm());
            
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Loads and displays the gameplay scene.
     * 
     * @param networkClient The NetworkClient instance to use
     */
    public void showGamePlayScene(NetworkClient networkClient) {
        this.networkClient = networkClient;
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/gameplay.fxml"));
            Parent root = loader.load();
            
            GamePlayController controller = loader.getController();
            controller.setApplication(this);
            controller.setNetworkClient(networkClient);
            
            Scene scene = new Scene(root, 900, 700);
            scene.getStylesheets().add(getClass().getResource(currentStylesheet).toExternalForm());
            
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Loads and displays the result scene.
     * 
     * @param result The game result to display
     */
    public void showResultScene(PokerInfo result) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/result.fxml"));
            Parent root = loader.load();
            
            ResultController controller = loader.getController();
            controller.setApplication(this);
            controller.setNetworkClient(networkClient);
            controller.displayResult(result);
            
            Scene scene = new Scene(root, 600, 600);
            scene.getStylesheets().add(getClass().getResource(currentStylesheet).toExternalForm());
            
            primaryStage.setScene(scene);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Switches between style themes.
     */
    public void switchTheme() {
        if (currentStylesheet.equals("/css/client-styles.css")) {
            currentStylesheet = "/css/client-styles-alt.css";
        } else {
            currentStylesheet = "/css/client-styles.css";
        }
        
        // Reload current scene with new stylesheet
        Scene currentScene = primaryStage.getScene();
        currentScene.getStylesheets().clear();
        currentScene.getStylesheets().add(getClass().getResource(currentStylesheet).toExternalForm());
    }
    
    /**
     * Gets the network client.
     * 
     * @return The NetworkClient instance
     */
    public NetworkClient getNetworkClient() {
        return networkClient;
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
