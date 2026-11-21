package edu.jsu.mcis.cs310.tas_fa26;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


/**
 *
 * @author rylee, Rodney
 */
public class TimeOffDatabase {
    
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/tas_fa26_v2";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "CS488";
    
    public static void main(String[] args) {

           // Create the PTO balance table
        String sqlQueryPTO =
            "CREATE TABLE IF NOT EXISTS ptobalance ("
            + "employeeid INT UNSIGNED PRIMARY KEY, "
            + "availablehours DECIMAL(7,2) NOT NULL DEFAULT 0, "
            + "FOREIGN KEY (employeeid) REFERENCES employee(id), "
            + "CONSTRAINT chk_pto_balance "
            + "CHECK (availablehours >= 0)"
            + ") ENGINE=InnoDB";


        // Create the time off request table
        String sqlQueryTimeOff =
            "CREATE TABLE IF NOT EXISTS timeoffrequest ("
            + "id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY, "
            + "employeeid INT UNSIGNED NOT NULL, "
            + "requestdate DATE NOT NULL, "
            + "hours DECIMAL(5,2) NOT NULL, "
            + "type VARCHAR(10) NOT NULL, "
            + "status VARCHAR(10) NOT NULL DEFAULT 'PENDING', "
            + "CONSTRAINT chk_timeoff_hours "
            + "CHECK (hours > 0 AND hours <= 24), "
            + "CONSTRAINT chk_timeoff_type "
            + "CHECK (type IN ('PTO', 'VTO')), "
            + "CONSTRAINT chk_timeoff_status "
            + "CHECK (status IN ('PENDING', 'APPROVED', 'DENIED')), "
            + "FOREIGN KEY (employeeid) REFERENCES employee(id)"
            + ") ENGINE=InnoDB";


        // Connect to the database
        try (
            Connection connection = DriverManager.getConnection(
                    SERVER_URL, USERNAME, PASSWORD);

            Statement statement = connection.createStatement()
        ) {

            // Execute the first SQL query
            statement.executeUpdate(sqlQueryPTO);

            System.out.println(
                    "PTO Balance table created successfully!");


            // Execute the second SQL query
            statement.executeUpdate(sqlQueryTimeOff);

            System.out.println(
                    "Time Off Request table created successfully!");

        } catch (SQLException e) {

            System.err.println(
                    "Error creating Time Off tables.");

            e.printStackTrace();
        }
    }
}