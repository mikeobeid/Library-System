package client;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import client.Controllers.ClientController;
import client.Controllers.LibrarianController;
import client.Controllers.MemberController;
import client.Library.Book;
import client.Library.BorrowingHistory;
import client.Library.Subscriber;
import client.Reports.LoanReport;
import client.Reports.SubscriberReport;
import javafx.application.Platform;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.util.List;

/**
 * This class represents the client-side connection to the server, managed as a singleton
 * and responsible for communication and handling messages.
 */
public class ClientConnection extends AbstractClient {

    /**
     * Singleton instance of ClientConnection.
     */
    private static ClientConnection instance;

    /**
     * Tracks the current operation being performed (e.g., login, fetch data).
     */
    private String currentOperation = ""; // Tracks the current operation

    /**
     * Indicates whether the client is logged in.
     */
    private boolean loggedIn = false; // Track login state

    /**
     * Reference to the LibrarianController for managing librarian-related actions.
     */
    private LibrarianController librarianController = null;

    /**
     * Reference to the ClientController for managing client-related actions and views.
     */
    private ClientController clientController;

    /**
     * Reference to the MemberController for managing member-subscriber actions.
     */
    private MemberController memberController = null;

    /**
     * Holds the subscriber ID of the currently logged-in member.
     */
    private int subscriberId;

    /**
     * Holds the librarian ID of the currently logged-in librarian.
     */
    private int librarianID;

    // Private constructor for singleton

    /**
     * Private constructor to prevent direct instantiation, initializes the connection to the server.
     *
     * @param host The hostname or IP address of the server.
     * @param port The port on which the server is listening.
     * @throws IOException If an I/O error occurs when opening the connection.
     */
    private ClientConnection(String host, int port) throws IOException {
        super(host, port);
        openConnection();
    }

    // Static method to initialize or retrieve the instance

    /**
     * Retrieves the singleton instance of ClientConnection. Initializes the connection if not available.
     *
     * @param host The hostname or IP address of the server.
     * @param port The port on which the server is listening.
     * @return The singleton instance of ClientConnection.
     * @throws IOException If an I/O error occurs when initializing the connection.
     */
    public static synchronized ClientConnection getInstance(String host, int port) throws IOException {
        if (instance == null) {
            instance = new ClientConnection(host, port);
        }
        return instance;
    }

    /**
     * Retrieves the singleton instance of ClientConnection. Throws an exception if not initialized.
     *
     * @return The singleton instance of ClientConnection.
     * @throws IllegalStateException If the connection is not yet initialized.
     */
    public static synchronized ClientConnection getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ClientConnection is not initialized. Call getInstance(String, int) first.");
        }
        return instance;
    }

    // Getter and Setter for subscriberId

    /**
     * Gets the subscriber ID of the logged-in member.
     *
     * @return The subscriber ID.
     */
    public int getSubscriberId() {
        return subscriberId;
    }

    /**
     * Sets the subscriber ID for the logged-in member.
     *
     * @param subscriberId The subscriber ID to set.
     */
    public void setSubscriberId(int subscriberId) {
        this.subscriberId = subscriberId;
    }

    // Getter and Setter for librarianID

    /**
     * Sets the librarian ID for the logged-in librarian.
     *
     * @param librarianID The librarian ID to set.
     */
    public void setLibrarianId(int librarianID) {
        this.librarianID = librarianID;
    }

    /**
     * Gets the librarian ID of the logged-in librarian.
     *
     * @return The librarian ID.
     */
    public int getLibrarianId() {
        return librarianID;
    }

    // Setter & Getter for the ClientController

    /**
     * Registers a ClientController to handle client-related actions.
     *
     * @param clientController The ClientController to register.
     */
    public void setClientController(ClientController clientController) {
        this.clientController = clientController;
        System.out.println("ClientController registered with ClientConnection.");
    }

    /**
     * Retrieves the registered ClientController.
     *
     * @return The registered ClientController instance.
     */
    public ClientController getClientController() {
        return clientController;
    }

    // Setter & Getter for LibrarianController

    /**
     * Registers a LibrarianController to handle librarian-related actions.
     *
     * @param librarianController The LibrarianController to register.
     */
    public void setLibrarianController(LibrarianController librarianController) {
        this.librarianController = librarianController;
        System.out.println("LibrarianController registered with ClientConnection.");
    }

    /**
     * Retrieves the registered LibrarianController.
     *
     * @return The registered LibrarianController instance.
     */
    public LibrarianController getLibrarianController() {
        return librarianController;
    }

    // Setter & Getter for the MemberController

    /**
     * Registers a MemberController to handle member-related operations.
     *
     * @param memberController The MemberController to register.
     */
    public void setMemberController(MemberController memberController) {
        this.memberController = memberController;
        System.out.println("MemberController registered with ClientConnection.");
    }

    /**
     * Retrieves the registered MemberController.
     *
     * @return The registered MemberController instance.
     */
    public MemberController getMemberController() {
        return memberController;
    }

    // Set & Getter the current operation (e.g., LOGIN_MEMBER, LOGIN_LIBRARIAN)

    /**
     * Sets the current operation being performed by the client.
     *
     * @param operation The operation name to be set (e.g., LOGIN_MEMBER, LOGIN_LIBRARIAN).
     */
    public void setCurrentOperation(String operation) {
        this.currentOperation = operation;
    }

    /**
     * Retrieves the current operation being performed by the client.
     *
     * @return The name of the current operation.
     */
    public String getCurrentOperation() {
        return currentOperation;
    }

    /**
     * Checks if the client is currently logged in.
     *
     * @return True if the client is logged in, false otherwise.
     */
    public boolean isLoggedIn() {
        return loggedIn;
    }

    /**
     * Sets the login status of the client.
     *
     * @param loggedIn True to indicate that the client is logged in, false otherwise.
     */
    public void setLoggedIn(boolean loggedIn) {
        this.loggedIn = loggedIn;
        System.out.println("LoggedIn status set to: " + loggedIn);  // Debugging
    }

    /**
     * Handles server messages containing subscriber or librarian information.
     *
     * @param serverMessage The server message, expected to start with
     *                      "SUBSCRIBER_INFO" or "LIBRARIAN_INFO", containing
     *                      data formatted as a string separated by pipes '|'.
     */
    public void handleSubscriberOrLibrarianInfo(String serverMessage) {
        // Check if the message is for SUBSCRIBER_INFO or LIBRARIAN_INFO
        String[] parts0 = serverMessage.split("\\|");

        // Check if the response has enough parts
        if (parts0.length < 5) {
            System.out.println("Error: Invalid response format.");
            return;
        }

        // Check if it's SUBSCRIBER_INFO or LIBRARIAN_INFO and call the appropriate controller method
        if (serverMessage.startsWith("SUBSCRIBER_INFO")) {
            if (memberController != null) {
                memberController.updateSubscriberInfo(
                        parts0[1], // Subscriber ID
                        parts0[2], // Name
                        parts0[3], // Phone
                        parts0[4], // Email
                        parts0[5]  // Card Number
                );
            } else {
                System.out.println("Error: Invalid SUBSCRIBER_INFO response or memberController is not initialized.");
            }
        } else if (serverMessage.startsWith("LIBRARIAN_INFO")) {
            if (librarianController != null) {
                librarianController.updateLibrarianInfo(
                        parts0[1], // Librarian ID
                        parts0[2], // Name
                        parts0[3], // Phone
                        parts0[4]  // Email
                );
            } else {
                System.out.println("Error: Invalid LIBRARIAN_INFO response or librarianController is not initialized.");
            }
        } else {
            System.out.println("Error: Unrecognized message type.");
        }

    }

    @Override
    protected void handleMessageFromServer(Object message) {
        Platform.runLater(() -> {
            if (message instanceof String serverMessage) {
                if(serverMessage.startsWith("Note")){
                    if (librarianController != null) {
                        librarianController.appendOutput("Note Added Successfully");
                        return;
                    }
                }
                if (serverMessage.startsWith("subscribers")) {
                    try {
                        // Extract the JSON part of the message
                        String jsonData = serverMessage.substring("subscribers ".length());
                        // Assume it's a JSON array of subscribers
                        ObjectMapper mapper = new ObjectMapper();
                        List<Subscriber> subscribers = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(subscribers.size() + " subscribers received from server.");
                        // Update the subscriber table in the librarian controller
                        if (librarianController != null) {
                            librarianController.updateSubscriberTable(subscribers);
                        } else {
                            System.out.println("Error: librarianController is not initialized.");
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                if (serverMessage.startsWith("History")) {
                    try {
                        // Extract the JSON part of the message
                        String jsonData = serverMessage.substring("History ".length());
                        // Assume it's a JSON array of subscribers
                        ObjectMapper mapper = new ObjectMapper();
                        mapper.registerModule(new JavaTimeModule()); // Register support for LocalDate
                        List<BorrowingHistory> historyList = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(historyList.size() + " history received from server.");
                        // Update the subscriber table in the librarian controller
                        if (librarianController != null) {
                            librarianController.updateHistoryTable(historyList);
                        }
                        // Update the subscriber table in the librarian controller
                        if (memberController != null) {
                            memberController.updateHistoryTable(historyList);
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                if (serverMessage.startsWith("Books")) {
                    try {
                        String jsonData = serverMessage.substring("Books ".length()); // Remove "Books " prefix
                        ObjectMapper mapper = new ObjectMapper();
                        List<Book> bookList = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(bookList.size() + " bookList received from server.");
                        if (librarianController != null) {
                            librarianController.updateBookTable(bookList);
                        }
                        // Update the subscriber table in the librarian controller
                        if (memberController != null) {
                            memberController.updateBookTable(bookList);
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                if (serverMessage.startsWith("Search")) {
                    try {
                        String jsonData = serverMessage.substring("Search ".length()); // Remove "Books " prefix
                        ObjectMapper mapper = new ObjectMapper();
                        List<Book> bookList = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(bookList.size() + " bookList received from server.");
                        // Update the subscriber table in the librarian controller
                        if (memberController != null) {
                            memberController.updateBookTable(bookList);
                        }
                        else if(clientController != null){
                            clientController.updateBookTable(bookList);
                        }
                        else {
                            System.out.println("Error: memberController is not initialized.");
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                if (serverMessage.startsWith("LoanReports")) {
                    try {
                        String jsonData = serverMessage.substring("LoanReports ".length()); // Remove "Books " prefix
                        ObjectMapper mapper = new ObjectMapper();
                        List<LoanReport> loanReports = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(loanReports.size() + " loanReports received from server.");
                        // Update the subscriber table in the librarian controller
                        if (librarianController != null) {
                            librarianController.displayLoanReport(loanReports);
                        } else {
                            System.out.println("Error: librarianController is not initialized.");
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                if (serverMessage.startsWith("SubReports")) {
                    try {
                        String jsonData = serverMessage.substring("SubReports ".length()); // Remove "Books " prefix
                        ObjectMapper mapper = new ObjectMapper();
                        List<SubscriberReport> subReports = mapper.readValue(jsonData, new TypeReference<>() {
                        });
                        System.out.println(subReports.size() + " SubReports received from server.");
                        // Update the subscriber table in the librarian controller
                        if (librarianController != null) {
                            librarianController.displaySubscriberReport(subReports);
                        } else {
                            System.out.println("Error: librarianController is not initialized.");
                        }
                        return;
                    } catch (Exception e) {
                        System.err.println("Error processing JSON array: " + e.getMessage());
                        e.printStackTrace();
                    }
                }


                // Check if the message starts with "LIBRARIAN_INFO" or "SUBSCRIBER_INFO"
                if (serverMessage.startsWith("LIBRARIAN_INFO") || serverMessage.startsWith("SUBSCRIBER_INFO")) {
                    handleSubscriberOrLibrarianInfo(serverMessage);
                    return;
                }

                System.out.println("Message from server: " + serverMessage);
                // Forward message to the appropriate controller
                if (librarianController != null) librarianController.appendOutput(serverMessage);
                if (memberController != null) memberController.appendOutput(serverMessage);
                else if (clientController != null) {
                    clientController.appendOutput(serverMessage);
                }
                // Split the message by spaces or another delimiter
                String[] parts = serverMessage.split(" ");
                if (parts.length > 0) {
                    String currentOperation = this.getCurrentOperation();
                    if ("SUCCESS".equals(parts[0])) {
                        if ("LOGIN_MEMBER".equals(currentOperation)) {
                            setLoggedIn(true);
                            int subscriberId = Integer.parseInt(parts[1]);
                            setSubscriberId(subscriberId);
                            System.out.println("Login successful for subscriber ID: " + subscriberId);

                            getClientController().loadMemberDashboard();

                            if (memberController != null) {
                                memberController.fetchSubscriberInfo();
                            } else {
                                System.out.println("Error: MemberController is not initialized.");
                            }
                        } else if ("LOGIN_LIBRARIAN".equals(currentOperation)) {
                            setLoggedIn(true);
                            int librarianId = Integer.parseInt(parts[1]);
                            setLibrarianId(librarianId);
                            System.out.println("Login successful for librarian ID: " + librarianId);

                            getClientController().loadLibrarianDashboard();

                            if (librarianController != null) {
                                librarianController.fetchLibrarianInfo();
                            } else {
                                System.out.println("Error: LibrarianController is not initialized.");
                            }
                        }
                    } else if ("FAIL".equals(parts[0])) {
                        setLoggedIn(false);
                        getClientController().showError(serverMessage);
                    } else {
                        getClientController().appendOutput("Unexpected message from server: " + serverMessage);
                    }
                } else {
                    getClientController().appendOutput("Error: Received invalid response format from server.");
                }
            } else {
                System.out.println("Unknown message type from server.");
            }
        });
    }

}