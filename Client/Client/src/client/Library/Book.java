/**
 * This package contains classes for the client-side library management system.
 */
package client.Library;

import java.io.Serializable;

/**
 * Represents a Book with details such as title, author, subject, availability,
 * location, copies, and return date. Implements {@link Serializable} to
 * support object serialization.
 */
public class Book implements Serializable {

    /**
     * The unique identifier for the book.
     */
    private int id;

    /**
     * The title of the book.
     */
    private String title;

    /**
     * The author of the book.
     */
    private String author;

    /**
     * The subject or genre of the book.
     */
    private String subject;

    /**
     * The availability status of the book (e.g., Available, Checked Out).
     */
    private String availability;

    /**
     * The number of copies available in the library.
     */
    private int copies;

    /**
     * The location of the book within the library.
     */
    private String location;

    /**
     * The expected return date for the book, if checked out.
     */
    private String returnDate;

    /**
     * Constructs a new Book instance with the specified details.
     *
     * @param id           The unique identifier for the book.
     * @param title        The title of the book.
     * @param author       The author of the book.
     * @param subject      The subject or genre of the book.
     * @param availability The availability status of the book.
     * @param copies       The number of copies available.
     * @param location     The location of the book in the library.
     * @param returnDate   The expected return date for the book.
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
     * Default constructor for creating an empty Book instance.
     */
    public Book() {

    }

    /**
     * Gets the unique identifier of the book.
     *
     * @return The book's identifier.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the title of the book.
     *
     * @return The title of the book.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the author of the book.
     *
     * @return The author of the book.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Gets the subject or genre of the book.
     *
     * @return The subject of the book.
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Gets the availability status of the book.
     *
     * @return The availability status of the book.
     */
    public String getAvailability() {
        return availability;
    }

    /**
     * Gets the number of available copies of the book.
     *
     * @return The number of copies available.
     */
    public int getCopies() {
        return copies;
    }

    /**
     * Gets the location of the book within the library.
     *
     * @return The location of the book.
     */
    public String getLocation() {
        return location;
    }

    /**
     * Gets the expected return date of the book, if checked out.
     *
     * @return The return date of the book.
     */
    public String getReturnDate() {
        return returnDate;
    }

}
