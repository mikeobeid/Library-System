package models;

import java.io.Serializable;

/**
 * Represents a book with details like ID, title, author, subject, availability,
 * number of copies, location, and return date.
 */
public class Book implements Serializable {
    /**
     * The unique identifier for the book.
     */
    private final int id;

    /**
     * The title of the book.
     */
    private final String title;

    /**
     * The author of the book.
     */
    private final String author;

    /**
     * The subject or category of the book.
     */
    private final String subject;

    /**
     * The availability status of the book.
     * Possible values could include "Available", "Borrowed", or "Reserved".
     */
    private final String availability;

    /**
     * The number of copies of the book available in the library.
     */
    private final int copies;

    /**
     * The location of the book within the library.
     * Typically, indicates where the book can be found (e.g., shelf or section).
     */
    private final String location;

    /**
     * The expected return date for a borrowed book.
     * If the book is not borrowed, this field may be empty or null.
     */
    private final String returnDate;


    /**
     * Constructs a new {@code Book}.
     *
     * @param id           the ID of the book
     * @param title        the title of the book
     * @param author       the author of the book
     * @param subject      the subject of the book
     * @param availability the availability status of the book
     * @param copies       the number of copies available
     * @param location     the location of the book
     * @param returnDate   the return date of the book
     */
    public Book(int id, String title, String author, String subject, String availability, int copies, String location, String returnDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.subject = subject;
        this.availability = availability;
        this.copies = copies;
        this.location = location;
        this.returnDate = returnDate;
    }

    /**
     * Gets the ID of the book.
     *
     * @return the book ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the title of the book.
     *
     * @return the book title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the author of the book.
     *
     * @return the book author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Gets the subject of the book.
     *
     * @return the book subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Gets the availability status of the book.
     *
     * @return the availability status
     */
    public String getAvailability() {
        return availability;
    }

    /**
     * Gets the number of copies available for the book.
     *
     * @return the number of copies
     */
    public int getCopies() {
        return copies;
    }

    /**
     * Gets the location of the book.
     *
     * @return the book location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Gets the return date of the book.
     *
     * @return the return date
     */
    public String getReturnDate() {
        return returnDate;
    }
}
