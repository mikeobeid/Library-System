import java.sql.*;


import java.util.Scanner;

public class mysqlConnection {

    // Entry point of the program
    public static void main(String[] args) {
        try {
            // Load and register MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver").newInstance();
            System.out.println("Driver definition succeed");
        } catch (Exception ex) {
            /* handle the error*/
            System.out.println("Driver definition failed");
        }

        try {
            // Establish a connection to the database
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/test?serverTimezone=IST&allowLoadLocalInfile=true", "root", "mike12345");

            System.out.println("SQL connection succeed");
            // Uncomment the line below to create table 'courses' if needed
            //createTableCourses(conn);
            // Print existing flights data
            //printFlights(conn);


//            UpdateMultipleFlights(conn);
//            // Update all flights coming from Paris
//            UpdateAllFlights(conn);
//            // Update Kuwait flight status
//            UpdateFlight(conn);

        } catch (SQLException ex) { /* handle any errors */
            System.out.println("SQLException: " + ex.getMessage());
            System.out.println("SQLState: " + ex.getSQLState());
            System.out.println("VendorError: " + ex.getErrorCode());
        }
    }

    // Method to print all flights
    public static void printFlights(Connection con) {
        Statement stmt;
        try {
            // Create SQL statement
            stmt = con.createStatement();

            ResultSet rs = stmt.executeQuery("SELECT * FROM flights;");

            while (rs.next()) {
                // Print out the values
                System.out.println(rs.getString(1) + "  " + rs.getString(2));
            }
            rs.close(); // Close the result set

        } catch (SQLException e) {
            e.printStackTrace();
        } // Handle SQL exception
    }

    // Method to update multiple flights' statuses
    public static void UpdateMultipleFlights(Connection con) {
        Scanner scanner = new Scanner(System.in);
        try {
            // Download the list of flights
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT flight, status FROM flights;");

            // Display flights
            System.out.println("Available flights:");
            while (rs.next()) {
                System.out.println("Flight: " + rs.getString("flight") + " | Status: " + rs.getString("status"));
            }

            // Prompt user for flight updates
            System.out.println("Enter flight number to update or 'exit' to finish:");
            String flight;
            PreparedStatement pstmt = con.prepareStatement("UPDATE flights SET status = ? WHERE flight = ?");
            while (!(flight = scanner.nextLine()).equalsIgnoreCase("exit")) {
                System.out.println("Enter new status for flight " + flight + ":");
                String status = scanner.nextLine();
                pstmt.setString(1, status);
                pstmt.setString(2, flight);
                int updated = pstmt.executeUpdate();
                if (updated > 0) {
                    System.out.println("Flight " + flight + " updated successfully.");
                } else {
                    System.out.println("Flight " + flight + " not found.");
                }
                System.out.println("Enter flight number to update or 'exit' to finish:");
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to update a specific flight's status(KU101)
    public static void UpdateFlight(Connection con) {
        Statement stmt;
        try {
            // Create SQL statement
            stmt = con.createStatement();

            int rs = stmt.executeUpdate("UPDATE flights SET status = \"Expected 14:30\" WHERE flight= \"KU101\"");
            // Print number of updated records
            System.out.println("Kuwait Flight Updated :" + rs);


        } catch (SQLException e) {
            e.printStackTrace();
        } // Handle SQL exception
    }

    // Method to update the status of all flights arriving from Paris
    public static void UpdateAllFlights(Connection con) {
        Statement stmt;
        try {
            // Create SQL statement
            stmt = con.createStatement();

            // Execute SQL update statement that modifies flight status based on specified conditions
            int rs = stmt.executeUpdate("UPDATE flights\r\n"

                    // Set new status for flights
                    + "SET status = 'Expected 13:45'\r\n"

                    // Only update flights arriving from Paris
                    + "WHERE arriving_from = 'Paris'\r\n"

                    // Ensure the status starts with 'Expected'
                    + "AND status LIKE 'Expected%'\r\n"

                    // Only update if the expected time is before 15:00
                    + "AND CAST(SUBSTRING(status, 10, 2) AS UNSIGNED) < 15;\r\n"
                    + "");
            // Print number of updated records
            System.out.println("Paris Flights Updated :" + rs);


        } catch (SQLException e) {
            e.printStackTrace();
        } // Handle SQL exception
    }

    // Method to create courses table and load data
    public static void createTableCourses(Connection con1) {
        Statement stmt;
        try {
            // Create SQL statement
            stmt = con1.createStatement();

            stmt.executeUpdate("create table courses(num int, name VARCHAR(40), semestr VARCHAR(10));");
            stmt.executeUpdate("load data local infile \"courses.txt\" into table courses"); // Load local data into new table

        } catch (SQLException e) {
            e.printStackTrace();
        } // Handle SQL exception

    }
}


