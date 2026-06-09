package models;

import java.lang.constant.ConstantDesc;
import java.time.LocalDate;

/**
 * Represents a reservation for a book in the library system.
 * Contains details such as reservation ID, book ID, subscriber ID,
 * reservation date, expiration date, and status of the reservation.
 */
public class Reservation {

    /**
     * Unique identifier for the reservation.
     */
    private final int id;

    /**
     * Identifier for the book being reserved.
     */
    private final int bookId;

    /**
     * Identifier for the subscriber making the reservation.
     */
    private final int subscriberId;

    /**
     * The date when the reservation was made.
     */
    private final LocalDate reservationDate;

    /**
     * The date when the reservation expires.
     */
    private final LocalDate expirationDate;

    /**
     * The current status of the reservation (e.g., 'active', 'expired').
     */
    private final String status;

    /**
     * Constructs a Reservation object with all fields initialized.
     *
     * @param id              The reservation ID
     * @param bookId          The ID of the reserved book
     * @param subscriberId    The ID of the subscriber
     * @param reservationDate The date the reservation was created
     * @param expirationDate  The date the reservation expires
     * @param status          The current status of the reservation
     */
    public Reservation(int id, int bookId, int subscriberId, LocalDate reservationDate, LocalDate expirationDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.subscriberId = subscriberId;
        this.reservationDate = reservationDate;
        this.expirationDate = expirationDate;
        this.status = status;
    }

    /**
     * Constructs a Reservation object with default values for certain fields.
     *
     * @param id           The reservation ID
     * @param bookId       The ID of the reserved book
     * @param subscriberId The ID of the subscriber
     * @param now          The current date (used as the reservation date)
     * @param aNull        Placeholder for expiration date (set to null)
     * @param active       The status set to 'active'
     */
    public Reservation(int id, int bookId, int subscriberId, LocalDate now, ConstantDesc aNull, String active) {
        this.id = id;
        this.bookId = bookId;
        this.subscriberId = subscriberId;
        this.reservationDate = now;
        this.expirationDate = null;
        this.status = active;
    }

    /**
     * Returns the unique ID of the reservation.
     *
     * @return The reservation ID
     */
    public int getReservationId() {
        return id;
    }

    /**
     * Returns the current status of the reservation.
     *
     * @return The reservation status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns the reservation ID.
     *
     * @return The reservation ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the ID of the reserved book.
     *
     * @return The book ID
     */
    public int getBookId() {
        return bookId;
    }

    /**
     * Returns the ID of the subscriber who made the reservation.
     *
     * @return The subscriber ID
     */
    public int getSubscriberId() {
        return subscriberId;
    }

    /**
     * Returns the date when the reservation was created.
     *
     * @return The reservation date
     */
    public LocalDate getReservationDate() {
        return reservationDate;
    }

    /**
     * Returns the date when the reservation expires.
     *
     * @return The expiration date
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

}
