package dao;

import models.BorrowingHistory;
import models.Reservation;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) class for handling Borrowing History operations in the database.
 * Provides methods to view, update, extend, and manage borrowing history records.
 */
public class BorrowingHistoryDAO {

    /**
     * Database connection object to be used for executing queries.
     */
    private final Connection conn;

    /**
     * DAO for managing Reservation data.
     */
    private final ReservationDAO reservationDAO;

    /**
     * DAO for handling notifications for subscribers and librarians.
     */
    private final NotificationsDAO notificationsDAO;

    /**
     * Constructor for initializing BorrowingHistoryDAO with a database connection.
     *
     * @param connection The database connection for executing queries.
     */
    public BorrowingHistoryDAO(Connection connection) {
        this.conn = connection;
        this.reservationDAO = new ReservationDAO(connection);
        this.notificationsDAO = new NotificationsDAO(connection);
    }

    /**
     * Retrieves the borrowing history of a subscriber based on their card number.
     *
     * @param cardNumber The card number of the subscriber.
     * @return A list of BorrowingHistory records for the subscriber.
     */
    public List<BorrowingHistory> viewHistory(String cardNumber) {
        List<BorrowingHistory> historyList = new ArrayList<>();
        // SQL query to fetch borrowing history along with subscriber notes
        String query = """
            SELECT bh.book_id, bh.subscriber_id, bh.librarian_id, bh.borrow_date, bh.due_date, bh.return_date, bh.notes
            FROM BorrowingHistory bh
            INNER JOIN Subscribers s ON bh.subscriber_id = s.subscriber_id
            WHERE s.card_number = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, cardNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BorrowingHistory history = new BorrowingHistory(
                            rs.getInt("subscriber_id"), // subscriber ID
                            rs.getInt("book_id"),       // book ID
                            rs.getInt("librarian_id"),  // librarian ID
                            rs.getDate("borrow_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null,
                            rs.getString("notes") != null ? rs.getString("notes") : "No Notes"  // Now fetching notes from BorrowingHistory
                    );
                    historyList.add(history);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Log the error for debugging
        }

        return historyList;
    }


    /**
     * Processes the return of a borrowed book and updates the system records.
     * Handles notifications, reservations, and overdue penalties.
     *
     * @param bookId      The ID of the book being returned.
     * @param cardNumber  The subscriber's card number.
     * @param returnDate  The date the book is returned.
     * @param librarianID The librarian's ID responsible for the return.
     * @return A string message indicating the result of the book return process.
     */
    public String returnBookWithDate(String bookId, String cardNumber, String returnDate, String librarianID) {
        try {
            int subscriberId = getSubscriberId(cardNumber);
            if (subscriberId == -1) {
                return "Error: Invalid card number. Subscriber not found.";
            }

            BorrowingHistory history = fetchBorrowingRecord(bookId, subscriberId);
            if (history == null) {
                return "Error: No active borrowing record found for this book and card number.";
            }
            LocalDate providedReturnDate = getLocalDate(returnDate, history);
            LocalDate dueDate = history.getDueDate();
            LocalDate returnDATE = LocalDate.parse(returnDate).minusDays(1);

            // Check if the book has available copies and if there are any reservations
            if (isBookAvailableForReservation(bookId)) {
                Reservation nextReservation = reservationDAO.getNextReservation(bookId);
                if (nextReservation != null) {
                    // Notify the first reserved subscriber that the book is available for 2 days
                    String message = String.format("The book ID '%s' you reserved is now available. Please pick it up within 2 days.", bookId);
                    notificationsDAO.addNotificationForSubscriber(nextReservation.getSubscriberId(), message);
                    // Set the expiration date for the reservation to 2 days from now
                    updateReservationExpiration(nextReservation.getReservationId());
                }
            }

            // Check if the return is overdue by more than a week
            long daysOverdue = ChronoUnit.DAYS.between(dueDate, providedReturnDate);
            if (daysOverdue > 7) {
                String note = String.format("Returned book by librarian '%s' on %s.", getLibrarianName(Integer.parseInt(librarianID)), returnDate);
                notificationsDAO.addBorrowingNotesForSubscriber(subscriberId, note);
                // Freeze the account if overdue by more than 7 days
                notificationsDAO.addNotificationForSubscriber(subscriberId,
                        String.format("Account frozen for 1 month due to overdue return of book ID '%s' on %s.\n",
                                bookId, LocalDate.now()));
                notificationsDAO.addBorrowingNotesForSubscriber(subscriberId, "Account is frozen for one month.\n");
                notificationsDAO.addBorrowingNotesForHistory(subscriberId, Integer.parseInt(bookId),
                        String.format("\nReturned book with ID '%s' on %s with delay of %s days by %s\n",
                                bookId, returnDate, daysOverdue, getLibrarianName(Integer.parseInt(librarianID))));
                notificationsDAO.addBorrowingNotesForHistory(subscriberId,Integer.parseInt(bookId),"Unfortunately account frozen for 1 month");
                updateBorrowingReturnDate(bookId, subscriberId, providedReturnDate);
                freezeAccount(subscriberId);
                incrementBookCopies(bookId);
                return "Book is Returned\nUnfortunately account frozen for 1 month due to overdue return of the book";
            }
            if (daysOverdue > 1)notificationsDAO.addBorrowingNotesForHistory(subscriberId, Integer.parseInt(bookId),
                    String.format("Returned book with ID '%s' on %s with delay of %s days by %s",
                            bookId, returnDATE, daysOverdue, getLibrarianName(Integer.parseInt(librarianID))));
            // Update the borrowing return date
            else notificationsDAO.addBorrowingNotesForHistory(subscriberId, Integer.parseInt(bookId),
                    String.format("Returned book with ID '%s' on %s by %s", bookId, returnDATE,getLibrarianName(Integer.parseInt(librarianID))));
            updateBorrowingReturnDate(bookId, subscriberId, providedReturnDate);
            incrementBookCopies(bookId);
            String note = String.format("Returned book by librarian '%s' on %s.", getLibrarianName(Integer.parseInt(librarianID)), returnDATE);
            notificationsDAO.addBorrowingNotesForSubscriber(subscriberId, note);
            return "Book returned successfully!";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Validates and parses a return date string into a LocalDate object.
     * Ensures the return date is not before the book's borrowing date.
     *
     * @param returnDate The return date in string format.
     * @param history    The BorrowingHistory record used for validation.
     * @return Parsed LocalDate of the return date.
     * @throws IllegalArgumentException If the return date is invalid.
     */
    private static LocalDate getLocalDate(String returnDate, BorrowingHistory history) {
        LocalDate providedReturnDate = LocalDate.parse(returnDate);
        LocalDate borrowDate = history.getBorrowDate();
        LocalDate dueDate = history.getDueDate();

        // Validate the return date
        if (providedReturnDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException(String.format(
                    "The provided return date (%s) cannot be before the borrow date (%s).",
                    returnDate, borrowDate
            ));
        }
        return providedReturnDate;
    }

    /**
     * Checks if a book is available for reservation based on its current copies.
     *
     * @param bookId The ID of the book.
     * @return True if the book is available for reservation, false otherwise.
     * @throws SQLException If a database error occurs.
     */

    private boolean isBookAvailableForReservation(String bookId) throws SQLException {
        String query = "SELECT copies FROM Books WHERE book_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(bookId));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int copies = rs.getInt("copies");
                    return copies > 0;
                }
            }
        }
        return false;
    }

    // Update the reservation expiration date to 2 days from now

    /**
     * Updates the expiration date of a reservation to 2 days from the current date.
     *
     * @param reservationId The ID of the reservation to be updated.
     * @throws SQLException If a database error occurs.
     */
    private void updateReservationExpiration(int reservationId) throws SQLException {
        LocalDate newExpirationDate = LocalDate.now().plusDays(2);
        String query = "UPDATE Reservations SET expiration_date = ? WHERE reservation_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(newExpirationDate));
            stmt.setInt(2, reservationId);
            stmt.executeUpdate();
        }
    }

    /**
     * Freezes a subscriber's account for one month due to overdue returns.
     *
     * @param subscriberId The ID of the subscriber whose account will be frozen.
     * @throws SQLException If a database error occurs.
     */
    private void freezeAccount(int subscriberId) throws SQLException {
        String query = "UPDATE Subscribers SET status = 'Frozen', freeze_until = DATE_ADD(CURDATE(), INTERVAL 1 MONTH) WHERE subscriber_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberId);
            stmt.executeUpdate();
        }
    }

    /**
     * Extends the borrowing period of a book to a specific date.
     * Validates date and reservation conflicts before updating.
     *
     * @param bookId        The ID of the book to be extended.
     * @param cardNumber    The subscriber's card number.
     * @param extensionDate The new due date for the book.
     * @return A message indicating the result of the extension process.
     */
    public String extendBorrowingPeriodDate(String bookId, String cardNumber, String extensionDate) {
        try {
            int subscriberId = getSubscriberId(cardNumber);
            if (subscriberId == -1) {
                return "Error: Invalid card number. Subscriber not found.";
            }

            if (hasReservations(bookId)) {
                return "Error: The book has a reservation. Extension denied.";
            }

            BorrowingHistory history = fetchBorrowingRecord(bookId, subscriberId);
            if (history == null) {
                return "Error: No active borrowing record found for this book and subscriber.";
            }


            // Fetch the current due date from the BorrowingHistory table
            LocalDate currentDueDate = history.getDueDate();
            // Check if the current due date is within 7 days from now
            if (currentDueDate.isAfter(LocalDate.now().plusDays(7))) {
                return "Error: The due date is more than 7 days from today. Extension denied.";
            }
            // Parse the provided extension date
            LocalDate providedExtensionDate = LocalDate.parse(extensionDate);

            // Check if the extension date is the same as the current due date
            if (currentDueDate.equals(providedExtensionDate)) {
                return "Error: The new due date is the same as the current due date. No update performed.";
            }
            validateExtensionDate(providedExtensionDate, history.getDueDate());

            extendBorrowing(bookId, subscriberId, providedExtensionDate, history.getLibrarianId(), true);
            return "Borrowing period successfully extended to " + providedExtensionDate.minusDays(1) + ".";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Extends the borrowing period of a book by a specified number of days.
     * Ensures the extension meets all required criteria.
     *
     * @param bookId        The ID of the book to be extended.
     * @param cardNumber    The subscriber's card number.
     * @param extensionDays The number of days to extend the borrowing period by.
     * @return A string message indicating the result of the extension.
     */
    public String extendBorrowingPeriod(String bookId, String cardNumber, int extensionDays) {
        try {
            int subscriberId = getSubscriberId(cardNumber);
            if (subscriberId == -1) {
                return "Error: Invalid card number. Subscriber not found.";
            }

            if (hasReservations(bookId)) {
                return "Error: The book has a reservation. Extension denied.";
            }

            BorrowingHistory history = fetchBorrowingRecord(bookId, subscriberId);
            if (history == null) {
                return "Error: No active borrowing record found for this book and subscriber.";
            }

            LocalDate currentDueDate = history.getDueDate();
            // Check if the current due date is within 7 days from now
            if (currentDueDate.isAfter(LocalDate.now().plusDays(7))) {
                return "Error: The due date is more than 7 days from today. Extension denied.";
            }
            LocalDate newDueDate = currentDueDate.plusDays(extensionDays);

            validateExtensionDate(newDueDate, currentDueDate);

            // Call extendBorrowing with addNotes = false
            extendBorrowing(bookId, subscriberId, newDueDate, history.getLibrarianId(), false);
            return "Borrowing period successfully extended by " + extensionDays + " days.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Updates the borrowing record for a book to extend the due date.
     * Sends notifications and optionally adds notes for the librarian.
     *
     * @param bookId       The ID of the book to be extended.
     * @param subscriberId The ID of the subscriber.
     * @param newDueDate   The new due date for the borrowing period.
     * @param librarianId  The ID of the librarian managing the extension.
     * @param addNotes     Whether to add notes to the borrowing record.
     * @throws SQLException If a database error occurs.
     */
    private void extendBorrowing(String bookId, int subscriberId, LocalDate newDueDate, Integer librarianId, boolean addNotes) throws SQLException {
        // Step 1: Update the borrowing due date
        updateBorrowingDueDate(bookId, subscriberId, newDueDate);

        // Step 2: Determine the librarian to notify
        if (librarianId == null || librarianId == 0) {
            // Fetch the librarian ID from BorrowingHistory
            String query = "SELECT librarian_id FROM BorrowingHistory WHERE book_id = ? AND subscriber_id = ? AND return_date IS NULL LIMIT 1";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, Integer.parseInt(bookId));
                stmt.setInt(2, subscriberId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        librarianId = rs.getInt("librarian_id");
                    }
                }
            }
        }

        // Step 3: Validate the librarian ID and send a notification if valid
        if (librarianId == null || librarianId == 0) {
            System.err.println("Invalid librarian ID. Notification not sent for Book ID: " + bookId + ", Subscriber ID: " + subscriberId);
            return;
        }

        // Send the notification
        notificationsDAO.addNotificationForLibrarian(librarianId,
                String.format("The borrowing period for Book ID: %s by Subscriber ID: %d has been extended to %s.",
                        bookId, subscriberId, newDueDate.minusDays(1)));

        // Step 4: Optionally add a note to BorrowingHistory
        if (addNotes) {
            String librarianName = getLibrarianName(librarianId);
            if (librarianName != null) {
                String note = String.format("Extended by librarian '%s' on date '%s'.\n", librarianName, LocalDate.now());
                addBorrowingNotes(bookId, subscriberId, note);
            }
        }
    }

    /**
     * Validates the new extension date for borrowing.
     * Ensures the date is within allowed limits and after the current due date.
     *
     * @param extensionDate  The proposed new due date.
     * @param currentDueDate The current due date of the borrowed book.
     * @throws IllegalArgumentException If the extension date is invalid.
     */
    private void validateExtensionDate(LocalDate extensionDate, LocalDate currentDueDate) {
        if (!extensionDate.isAfter(currentDueDate)) {
            throw new IllegalArgumentException("The new due date must be after the current due date.");
        }
        if (ChronoUnit.DAYS.between(currentDueDate, extensionDate) > 14) {
            throw new IllegalArgumentException("The borrowing period can only be extended by up to " + 14 + " days.");
        }
    }

    /**
     * Fetches a specific BorrowingHistory record for a book and subscriber.
     *
     * @param bookId       The ID of the borrowed book.
     * @param subscriberId The ID of the subscriber.
     * @return The BorrowingHistory record if found, null otherwise.
     * @throws SQLException If a database error occurs.
     */
    private BorrowingHistory fetchBorrowingRecord(String bookId, int subscriberId) throws SQLException {
        String query = "SELECT book_id, subscriber_id, librarian_id, borrow_date, due_date, return_date, notes " +
                "FROM BorrowingHistory WHERE book_id = ? AND subscriber_id = ? AND return_date IS NULL";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(bookId));
            stmt.setInt(2, subscriberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new BorrowingHistory(
                            rs.getInt("subscriber_id"),
                            rs.getInt("librarian_id"),
                            rs.getInt("book_id"),
                            rs.getDate("borrow_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null,
                            rs.getString("notes") != null ? rs.getString("notes") : "No Notes"
                    );
                }
            }
        }
        return null;
    }

    // Helper methods

    /**
     * Retrieves the subscriber ID associated with a given card number.
     *
     * @param cardNumber The card number of the subscriber.
     * @return The subscriber ID, or -1 if not found.
     * @throws SQLException If a database error occurs.
     */
    private int getSubscriberId(String cardNumber) throws SQLException {
        String query = "SELECT subscriber_id FROM Subscribers WHERE card_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, cardNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("subscriber_id") : -1;
            }
        }
    }

    /**
     * Checks if there are active reservations for a specific book.
     *
     * @param bookId The ID of the book.
     * @return True if the book has active reservations, false otherwise.
     * @throws SQLException If a database error occurs.
     */
    private boolean hasReservations(String bookId) throws SQLException {
        String query = "SELECT COUNT(*) FROM Reservations WHERE book_id = ? AND expiration_date >= CURDATE()";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(bookId));
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Updates the return date of a borrowing record.
     *
     * @param bookId       The ID of the returned book.
     * @param subscriberId The ID of the subscriber returning the book.
     * @param returnDate   The date the book was returned.
     * @throws SQLException If a database error occurs.
     */
    private void updateBorrowingReturnDate(String bookId, int subscriberId, LocalDate returnDate) throws SQLException {
        String query = "UPDATE BorrowingHistory SET return_date = ? WHERE book_id = ? AND subscriber_id = ? AND return_date IS NULL";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(returnDate));
            stmt.setInt(2, Integer.parseInt(bookId));
            stmt.setInt(3, subscriberId);
            stmt.executeUpdate();
        }
    }

    /**
     * Increments the number of available copies for a specific book in the database.
     * Also sets the book's availability status to 'Available.'
     *
     * @param bookId The ID of the book being returned.
     * @throws SQLException If a database error occurs.
     */
    private void incrementBookCopies(String bookId) throws SQLException {
        String query = "UPDATE Books SET availability = 'Available', copies = copies + 1 WHERE book_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(bookId));
            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves the name of a librarian based on their ID.
     *
     * @param librarianId The ID of the librarian.
     * @return The name of the librarian, or null if not found.
     * @throws SQLException If a database error occurs.
     */
    private String getLibrarianName(int librarianId) throws SQLException {
        String query = "SELECT name FROM LibrarianLogin WHERE librarian_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, librarianId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("name") : null;
            }
        }
    }

    /**
     * Updates the due date of a borrowing record in the BorrowingHistory table.
     *
     * @param bookId        The ID of the book being borrowed.
     * @param subscriberId  The ID of the subscriber.
     * @param extensionDate The new due date for the borrowing period.
     * @throws SQLException If a database error occurs.
     */
    private void updateBorrowingDueDate(String bookId, int subscriberId, LocalDate extensionDate) throws SQLException {
        // Correct the SQL query by removing the extra comma before WHERE clause
        String query = "UPDATE BorrowingHistory SET due_date = ? WHERE book_id = ? AND subscriber_id = ? AND return_date IS NULL";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(extensionDate));  // Set the new due date
            stmt.setInt(2, Integer.parseInt(bookId));  // Set the book ID
            stmt.setInt(3, subscriberId);  // Set the subscriber ID
            stmt.executeUpdate();  // Execute the update
        }
    }

    /**
     * Adds notes to a borrowing record and sends notifications if necessary.
     * Updates the notes field in the BorrowingHistory table.
     *
     * @param bookId       The ID of the book being returned or extended.
     * @param subscriberId The ID of the subscriber associated with the record.
     * @param note         The note to add to the borrowing history.
     * @throws SQLException If a database error occurs.
     */
    private void addBorrowingNotes(String bookId, int subscriberId, String note) throws SQLException {
        // Note to be added
        notificationsDAO.addBorrowingNotesForSubscriber(subscriberId, note);
        // Update notes in BorrowingHistory
        String borrowingHistoryQuery = "UPDATE BorrowingHistory SET notes = CONCAT(IFNULL(notes, ''), ?) WHERE book_id = ? AND subscriber_id = ? AND return_date IS NULL";
        try (PreparedStatement stmt = conn.prepareStatement(borrowingHistoryQuery)) {
            stmt.setString(1, note);
            stmt.setInt(2, Integer.parseInt(bookId));
            stmt.setInt(3, subscriberId);
            stmt.executeUpdate();
        }
    }
}
