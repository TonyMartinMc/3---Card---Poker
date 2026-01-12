import javafx.application.Platform;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * PokerServer is the main server class that runs on its own thread.
 * It accepts client connections (up to 8) and creates a ClientHandler
 * for each one. The server runs independently of the JavaFX UI thread.
 */
public class PokerServer extends Thread {
    
    private int port;
    private ServerSocket serverSocket;
    private ArrayList<ClientHandler> clientHandlers;
    private boolean running;
    private Consumer<String> logCallback;
    private int clientCounter;
    private static final int MAX_CLIENTS = 8;
    
    /**
     * Constructor for PokerServer.
     * 
     * @param port The port number to listen on
     * @param logCallback Callback function to send log messages to the GUI
     */
    public PokerServer(int port, Consumer<String> logCallback) {
        this.port = port;
        this.logCallback = logCallback;
        this.clientHandlers = new ArrayList<>();
        this.running = false;
        this.clientCounter = 1;
    }
    
    /**
     * Main run method for the server thread.
     * Accepts incoming client connections and creates handlers for them.
     */
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            
            logToServer("Server started on port " + port);
            logToServer("Waiting for clients to connect...");
            
            while (running) {
                try {
                    // Accept new client connection
                    Socket clientSocket = serverSocket.accept();
                    
                    // Check if we've reached max clients
                    if (clientHandlers.size() >= MAX_CLIENTS) {
                        logToServer("Client rejected - server is full (max 8 clients)");
                        clientSocket.close();
                        continue;
                    }
                    
                    // Create and start new client handler
                    ClientHandler handler = new ClientHandler(clientSocket, clientCounter, this);
                    clientHandlers.add(handler);
                    handler.start();
                    
                    logToServer("New client connected: Client #" + clientCounter);
                    logToServer("Total clients connected: " + clientHandlers.size());
                    
                    clientCounter++;
                    
                } catch (Exception e) {
                    if (running) {
                        logToServer("Error accepting client: " + e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            logToServer("Server error: " + e.getMessage());
        }
    }
    
    /**
     * Stops the server and closes all client connections.
     */
    public void stopServer() {
        try {
            running = false;
            
            // Close all client handlers
            for (ClientHandler handler : new ArrayList<>(clientHandlers)) {
                handler.closeConnection();
            }
            
            // Close server socket
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            logToServer("Server stopped");
            
        } catch (Exception e) {
            logToServer("Error stopping server: " + e.getMessage());
        }
    }
    
    /**
     * Removes a client handler from the active list.
     * Called when a client disconnects.
     * 
     * @param handler The ClientHandler to remove
     */
    public void removeClient(ClientHandler handler) {
        clientHandlers.remove(handler);
        logToServer("Client #" + handler.getClientId() + " removed. " +
                   "Total clients: " + clientHandlers.size());
    }
    
    /**
     * Sets the log callback function.
     * 
     * @param logCallback The callback function for log messages
     */
    public void setLogCallback(Consumer<String> logCallback) {
        this.logCallback = logCallback;
    }
    
    /**
     * Sends a log message to the GUI using Platform.runLater.
     * This ensures thread-safe updates to the JavaFX UI.
     * 
     * @param message The message to log
     */
    public void logToServer(String message) {
        Platform.runLater(() -> {
            if (logCallback != null) {
                logCallback.accept(message);
            }
        });
    }
    
    /**
     * Gets the number of currently connected clients.
     * 
     * @return Number of active clients
     */
    public int getClientCount() {
        return clientHandlers.size();
    }
    
    /**
     * Checks if the server is currently running.
     * 
     * @return true if server is running
     */
    public boolean isRunning() {
        return running;
    }
}
