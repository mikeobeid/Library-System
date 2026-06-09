package dao;

import java.sql.*;

/**
 * DAO class for handling authentication of subscribers and librarians.
 * This class provides methods to validate login credentials for subscribers and librarians.
 */
public class AuthenticationDAO {

    private final Connection conn;

    /**
     * Constructor to initialize the DAO with a database connection.
     *
     * @param connection The database connection to be used for authentication queries.
     */
    public AuthenticationDAO(Connection connection) {
        this.conn = connection;
    }

    /**
     * Validates the login credentials of a subscriber.
     * Checks if the provided username or card number exists in the database,
     * and then validates the provided password.
     *
     * @param usernameOrCardNumber The username or card number of the subscriber.
     * @param password             The password of the subscriber.
     * @return A success message with subscriber details if validation succeeds,
     *         or a failure message if validation fails.
     */
    public String validateSubscriberLogin(String usernameOrCardNumber, String password) {
        // Query to check if the username/card number exists
        String checkUserQuery = "SELECT subscriber_id FROM SubscriberLogin WHERE username = ? OR card_number = ?";
        // Query to validate both username/card number and password
        String validateQuery = "SELECT subscriber_id, username, card_number FROM SubscriberLogin " +
                "WHERE (username = ? OR card_number = ?) AND password = ?";

        try {
            // Step 1: Check if the username or card number exists
            try (PreparedStatement checkUserStmt = conn.prepareStatement(checkUserQuery)) {
                checkUserStmt.setString(1, usernameOrCardNumber);
                checkUserStmt.setString(2, usernameOrCardNumber);

                try (ResultSet userRs = checkUserStmt.executeQuery()) {
                    if (!userRs.next()) {
                        return "FAIL : Incorrect Username or Card number";
                    }
                }
            }

            // Step 2: Validate username/card number and password
            try (PreparedStatement validateStmt = conn.prepareStatement(validateQuery)) {
                validateStmt.setString(1, usernameOrCardNumber);
                validateStmt.setString(2, usernameOrCardNumber);
                validateStmt.setString(3, password);

                try (ResultSet rs = validateStmt.executeQuery()) {
                    if (rs.next()) {
                        int subscriberId = rs.getInt("subscriber_id");
                        String actualUsername = rs.getString("username") != null ? rs.getString("username") : rs.getString("card_number");
                        return "SUCCESS " + subscriberId + " " + actualUsername;
                    } else {
                        return "FAIL : Incorrect password.";
                    }
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Validates the login credentials of a librarian.
     * Checks if the provided username exists in the database,
     * and then validates the provided password.
     *
     * @param username The username of the librarian.
     * @param password The password of the librarian.
     * @return A success message with librarian details if validation succeeds,
     *         or a failure message if validation fails.
     */
    public String validateLibrarianLogin(String username, String password) {
        // Query to check if the username exists
        String checkUserQuery = "SELECT librarian_id FROM LibrarianLogin WHERE username = ?";
        // Query to validate both username and password
        String validateQuery = "SELECT librarian_id FROM LibrarianLogin WHERE username = ? AND password = ?";

        try {
            // Step 1: Check if the username exists
            try (PreparedStatement checkUserStmt = conn.prepareStatement(checkUserQuery)) {
                checkUserStmt.setString(1, username);

                try (ResultSet userRs = checkUserStmt.executeQuery()) {
                    if (!userRs.next()) {
                        return "FAIL : Incorrect Username.";
                    }
                }
            }

            // Step 2: Validate username and password
            try (PreparedStatement validateStmt = conn.prepareStatement(validateQuery)) {
                validateStmt.setString(1, username);
                validateStmt.setString(2, password);

                try (ResultSet rs = validateStmt.executeQuery()) {
                    if (rs.next()) {
                        int librarianId = rs.getInt("librarian_id");
                        return "SUCCESS " + librarianId + " " + username;
                    } else {
                        return "FAIL : Incorrect password.";
                    }
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

}
