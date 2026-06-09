package client.Controllers;

import client.ClientConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * The ConnectionController class is responsible for managing the server connection process.
 * It validates user input for the server IP and port, attempts to establish a connection,
 * and transitions to the Login GUI upon successful connection.
 */
public class ConnectionController {

    /**
     * TextField for entering the server IP address.
     */
    @FXML
    private TextField ipField;

    /**
     * TextField for entering the server port.
     */
    @FXML
    private TextField portField;

    /**
     * Label to display error messages to the user.
     */
    public Label errorLabel;

    /**
     * Attempts to connect to the server using the IP and port provided by the user.
     * If successful, transitions to the Login GUI. Handles validation and error reporting
     * for incorrect input or connection issues.
     */
    public void connectToServer() {
        String serverIp = ipField.getText().trim();
        String portText = portField.getText().trim();

        // Check if fields are empty
        if (serverIp.isEmpty() || portText.isEmpty()) {
            errorLabel.setText("Error: Server IP and Port are required.");
            System.out.println("Error: Server IP and Port are required.");
            return;
        }

        try {
            // Validate if port is a number
            int port = Integer.parseInt(portText);
            System.out.println("Connecting to server at " + serverIp + ":" + port);

            // Initialize the ClientConnection singleton
            ClientConnection.getInstance(serverIp, port);

            // Log connection success
            System.out.println("Connected! Transitioning to Login GUI...");

            // Load the Login GUI
            Parent root = FXMLLoader.load(getClass().getResource("/gui/Login/LoginUI.fxml"));
            Stage stage = (Stage) ipField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");

            // Get the screen dimensions
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // Calculate the position
            stage.setX((screenBounds.getWidth() - 1300) / 2); // Center horizontally
            stage.setY((screenBounds.getHeight() - 1000) / 2); // Center vertically

            stage.show();
        } catch (NumberFormatException e) {
            // Handle invalid port input
            errorLabel.setText("Error: Port must be a valid number.");
            System.out.println("Error: Port must be a valid number.");
        } catch (IOException e) {
            // Handle connection failure or GUI loading issues
            errorLabel.setText("Error connecting to server: " + e.getMessage());
            System.out.println("Error connecting to server: " + e.getMessage());
        }
    }
}
