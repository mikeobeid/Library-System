package server;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import dao.*;
import models.*;
import ocsf.server.*;

import java.io.*;
import java.sql.*;
import java.util.Arrays;
import java.util.List;


/**
 * Handles client requests and server interactions in a library management system.
 */
public class ClientHandler {

    /**
     * The controller for managing server GUI interactions.
     */
    private final ServerController serverController;

    /**
     * Creates a new ClientHandler with the specified server controller.
     *
     * @param serverController the server controller for GUI interactions.
     */
    public ClientHandler(ServerController serverController) {
        this.serverController = serverController;
    }

    /**
     * Handles a client request, logs it, processes it, and sends a response.
     *
     * @param request the request received from the client.
     * @param client  the client connection.
     */
    public void handleClientRequest(Object request, ConnectionToClient client) {
        try {
            // Log client request to the server GUI
            String requestStr = request.toString();
            serverController.logMessage("\nClient (" + client.getInetAddress() + "): " + requestStr);

            // Process the request
            Object response = handleRequest(requestStr, client);
            // Send the response back to the client
            client.sendToClient(response);
            // Log the server's response to the GUI
            serverController.logMessage("Response to Client: \n" + response);
        } catch (IOException e) {
            serverController.logMessage("Error communicating with client (" + client.getInetAddress() + "): " + e.getMessage());
        }
    }

    /**
     * Processes a client request and returns an appropriate response based on the command.
     *
     * @param request the string representation of the client request.
     * @param client  the client connection.
     * @return the processed response object.
     */
    public Object handleRequest(String request, ConnectionToClient client) {
        String[] parts = request.split(" ");

        String command = parts[0];

/*
  Establishes a database connection and processes DAO-level commands.
 */
        try (Connection conn = DBConnection.getConnection()) {

            SubscriberDAO subscriberDAO = new SubscriberDAO(conn);
            LibrarianDAO librarianDAO = new LibrarianDAO(conn);
            AuthenticationDAO authenticationDAO = new AuthenticationDAO(conn);
            BorrowingHistoryDAO borrowingHistoryDAO = new BorrowingHistoryDAO(conn);
            BookDAO bookDAO = new BookDAO(conn);
            NotificationsDAO notificationsDAO = new NotificationsDAO(conn);

/*
  Parses and executes the client command with appropriate DAO operations.
 */
            switch (command.toUpperCase()) {

/*
  Retrieves information about a subscriber by their ID.
 */
                case "GET_SUBSCRIBER_INFO":
                    if (parts.length < 2) return "ERROR: Subscriber ID is required.";
                    String subscriberId = parts[1];
                    return subscriberDAO.getSubscriberInfo(subscriberId);

/*
  Views a list of all library subscribers in JSON format.
 */
                case "SUB_NOTES":
                    String bookId12 = parts[1];
                    String CardNumber12 = parts[2];
                    String note = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
                    notificationsDAO.addBorrowingNotesForHistoryByCard(CardNumber12, Integer.parseInt(bookId12), note);
                    return "Note";
                case "VIEW_SUBSCRIBERS":
                    List<Subscriber> subscribers = subscriberDAO.viewSubscribers();
                    ObjectMapper mapper = new ObjectMapper();
                    String m_subscribers = mapper.writeValueAsString(subscribers);
                    return "subscribers " + m_subscribers;

/*
  Adds a new library member with the provided personal and login details.
 */
                case "ADD_MEMBER":
                    String firstName = parts[1];
                    String lastName = parts[2];
                    String phoneNumber = parts[3];
                    String memEmail = parts[4];
                    String username = parts[5];
                    String password = parts[6];
                    System.out.println(firstName + phoneNumber + memEmail);
                    return subscriberDAO.addSubscriber(firstName, lastName, phoneNumber, memEmail, username, password);

/*
  Updates subscriber details such as phone number or email.
 */
                case "UPDATE_SUBSCRIBER":
                    if (parts.length < 2) {
                        client.sendToClient("Notification: Error: UPDATE command requires at least an ID.");
                        return "Error: UPDATE command requires at least an ID.";
                    }

                    String id = parts[1];
                    String phone = parts.length > 2 ? parts[2] : "";
                    String email = parts.length > 3 ? parts[3] : "";
                    return subscriberDAO.updateSubscriber(id, phone, email);

/*
  Retrieves borrowing history of a subscriber and returns it in JSON format.
 */
                case "VIEW_HISTORY":
                    String cardNumber1 = parts[1];
                    // Retrieve the borrowing history as a list
                    List<BorrowingHistory> historyList = borrowingHistoryDAO.viewHistory(cardNumber1);

                    // Send the list back to the client as JSON
                    ObjectMapper mapper_BorrowingHistory = new ObjectMapper();
                    mapper_BorrowingHistory.registerModule(new JavaTimeModule()); // Register support for LocalDate
                    mapper_BorrowingHistory.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // Use ISO-8601 format

                    String m_history = mapper_BorrowingHistory.writeValueAsString(historyList);
                    return "History " + m_history;

/*
  Processes a book return with a specified return date and librarian ID.
 */
                case "RETURN_BOOK_DATE":
                    if (parts.length < 3) return "Error: RETURN BOOK requires Book ID and Card Number";
                    String dateBookId = parts[1];
                    String CardNumber_date = parts[2];
                    String return_Date = parts[3];
                    String libID = parts[4];
                    return borrowingHistoryDAO.returnBookWithDate(dateBookId, CardNumber_date, return_Date, libID);

/*
  Extends the borrowing period by a specified number of days.
 */
                case "EXTEND_PERIOD":
                    if (parts.length < 4) return "Error: input numbers don't match";
                    String extBookId = parts[1];
                    String extCardNum = parts[2];
                    int extendDays = Integer.parseInt(parts[3]);
                    return borrowingHistoryDAO.extendBorrowingPeriod(extBookId, extCardNum, extendDays);

/*
  Extends the borrowing period by a specified extension date.
 */
                case "EXTEND_PERIODD":
                    if (parts.length < 4) return "Error: input numbers don't match";
                    String extBookId0 = parts[1];
                    String extCardNum0 = parts[2];
                    String extensionDate = parts[3];
                    return borrowingHistoryDAO.extendBorrowingPeriodDate(extBookId0, extCardNum0, extensionDate);

/*
  Allows a subscriber to reserve a book by its ID.
 */
                case "RESERVE_BOOK":
                    if (parts.length < 3) {
                        return "Error: RESERVE_BOOK requires Book ID and Card Number";
                    }
                    String resBookId = parts[1].trim(); // Use trim() to avoid leading/trailing spaces
                    String resIdSub = parts[2].trim(); // Same for subscriber ID

                    if (resBookId.isEmpty() || resIdSub.isEmpty()) {
                        return "Error: Invalid Book ID or Card Number.";
                    }

                    System.out.println("Book Id: " + resBookId + " Card Number: " + resIdSub);
                    return bookDAO.reserveBook(resBookId, Integer.parseInt(resIdSub));

/*
  Searches for books based on a query string and returns the results in JSON format.
 */
                case "SEARCH_BOOK":
                    if (parts.length < 2) {
                        return "Error: SEARCH_BOOK requires a search query.";
                    }
                    String searchQuery = parts[1];
                    List<Book> sBooks = bookDAO.searchBooks(searchQuery);
                    ObjectMapper ms_view = new ObjectMapper();
                    String sJsonBooks = ms_view.writeValueAsString(sBooks);
                    return "Search " + sJsonBooks;

/*
  Processes a book borrowing request with subscriber and librarian data.
 */
                case "BORROW_BOOK":
                    if (parts.length < 4) return "Error: BORROW_BOOK requires Book ID and Subscriber ID.";
                    String bookId = parts[1];
                    String CardNumber = parts[2];
                    int borrowingDays = Integer.parseInt(parts[3]);
                    int librarianId = Integer.parseInt(parts[4]);
                    return bookDAO.borrowBook(bookId, CardNumber, borrowingDays, librarianId);

/*
  Retrieves a list of all books and returns them in JSON format.
 */
                case "VIEW_BOOKS":
                    List<Book> books = bookDAO.viewBooks();
                    ObjectMapper m_view = new ObjectMapper();
                    String jsonBooks = m_view.writeValueAsString(books);
                    return "Books " + jsonBooks;

/*
  Retrieves information about a librarian by their ID.
 */
                case "GET_LIBRARIAN_INFO":
                    if (parts.length < 2) return "ERROR: Librarian ID is required.";
                    String librarianId0 = parts[1];
                    return librarianDAO.getLibrarianInfo(librarianId0);

/*
  Updates librarian details such as phone number or email.
 */
                case "UPDATE_LIBRARIAN":
                    if (parts.length < 2) {
                        client.sendToClient("Notification: Error: UPDATE command requires at least an ID.");
                        return "Error: UPDATE command requires at least an ID.";
                    }
                    String idLibrarian = parts[1];
                    String phoneLibrarian = parts.length > 2 ? parts[2] : "";
                    String emailLibrarian = parts.length > 3 ? parts[3] : "";
                    return librarianDAO.updateLibrarian(idLibrarian, phoneLibrarian, emailLibrarian);

/*
  Retrieves all notifications for a specific librarian by their ID.
 */
                case "NOTIFICATIONS":
                    int idLibrarian0 = Integer.parseInt(parts[1]);
                    return notificationsDAO.getNotificationsForLibrarian(idLibrarian0);

/*
  Clears all notifications for a specific librarian by their ID.
 */
                case "CLEAR":
                    int idLibrarian2 = Integer.parseInt(parts[1]);
                    return notificationsDAO.clearNotificationsForLibrarian(idLibrarian2);
/*
  Retrieves all notifications for a specific subscriber by their ID.
 */
                case "NOTIFICATIONS_SUB":
                    int idSUB0 = Integer.parseInt(parts[1]);
                    return notificationsDAO.getNotificationsForSubscriber(idSUB0);

/*
  Clears all notifications for a specific subscriber by their ID.
 */
                case "CLEAR_SUB":
                    int idSUB = Integer.parseInt(parts[1]);
                    return notificationsDAO.clearNotificationsForSubscriber(idSUB);

/*
  Validates subscriber login credentials.
 */
                case "LOGIN_MEMBER":
                    String memberUsername = parts[1];
                    String memberPassword = parts[2];
                    return authenticationDAO.validateSubscriberLogin(memberUsername, memberPassword);

/*
  Validates librarian login credentials.
 */
                case "LOGIN_LIBRARIAN":
                    String librarianUsername = parts[1];
                    String librarianPassword = parts[2];
                    return authenticationDAO.validateLibrarianLogin(librarianUsername, librarianPassword);
/*
  Generates and returns a report on loan activities including delays.
 */
                case "GENERATE_LOAN_REPORT":
                    // Step 1: Call the LoanReportController to generate the report
                    LoanReportController loanReportController = new LoanReportController(conn);
                    List<LoanReport> loanReports = loanReportController.generateLoanReportWithDelays();  // Returns the List<LoanReport>

                    // Convert List<LoanReport> to JSON format
                    ObjectMapper objectMapper = new ObjectMapper();
                    String jsonResponse = objectMapper.writeValueAsString(loanReports);  // Convert List to JSON string

                    // Return the response with JSON string
                    return "LoanReports " + jsonResponse;
                // Return only the JSON string, not combined with other strings

/*
  Generates a subscriber report with statistics for the current month.
 */
                case "GENERATE_SUB_REPORT":
                    // Step 1: Call the LoanReportController to generate the report
                    SubscriberReportController subReportController = new SubscriberReportController(conn);
                    List<SubscriberReport> subReports = subReportController.getSubscriberStatsForCurrentMonth();  // Returns the List<LoanReport>

                    // Convert List<LoanReport> to JSON format
                    ObjectMapper objectMapperSub = new ObjectMapper();
                    String jsonResponseSub = objectMapperSub.writeValueAsString(subReports);  // Convert List to JSON string

                    // Return the response with JSON string
                    return "SubReports " + jsonResponseSub;  // Return only the JSON string, not combined with other strings

/*
  Responds when a client disconnects from the server.
 */
                case "DISCONNECTED":
                    return "Client with IP:" + client.getInetAddress() + "disconnected.";
                default:
                    return "Error: Unknown command: " + command;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                client.sendToClient("Notification: Database error occurred: " + e.getMessage());
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
            return "Database error: " + e.getMessage();
        } catch (IOException e) {
            e.printStackTrace();
            return "Error sending notification to client: " + e.getMessage();
        }
    }
}
