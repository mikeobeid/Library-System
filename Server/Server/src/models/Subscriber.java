
package models;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a subscriber with personal information
 * including ID, name, phone, email, card number, and status.
 * Implements {@link Serializable}.
 */
public class Subscriber implements Serializable {
    /**
     * Unique identifier for the subscriber.
     */
    private int id;

    /**
     * Name of the subscriber.
     */
    private String name;

    /**
     * Phone number associated with the subscriber.
     */
    private String phone;

    /**
     * Email address of the subscriber.
     */
    private String email;

    /**
     * Card number associated with the subscriber.
     */
    private String cardNumber;

    /**
     * Current status of the subscriber.
     */
    private String status;

    /**
     * Serial version UID for ensuring class compatibility during deserialization.
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Default no-argument constructor.
     */
    public Subscriber() {
    }

    /**
     * Constructs a new Subscriber with the specified details.
     *
     * @param id         Unique identifier for the subscriber.
     * @param name       Name of the subscriber.
     * @param phone      Phone number of the subscriber. Default is "N/A" if null.
     * @param email      Email address of the subscriber. Default is "N/A" if null.
     * @param cardNumber Card number associated with the subscriber.
     * @param status     Current status of the subscriber.
     */
    public Subscriber(int id, String name, String phone, String email, String cardNumber, String status) {
        this.id = id;
        this.name = name;
        this.phone = phone != null ? phone : "N/A";
        this.email = email != null ? email : "N/A";
        this.cardNumber = cardNumber;
        this.status = status;
    }

    /**
     * Returns the unique identifier of the subscriber.
     *
     * @return the subscriber ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the subscriber.
     *
     * @return the subscriber's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the phone number of the subscriber.
     *
     * @return the subscriber's phone number.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns the email address of the subscriber.
     *
     * @return the subscriber's email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the card number of the subscriber.
     *
     * @return the subscriber's card number.
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Returns the current status of the subscriber.
     *
     * @return the status of the subscriber.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns a string representation of the Subscriber object.
     *
     * @return a formatted string with subscriber details.
     */
    @Override
    public String toString() {
        return String.format("Subscriber{id=%d, name='%s', phone='%s', email='%s', cardNumber='%s', status='%s'}",
                id, name, phone, email, cardNumber, status);
    }
}
