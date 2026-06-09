package dao;

import models.Reservation;

import java.sql.*;

/**
 * DAO class for handling operations related to reservations in the database.
 * Provides methods for adding reservations, checking reservation status, and retrieving reservations.
 */
public class ReservationDAO {

    private final Connection connection;

    /**
     * Constructs a new `ReservationDAO` with the provided database connection.
     *
     * @param connection The database connection to be used for reservation operations.
     */
    public ReservationDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Adds a new reservation to the database.
     *
     * @param reservation The {@link Reservation} object containing reservation details.
     * @return {@code true} if the reservation was successfully added; {@code false} otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean addReservation(Reservation reservation) throws SQLException {
        String query = "INSERT INTO Reservations (book_id, subscriber_id, reservation_date, expiration_date) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, reservation.getBookId());
            stmt.setInt(2, reservation.getSubscriberId());
            stmt.setDate(3, Date.valueOf(reservation.getReservationDate()));
            stmt.setDate(4, Date.valueOf(reservation.getExpirationDate()));
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Checks if a specific book is already reserved by a specific subscriber.
     *
     * @param bookId        The ID of the book to check.
     * @param subscriberId  The ID of the subscriber to check.
     * @return {@code true} if the book is reserved by the subscriber; {@code false} otherwise.
     * @throws SQLException If a database access error occurs.
     */
    public boolean isBookReservedBySubscriber(int bookId, int subscriberId) throws SQLException {
        String query = "SELECT COUNT(*) FROM Reservations WHERE book_id = ? AND subscriber_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bookId);
            stmt.setInt(2, subscriberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Retrieves the next active reservation for a specific book.
     *
     * @param bookId The ID of the book for which to retrieve the next reservation.
     * @return A {@link Reservation} object containing the details of the next reservation, or {@code null} if no active reservation exists.
     * @throws SQLException If a database access error occurs.
     */
    public Reservation getNextReservation(String bookId) throws SQLException {
        String query = "SELECT * FROM Reservations WHERE book_id = ? AND status = 'ACTIVE' ORDER BY reservation_date ASC, reservation_id ASC LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(bookId));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Reservation(
                            rs.getInt("reservation_id"),
                            rs.getInt("subscriber_id"),
                            rs.getInt("book_id"),
                            rs.getDate("reservation_date").toLocalDate(),
                            rs.getDate("expiration_date").toLocalDate(),
                            rs.getString("status")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Maps a {@link ResultSet} to a {@link Reservation} object.
     *
     * @param rs The {@link ResultSet} containing reservation data.
     * @return A {@link Reservation} object populated with the data from the {@link ResultSet}.
     * @throws SQLException If a database access error occurs while retrieving data from the {@link ResultSet}.
     */
    private Reservation mapToReservation(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getInt("reservation_id"),
                rs.getInt("book_id"),
                rs.getInt("subscriber_id"),
                rs.getDate("reservation_date").toLocalDate(),
                rs.getDate("expiration_date").toLocalDate(),
                rs.getString("status")
        );
    }
}
