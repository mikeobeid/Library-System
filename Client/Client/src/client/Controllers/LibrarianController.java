package client.Controllers;

import client.ClientConnection;
import client.Library.Book;
import client.Library.BorrowingHistory;
import client.Library.Subscriber;
import client.Reports.LoanReport;
import client.Reports.SubscriberReport;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import java.util.*;
import java.io.IOException;
import java.time.LocalDate;
/**
 * Controller class for managing librarian-specific operations and UI interactions.
 */
public class LibrarianController {

    public TextField notesFeild;
    private ClientConnection client;
    // Subscriber Table
    @FXML
    private TableView<Subscriber> subscriberTableView;
    @FXML
    private TableColumn<Subscriber, Integer> idColumn;
    @FXML
    private TableColumn<Subscriber, String> nameColumn;
    @FXML
    private TableColumn<Subscriber, String> phoneColumn;
    @FXML
    private TableColumn<Subscriber, String> emailColumn;
    @FXML
    private TableColumn<Subscriber, String> cardNumberColumn;
    @FXML
    private TableColumn<Subscriber, String> statusColumn;
    // History Table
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
    // Book table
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
    // Charts
    @FXML
    private BarChart<String, Number> loanReportChart; // Loan report bar chart
    @FXML
    private CategoryAxis xAxis; // X-axis for loan chart

    @FXML
    private LineChart<String, Number> subscriberChart; // Subscriber line chart
    @FXML
    private CategoryAxis xAxisS; // X-axis for subscriber chart

    // Librarian Info
    @FXML
    private Label librarianIdLabel, librarianNameLabel, librarianPhoneLabel, librarianEmailLabel;
    @FXML
    private Label librarianNameLabelTitle;
    @FXML
    private int librarianId = 0;

    // Text Fields for Book Information
    @FXML
    private TextField bookIdField;
    @FXML
    private TextField BookIDSub;

    // Text Fields for Subscriber Information
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField cardNumber;
    @FXML
    private TextField cardNumberS;
    @FXML
    private TextField memPhoneNumber;
    @FXML
    private TextField memEmail;
    @FXML
    private TextField memFirstName;
    @FXML
    private TextField memLastName;
    @FXML
    private TextField memUsername;
    @FXML
    private TextField memPassword;

    // Date Pickers
    @FXML
    private DatePicker returnDatePicker;
    @FXML
    private DatePicker extendDatePicker;

    // Buttons
    @FXML
    private Button logoutButton;
    // CombBox
    @FXML
    private ComboBox<Integer> borrowingDaysComboBox;
    // Output and Tabs
    @FXML
    private TextArea outputArea;
    @FXML
    private Tab reportsTab;


    /**
     * Initializes the LibrarianController class by setting up table views,
     * populating combo boxes, and preparing the UI components.
     * Establishes a connection with the client and assigns this controller to it.
     */
    public void initialize() {

        // Use the TableInitializer to set up the tables
        TableInitializer.initializeSubscriberTable(subscriberTableView, idColumn, nameColumn, phoneColumn, emailColumn, cardNumberColumn, statusColumn);
        TableInitializer.initializeHistoryTable(historyTableView, bookIdColumn, borrowDateColumn, dueDateColumn, returnDateColumn, notesColumn);
        TableInitializer.initializeBookTable(bookTableView, idBookColumn, titleColumn, authorColumn, subjectColumn, availabilityColumn, copiesColumn, locationColumn, returnColumn);

        borrowingDaysComboBox.getItems().addAll(java.util.stream.IntStream.rangeClosed(1, 14).boxed().toList());
        returnDatePicker.setValue(LocalDate.now());
        subscriberTableView.setVisible(false);
        historyTableView.setVisible(false);

        // Set outputArea visible by default
        outputArea.setVisible(true);

        // Add a listener for tab selection
        reportsTab.setOnSelectionChanged(event -> {
            if (reportsTab.isSelected()) {
                // Trigger action when "Reports" tab is selected
                outputArea.setVisible(false); // Hide outputArea for Reports tab
            } else {
                // Make outputArea visible for other tabs
                outputArea.setVisible(true);
            }
        });

        try {
            client = ClientConnection.getInstance();
            client.setLibrarianController(this);
            System.out.println("LibrarianController connected to server.");
            librarianId = client.getLibrarianId();
            // Populate borrowingDaysComboBox with values from 1 to 14
        } catch (IllegalStateException e) {
            appendOutput("Error: ClientConnection is not initialized.\n");
        }
    }

    /**
     * Updates the book table with a given list of books.
     *
     * @param books The list of books to populate the book table.
     */
    public void updateBookTable(List<Book> books) {
        ObservableList<Book> bookData = FXCollections.observableArrayList(books);
        if (bookTableView != null) bookTableView.setItems(bookData);
    }

    /**
     * Updates the borrowing history table with a given history list.
     *
     * @param historyList The list of borrowing history to populate the table.
     */
    public void updateHistoryTable(List<BorrowingHistory> historyList) {
        ObservableList<BorrowingHistory> data = FXCollections.observableArrayList(historyList);
        if (bookTableView != null) {
            historyTableView.setItems(data);
            historyTableView.setVisible(true);
            subscriberTableView.setVisible(false);
        }
    }

    /**
     * Updates the subscriber table with a given list of subscribers.
     *
     * @param subscribers The list of subscribers to populate the table.
     */
    public void updateSubscriberTable(List<Subscriber> subscribers) {
        ObservableList<Subscriber> data = FXCollections.observableArrayList(subscribers);
        if (subscriberTableView != null) {
            subscriberTableView.setItems(data);
            historyTableView.setVisible(false);
            subscriberTableView.setVisible(true);
        }
    }

    /**
     * Extends the borrowing period for a book.
     *
     * Retrieves the book ID, card number, and extension date from the input fields
     * and sends the necessary command to the server.
     */

    public void extendPeriod() {
        // Get values from the fields
        String bookId = BookIDSub.getText().trim();
        String CardNumS = cardNumberS.getText().trim();
        LocalDate extendDate = extendDatePicker.getValue();

        // Check if the DatePicker value is null
        if (extendDate == null) {
            appendOutput("Error: Extend Date is required.\n");
            return;
        }

        // Check if the Book ID is empty
        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }

        // Check if the Card Number is empty
        if (CardNumS.isEmpty()) {
            appendOutput("Error: Card Number is required.\n");
            return;
        }

        // Extend the date by one day
        extendDate = extendDate.plusDays(1);
        String updatedExtend = extendDate.toString();

        // Send the command to the server
        sendCommandToServer("EXTEND_PERIODD", bookId, CardNumS, updatedExtend);

        // Update the history view
        viewHistory();
    }

    /**
     * Allows the librarian to borrow a book on behalf of a subscriber.
     *
     * Retrieves the book ID, card number, and borrowing days from the input fields
     * and sends the necessary command to the server.
     */

    public void borrowBook() {
        Integer borrowingDays = borrowingDaysComboBox.getValue();
        String bookId = bookIdField.getText().trim();
        String CardNum = cardNumber.getText().trim();

        if (CardNum.isEmpty()) {
            appendOutput("Error: Card Number is required.\n");
            return;
        }
        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }
        if (borrowingDays == null || borrowingDays == 0) {
            appendOutput("Error: Borrowing Days is required.\n");
            return;
        }
        sendCommandToServer("BORROW_BOOK", bookId, CardNum, String.valueOf(borrowingDays), String.valueOf(librarianId));
        viewBooks();
    }
    /**
     * Sends a command to the server to fetch and display the list of subscribers.
     */
    @FXML
    public void viewSubscribers() {
        sendCommandToServer("VIEW_SUBSCRIBERS");
    }

    /**
     * Returns a borrowed book to the library.
     * Retrieves the book ID, card number, and return date from the input fields
     * and sends the necessary command to the server.
     */
    @FXML
    public void returnBook() {
        String bookId = BookIDSub.getText().trim();
        LocalDate returnDate = returnDatePicker.getValue();
        String CardNumS = cardNumberS.getText().trim();

        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }
        if (CardNumS.isEmpty()) {
            appendOutput("Card Number is required.\n");
            return;
        }
        if (returnDate == null) {
            returnDate = (LocalDate.now().plusDays(1));
        }

        // Add one day to the selected return date
        LocalDate updatedReturnDate = returnDate.plusDays(1);

        // Convert the updated return date to a string
        String updatedReturnDateString = updatedReturnDate.toString();

        sendCommandToServer("RETURN_BOOK_DATE", bookId, CardNumS,
                updatedReturnDateString, String.valueOf(librarianId));
        viewHistory();
    }
    /**
     * Views the borrowing history of a subscriber using their card number.
     */
    @FXML
    public void viewHistory() {
        if (cardNumberS.getText().trim().isEmpty()) {
            appendOutput("Error: Card Number is required\n");
            return;
        }
        sendCommandToServer("VIEW_HISTORY", String.valueOf(cardNumberS.getText().trim()));
    }

    /**
     * Sends a command to the server to fetch and display the list of books.
     */

    public void viewBooks() {
        sendCommandToServer("VIEW_BOOKS");
    }

    /**
     * Adds a new member to the library system.
     * Validates the provided member information (e.g., name, phone number, email)
     * and sends the necessary command to the server.
     */

    public void addMember() {
        String firstName = memFirstName.getText().trim();
        String lastName = memLastName.getText().trim();
        String phoneNumber = memPhoneNumber.getText().trim();
        String email = memEmail.getText().trim();
        String username = memUsername.getText().trim();
        String password = memPassword.getText().trim();
        // Validate first name
        if (firstName.isEmpty()) {
            appendOutput("Error: First Name is required to add member.");
            return;
        }
        firstName = firstName.substring(0, 1).toUpperCase() + firstName.substring(1).toLowerCase();

        // Validate last name
        if (lastName.isEmpty()) {
            appendOutput("Error: Last Name is required to add member.");
            return;
        }
        lastName = lastName.substring(0, 1).toUpperCase() + lastName.substring(1).toLowerCase();
        // Validate phone number
        if (phoneNumber.isEmpty()) {
            appendOutput("Error: Phone Number is required to add member.");
            return;
        } else if (!phoneNumber.matches("05\\d{8}")) {
            appendOutput("Error: Phone Number must be 10 digits and start with '05'.");
            return;
        }

        // Validate email
        if (email.isEmpty()) {
            appendOutput("Error: Email is required to add member.");
            return;
        } else if (!email.contains("@")) {
            appendOutput("Error: Email must contain '@'.");
            return;
        }

        // Validate username
        if (username.isEmpty()) {
            appendOutput("Error: Username is required to add member.");
            return;
        } else if (username.length() < 4) {
            appendOutput("Error: Username must be at least 4 characters long.");
            return;
        }

        // Validate password
        if (password.isEmpty()) {
            appendOutput("Error: Password is required to add member.");
            return;
        } else if (password.length() < 4) {
            appendOutput("Error: Password must be at least 4 characters long.");
            return;
        }

        // If all validations pass, send the command to the server
        sendCommandToServer("ADD_MEMBER", firstName, lastName, phoneNumber, email, username, password);
    }
    /**
     * Updates the librarian's phone number or email address.
     * Retrieves the updated phone number and email address from the input fields
     * and sends the necessary command to the server.
     */
    @FXML
    public void updateLibrarian() {
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (phone.isEmpty() && email.isEmpty()) {
            appendOutput("\nError: No fields to update.");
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

        sendCommandToServer("UPDATE_LIBRARIAN " + String.valueOf(librarianId) + " " + phone + " " + email);
        fetchLibrarianInfo();
    }
    /**
     * Shows the notifications for the librarian.
     */
    @FXML
    public void showNotifications() {
        sendCommandToServer("NOTIFICATIONS " + librarianId);
    }
    /**
     * Clears all notifications for the currently logged-in librarian.
     */
    @FXML
    public void clearNotifications() {
        sendCommandToServer("CLEAR " + librarianId);
    }

    @FXML
    /**
     * Logs out the librarian and redirects to the login screen.
     */
    private void logout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/gui/Login/LoginUI.fxml"));
            client.setLibrarianController(null);
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Client Application");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Updates the librarian's information displayed on the UI.
     *
     * @param id    The librarian's ID.
     * @param name  The librarian's name (first and last names should be capitalized).
     * @param phone The librarian's phone number.
     * @param email The librarian's email address.
     */
    public void updateLibrarianInfo(String id, String name, String phone, String email) {
        // Ensure the name is properly capitalized
        String capitalizedName = capitalizeName(name);
        // Update the UI elements
        librarianIdLabel.setText(id);
        librarianNameLabel.setText(capitalizedName);
        librarianNameLabelTitle.setText("Welcome Back " + capitalizedName);
        librarianPhoneLabel.setText(phone);
        librarianEmailLabel.setText(email);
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
     * Fetches the librarian's information from the server.
     */
    public void fetchLibrarianInfo() {
        if (client == null) {
            appendOutput("Error: Client connection is not initialized.\n");
            return;
        }

        if (this.librarianId == 0) {
            appendOutput("Error: Subscriber ID is not available.\n");
            return;
        }

        try {
            client.sendToServer("GET_LIBRARIAN_INFO " + librarianId);
        } catch (IOException e) {
            appendOutput("Error: Unable to send command to server.\n");
        }
    }

    /**
     * Clears all input fields for member information.
     */
    public void clearFields() {
        memPhoneNumber.clear();
        memEmail.clear();
        memFirstName.clear();
        memLastName.clear();
        memUsername.clear();
        memPassword.clear();
    }

    /**
     * Sends a command to the server with optional arguments.
     *
     * @param command The command string to send to the server.
     * @param args    Additional arguments for the command.
     */
    private void sendCommandToServer(String command, String... args) {
        if (client == null || !client.isConnected()) {
            appendOutput("Error: Client connection is not initialized or closed.\n");
            return;
        }

        StringBuilder fullCommand = new StringBuilder(command);
        for (String arg : args) {
            fullCommand.append(" ").append(arg);
        }

        try {
            synchronized (client) { // Ensure thread-safety if commands are sent concurrently
                client.sendToServer(fullCommand.toString());
            }
        } catch (IOException e) {
            appendOutput("Error: Unable to send command to server.\n");
            e.printStackTrace(); // Log the exception for debugging
        }
    }

    /**
     * Appends a message to the output area in the UI.
     *
     * @param message The message to append.
     */
    /**
     * Appends a message to the output area in the UI.
     *
     * @param message The message to append.
     */
    /**
     * Appends a message to the output area in the UI.
     *
     * @param message The message to append.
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
     * Sends a command to the server to generate a loan report for visualization.
     */
    public void generateLoanReport() {
        sendCommandToServer("GENERATE_LOAN_REPORT ");
    }

    /**
     * Sends a command to the server to generate a subscriber report for visualization.
     */
    public void generateSubReport() {
        sendCommandToServer("GENERATE_SUB_REPORT ");
    }

    // Method to populate the chart with loan report data
    /**
     * Displays the loan report data on the bar chart.
     *
     * @param loanReports The list of loan report data to display.
     */
    public void displayLoanReport(List<LoanReport> loanReports) {
        subscriberChart.setVisible(false);
        // Step 1: Clear any existing data and categories
        loanReportChart.getData().clear();
        xAxis.getCategories().clear(); // Ensure all categories are cleared

        // Step 2: Pre-fill the axis with placeholders
        if (loanReports == null || loanReports.isEmpty()) {
            appendOutput("No loan reports available.");
            return;
        }

        // Step 3: Create the series for the chart
        XYChart.Series<String, Number> dataSeries = new XYChart.Series<>();
        dataSeries.setName("Loan Counts");

        // Use a Set to track unique loan categories (e.g., "On Time", "1-3 Days Late")
        Set<String> uniqueCategories = new HashSet<>();

        // Add data to the series

        for (LoanReport loanReport : loanReports) {
            String loanCategory = loanReport.getLoanCategory();

            XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(loanCategory, loanReport.getLoanCount());

            // Add a listener to wait until the Node is created
            dataPoint.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null) {
                    switch (loanCategory) {
                        case "On Time":
                            newNode.setId("on-time");
                            break;
                        case "1-3 Days Late":
                            newNode.setId("one-to-three");
                            break;
                        case "4-7 Days Late":
                            newNode.setId("four-to-seven");
                            break;
                        case "8+ Days Late":
                            newNode.setId("eight-plus");
                            break;
                    }
                }
            });

            dataSeries.getData().add(dataPoint);
            xAxis.getCategories().add(loanCategory);
        }
        // Step 4: Add the data series to the chart
        loanReportChart.getData().add(dataSeries);

        // Step 5: Force chart redraw by toggling visibility
        loanReportChart.setVisible(false);
        loanReportChart.layout(); // Trigger a layout pass
        loanReportChart.setVisible(true);

        // Step 6: Adjust the X-axis labels
        xAxis.setTickLabelRotation(45); // Rotate labels diagonally for better readability
        xAxis.setTickLabelGap(5); // Add spacing between tick labels
        loanReportChart.getScene().getStylesheets().add(getClass().getResource("/gui/Reports/ReportsStyle.css").toExternalForm());

    }

    // Method to populate the chart with subscriber report data
    /**
     * Displays the subscriber report data on the line chart.
     *
     * @param subscriberReports The list of subscriber report data to display.
     */
    public void displaySubscriberReport(List<SubscriberReport> subscriberReports) {
        loanReportChart.setVisible(false);
        // Step 1: Clear any existing data and categories
        subscriberChart.getData().clear();
        xAxisS.getCategories().clear(); // Ensure all categories are cleared

        // Step 2: Check if data is available
        if (subscriberReports == null || subscriberReports.isEmpty()) {
            appendOutput("No subscriber data available.");
            return;
        }

        // Step 3: Create the series for Active and Frozen subscribers
        XYChart.Series<String, Number> activeSeries = new XYChart.Series<>();
        activeSeries.setName("Active Subscribers");

        XYChart.Series<String, Number> frozenSeries = new XYChart.Series<>();
        frozenSeries.setName("Frozen Subscribers");

        // Step 4: Populate the series with data
        for (SubscriberReport report : subscriberReports) {
            String day = report.getDate(); // Day of the month
            int activeCount = report.getActiveCount();
            int frozenCount = report.getFrozenCount();

            activeSeries.getData().add(new XYChart.Data<>(day, activeCount));
            frozenSeries.getData().add(new XYChart.Data<>(day, frozenCount));
            xAxisS.getCategories().add(day); // Add the day to the X-axis categories
        }

        // Step 5: Add the series to the chart
        subscriberChart.getData().addAll(activeSeries, frozenSeries);
        // Step 5: Force chart redraw by toggling visibility
        subscriberChart.setVisible(false);
        subscriberChart.layout(); // Trigger a layout pass
        subscriberChart.setVisible(true);
        // Step 6: Adjust the X-axis labels
        xAxisS.setTickLabelRotation(45); // Rotate labels diagonally for better readability
        xAxisS.setTickLabelGap(5); // Add spacing between tick labels

        // Step 8: Apply styles properly
        subscriberChart.getScene().getStylesheets().add(getClass().getResource("/gui/Reports/SubReportStyle.css").toExternalForm());
    }


    public void sendNote() {
        String bookId = bookIdField.getText().trim();
        String CardNum = cardNumber.getText().trim();

        if (CardNum.isEmpty()) {
            appendOutput("Error: Card Number is required.\n");
            return;
        }
        if (bookId.isEmpty()) {
            appendOutput("Error: Book ID is required.\n");
            return;
        }
        String note = notesFeild.getText().trim();
        sendCommandToServer("SUB_NOTES", bookId, CardNum, note);
    }
}