package client.Library;

import java.io.Serializable;

/**
 * Represents a library subscriber with related details.
 * This class implements {@link Serializable} for object persistence.
 */
public class Subscriber implements Serializable {

    /**
     * Unique identifier for serialization to verify stored object compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier of the subscriber.
     */
    private int id;

    /**
     * Name of the subscriber.
     */
    private String name;

    /**
     * Phone number of the subscriber.
     */
    private String phone;

    /**
     * Email address of the subscriber.
     */
    private String email;

    /**
     * Library card number of the subscriber.
     */
    private String cardNumber;

    /**
     * Subscription status of the subscriber.
     */
    private String status;

    // Default no-arg constructor (required for deserialization)

    /**
     * Default no-argument constructor, required for deserialization.
     */
    public Subscriber() {
    }

    // Constructor

    /**
     * Constructs a new {@code Subscriber} with the specified details.
     *
     * @param id         the unique identifier of the subscriber
     * @param name       the name of the subscriber
     * @param phone      the phone number of the subscriber
     * @param email      the email address of the subscriber
     * @param cardNumber the library card number of the subscriber
     * @param status     the subscription status of the subscriber
     */
    public Subscriber(int id, String name, String phone, String email, String cardNumber, String status) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.cardNumber = cardNumber;
        this.status = status;
    }

    // Getters

    /**
     * Returns the unique identifier of the subscriber.
     *
     * @return the subscriber ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the subscriber.
     *
     * @return the subscriber's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the phone number of the subscriber.
     *
     * @return the subscriber's phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns the email address of the subscriber.
     *
     * @return the subscriber's email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the library card number of the subscriber.
     *
     * @return the subscriber's card number
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Returns the subscription status of the subscriber.
     *
     * @return the subscriber's status
     */
    public String getStatus() {
        return status;
    }
}
