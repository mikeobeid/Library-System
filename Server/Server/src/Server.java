import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main class to start the JavaFX-based Server application.
 */
public class Server extends Application {

    /**
     * Initializes and starts the primary stage of the application.
     *
     * @param primaryStage The primary JavaFX stage for the application.
     */
    @Override
    public void start(Stage primaryStage) {
        // Handle window close button (X)
        primaryStage.setOnCloseRequest(event -> {
            System.gc();
            System.exit(0); // Terminates the application
        });
        primaryStage.show();

        try {
            // Load the FXML file
            Parent root = FXMLLoader.load(getClass().getResource("/gui/ServerUI.fxml"));
            // Create a Scene and apply the external CSS
            Scene scene = new Scene(root, 1000, 700);
            // Configure the Stage
            primaryStage.setTitle("Server Application");
            primaryStage.setScene(scene);
            // Center the stage on the screen
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading FXML or CSS file: " + e.getMessage());
        }
    }

    /**
     * Main entry point of the application.
     *
     * @param args Command line arguments passed to the application.
     */
    public static void main(String[] args) {
        launch(args); // Starts the JavaFX application
    }
}
