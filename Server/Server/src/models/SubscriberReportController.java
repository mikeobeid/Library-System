package models;

import dao.SubscriberReportDAO;

import java.sql.*;
import java.util.List;

/**
 * Controller for handling subscriber reports.
 */
public class SubscriberReportController {

    /**
     * Database connection instance used for executing queries.
     */
    private final Connection connection;

    /**
     * Initializes the controller with a given database connection.
     *
     * @param connection the database connection to be used
     */
    public SubscriberReportController(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves subscriber statistics for the current month.
     * Delegates the database call to a data access object.
     *
     * @return a list of {@link SubscriberReport} containing the monthly statistics,
     * or {@code null} if there is an error
     */
    public List<SubscriberReport> getSubscriberStatsForCurrentMonth() {
        SubscriberReportDAO subReportDAO = new SubscriberReportDAO(connection);
        try {
            return subReportDAO.getSubscriberStatsForCurrentMonth();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
