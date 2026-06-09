package dao;

import models.Subscriber;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) class for handling Subscriber-related operations with the database.
 */
public class SubscriberDAO {

    private final Connection conn;

    /**
     * Initializes the DAO with a database connection.
     *
     * @param connection the database connection to use
     */
    public SubscriberDAO(Connection connection) {
        this.conn = connection;
    }

    /**
     * Executes a SQL query with the provided parameters and returns the result set.
     *
     * @param query  the SQL query to execute
     * @param params the parameters to set in the query
     * @return the result set of the executed query
     * @throws SQLException if a database access error occurs
     */
    private ResultSet executeQuery(String query, Object... params) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt.executeQuery();
    }

    /**
     * Executes a SQL update (INSERT, UPDATE, DELETE) with the provided parameters and returns the number of affected rows.
     *
     * @param query  the SQL query to execute
     * @param params the parameters to set in the query
     * @return the number of rows affected by the update
     * @throws SQLException if a database access error occurs
     */
    private int executeUpdate(String query, Object... params) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt.executeUpdate();
    }

    /**
     * Retrieves subscriber details based on the card number.
     *
     * @param cardNumber the card number of the subscriber
     * @return the Subscriber object if found, or null if not found
     * @throws SQLException if a database access error occurs
     */
    public Subscriber getSubscriberByCardNumber(String cardNumber) throws SQLException {
        String query = "SELECT subscriber_id, name, phone, email, card_number, status FROM Subscribers WHERE card_number = ?";
        try (ResultSet rs = executeQuery(query, cardNumber)) {
            if (rs.next()) {
                return new Subscriber(
                        rs.getInt("subscriber_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("card_number"),
                        rs.getString("status")
                );
            }
        }
        return null;
    }

    /**
     * Retrieves formatted subscriber information based on the subscriber ID.
     *
     * @param subscriberId the ID of the subscriber to retrieve
     * @return formatted subscriber information or an error message
     */
    public String getSubscriberInfo(String subscriberId) {
        String query = "SELECT subscriber_id, name, phone, email, card_number FROM Subscribers WHERE subscriber_id = ?";
        try (ResultSet rs = executeQuery(query, Integer.parseInt(subscriberId))) {
            if (rs.next()) {
                return String.format("SUBSCRIBER_INFO|%d|%s|%s|%s|%s",
                        rs.getInt("subscriber_id"),
                        rs.getString("name").replace("|", " "),
                        rs.getString("phone") != null ? rs.getString("phone") : "N/A",
                        rs.getString("email") != null ? rs.getString("email") : "N/A",
                        rs.getString("card_number") != null ? rs.getString("card_number") : "N/A");
            }
            return "ERROR: Subscriber not found.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }


    /**
     * Retrieves all subscribers from the database and returns them as a list.
     *
     * @return a list of Subscriber objects
     */
    public List<Subscriber> viewSubscribers() {
        List<Subscriber> subscribers = new ArrayList<>();
        String query = "SELECT subscriber_id, card_number, name, phone, email, status FROM Subscribers ORDER BY subscriber_id";

        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Create a Subscriber object with the data from the result set
                Subscriber subscriber = new Subscriber(
                        rs.getInt("subscriber_id"), // Fetch subscriber_id
                        rs.getString("name"),
                        rs.getString("phone") != null ? rs.getString("phone") : "Not Provided", // Handle null phone
                        rs.getString("email"),
                        rs.getString("card_number"),
                        rs.getString("status")
                );
                subscribers.add(subscriber);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Log the error for debugging
        }

        return subscribers;
    }

    /**
     * Adds a new subscriber to the database with the provided details.
     *
     * @param firstName   the first name of the subscriber
     * @param lastName    the last name of the subscriber
     * @param phoneNumber the phone number of the subscriber
     * @param email       the email address of the subscriber
     * @param username    the username for the subscriber's login
     * @param password    the password for the subscriber's login
     * @return a success message or an error message
     */
    public String addSubscriber(String firstName, String lastName, String phoneNumber, String email, String username, String password) {
        String fullName = firstName + " " + lastName;
        String checkDuplicateQuery = "SELECT COUNT(*) FROM Subscribers WHERE phone = ? OR email = ?";
        String checkUsernameQuery = "SELECT COUNT(*) FROM SubscriberLogin WHERE username = ?";
        String insertSubscriberQuery = "INSERT INTO Subscribers (name, phone, email, card_number, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
        String getMaxCardNumberQuery = "SELECT COALESCE(MAX(CAST(card_number AS UNSIGNED)), 1000) AS max_card_number FROM Subscribers";
        String insertLoginQuery = "INSERT INTO SubscriberLogin (subscriber_id, username, card_number, password, email, full_name, phone_number) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            // Check for duplicate phone or email in Subscribers table
            try (PreparedStatement checkStmt = conn.prepareStatement(checkDuplicateQuery)) {
                checkStmt.setString(1, phoneNumber);
                checkStmt.setString(2, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Error: A subscriber with this phone number or email already exists.";
                    }
                }
            }

            // Check if username is already taken in SubscriberLogin table
            try (PreparedStatement checkUsernameStmt = conn.prepareStatement(checkUsernameQuery)) {
                checkUsernameStmt.setString(1, username);
                try (ResultSet rs = checkUsernameStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Error: Username is already taken.";
                    }
                }
            }

            // Get the next card number
            int nextCardNumber;
            try (PreparedStatement getMaxCardNumberStmt = conn.prepareStatement(getMaxCardNumberQuery);
                 ResultSet rs = getMaxCardNumberStmt.executeQuery()) {
                if (rs.next()) {
                    nextCardNumber = rs.getInt("max_card_number") + 1;
                } else {
                    return "Error: Unable to generate card number.";
                }
            }

            // Insert subscriber into Subscribers table
            int subscriberId;
            try (PreparedStatement stmt = conn.prepareStatement(insertSubscriberQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, fullName);
                stmt.setString(2, phoneNumber);
                stmt.setString(3, email);
                stmt.setString(4, String.valueOf(nextCardNumber));
                stmt.executeUpdate();

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        subscriberId = keys.getInt(1);
                    } else {
                        return "Error: Failed to retrieve subscriber ID.";
                    }
                }
            }

            // Insert login details into SubscriberLogin table
            try (PreparedStatement stmt = conn.prepareStatement(insertLoginQuery)) {
                stmt.setInt(1, subscriberId);
                stmt.setString(2, username);
                stmt.setString(3, String.valueOf(nextCardNumber));
                stmt.setString(4, password);
                stmt.setString(5, email);
                stmt.setString(6, fullName);
                stmt.setString(7, phoneNumber);
                stmt.executeUpdate();
            }

            return String.format("Subscriber '%s' added successfully with card number '%d' and username '%s'.",
                    fullName, nextCardNumber, username);
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }


    /**
     * Updates subscriber details based on the provided ID, phone, and email.
     *
     * @param id    the ID of the subscriber to update
     * @param phone the new phone number, or null to leave unchanged
     * @param email the new email address, or null to leave unchanged
     * @return a success or error message based on the update result
     */
    public String updateSubscriber(String id, String phone, String email) {
        String getCurrentValuesQuery = "SELECT phone, email FROM Subscribers WHERE subscriber_id = ?";
        StringBuilder updateQuery = new StringBuilder("UPDATE Subscribers SET ");
        boolean updatePhone = phone != null && !phone.isEmpty() && !phone.equals("-");
        boolean updateEmail = email != null && !email.isEmpty() && !email.equals("-");

        if (!updatePhone && !updateEmail) {
            return "Error: No fields to update.";
        }

        try {
            try (ResultSet rs = executeQuery(getCurrentValuesQuery, Integer.parseInt(id))) {
                if (!rs.next()) {
                    return "Error: Subscriber ID not found.";
                }

                String currentPhone = rs.getString("phone");
                String currentEmail = rs.getString("email");

                // Dynamically build the update query based on fields to be updated
                if (updatePhone) updateQuery.append("phone = ?");
                if (updateEmail) {
                    if (updatePhone) updateQuery.append(", ");
                    updateQuery.append("email = ?");
                }
                updateQuery.append(" WHERE subscriber_id = ?");

                // Collect parameters
                List<Object> parameters = new ArrayList<>();
                if (updatePhone) parameters.add(phone); // Add phone parameter if updating
                if (updateEmail) parameters.add(email); // Add email parameter if updating
                parameters.add(Integer.parseInt(id)); // Always add subscriber_id as the last parameter

                // Execute the update with dynamic parameters
                int rows = executeUpdate(updateQuery.toString(), parameters.toArray());

                if (rows > 0) {
                    StringBuilder result = new StringBuilder("Update successful for Subscriber ID: " + id + "\n");
                    if (updatePhone)
                        result.append("Phone: ").append(currentPhone).append(" -> ").append(phone).append("\n");
                    if (updateEmail)
                        result.append("Email: ").append(currentEmail).append(" -> ").append(email).append("\n");
                    return result.toString();
                } else {
                    return "Error: No changes were made.";
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

}
