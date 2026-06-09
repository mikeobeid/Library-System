package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The Client class serves as the main entry point for the GUI application.
 * It initializes and displays the primary stage using JavaFX.
 */
public class Client extends Application {

    /**
     * The entry point of the JavaFX application.
     * Responsible for loading and displaying the initial GUI scene.
     *
     * @param primaryStage the primary stage for this application
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/Login/ConnectionUI.fxml"));
            Scene scene = new Scene(root);
            primaryStage.setTitle("Establish Connection");
            primaryStage.setScene(scene);
            // Center the stage on the screen
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading ConnectionUI.fxml");
        }
    }

    /**
     * The main method acts as the entry point for the application.
     * Invokes the {@code launch(args)} method to start the JavaFX application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
