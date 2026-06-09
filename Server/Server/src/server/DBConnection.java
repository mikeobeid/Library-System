package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * A utility class for establishing a connection to the MySQL database.
 * Provides a method to obtain a {@link Connection} object configured with the database URL, username, and password.
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost/Library?serverTimezone=IST&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "mike12345";

    /**
     * Establishes a connection to the database using the configured URL, username, and password.
     *
     * @return a {@link Connection} object to interact with the database
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
