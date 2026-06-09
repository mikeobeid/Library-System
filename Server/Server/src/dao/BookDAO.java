package dao;

import models.Reservation;
import models.Subscriber;
import models.Book;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * BookDAO is responsible for managing all database interactions
 * related to books, including borrowing, reservations, and searches.
 * It uses various DAO classes (ReservationDAO, NotificationsDAO)
 * to maintain single responsibility and separation of concerns.
 */
public class BookDAO {

    private final Connection conn;
    private final ReservationDAO reservationDAO;
    private final NotificationsDAO notificationsDAO;

    /**
     * Constructs a BookDAO instance with the given connection.
     * Initializes other DAO dependencies used in the class.
     *
     * @param connection The database connection used for database operations.
     */
    public BookDAO(Connection connection) {
        this.conn = connection;
        this.reservationDAO = new ReservationDAO(connection);
        this.notificationsDAO = new NotificationsDAO(connection);
    }

    /**
     * Checks if the subscriber with the given subscriberId is active.
     *
     * @param subscriberId The ID of the subscriber to check.
     * @return true if the subscriber is inactive or not found, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    private boolean isSubscriberActive(int subscriberId) throws SQLException {
        String query = "SELECT status FROM Subscribers WHERE subscriber_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return !"Active".equalsIgnoreCase(rs.getString("status"));
                }
            }
        }
        return true; // Default to inactive if not found
    }

    /**
     * Determines if the subscriber has overdue books for the given book ID.
     *
     * @param subscriberId The ID of the subscriber.
     * @param bookId       The ID of the book.
     * @return true if there are overdue books, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    private boolean hasOverdueBooks(int subscriberId, String bookId) throws SQLException {
        String query = " SELECT COUNT(*) FROM BorrowingHistory WHERE book_id = ? AND subscriber_id = ? " +
                "AND return_date IS NULL AND due_date < CURDATE()";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, bookId);
            stmt.setInt(2, subscriberId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Checks if the book with the given book ID is available for borrowing.
     *
     * @param bookId The ID of the book to check.
     * @return true if the book has available copies, false otherwise.
     * @throws SQLException If a database access error occurs.
     */
    private boolean isBookAvailable(String bookId) throws SQLException {
        String query = "SELECT copies FROM Books WHERE book_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("copies") > 0;
                }
            }
        }
        return false;
    }

    /**
     * Attempts to reserve a book for a subscriber.
     * Includes various validations like subscriber status, book availability,
     * overdue books, and previous borrowings.
     *
     * @param bookId       The ID of the book to reserve.
     * @param subscriberId The ID of the subscriber making the reservation.
     * @return A string explaining the outcome of the reservation attempt.
     */
    public String reserveBook(String bookId, int subscriberId) {
        try {
            // Check if subscriber is active
            System.out.println("hello1");
            if (isSubscriberActive(subscriberId)) {
                return "Error: Only active subscribers can reserve books.";
            }
            // Check if book is available for reservation
            if (isBookAvailable(bookId)) {
                return "Error: Book is available. Reservation is allowed only when all copies are borrowed.";
            }
            // Check if the subscriber has already borrowed the book
            if (hasBorrowedBook(subscriberId, bookId)) {
                return "Error: You have already borrowed this book. You cannot borrow it again.";
            }

            // Check total reservations for the book
            String reservationCountQuery = """
                        SELECT COUNT(*) AS reservation_count 
                        FROM Reservations 
                        WHERE book_id = ?
                    """;
            String totalCopiesQuery = "SELECT total_copies FROM Books WHERE book_id = ?";

            int reservationCount = 0;
            int totalCopies = 0;


            try (PreparedStatement stmt = conn.prepareStatement(reservationCountQuery)) {
                stmt.setInt(1, Integer.parseInt(bookId));

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        reservationCount = rs.getInt("reservation_count");
                        System.out.println("Reservation count fetched: " + reservationCount);
                    }
                }
            } catch (SQLException e) {
                System.err.println("SQLException occurred while executing reservation count query: " + e.getMessage());
                e.printStackTrace();
            }


            // Fetch the total number of copies for the book
            try (PreparedStatement stmt = conn.prepareStatement(totalCopiesQuery)) {
                stmt.setInt(1, Integer.parseInt(bookId));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalCopies = rs.getInt("total_copies");
                    }
                }
            }

            // Check if total reservations exceed total copies
            if (reservationCount >= totalCopies) {
                return String.format("Error: Reservations for this book have reached the limit of %d (total copies).", totalCopies);
            }
            String query = """
                    SELECT due_date
                    FROM BorrowingHistory
                    WHERE book_id = ? AND return_date IS NULL
                    ORDER BY borrow_date DESC
                    LIMIT 1;
                    """;
            LocalDate dueDate = null;
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, bookId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        dueDate = rs.getDate("due_date").toLocalDate();
                        if (dueDate.isBefore(LocalDate.now())) {
                            return "Error: The due date for the book is in the past. You cannot reserve it.";
                        }
                    }
                }
            }
            // Add the reservation
            Reservation newReservation = new Reservation(
                    0, // ID will be auto-generated
                    Integer.parseInt(bookId),
                    subscriberId,
                    LocalDate.now(),
                    dueDate, // Expiration date is 2 days from now
                    "ACTIVE"
            );
            System.out.println("hello10");

            // Use ReservationDAO to add the reservation
            if (reservationDAO.addReservation(newReservation)) {
                // Update notifications
                System.out.println("hi1");
                String notificationMessage = String.format("You have successfully reserved the book (ID: %s).", bookId);
                notificationsDAO.addNotificationForSubscriber(subscriberId, notificationMessage);
                return "Book reserved successfully, we will notify you when it's available.";
            } else {
                return "Error: Could not complete the reservation.";
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Gets the nearest return date for the specified book if borrowed.
     *
     * @param bookId The ID of the book.
     * @return The nearest return date as a string, or "-" if no books are borrowed.
     * @throws SQLException If a database access error occurs.
     */
    private String getReturnDateForBook(int bookId) throws SQLException {
        String returnDate = "-"; // Default value if book is available
        String returnDateQuery = "SELECT MIN(due_date) AS due_date FROM BorrowingHistory " +
                "WHERE book_id = ? AND return_date IS NULL";
        try (PreparedStatement returnStmt = conn.prepareStatement(returnDateQuery)) {
            returnStmt.setInt(1, bookId);
            try (ResultSet returnRs = returnStmt.executeQuery()) {
                if (returnRs.next() && returnRs.getDate("due_date") != null) {
                    returnDate = returnRs.getDate("due_date").toString(); // Return date if book is borrowed
                }
            }
        }

        return returnDate;
    }

    /**
     * Searches for books based on the provided query.
     *
     * @param searchQuery The query specifying book criteria, such as name or subject.
     * @return A list of books matching the search criteria.
     */
    public List<Book> searchBooks(String searchQuery) {
        List<Book> books = new ArrayList<>();
        String query;
        String searchName = null;
        String searchSubject = null;
        String searchAny = null;

        // Parse the search query
        if (searchQuery.startsWith("NAME:") && searchQuery.contains(";SUBJECT:")) {
            String[] parts = searchQuery.split(";SUBJECT:");
            searchName = parts[0].replace("NAME:", "").trim();
            searchSubject = parts[1].trim();
            query = "SELECT * FROM Books WHERE title LIKE ? AND subject LIKE ? ORDER BY book_id";
        } else if (searchQuery.startsWith("NAME:")) {
            searchName = searchQuery.replace("NAME:", "").trim();
            query = "SELECT * FROM Books WHERE title LIKE ? ORDER BY book_id";
        } else if (searchQuery.startsWith("SUBJECT:")) {
            searchSubject = searchQuery.replace("SUBJECT:", "").trim();
            query = "SELECT * FROM Books WHERE subject LIKE ? ORDER BY book_id";
        } else if (searchQuery.startsWith("ANY:")) {
            searchAny = searchQuery.replace("ANY:", "").trim();
            query = "SELECT * FROM Books WHERE title LIKE ? OR subject LIKE ? " +
                    "OR author LIKE ? OR availability LIKE ? OR location LIKE ? ORDER BY book_id";
        } else {
            throw new IllegalArgumentException("Error: Invalid search query.");
        }

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            // Set the parameters for the query
            if (searchName != null && searchSubject != null) {
                stmt.setString(1, "%" + searchName + "%");
                stmt.setString(2, "%" + searchSubject + "%");
            } else if (searchName != null) {
                stmt.setString(1, "%" + searchName + "%");
            } else if (searchSubject != null) {
                stmt.setString(1, "%" + searchSubject + "%");
            } else if (searchAny != null) {
                stmt.setString(1, "%" + searchAny + "%");
                stmt.setString(2, "%" + searchAny + "%");
                stmt.setString(3, "%" + searchAny + "%");
                stmt.setString(4, "%" + searchAny + "%");
                stmt.setString(5, "%" + searchAny + "%");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String returnDate = "-"; // Default value if book is available
                    int copies = rs.getInt("copies");

                    // If copies are 0, fetch the return date using the shared method
                    if (copies == 0) {
                        returnDate = getReturnDateForBook(rs.getInt("book_id"));
                    }

                    Book book = new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("subject"),
                            rs.getString("availability"),
                            rs.getInt("copies"),
                            rs.getString("location") != null ? rs.getString("location") : "N/A", // Handle null location
                            returnDate// Add return date
                    );
                    books.add(book);
                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error executing search: " + e.getMessage());
        }

        return books;
    }

    /**
     * Retrieves all books available in the database and sorts them
     * by their book_id.
     *
     * @return A list of all books in the database.
     */
    public List<Book> viewBooks() {
        List<Book> books = new ArrayList<>();
        String query = """
                    SELECT b.book_id, b.title, b.author, b.subject, b.availability, b.copies, b.location
                    FROM Books b
                    ORDER BY b.book_id
                """;

        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String returnDate = "-"; // Default value if book is available
                int copies = rs.getInt("copies");

                // If copies are 0, fetch the return date using the shared method
                if (copies == 0) {
                    returnDate = getReturnDateForBook(rs.getInt("book_id"));
                }

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("subject"),
                        rs.getString("availability"),
                        rs.getInt("copies"),
                        rs.getString("location") != null ? rs.getString("location") : "N/A", // Handle null location
                        returnDate // Add return date
                );
                books.add(book);
            }

        } catch (SQLException e) {
            e.printStackTrace(); // Log errors for debugging
        }

        return books;
    }

    /**
     * Handles the borrowing of a book by a subscriber.
     * Performs checks such as subscriber validity, overdue books,
     * and book availability before proceeding.
     *
     * @param bookId        The ID of the book to borrow.
     * @param cardNumber    The card number of the subscriber borrowing the book.
     * @param borrowingDays The number of days the subscriber will borrow the book.
     * @param librarianId   The ID of the librarian overseeing the borrowing process.
     * @return A string indicating the status of the borrowing process.
     */
    public String borrowBook(String bookId, String cardNumber, int borrowingDays, int librarianId) {
        try {

            // Get subscriber details
            SubscriberDAO subscriberDAO = new SubscriberDAO(conn);
            Subscriber subscriber = subscriberDAO.getSubscriberByCardNumber(cardNumber);
            if (subscriber == null) {
                return "Error: Invalid card number.";
            }

            int subscriberId = subscriber.getId();

            // Check if subscriber is active
            if (isSubscriberActive(subscriberId)) {
                return String.format("Error: Subscriber '%s' (ID: %d) is not active. Borrowing is not allowed.", subscriber.getName(), subscriberId);
            }

            // Check if the subscriber has already borrowed the book
            if (hasBorrowedBook(subscriberId, bookId)) {
                return "Error: You have already borrowed this book. You cannot borrow it again.";
            }

            // Check for overdue books
            if (hasOverdueBooks(subscriberId, bookId)) {
                return "Error: You have an overdue book that must be returned before borrowing again.";
            }

            // Check if book is available
            if (!isBookAvailable(bookId)) {
                // Query the next return date
                String nextReturnDateQuery = "SELECT MIN(due_date) AS next_return_date FROM BorrowingHistory " +
                        "WHERE book_id = ? AND return_date IS NULL";
                String nextReturnDate = "-";
                try (PreparedStatement stmt = conn.prepareStatement(nextReturnDateQuery)) {
                    stmt.setString(1, bookId);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next() && rs.getDate("next_return_date") != null) {
                            nextReturnDate = rs.getDate("next_return_date").toString();
                        }
                    }
                }
                return String.format("Sorry, no copies are available for this book. The nearest return date is %s.", nextReturnDate);
            }

            // Borrow the book
            String borrowQuery = "INSERT INTO BorrowingHistory (book_id, subscriber_id, borrow_date, due_date, librarian_id) " +
                    "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY), ?)";
            try (PreparedStatement stmt = conn.prepareStatement(borrowQuery)) {
                stmt.setString(1, bookId);  // Set Book ID
                stmt.setInt(2, subscriberId);  // Set Subscriber ID
                stmt.setInt(3, borrowingDays);  // Set Borrowing Days
                stmt.setInt(4, librarianId);  // Set Librarian ID
                stmt.executeUpdate();
            }

            // Update book copies
            String updateCopiesQuery = "UPDATE Books SET copies = copies - 1 WHERE book_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateCopiesQuery)) {
                stmt.setString(1, bookId);  // Ensure Book ID is set
                stmt.executeUpdate();
            }

            // Check if copies are now 0 and update availability
            String checkAndUpdateAvailabilityQuery = "UPDATE Books SET availability = CASE WHEN copies = 0 THEN " +
                    "'Borrowed' ELSE 'Available' END WHERE book_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkAndUpdateAvailabilityQuery)) {
                stmt.setString(1, bookId);  // Ensure Book ID is set
                stmt.executeUpdate();
            }

            // Adding notifications and borrowing notes
            notificationsDAO.addBorrowingNotesForSubscriber(subscriberId, String.format("Book ID '%s' borrowed.\n", bookId));
            notificationsDAO.addBorrowingNotesForHistory(subscriberId, Integer.parseInt(bookId), String.format("Book ID '%s' borrowed.", bookId));
            return String.format("Book ID '%s' borrowed successfully by '%s'.", bookId, subscriber.getName());
        } catch (SQLException e) {
            return "Database error in borrow function: " + e.getMessage();
        }
    }

    /**
     * Checks if the subscriber has already borrowed the specified book.
     *
     * @param subscriberId The ID of the subscriber.
     * @param bookId       The ID of the book to check for borrowing status.
     * @return true if the subscriber is currently borrowing the book, false otherwise.
     * @throws SQLException If a database access error occurs.
     */

    private boolean hasBorrowedBook(int subscriberId, String bookId) throws SQLException {
        String query = """
                SELECT COUNT(*) FROM BorrowingHistory
                WHERE subscriber_id = ? AND book_id = ? AND return_date IS NULL
                """;
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, subscriberId);
            stmt.setString(2, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // If the count is greater than 0, the subscriber has borrowed the book
                }
            }
        }
        return false;
    }

}
