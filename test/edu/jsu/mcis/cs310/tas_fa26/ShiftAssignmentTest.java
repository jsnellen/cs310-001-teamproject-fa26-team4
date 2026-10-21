
package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.ShiftAssignmentDAO;
import java.time.LocalDate;
import java.util.List;
import org.junit.*;
import static org.junit.Assert.*;

public class ShiftAssignmentTest {

    private DAOFactory daoFactory;
    
    @Before
    public void setup() {
        
        //Connect to the database before each test
        daoFactory = new DAOFactory("tas.jdbc");
        
    }

    
    @Test
    public void testCreateShiftAssignment() {

        //Get shift assignment DAO
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        //Set employee, shift, and work date
        int employeeId = 1;
        int shiftId = 1;
        LocalDate workDate = LocalDate.of(2026, 10, 19);

        //Create shift assignment
        ShiftAssignment assignment = assignmentDAO.create(employeeId, shiftId, workDate);

        //Compare assignment to expected values
       assertEquals("Assignment #" + assignment.GetId() + ": Employee #1, Shift #1, Date: 2026-10-19", assignment.toString());

    }
        
    @Test
    public void testCreateAssignmentDifferentEmployee() {

        //Get shift assignment DAO
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        //Create assignment using different IDs
        int employeeId = 2;
        int shiftId = 2;
        LocalDate workDate = LocalDate.of(2026, 10, 20);

        ShiftAssignment assignment = assignmentDAO.create(employeeId, shiftId, workDate);

        //Compare assignment to expected string
        assertEquals("Assignment #" + assignment.GetId() + ": Employee #2, Shift #2, Date: 2026-10-20", assignment.toString());
        
    }
    
    @Test
    public void testListMultipleAssignments() {

        //Get shift assignment DAO
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        //Create two assignments for the same date
        LocalDate workDate = LocalDate.of(2026, 10, 21);

        ShiftAssignment a1 = assignmentDAO.create(1, 1, workDate);

        ShiftAssignment a2 = assignmentDAO.create(2, 2, workDate);

        //Retrieve assignments from database
        List<ShiftAssignment> assignments = assignmentDAO.list(workDate);

        //Check that both assignments were retrieved
        boolean foundFirst = false;
        boolean foundSecond = false;

        for (ShiftAssignment assignment : assignments) {

            if (assignment.GetId() == a1.GetId()) {
                
                foundFirst = true;
                
            }

            if (assignment.GetId() == a2.GetId()) {
                
                foundSecond = true;
                
            }
        }

        assertTrue("First assignment should be found", foundFirst);
        assertTrue("Second assignment should be found", foundSecond);
        
    }
    
    @Test
    public void testListNoAssignments() {

        //Get shift assignment DAO
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        //Use a date with no test assignments
        LocalDate workDate = LocalDate.of(1900, 1, 1);

        //Retrieve assignments from database
        List<ShiftAssignment> assignments = assignmentDAO.list(workDate);

        //Verify that the list is empty
        assertTrue(assignments.isEmpty());
        
    }
    
    @Test
    public void testAssignmentToString() {

        //Create an assignment object
        LocalDate workDate = LocalDate.of(2026, 10, 22);

        ShiftAssignment assignment = new ShiftAssignment(99, 1, 3, workDate);

        //Compare to expected string
        assertEquals("Assignment #99: Employee #1, Shift #3, Date: 2026-10-22", assignment.toString());
        
    }
    
}