package client.Controllers;

import client.ClientConnection;
import client.Library.Book;
import client.Library.BorrowingHistory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * The ClientController class manages the client-side login functionality and dashboard transitions.
 * It interacts with the server for user authentication and handles user interface updates.
 */
public class ClientController {
    /**
     * A text field for entering the name-based search query.
     * Typically used for filtering results based on names.
     */
    public TextField nameSearchField;

    /**
     * A text field for entering the subject-based search query.
     * Used for filtering or searching records based on subjects.
     */
    public TextField subjectSearchField;

    /**
     * A text field for entering any generic search query.
     * Allows flexible search functionality with any text input.
     */
    public TextField anyTextSearchField;

    /**
     * A pane that contains search-related UI components.
     * This pane is displayed when the search functionality is active.
     */
    public Pane SearchPane;

    /**
     * A pane representing the starting interface of the application.
     * Typically displayed when the application is first launched.
     */
    public Pane StartPane;

    /**
     * A pane containing the login interface.
     * Includes fields and controls for user authentication.
     */
    public Pane loginBox;

    /**
     * TextField for entering the username.
     */
    @FXML
    private TextField usernameField;

    /**
     * PasswordField for entering the password.
     */
    @FXML
    private PasswordField passwordField;

    /**
     * Label to display error messages.
     */
    @FXML
    private Label errorLabel;

    @FXML
    private TableView<Book> bookTableView;
    @FXML
    private TableColumn<Book, Integer> idBookColumn;
    @FXML
    private TableColumn<Book, String> titleColumn;
    @FXML
    private TableColumn<Book, String> authorColumn;
    @FXML
    private TableColumn<Book, String> subjectColumn;
    @FXML
    private TableColumn<Book, String> availabilityColumn;
    @FXML
    private TableColumn<Book, Integer> copiesColumn;
    @FXML
    private TableColumn<Book, String> locationColumn;
    @FXML
    private TableColumn<Book, String> returnColumn;
    /**
     * The client connection instance for interacting with the server.
     */
    private ClientConnection client;

    /**
     * Initializes the ClientController by setting up the client connection
     * and registering this controller with the client.
     */
    public void initialize() {
        // Initialize main book table
        TableInitializer.initializeBookTable(bookTableView, idBookColumn, titleColumn, authorColumn, subjectColumn, availabilityColumn,
                copiesColumn, locationColumn, returnColumn
        );
        loginBox.setVisible(false);
        SearchPane.setVisible(false);
        StartPane.setVisible(true);
        try {
            client = ClientConnection.getInstance(); // This ensures client is properly initialized
            client.setClientController(this); // Register this controller
            System.out.println("ClientController connected to server.");
        } catch (IllegalStateException e) {
            System.out.println("ClientConnection not initialized: " + e.getMessage());
        }
    }

    /**
     * Handles login as a member. Sends the login command to the server
     * and ensures the MemberController is set up.
     */
    @FXML
    public void loginAsMember() {
        sendLoginCommand("LOGIN_MEMBER");
        if (client.getMemberController() == null) {
            client.setMemberController(new MemberController());
        }
    }

    /**
     * Handles login as a librarian. Sends the login command to the server
     * and ensures the LibrarianController is set up.
     */
    @FXML
    public void loginAsLibrarian() {
        sendLoginCommand("LOGIN_LIBRARIAN");
        if (client.getLibrarianController() == null) {
            client.setLibrarianController(new LibrarianController());
        }
    }

    /**
     * Sends a login command to the server with the specified command type.
     *
     * @param command The login command (e.g., "LOGIN_MEMBER" or "LOGIN_LIBRARIAN").
     */
    private void sendLoginCommand(String command) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and Password are required!");
            return;
        }

        String fullCommand = command + " " + username + " " + password;
        System.out.println("Sending command to server: " + fullCommand);

        try {
            client.setCurrentOperation(command); // Set the operation context
            client.sendToServer(fullCommand);   // Send the command
        } catch (IOException e) {
            showError("Connection Error: " + e.getMessage());
        }
    }

    /**
     * Displays an error message on the error label.
     *
     * @param message The error message to display.
     */
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    /**
     * Appends a message to the error label or logs the error if the label is unavailable.
     *
     * @param message The message to display or log.
     */
    public void appendOutput(String message) {
        Platform.runLater(() -> {
            if (errorLabel != null) {
                errorLabel.setText(message);
                errorLabel.setVisible(true);
            } else {
                System.out.println("Error: No UI component to display message.");
            }
        });
    }

    /**
     * Loads the Member Dashboard scene.
     */
    public void loadMemberDashboard() {
        loadNewScene("/gui/Users/MemberUI.fxml", "Member Dashboard");
    }

    /**
     * Loads the Librarian Dashboard scene.
     */
    public void loadLibrarianDashboard() {
        loadNewScene("/gui/Users/LibrarianUI.fxml", "Librarian Dashboard");
    }

    /**
     * Loads a new scene with the specified FXML path and title.
     *
     * @param fxmlPath The path to the FXML file.
     * @param title    The title of the new scene.
     */
    private void loadNewScene(String fxmlPath, String title) {
        if (!client.isLoggedIn() && !title.startsWith("Establish")) {
            showError("You must be logged in to view this page.");
            return; // Prevent loading the page if not logged in
        }

        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) errorLabel.getScene().getWindow();
            Scene scene = new Scene(root);
            // Center the stage on the screen

            stage.setScene(scene);
            stage.setTitle(title);

            // Center the stage on the screen
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            stage.setX((screenBounds.getWidth() - 1300) / 2);
            stage.setY((screenBounds.getHeight() - 1000) / 2);

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading " + title + " UI. Please try again.");
        }
    }

    /**
     * Handles the exit action. Sends a disconnect message to the server and shuts down the application.
     *
     * @throws IOException If an error occurs while sending the disconnect message.
     */
    public void exit() throws IOException {
        client.sendToServer("DISCONNECTED");
        System.gc();
        Platform.exit();
        System.exit(0);
    }
    /**
     * Handles the book search functionality.
     * Collects input from the search fields, validates the input, constructs a search query,
     * and sends the query to the server for processing.
     * Validation rules:
     * - At least one of the fields (Book Name, Subject, or Any Text) must be filled.
     * - The "Any Text" search field cannot be combined with "Book Name" or "Subject".
     * Sends the constructed query to the server with the "SEARCH_BOOK" command.
     */
    @FXML
    public void searchBooks() {
        String name = nameSearchField.getText().trim();
        String subject = subjectSearchField.getText().trim();
        String anyText = anyTextSearchField.getText().trim();

        // Validate input fields
        if (name.isEmpty() && subject.isEmpty() && anyText.isEmpty()) {
            appendOutput("Error: Please fill at least one field to search.\n");
            return;
        }

        // Prevent invalid field combinations
        if ((!name.isEmpty() && !anyText.isEmpty()) || (!subject.isEmpty() && !anyText.isEmpty())) {
            appendOutput("Error: Cannot search by 'Any Text' together with 'Book Name' or 'Subject'.\n");
            return;
        }

        // Build the search query string
        StringBuilder searchQuery = new StringBuilder();
        if (!name.isEmpty() && !subject.isEmpty()) {
            searchQuery.append("NAME:").append(name).append(";SUBJECT:").append(subject);
        } else if (!name.isEmpty()) {
            searchQuery.append("NAME:").append(name);
        } else if (!subject.isEmpty()) {
            searchQuery.append("SUBJECT:").append(subject);
        } else if (!anyText.isEmpty()) {
            searchQuery.append("ANY:").append(anyText);
        }

        // Send the query to the server
        sendCommandToServer("SEARCH_BOOK", searchQuery.toString());
    }

    /**
     * Updates the book table views with the provided list of books.
     *
     * @param books The list of books to display in the table.
     */
    public void updateBookTable(List<Book> books) {
        ObservableList<Book> bookData = FXCollections.observableArrayList(books);
        if (bookTableView != null) {
            bookTableView.setItems(bookData);
        }
    }

    /**
     * Sends a command to the server with optional arguments.
     * Constructs the full command by appending all provided arguments to the base command.
     * Logs the full command for debugging purposes before sending it to the server.
     *
     * @param command The base command to be sent to the server.
     * @param args    Optional arguments to append to the command.
     */
    private void sendCommandToServer(String command, String... args) {
        if (client == null) {
            appendOutput("Error: Client connection is not initialized.\n");
            return;
        }

        StringBuilder fullCommand = new StringBuilder(command);
        for (String arg : args) {
            fullCommand.append(" ").append(arg);
        }
        try {
            System.out.println("fullCommand: " + fullCommand.toString() + "\n");
            client.sendToServer(fullCommand.toString());
        } catch (IOException e) {
            appendOutput("Error: Unable to send command to server.\n");
        }
    }

    /**
     * Displays the search pane and hides other UI components (start pane and login box).
     * This method is used to transition the user interface to the search functionality.
     */
    public void openSearchPane() {
        bookTableView.getItems().clear();
        nameSearchField.clear();
        subjectSearchField.clear();
        anyTextSearchField.clear();
        SearchPane.setVisible(true);
        StartPane.setVisible(false);
        loginBox.setVisible(false);
    }

    /**
     * Displays the login pane and hides other UI components (search pane and start pane).
     * Clears any previous error messages displayed in the error label.
     * This method is used to transition the user interface to the login functionality.
     */
    public void openLoginPain() {
        SearchPane.setVisible(false);
        StartPane.setVisible(false);
        errorLabel.setText("");
        loginBox.setVisible(true);
    }

}
