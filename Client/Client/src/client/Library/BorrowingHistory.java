package client.Library;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents the borrowing history of a library subscriber.
 * This class contains details such as book, subscriber, borrowing, and return information.
 * It is used to track the loan history of a library's books.
 */
public class BorrowingHistory implements Serializable {

    /**
     * Unique identifier for the borrowing record.
     */
    private int id;

    /**
     * Unique identifier of the book being borrowed.
     */
    private int bookId;

    /**
     * Unique identifier of the subscriber borrowing the book.
     */
    private int subscriberId;

    /**
     * Date when the book was borrowed.
     */
    private LocalDate borrowDate;

    /**
     * Date when the book is due to be returned.
     */
    private LocalDate dueDate;

    /**
     * Date when the book was actually returned. May be null if not returned yet.
     */
    private LocalDate returnDate;

    /**
     * Unique identifier of the librarian who processed the transaction.
     */
    private int librarianId;

    /**
     * Additional notes about the borrowing transaction.
     */
    private String notes;

    // Default constructor for deserialization

    /**
     * Default constructor for deserialization or object initialization.
     */
    public BorrowingHistory() {
    }

    /**
     * Constructs a BorrowingHistory object with the specified details.
     *
     * @param id           Unique identifier for the borrowing record.
     * @param bookId       Unique identifier of the book being borrowed.
     * @param subscriberId Unique identifier of the subscriber borrowing the book.
     * @param borrowDate   Date when the book was borrowed.
     * @param dueDate      Date when the book is due to be returned.
     * @param returnDate   Date when the book was actually returned.
     * @param librarianId  Unique identifier of the librarian handling the transaction.
     * @param notes        Additional notes about the transaction.
     */
    public BorrowingHistory(int id, int bookId, int subscriberId, LocalDate borrowDate, LocalDate dueDate,
                            LocalDate returnDate, int librarianId, String notes) {
        this.id = id;
        this.bookId = bookId;
        this.subscriberId = subscriberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.librarianId = librarianId;
        this.notes = notes;
    }

    // Getters and setters for all fields

    /**
     * Gets the unique identifier for the borrowing record.
     *
     * @return The borrowing record ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for the borrowing record.
     *
     * @param id The borrowing record ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the unique identifier of the book being borrowed.
     *
     * @return The book ID.
     */
    public int getBookId() {
        return bookId;
    }

    /**
     * Sets the unique identifier of the book being borrowed.
     *
     * @param bookId The book ID.
     */
    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    /**
     * Gets the unique identifier of the subscriber borrowing the book.
     *
     * @return The subscriber ID.
     */
    public int getSubscriberId() {
        return subscriberId;
    }

    /**
     * Sets the unique identifier of the subscriber borrowing the book.
     *
     * @param subscriberId The subscriber ID.
     */
    public void setSubscriberId(int subscriberId) {
        this.subscriberId = subscriberId;
    }

    /**
     * Gets the date when the book was borrowed.
     *
     * @return The borrow date.
     */
    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    /**
     * Sets the date when the book was borrowed.
     *
     * @param borrowDate The borrow date.
     */
    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    /**
     * Gets the date when the book is due to be returned.
     *
     * @return The due date.
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Sets the date when the book is due to be returned.
     *
     * @param dueDate The due date.
     */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Gets the date when the book was actually returned.
     *
     * @return The return date.
     */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /**
     * Sets the date when the book was actually returned.
     *
     * @param returnDate The return date.
     */
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    /**
     * Gets the unique identifier of the librarian handling the transaction.
     *
     * @return The librarian ID.
     */
    public int getLibrarianId() {
        return librarianId;
    }

    /**
     * Sets the unique identifier of the librarian handling the transaction.
     *
     * @param librarianId The librarian ID.
     */
    public void setLibrarianId(int librarianId) {
        this.librarianId = librarianId;
    }

    /**
     * Gets any additional notes about the borrowing transaction.
     *
     * @return Notes about the transaction.
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets additional notes about the borrowing transaction.
     *
     * @param notes Notes about the transaction.
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
