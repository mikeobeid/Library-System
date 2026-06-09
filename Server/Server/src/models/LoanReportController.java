package models;

import dao.LoanReportDAO;

import java.sql.*;
import java.util.List;

/**
 * Controller class that handles operations related to loan reports,
 * such as generating reports involving loan delays.
 */
public class LoanReportController {

    /**
     * Database connection used to interact with the data source.
     */
    private final Connection connection;

    /**
     * Constructs a LoanReportController with a database connection.
     *
     * @param connection The connection to the database.
     */
    public LoanReportController(Connection connection) {
        this.connection = connection;
    }

    // Method to handle the "GENERATE_LOAN_REPORT" command

    /**
     * Generates a loan report with information on delays in payments.
     * Retrieves the data using the {@link LoanReportDAO}.
     *
     * @return A list of {@link LoanReport} objects, or {@code null} if an error occurs.
     */
    public List<LoanReport> generateLoanReportWithDelays() {
        LoanReportDAO loanReportDAO = new LoanReportDAO(connection);
        try {
            return loanReportDAO.generateLoanReportWithDelays();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
