package dao;

import models.LoanReport;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * The LoanReportDAO class provides data access methods to interact with the database
 * and generate reports related to loan transactions, including general loan reports
 * and loan reports with categorized delays.
 */
public class LoanReportDAO {

    /**
     * Database connection instance used to execute queries.
     */
    private Connection connection;

    // Constructor to initialize the DB connection

    /**
     * Constructor to initialize the LoanReportDAO with a database connection.
     *
     * @param connection The Connection instance for interacting with the database.
     */
    public LoanReportDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Generates a loan report categorizing loans based on return delays, such as on-time returns,
     * 1-3 days late, 4-7 days late, and 8+ days late.
     *
     * @return A list of LoanReport objects, where each object contains the delay category
     * and the count of returns in that category.
     * @throws SQLException If a database access error occurs.
     */
    public List<LoanReport> generateLoanReportWithDelays() throws SQLException {
        List<LoanReport> loanReports = new ArrayList<>();

        String query = """
                SELECT
                        CASE
                WHEN DATEDIFF (bh.return_date, bh.due_date) <=0 THEN 'On Time'
                WHEN DATEDIFF (bh.return_date, bh.due_date)BETWEEN 1 AND 3 THEN '1-3 Days Late'
                WHEN DATEDIFF (bh.return_date, bh.due_date)BETWEEN 4 AND 7 THEN '4-7 Days Late'
                ELSE '8+ Days Late'
                END AS loan_category,
                        COUNT( *)AS loan_count
                FROM BorrowingHistory bh
                WHERE bh.return_date IS NOT NULL
                GROUP BY loan_category
                ORDER BY FIELD(loan_category, 'On Time', '1-3 Days Late', '4-7 Days Late', '8+ Days Late');
                """;

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String loanCategory = rs.getString("loan_category");
                int loanCount = rs.getInt("loan_count");
                loanReports.add(new LoanReport(loanCategory, loanCount));
            }
        }

        return loanReports;
    }

}
