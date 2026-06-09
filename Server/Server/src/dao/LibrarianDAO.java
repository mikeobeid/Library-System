package dao;

import java.sql.*;


/**
 * Data Access Object (DAO) for interacting with the Librarian database.
 */
public class LibrarianDAO {

    private final Connection conn;

    /**
     * Constructor to initialize LibrarianDAO with a database connection.
     *
     * @param connection A {@link Connection} instance for database access.
     */
    public LibrarianDAO(Connection connection) {
        this.conn = connection;
    }

    /**
     * Fetches information about a librarian by their ID.
     *
     * @param librarianId The librarian's unique ID.
     * @return A formatted string containing librarian information or an error message
     * if the librarian is not found or a database error occurs.
     */
    public String getLibrarianInfo(String librarianId) {
        String query = "SELECT librarian_id, name, phone, email FROM LibrarianLogin WHERE librarian_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(librarianId));  // Set the librarianId as an integer parameter
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Format the result as required for librarian info
                    return String.format("LIBRARIAN_INFO|%d|%s|%s|%s",
                            rs.getInt("librarian_id"),
                            rs.getString("name").replace("|", " "),  // Ensure no | characters in the name
                            rs.getString("phone") != null ? rs.getString("phone") : "N/A",  // Handle null values for phone
                            rs.getString("email") != null ? rs.getString("email") : "N/A");  // Handle null values for email
                } else {
                    return "ERROR: Librarian not found.";
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Updates the phone number and/or email address of a librarian based on their ID.
     *
     * @param id    The librarian's unique ID.
     * @param phone The new phone number for the librarian (optional; pass "-" to skip).
     * @param email The new email address for the librarian (optional; pass "-" to skip).
     * @return A success message with details of the changes or an error message if the update
     * fails, no fields are modified, or if the phone/email is already in use.
     */
    public String updateLibrarian(String id, String phone, String email) {
        String getCurrentValuesQuery = "SELECT phone, email FROM LibrarianLogin WHERE librarian_id = ?";
        String checkPhoneQuery = "SELECT librarian_id FROM LibrarianLogin WHERE phone = ? AND librarian_id != ? " +
                "UNION SELECT subscriber_id FROM Subscribers WHERE phone = ?";
        String checkEmailQuery = "SELECT librarian_id FROM LibrarianLogin WHERE email = ? AND librarian_id != ? " +
                "UNION SELECT subscriber_id FROM Subscribers WHERE email = ?";
        StringBuilder query = new StringBuilder("UPDATE LibrarianLogin SET ");
        boolean updatePhone = phone != null && !phone.isEmpty() && !phone.equals("-");
        boolean updateEmail = email != null && !email.isEmpty() && !email.equals("-");

        if (!updatePhone && !updateEmail) {
            return "\nError: No fields to update.";
        }

        try (PreparedStatement getCurrentStmt = conn.prepareStatement(getCurrentValuesQuery)) {
            // Get the current phone and email
            getCurrentStmt.setInt(1, Integer.parseInt(id));
            try (ResultSet rs = getCurrentStmt.executeQuery()) {
                if (!rs.next()) {
                    return "Error: Librarian ID not found.";
                }

                String currentPhone = rs.getString("phone");
                String currentEmail = rs.getString("email");

                // Check if the new phone number is already in use
                if (updatePhone) {
                    try (PreparedStatement checkPhoneStmt = conn.prepareStatement(checkPhoneQuery)) {
                        checkPhoneStmt.setString(1, phone);
                        checkPhoneStmt.setInt(2, Integer.parseInt(id));
                        checkPhoneStmt.setString(3, phone);
                        try (ResultSet phoneRs = checkPhoneStmt.executeQuery()) {
                            if (phoneRs.next()) {
                                return "Error: Phone number is already in use by another librarian or subscriber.";
                            }
                        }
                    }
                }

                // Check if the new email is already in use
                if (updateEmail) {
                    try (PreparedStatement checkEmailStmt = conn.prepareStatement(checkEmailQuery)) {
                        checkEmailStmt.setString(1, email);
                        checkEmailStmt.setInt(2, Integer.parseInt(id));
                        checkEmailStmt.setString(3, email);
                        try (ResultSet emailRs = checkEmailStmt.executeQuery()) {
                            if (emailRs.next()) {
                                return "Error: Email address is already in use by another librarian or subscriber.";
                            }
                        }
                    }
                }

                // Build the dynamic update query
                if (updatePhone) query.append("phone = ?");
                if (updateEmail) {
                    if (updatePhone) query.append(", ");
                    query.append("email = ?");
                }
                query.append(" WHERE librarian_id = ?");

                try (PreparedStatement pstmt = conn.prepareStatement(query.toString())) {
                    int paramIndex = 1;
                    if (updatePhone) pstmt.setString(paramIndex++, phone);
                    if (updateEmail) pstmt.setString(paramIndex++, email);
                    pstmt.setInt(paramIndex, Integer.parseInt(id));

                    int rows = pstmt.executeUpdate();

                    // Return the changes
                    if (rows > 0) {
                        StringBuilder result = new StringBuilder("Update successful for Librarian ID: " + id + "\n");
                        if (updatePhone) {
                            result.append("Phone: ").append(currentPhone != null ? currentPhone : "None")
                                    .append(" -> ").append(phone).append("\n");
                        }
                        if (updateEmail) {
                            result.append("Email: ").append(currentEmail != null ? currentEmail : "None")
                                    .append(" -> ").append(email).append("\n");
                        }
                        return result.toString();
                    } else {
                        return "Error: No changes were made.";
                    }
                }
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (NumberFormatException e) {
            return "\nError: Invalid librarian ID format.";
        }
    }

}
