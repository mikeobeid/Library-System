package client.Controllers;

import client.ClientConnection;
import client.Library.Book;
import client.Library.BorrowingHistory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller for managing member-related operations and interactions in the client library system.
 */
public class MemberController {

    /**
     * A {@link TextField} field used for entering a phone number.
     */
    public TextField phoneField;

    /**
     * A {@link TextField} field used for entering an email address.
     */
    public TextField emailField;

    /**
     * A {@link Button} for triggering the action to update subscriber details.
     */
    public Button updateSubscriberButton;

    /**
     * A {@link Button} used for performing search operations.
     */
    public Button searchButton;

    /**
     * A {@link Button} for viewing all the books in the system.
     */
    public Button viewAllBooksButton;

    /**
     * A {@link Button} for reserving a book in the library's system.
     */
    public Button reserveButton;

    /**
     * A {@link Button} for viewing the borrowing history of a member.
     */
    public Button historyButton;

    /**
     * A {@link Button} for displaying all the books when reserving is required.
     */
    public Button viewAllBooksButtonReserve;

    /**
     * A {@link TextField} for entering a book's name as part of a search query.
     */
    public TextField nameSearchField;

    /**
     * A {@link TextField} for entering a book's subject as part of a search query.
     */
    public TextField subjectSearchField;

    /**
     * A {@link TextField} for entering any text as a part of a generalized search query.
     */
    public TextField anyTextSearchField;

    /**
     * A {@link Label} used for displaying a title with the member's name.
     */
    public Label memberNameLabelTitle;
    @FXML

    private TextField searchField, bookIdField;

    @FXML
    private TextArea outputArea;

    @FXML
    private Button logoutButton;
    @FXML
    private ComboBox<Integer> extendingDaysComboBox;

    @FXML
    private Label subscriberIdLabel, subscriberNameLabel,
            subscriberPhoneLabel, subscriberEmailLabel, cardNumberField;

    @FXML
    private TableView<BorrowingHistory> historyTableView;

    @FXML
    private TableColumn<BorrowingHistory, Integer> bookIdColumn;

    @FXML
    private TableColumn<BorrowingHistory, LocalDate> borrowDateColumn;

    @FXML
    private TableColumn<BorrowingHistory, LocalDate> dueDateColumn;

    @FXML
    private TableColumn<BorrowingHistory, LocalDate> returnDateColumn;
    @FXML
    private TableColumn<BorrowingHistory, String> notesColumn;
    @FXML
    private TableView<Book> bookTableView, bookTableViewReserve;
    @FXML
    private TableColumn<Book, Integer> idBookColumn, idBookColumnReserve;
    @FXML
    private TableColumn<Book, String> titleColumn, titleColumnReserve;
    @FXML
    private TableColumn<Book, String> authorColumn, authorColumnReserve;
    @FXML
    private TableColumn<Book, String> subjectColumn, subjectColumnReserve;
    @FXML
    private TableColumn<Book, String> availabilityColumn, availabilityColumnReserve;
    @FXML
    private TableColumn<Book, Integer> copiesColumn, copiesColumnReserve;
    @FXML
    private TableColumn<Book, String> locationColumn, locationColumnReserve;
    @FXML
    private TableColumn<Book, String> returnColumn, returnColumnReserve;
    int subscriberId = 0;
    // Shared client connection
    private ClientConnection client;

    /**
     * Initializes the MemberController. Sets up table views, combo boxes, and client connection,
     * and retrieves subscriber details after login.
     */
    public void initialize() {
        // Populate borrowingDaysComboBox with values from 1 to 14
        extendingDaysComboBox.getItems().addAll(java.util.stream.IntStream.rangeClosed(1, 14).boxed().toList());
        // Set up columns
        // Initialize history table
        TableInitializer.initializeHistoryTable(historyTableView, bookIdColumn, borrowDateColumn, dueDateColumn,
                returnDateColumn, notesColumn
        );

        // Initialize main book table
        TableInitializer.initializeBookTable(bookTableView, idBookColumn, titleColumn, authorColumn, subjectColumn, availabilityColumn,
                copiesColumn, locationColumn, returnColumn
        );

        // Initialize reserve book table
        TableInitializer.initializeBookTable(bookTableViewReserve, idBookColumnReserve, titleColumnReserve, authorColumnReserve,
                subjectColumnReserve, availabilityColumnReserve, copiesColumnReserve, locationColumnReserve, returnColumnReserve
        );
        try {
            client = ClientConnection.getInstance();
            client.setMemberController(this);
            // Get the subscriber ID after login
            subscriberId = client.getSubscriberId();
            System.out.println("Logged in subscriber ID: " + subscriberId);
        } catch (IllegalStateException e) {
            appendOutput("Error: ClientConnection is not initialized.\n");
        }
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
            bookTableViewReserve.setItems(bookData);
        }
    }

    /**
     * Updates the history table view with the provided borrowing history.
     *
     * @param historyList The list of borrowing history records to display.
     */
    public void updateHistoryTable(List<BorrowingHistory> historyList) {
        ObservableList<BorrowingHistory> data = FXCollections.observableArrayList(historyList);
        if (bookTableView != null)
            historyTableView.setItems(data);
//        historyTableView.setVisible(true);
    }

    /**
     * Updates subscriber-related display fields with the given information.
     *
     * @param id         The subscriber ID.
     * @param name       The subscriber's name.
     * @param phone      The subscriber's phone number.
     * @param email      The subscriber's email address.
     * @param cardNumber The subscriber's card number.
     */
    public void updateSubscriberInfo(String id, String name, String phone, String email, String cardNumber) {
        String capitalizedName = capitalizeName(name);
        subscriberNameLabel.setText(capitalizedName);
        memberNameLabelTitle.setText("Welcome Back " + capitalizedName);
        subscriberIdLabel.setText(id);
        subscriberPhoneLabel.setText(phone);
        subscriberEmailLabel.setText(email);
        cardNumberField.setText(cardNumber);
    }
    /**
     * Capitalizes the first letter of each word in a given name.
     *
     * @param name The name to capitalize (e.g., "john doe").
     * @return The capitalized name (e.g., "John Doe").
     */
    private String capitalizeName(String name) {
        // Split the name into words and capitalize each word
        String[] words = name.split("\\s+");
        StringBuilder capitalizedName = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                capitalizedName.append(word.substring(0, 1).toUpperCase())
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        // Trim trailing space and return the formatted name
        return capitalizedName.toString().trim();
    }

    /**
     * Fetches subscriber information from the server using the subscriber ID.
     */
    public void fetchSubscriberInfo() {
        if (client == null) {
            appendOutput("Error: Client connection is not initialized.\n");
            return;
        }

        if (this.subscriberId == 0) {
            appendOutput("Error: Subscriber ID is not available.\n");
            return;
        }

        try {
            client.sendToServer("GET_SUBSCRIBER_INFO " + subscriberId);
        } catch (IOException e) {
            appendOutput("Error: Unable to send command to server.\n");
        }
    }

    /**
     * Updates the subscriber's phone number and/or email address.
     */
    public void updateSubscriber() {
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (phone.isEmpty() && email.isEmpty()) {
            appendOutput("Error: No fields to update.");
            return;
        }
        if (!phone.isEmpty() && !phone.matches("05\\d{8}")) {
            appendOutput("Error: Phone Number must be 10 digits and start with '05'.");
            return;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            appendOutput("Error: Email must contain '@'.");
            return;
        }
        sendCommandToServer("UPDATE_SUBSCRIBER " + String.valueOf(subscriberId) + " " + phone + " " + email);
        fetchSubscriberInfo();
    }

    /**
     * Sends a request to reserve a book using the entered book ID.
     */

    public void reserveBook() {
        String bookId = bookIdField.getText().trim();
        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }
        sendCommandToServer("RESERVE_BOOK", bookId, String.valueOf(subscriberId));
//        viewAllBooks();
    }

    /**
     * Sends a request to fetch borrowing history using the card number.
     */

    public void viewHistory() {
        String cardNumber = cardNumberField.getText().trim();
        if (cardNumber.isEmpty()) {
            appendOutput("Error: Card Number is required\n");
            return;
        }
        sendCommandToServer("VIEW_HISTORY", cardNumber);
    }

    /**
     * Sends a request to the server to retrieve and display all books.
     */

    public void viewAllBooks() {
        sendCommandToServer("VIEW_BOOKS");
    }
    /**
     * Searches for books based on the specified criteria (name, subject, or any text).
     * Ensures that invalid field combinations are prevented.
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
     * Sends a request to extend the borrowing period of a book for the subscriber.
     * Ensures that the book ID, extend days, and card number are provided and valid.
     */

    public void extendPeriod() {
        String bookId = bookIdField.getText().trim();
        Integer extendDays = extendingDaysComboBox.getValue();
        String cardNumber = cardNumberField.getText().trim();
        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }
        if (extendDays == null || extendDays == 0) {
            appendOutput("Error: Extend Days is required.\n");
            return;
        }
        if (extendDays > 14 || extendDays < 1) {
            appendOutput("Error: Extend Days must be between 1 and 14.\n");
            return;
        }
        sendCommandToServer("EXTEND_PERIOD", bookId, cardNumber, String.valueOf(extendDays));
    }
    /**
     * Shows the notifications for the subscriber.
     */
    @FXML
    public void showNotifications() {
        sendCommandToServer("NOTIFICATIONS_SUB " + subscriberId);
    }
    /**
     * Clears all notifications for the subscriber.
     */
    @FXML
    public void clearNotifications() {
        sendCommandToServer("CLEAR_SUB " + subscriberId);
    }
    /**
     * Sends a formatted command along with its arguments to the server.
     *
     * @param command The main command to send.
     * @param args    The optional arguments for the command.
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
     * Appends a message to the output area in the UI, or prints to the console if the output area is not initialized.
     *
     * @param message The message to display.
     */
    public void appendOutput(String message) {
        Platform.runLater(() -> {
            String formattedMessage = message; // Create a new variable to hold the formatted message
            if (formattedMessage.startsWith("Error:") && outputArea != null) {
                // Replace "Error:" with "Warning:"
                outputArea.clear();
                formattedMessage = "Warning:" + formattedMessage.substring(6);
                outputArea.setStyle("-fx-text-fill: red;"); // Set text color to red for warnings
                outputArea.appendText(formattedMessage + "\n");
            }
            // Append the formatted message
            else if (outputArea != null) {
                outputArea.clear();
                outputArea.setStyle("-fx-text-fill: black;");
                outputArea.appendText(formattedMessage + "\n");
            } else {
                System.out.println("Output area not initialized from Librarian.");
            }
        });
    }

    /**
     * Logs the user out and redirects to the login screen.
     */
    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/Login/LoginUI.fxml"));
            client.setMemberController(null);
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Client Application");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
