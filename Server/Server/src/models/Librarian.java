package models;

/**
 * Represents a librarian in the library management system with details
 * such as personal information, login credentials, and notifications.
 */
public class Librarian {

    /**
     * Unique identifier for the librarian.
     */
    private final int id;

    /**
     * Full name of the librarian.
     */
    private final String name;

    /**
     * Phone number of the librarian.
     */
    private String phone;

    /**
     * Email address of the librarian.
     */
    private String email;

    /**
     * Username used by the librarian for login.
     */
    private final String username;

    /**
     * Password used for librarian authentication.
     */
    private final String password;

    /**
     * Notifications associated with the librarian.
     */
    private String notifications;

    /**
     * Constructs a new librarian instance with the specified details.
     *
     * @param id            the unique identifier for the librarian
     * @param name          the full name of the librarian
     * @param phone         the phone number of the librarian
     * @param email         the email address of the librarian
     * @param username      the username for the librarian's login
     * @param password      the password for the librarian's login
     * @param notifications the notifications associated with the librarian
     */
    public Librarian(int id, String name, String phone, String email, String username, String password, String notifications) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.username = username;
        this.password = password;
        this.notifications = notifications;
    }

    /**
     * Retrieves the unique identifier of the librarian.
     *
     * @return the librarian's ID
     */
    public int getId() {
        return id;
    }

    /**
     * Retrieves the full name of the librarian.
     *
     * @return the librarian's name
     */
    public String getName() {
        return name;
    }

    /**
     * Retrieves the phone number of the librarian.
     *
     * @return the librarian's phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Retrieves the email address of the librarian.
     *
     * @return the librarian's email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Retrieves the librarian's username.
     *
     * @return the librarian's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Retrieves the librarian's password.
     *
     * @return the librarian's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Retrieves the notifications associated with the librarian.
     *
     * @return the librarian's notifications
     */
    public String getNotifications() {
        return notifications;
    }

    /**
     * Updates the phone number for the librarian.
     *
     * @param phone the new phone number
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Updates the email address for the librarian.
     *
     * @param email the new email address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Updates the notifications associated with the librarian.
     *
     * @param notifications the new notifications
     */
    public void setNotifications(String notifications) {
        this.notifications = notifications;
    }
}
