package models;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents the borrowing history of a subscriber for a specific book.
 * This class tracks details like borrowing dates, return dates, and librarian notes.
 * Implements {@link Serializable}.
 */
public class BorrowingHistory implements Serializable {

    /**
     * Unique identifier for the borrowing record.
     */
    private final int id;

    /**
     * Identifier for the book being borrowed.
     */
    private final int bookId;

    /**
     * Identifier for the subscriber who borrowed the book.
     */
    private final int subscriberId;

    /**
     * The date the book was borrowed.
     */
    private final LocalDate borrowDate;

    /**
     * The due date by which the book should be returned.
     */
    private final LocalDate dueDate;

    /**
     * The actual date the book was returned.
     * This can be {@code null} if the book has not yet been returned.
     */
    private LocalDate returnDate;

    /**
     * Identifier for the librarian associated with this record.
     */
    private int librarianId;

    /**
     * Additional notes related to the borrowing record.
     */
    private String notes;

    /**
     * Constructs a {@code BorrowingHistory} object with the specified details.
     *
     * @param id           Unique identifier for the borrowing record.
     * @param bookId       Identifier for the book being borrowed.
     * @param subscriberId Identifier for the subscriber who borrowed the book.
     * @param borrowDate   The date the book was borrowed.
     * @param dueDate      The due date by which the book should be returned.
     * @param returnDate   The actual date the book was returned (nullable).
     * @param notes        Additional notes related to the borrowing record.
     */
    public BorrowingHistory(int id, int bookId, int subscriberId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, String notes) {
        this.id = id;
        this.bookId = bookId;
        this.subscriberId = subscriberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.notes = notes;
    }

    // Getters and Setters

    /**
     * Gets the unique identifier for the borrowing record.
     *
     * @return The borrowing record's unique identifier.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the identifier of the borrowed book.
     *
     * @return The book's identifier.
     */
    public int getBookId() {
        return bookId;
    }

    /**
     * Gets the identifier of the subscriber who borrowed the book.
     *
     * @return The subscriber's identifier.
     */
    public int getSubscriberId() {
        return subscriberId;
    }

    /**
     * Gets the date the book was borrowed.
     *
     * @return The borrowing date.
     */
    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    /**
     * Gets the due date for returning the borrowed book.
     *
     * @return The due date.
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Gets the actual return date of the borrowed book.
     * Can be {@code null} if the book is not returned yet.
     *
     * @return The return date or {@code null} if not returned.
     */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /**
     * Gets the identifier of the librarian associated with this record.
     *
     * @return The librarian's identifier.
     */
    public int getLibrarianId() {
        return librarianId;
    }

    /**
     * Gets additional notes related to the borrowing record.
     *
     * @return Notes about the borrowing record.
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the actual return date of the borrowed book.
     *
     * @param returnDate The date the book was returned.
     */
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    /**
     * Sets additional notes related to the borrowing record.
     *
     * @param notes Additional details about the borrowing record.
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
