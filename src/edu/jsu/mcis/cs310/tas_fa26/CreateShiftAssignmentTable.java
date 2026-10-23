
package edu.jsu.mcis.cs310.tas_fa26;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * <p>This is for making the table in mySQL for the ShiftAssignment.Java</p>
 *
 * @author Rodney Hicks
 */
public class CreateShiftAssignmentTable {
     
    // Connect to your existing database
    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/tas_fa26_v1";

    private static final String USERNAME = "tas_fa26_user";
    private static final String PASSWORD = "CS488";
    

    public static void main(String[] args) {

        // SQL query to create the shift_assignment table
        String sqlQuery =
                "CREATE TABLE IF NOT EXISTS shift_assignment ("
                + "id INT UNSIGNED NOT NULL AUTO_INCREMENT, "
                + "employeeid INT UNSIGNED NOT NULL, "
                + "shiftid TINYINT UNSIGNED NOT NULL, "
                + "workdate DATE NOT NULL, "
                + "PRIMARY KEY (id), "
                + "CONSTRAINT fk_assignment_employee "
                + "FOREIGN KEY (employeeid) REFERENCES employee(id), "
                + "CONSTRAINT fk_assignment_shift "
                + "FOREIGN KEY (shiftid) REFERENCES shift(id), "
                + "INDEX idx_assignment_date (workdate), "
                + "INDEX idx_assignment_employee_date "
                + "(employeeid, workdate)"
                + ")";

        try (
            Connection connection = DriverManager.getConnection(
                    SERVER_URL, USERNAME, PASSWORD);
            Statement statement = connection.createStatement()
        ) {

            // Execute the SQL query
            statement.executeUpdate(sqlQuery);

            System.out.println(
                    "shift_assignment table created successfully!");

        } catch (SQLException e) {
            System.err.println("Error creating shift_assignment table.");
        }
    }
}
   