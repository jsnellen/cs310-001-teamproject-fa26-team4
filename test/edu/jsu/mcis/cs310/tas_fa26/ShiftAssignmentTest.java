package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftAssignmentDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ShiftAssignmentTest {

    public static void main(String[] args) {

        //Allows you to type employee and shift IDs
        Scanner input = new Scanner(System.in);

        //Connect to the database using the project's configuration
        DAOFactory daoFactory = new DAOFactory("tas.jdbc");

        // Get the DAO that creates and retrieves assignments.
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        try {
            
            //Ask which employee you want to test
            System.out.print("Enter an existing employee ID: ");
            int employeeId = input.nextInt();

            //Ask which shift that employee will work
            System.out.print("Enter an existing shift ID: ");
            int shiftId = input.nextInt();

            //Use today's date for the test assignment
            LocalDate testDate = LocalDate.now();

            //Create the assignment in the database
            System.out.println("\nCreating shift assignment...");

            ShiftAssignment created = assignmentDAO.create(employeeId, shiftId, testDate);

            System.out.println("Created successfully!");
            System.out.println(created);

            //Retrieve all assignments for today's date
            System.out.println("\nChecking saved assignments...");

            List<ShiftAssignment> assignments = assignmentDAO.list(testDate);

            //Look for the specific assignment we just created
            boolean found = false;

            for (ShiftAssignment assignment : assignments) {
                
                if (assignment.GetId() == created.GetId()) {
                    
                    found = true;
                    break;
                    
                }
                
            }

            //Display the test result
            if (found) {
                
                System.out.println("PASS: Assignment was saved and retrieved.");
                
            } else {
                System.out.println("FAIL: Assignment was not found.");
                
            }

        } catch (Exception e) {
            
            //Display database or other errors
            System.out.println("TEST FAILED: " + e.getMessage());
            e.printStackTrace();

        } finally {
            
            //Close the input scanner
            input.close();

        }
    }
}
