package dao;

import models.SubscriberReport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 * DAO (Data Access Object) class for managing subscriber reports in the database.
 * Provides methods to interact with the database for retrieving and managing subscriber-related data.
 */
public class SubscriberReportDAO {
    private Connection connection;
    /**
     * Constructs a new `SubscriberReportDAO` with the specified database connection.
     *
     * @param connection The {@link Connection} object to interact with the database.
     */
    public SubscriberReportDAO(Connection connection) {
        this.connection = connection;
    }
    /**
     * Method to fetch subscriber statistics for the current month.
     * Calculates daily counts for active and frozen subscribers.
     *
     * @return a list of SubscriberReport containing the date, active count, and frozen count
     * @throws SQLException if a database error occurs
     */
    public List<SubscriberReport> getSubscriberStatsForCurrentMonth() throws SQLException {
        String query = """
        WITH RECURSIVE DateRange AS (
            SELECT DATE_FORMAT(CURDATE(), '%Y-%m-01') AS report_date
            UNION ALL
            SELECT DATE_ADD(report_date, INTERVAL 1 DAY)
            FROM DateRange
            WHERE report_date < LAST_DAY(CURDATE())
        )
        SELECT 
            d.report_date,
            SUM(CASE 
                WHEN s.freeze_until IS NULL 
                     OR DATE_SUB(s.freeze_until, INTERVAL 1 MONTH) > d.report_date THEN 1 
                ELSE 0 
            END) AS active_count,
            SUM(CASE 
                WHEN s.freeze_until IS NOT NULL 
                     AND DATE_SUB(s.freeze_until, INTERVAL 1 MONTH) <= d.report_date THEN 1 
                ELSE 0 
            END) AS frozen_count
        FROM 
            DateRange d
        LEFT JOIN 
            Subscribers s
        ON 
            s.freeze_until IS NULL OR s.freeze_until >= DATE_FORMAT(CURDATE(), '%Y-%m-01')
        GROUP BY 
            d.report_date
        ORDER BY 
            d.report_date;
    """;

        List<SubscriberReport> stats = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String date = rs.getString("report_date");
                int activeCount = rs.getInt("active_count");
                int frozenCount = rs.getInt("frozen_count");
                stats.add(new SubscriberReport(date, activeCount, frozenCount));
            }
        }
        return stats;
    }

}
