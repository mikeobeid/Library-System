package server;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * A utility class to test database connectivity.
 */
public class TestConn {

    /**
     * The main method demonstrates establishing a connection to the database.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {

        try (Connection conn = DBConnection.getConnection()) { // Obtain database connection
            System.out.println("Connected to the database successfully!");
        } catch (SQLException e) {
            System.err.println("Error connecting to the database: " + e.getMessage());
        }
    }
}
