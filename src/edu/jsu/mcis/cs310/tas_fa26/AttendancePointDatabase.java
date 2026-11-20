
package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class AttendancePointDatabase {
    
      // Connect to your existing database
    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/tas_fa26_v2";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "CS488";
    

    public static void main(String[] args) {

        String CREATE_TABLE =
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
    }

    public static void initialize(Connection conn)
            throws SQLException {

        try (Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(CREATE_TABLE);

        }
    }
}

