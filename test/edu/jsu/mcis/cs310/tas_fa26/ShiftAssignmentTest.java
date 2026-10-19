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

        //Get Shift Assignment DAO
        ShiftAssignmentDAO assignmentDAO = daoFactory.getShiftAssignmentDAO();

        //Set Employee, Shift, and Work Date
        int employeeId = 1;
        int shiftId = 1;
        LocalDate workDate = LocalDate.of(2026, 10, 19);

        //Create Shift Assignment
        ShiftAssignment assignment = assignmentDAO.create(employeeId, shiftId, workDate);

        // Compare Assignment to Expected Values
       assertEquals("Assignment #" + assignment.GetId() + ": Employee #1, Shift #1, Date: 2026-10-19", assignment.toString());

    }
}