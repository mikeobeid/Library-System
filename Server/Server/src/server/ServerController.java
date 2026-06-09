package server;

import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import ocsf.server.*;

import java.io.IOException;

/**
 * The {@code ServerController} class handles the functionality of the server
 * including starting, stopping, managing client connections, and message logging.
 * It extends {@link AbstractServer} and integrates JavaFX UI components.
 */
public class ServerController extends AbstractServer {

    /**
     * The {@code TextArea} for displaying log messages in the UI.
     */
    @FXML
    private TextArea textArea;

    /**
     * The {@code Circle} UI element representing server connection status.
     */
    @FXML
    private Circle statusIndicator;

    /**
     * UI buttons for starting, stopping, and exiting the server.
     */
    @FXML
    private Button startCon, stopCon, exitButton;

    /**
     * Input {@code TextField} for entering the server port.
     */
    @FXML
    private TextField Port;

    /**
     * Handles client requests and interactions.
     */
    private final ClientHandler clientHandler = new ClientHandler(this);

    /**
     * Constructs the {@code ServerController} with a default port of 5555.
     */
    public ServerController() {
        super(5555);
    }

    /**
     * Initializes the UI components and default server state.
     * Sets up the {@code Port} TextField to trigger connection when Enter is pressed.
     */
    public void initialize() {
        setClientStatus(false);
        Port.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && !Port.getText().trim().isEmpty()) {
                startCon.fire();
            }
        });
    }

    /**
     * Starts the server on the port specified in the {@code Port} TextField.
     * Enables or disables UI buttons based on the server's state.
     */
    public void startServer() {
        try {
            int port = Integer.parseInt(Port.getText().trim());
            setPort(port);

            listen();
            logMessage("Server started on port: " + getPort());
            startCon.setDisable(true);
            stopCon.setDisable(false);
            exitButton.setDisable(false);
        } catch (NumberFormatException e) {
            logMessage("Error: Invalid port number.");
        } catch (IOException e) {
            logMessage("Error starting server: " + e.getMessage());
        }
    }

    /**
     * Stops the server and closes all active connections.
     * Updates the UI by enabling and disabling relevant buttons.
     */
    public void stopServer() {
        try {
            close();
            setClientStatus(false);
            startCon.setDisable(false);
            stopCon.setDisable(true);
        } catch (IOException e) {
            logMessage("Error stopping server: " + e.getMessage());
        }
    }

    /**
     * Exits the application by stopping the server and terminating the JVM.
     */
    public void sendExit() {
        stopServer();
        Platform.exit();
        System.gc();
        System.exit(0);
    }

    /**
     * Updates the status indicator in the UI to show client connection status.
     *
     * @param connected {@code true} if clients are connected, {@code false} otherwise.
     */
    public void setClientStatus(boolean connected) {
        Platform.runLater(() -> statusIndicator.setFill(connected ? Color.GREEN : Color.RED));
    }

    /**
     * Logs a message to the {@code TextArea} in the UI.
     *
     * @param message The message to log.
     */
    public void logMessage(String message) {
        Platform.runLater(() -> textArea.appendText(message + "\n"));
    }

    /**
     * Processes a message received from a client.
     *
     * @param msg    The message received from the client.
     * @param client The connection to the client that sent the message.
     */
    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        clientHandler.handleClientRequest(msg, client);
    }

    /**
     * Called when a client connects to the server.
     *
     * @param client The connection to the client that was established.
     */
    @Override
    protected void clientConnected(ConnectionToClient client) {
        Platform.runLater(() -> {
            logMessage("Client connected: " + client.getInetAddress());
            setClientStatus(true);
        });
    }

    /**
     * Called when a client disconnects from the server.
     *
     * @param client The connection to the client that was terminated.
     */
    @Override
    synchronized protected void clientDisconnected(ConnectionToClient client) {
        Platform.runLater(() -> {
            logMessage("Client disconnected: ");
            if (getNumberOfClients() == 0) {
                setClientStatus(false);
            }
        });
    }

    /**
     * Handles exceptions that occur while listening for connections.
     *
     * @param exception The exception that occurred.
     */
    @Override
    protected void listeningException(Throwable exception) {
        Platform.runLater(() -> logMessage("Listening exception: " + exception.getMessage()));
    }

    /**
     * Called when the server starts successfully.
     */
    @Override
    protected void serverStarted() {
        Platform.runLater(() -> logMessage("Server started."));
    }

    /**
     * Called when the server stops.
     */
    @Override
    protected void serverStopped() {
        Platform.runLater(() -> logMessage("\nServer stopped."));
    }
}
