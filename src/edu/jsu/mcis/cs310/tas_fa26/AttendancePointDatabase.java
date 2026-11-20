package edu.jsu.mcis.cs310.tas_fa26;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class AttendancePointDatabase {
    
      // Connect to your existing database
    
    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/tas_fa26_v2";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "CS488";

    public static void main(String[] args) {

         String sqlQuery =
            // Creating the database in SQL
            "CREATE TABLE IF NOT EXISTS attendancepoints ("
            + "id INT NOT NULL AUTO_INCREMENT, "
            + "employeeid INT UNSIGNED NOT NULL, "
            + "eventdate DATE NOT NULL, "
            + "reason VARCHAR(100) NOT NULL, "
            + "points DECIMAL(5,2) NOT NULL, "
            + "notes VARCHAR(255), "
            + "PRIMARY KEY (id), "
            + "CONSTRAINT fk_attendancepoints_employee "
            + "FOREIGN KEY (employeeid) REFERENCES employee(id)"
            + ") ENGINE=InnoDB";
    

        try (
            Connection connection = DriverManager.getConnection(
                    SERVER_URL, USERNAME, PASSWORD);
            Statement statement = connection.createStatement()
        ) {

            // Execute the SQL query
            statement.executeUpdate(sqlQuery);

            System.out.println(
                    "Attendance_Point table created successfully!");

        } catch (SQLException e) {
            System.err.println("Error creating Attendance_Point table.");
        }
    }
}

