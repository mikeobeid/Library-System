package dao;

import java.sql.*;

/**
 * This class provides functionality for managing notifications and notes
 * for subscribers and librarians using an SQL database.
 */
public class NotificationsDAO {

    private final Connection connection;

    /**
     * Constructs a new NotificationsDAO with the specified database connection.
     *
     * @param connection the database connection to be used by this DAO
     */
    public NotificationsDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Adds a note to the borrowing history record for a specific subscriber and book.
     *
     * @param subscriberId the ID of the subscriber
     * @param bookId       the ID of the borrowed book
     * @param note         the note to be added to the borrowing history
     * @throws SQLException if a database access error occurs
     */
    public void addBorrowingNotesForHistory(int subscriberId, int bookId, String note) throws SQLException {
        String updateBorrowingHistoryQuery = "UPDATE BorrowingHistory SET notes = CONCAT(IFNULL(notes, ''), ?) WHERE subscriber_id = ? AND book_id = ? AND return_date IS NULL";

        try (PreparedStatement borrowingHistoryStmt = connection.prepareStatement(updateBorrowingHistoryQuery)) {
            // Update BorrowingHistory's notes
            borrowingHistoryStmt.setString(1, note + "\n"); // Add newline for separation
            borrowingHistoryStmt.setInt(2, subscriberId);
            borrowingHistoryStmt.setInt(3, bookId);
            borrowingHistoryStmt.executeUpdate();
        }
    }

    public void addBorrowingNotesForHistoryByCard(String cardNumber, int bookId, String note) throws SQLException {
        // SQL query to update notes for a borrower identified by card number
        String updateBorrowingHistoryQuery =
                "UPDATE BorrowingHistory bh " +
                        "JOIN Subscribers s ON bh.subscriber_id = s.subscriber_id " +
                        "SET bh.notes = CONCAT(IFNULL(bh.notes, ''), ?) " +
                        "WHERE s.card_number = ? AND bh.book_id = ? AND bh.return_date IS NULL";

        try (PreparedStatement borrowingHistoryStmt = connection.prepareStatement(updateBorrowingHistoryQuery)) {
            // Set parameters for the query
            borrowingHistoryStmt.setString(1, note + "\n"); // Add newline for separation
            borrowingHistoryStmt.setString(2, cardNumber);
            borrowingHistoryStmt.setInt(3, bookId);

            // Execute update
            borrowingHistoryStmt.executeUpdate();
        }
    }



    /**
     * Adds a note to a subscriber's record in the database.
     *
     * @param subscriberId the ID of the subscriber
     * @param note         the note to be added to the subscriber's record
     * @throws SQLException if a database access error occurs
     */
    public void addBorrowingNotesForSubscriber(int subscriberId, String note) throws SQLException {
        String query = "UPDATE Subscribers SET notes = CONCAT(IFNULL(notes, ''), ?) WHERE subscriber_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, note + "\n"); // Add a newline for separation
            stmt.setInt(2, subscriberId);
            stmt.executeUpdate();
        }
    }


    /**
     * Adds a notification message to a subscriber's record in the database.
     *
     * @param subscriberId the ID of the subscriber
     * @param notification the notification message to be added
     * @throws SQLException if a database access error occurs
     */
    public void addNotificationForSubscriber(int subscriberId, String notification) throws SQLException {
        String query = "UPDATE Subscribers SET notifications = CONCAT(COALESCE(notifications, ''), ?) WHERE subscriber_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, notification + "\n");
            stmt.setInt(2, subscriberId);
            stmt.executeUpdate();
        }
    }

    /**
     * Adds a notification message to a librarian's record in the database.
     *
     * @param librarianId  the ID of the librarian
     * @param notification the notification message to be added
     * @throws SQLException if a database access error occurs
     */
    public void addNotificationForLibrarian(int librarianId, String notification) throws SQLException {
        String query = "UPDATE LibrarianLogin SET notifications = CONCAT(COALESCE(notifications, ''), ?) WHERE librarian_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, notification + "\n");
            stmt.setInt(2, librarianId);
            stmt.executeUpdate();
        }
    }


    /**
     * Retrieves all notifications for a specific librarian.
     *
     * @param librarianId the ID of the librarian
     * @return the notifications for the librarian or a relevant message if none exist
     */
    public String getNotificationsForLibrarian(int librarianId) {
        String resultMessage = "";

        // Query to get librarian's name
        String librarianQuery = "SELECT name FROM LibrarianLogin WHERE librarian_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(librarianQuery)) {
            stmt.setInt(1, librarianId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String librarianName = rs.getString("name");

                    // Query to get librarian's notifications
                    String notificationsQuery = "SELECT notifications FROM LibrarianLogin WHERE librarian_id = ?";
                    try (PreparedStatement stmt2 = connection.prepareStatement(notificationsQuery)) {
                        stmt2.setInt(1, librarianId);

                        try (ResultSet notificationsRs = stmt2.executeQuery()) {
                            if (notificationsRs.next()) {
                                String notifications = notificationsRs.getString("notifications");

                                // Check if notifications is NULL
                                if (notifications == null || notifications.trim().isEmpty()) {
                                    resultMessage = "You have no notifications, " + librarianName + ".";
                                } else {
                                    resultMessage = notifications;
                                }
                            } else {
                                // If no notifications found
                                resultMessage = "You have no notifications dear " + librarianName + ".";
                            }
                        }
                    }
                } else {
                    // No librarian found with the provided ID
                    resultMessage = "Librarian not found.";
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            resultMessage = "Database error: " + e.getMessage();
        }

        return resultMessage;
    }

    /**
     * Clears all notifications for a specific librarian.
     *
     * @param librarianId the ID of the librarian
     * @return a message indicating the result of the operation
     * @throws SQLException if a database access error occurs
     */
    public String clearNotificationsForLibrarian(int librarianId) throws SQLException {
        // First, check if the librarian has any notifications
        String checkNotificationQuery = "SELECT notifications FROM LibrarianLogin WHERE librarian_id = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkNotificationQuery)) {
            checkStmt.setInt(1, librarianId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    String notifications = rs.getString("notifications");
                    if (notifications != null) {
                        // Notifications exist, proceed to clear them
                        String updateQuery = "UPDATE LibrarianLogin SET notifications = NULL WHERE librarian_id = ?";
                        try (PreparedStatement updateStmt = connection.prepareStatement(updateQuery)) {
                            updateStmt.setInt(1, librarianId);
                            int rowsAffected = updateStmt.executeUpdate();
                            return rowsAffected > 0 ? "Your notifications are cleared." : "Error clearing notifications.";
                        }
                    } else {
                        // No notifications to clear
                        return "Notifications already cleared!";
                    }
                } else {
                    // If librarian_id is not found, handle the case
                    return "Error: Librarian not found.";
                }
            }
        }
    }

    /**
     * Clears all notifications for a specific subscriber.
     *
     * @param subscriberId the ID of the subscriber
     * @return a message indicating the result of the operation
     * @throws SQLException if a database access error occurs
     */
    public String clearNotificationsForSubscriber(int subscriberId) throws SQLException {
        // First, check if the subscriber has any notifications
        String checkNotificationQuery = "SELECT notifications FROM Subscribers WHERE subscriber_id = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkNotificationQuery)) {
            checkStmt.setInt(1, subscriberId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    String notifications = rs.getString("notifications");
                    if (notifications != null) {
                        // Notifications exist, proceed to clear them
                        String updateQuery = "UPDATE Subscribers SET notifications = NULL WHERE subscriber_id = ?";
                        try (PreparedStatement updateStmt = connection.prepareStatement(updateQuery)) {
                            updateStmt.setInt(1, subscriberId);
                            int rowsAffected = updateStmt.executeUpdate();
                            return rowsAffected > 0 ? "Your notifications are cleared." : "Error clearing notifications.";
                        }
                    } else {
                        // No notifications to clear
                        return "Notifications already cleared!";
                    }
                } else {
                    // If subscriber_id is not found, handle the case
                    return "Error: Subscriber not found.";
                }
            }
        }
    }

    /**
     * Retrieves all notifications for a specific subscriber.
     *
     * @param subscriberId the ID of the subscriber
     * @return the notifications for the subscriber or a relevant message if none exist
     */
    public String getNotificationsForSubscriber(int subscriberId) {
        String resultMessage = "";

        // Query to get subscriber's name
        String subscriberQuery = "SELECT name FROM Subscribers WHERE subscriber_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(subscriberQuery)) {
            stmt.setInt(1, subscriberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String subscriberName = rs.getString("name");

                    // Query to get subscriber's notifications
                    String notificationsQuery = "SELECT notifications FROM Subscribers WHERE subscriber_id = ?";
                    try (PreparedStatement stmt2 = connection.prepareStatement(notificationsQuery)) {
                        stmt2.setInt(1, subscriberId);

                        try (ResultSet notificationsRs = stmt2.executeQuery()) {
                            if (notificationsRs.next()) {
                                String notifications = notificationsRs.getString("notifications");

                                // Check if notifications is NULL
                                if (notifications == null || notifications.trim().isEmpty()) {
                                    resultMessage = "You have no notifications, " + subscriberName + ".";
                                } else {
                                    resultMessage = notifications;
                                }
                            } else {
                                // If no notifications found
                                resultMessage = "You have no notifications, dear " + subscriberName + ".";
                            }
                        }
                    }
                } else {
                    // No subscriber found with the provided ID
                    resultMessage = "Subscriber not found.";
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            resultMessage = "Database error: " + e.getMessage();
        }

        return resultMessage;
    }


}
