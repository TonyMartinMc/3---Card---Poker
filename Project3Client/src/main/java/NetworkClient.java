import javafx.application.Platform;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * NetworkClient handles the socket connection and communication with the server.
 * It runs on a separate thread to avoid blocking the JavaFX UI thread.
 */
public class NetworkClient extends Thread {
    
    private Socket socket;
    private ObjectInputStream objectIn;
    private ObjectOutputStream objectOut;
    private String ipAddress;
    private int port;
    private boolean connected;
    private Consumer<PokerInfo> responseHandler;
    private Object connectionLock = new Object();
    private boolean connectionAttempted = false;
    private boolean listeningStarted = false;
    
    /**
     * Constructor for NetworkClient.
     * 
     * @param ip Server IP address
     * @param port Server port number
     */
    public NetworkClient(String ip, int port) {
        this.ipAddress = ip;
        this.port = port;
        this.connected = false;
    }
    
    /**
     * Main run method for the network client thread.
     * Establishes connection and listens for server responses.
     */
    @Override
    public void run() {
        try {
            synchronized (connectionLock) {
                // Connect to server
                socket = new Socket(ipAddress, port);
                objectOut = new ObjectOutputStream(socket.getOutputStream());
                objectIn = new ObjectInputStream(socket.getInputStream());
                connected = true;
                connectionAttempted = true;
                connectionLock.notifyAll();  // Notify waiting threads
            }
            
            System.out.println("Connected to server at " + ipAddress + ":" + port);
            
            // Don't start reading immediately - wait for client to send something first
            // The read loop will be started when the first message is sent
            
        } catch (Exception e) {
            synchronized (connectionLock) {
                System.err.println("Connection error: " + e.getMessage());
                connected = false;
                connectionAttempted = true;
                connectionLock.notifyAll();  // Notify waiting threads of failure
            }
        }
    }
    
    /**
     * Starts the message listening loop.
     * This should be called after the first message is sent to avoid blocking.
     */
    private void startListening() {
        if (!listeningStarted) {
            listeningStarted = true;
            Thread listenThread = new Thread(() -> {
                // Listen for server responses
                while (connected) {
                    try {
                        PokerInfo info = (PokerInfo) objectIn.readObject();
                        
                        // Pass response to handler on JavaFX thread
                        Platform.runLater(() -> {
                            if (responseHandler != null) {
                                responseHandler.accept(info);
                            }
                        });
                        
                    } catch (Exception e) {
                        if (connected) {
                            System.err.println("Error receiving from server: " + e.getMessage());
                            connected = false;
                        }
                        break;
                    }
                }
            });
            listenThread.setDaemon(true);
            listenThread.start();
        }
    }
    
    /**
     * Waits for connection to be established with a timeout.
     * 
     * @param timeoutMs Maximum time to wait in milliseconds
     * @return true if connected, false if timeout or failed
     */
    public boolean waitForConnection(int timeoutMs) {
        synchronized (connectionLock) {
            long startTime = System.currentTimeMillis();
            
            while (!connectionAttempted) {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed >= timeoutMs) {
                    return false;  // Timeout
                }
                
                try {
                    long remainingTime = timeoutMs - elapsed;
                    if (remainingTime > 0) {
                        connectionLock.wait(remainingTime);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            
            return connected;
        }
    }
    
    /**
     * Sends a PokerInfo object to the server.
     * 
     * @param info The PokerInfo to send
     */
    public void sendToServer(PokerInfo info) {
        try {
            if (connected && objectOut != null) {
                objectOut.writeObject(info);
                objectOut.flush();
                objectOut.reset();  // Prevent caching issues
                
                // Start listening for responses on first send
                startListening();
            }
        } catch (Exception e) {
            System.err.println("Error sending to server: " + e.getMessage());
            connected = false;
        }
    }
    
    /**
     * Sets the response handler callback.
     * This will be called whenever a PokerInfo is received from the server.
     * 
     * @param handler Consumer that handles PokerInfo responses
     */
    public void setResponseHandler(Consumer<PokerInfo> handler) {
        this.responseHandler = handler;
    }
    
    /**
     * Disconnects from the server.
     */
    public void disconnect() {
        try {
            connected = false;
            if (objectIn != null) objectIn.close();
            if (objectOut != null) objectOut.close();
            if (socket != null) socket.close();
            System.out.println("Disconnected from server");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Checks if the client is connected to the server.
     * 
     * @return true if connected
     */
    public boolean isConnected() {
        return connected;
    }
}
