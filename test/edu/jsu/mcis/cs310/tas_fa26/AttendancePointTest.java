package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.AttendancePoint;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.AttendancePointDAO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class AttendancePointTest{

    private DAOFactory daoFactory;
    private AttendancePointDAO pointDAO;
    private int employeeID;
    private final ArrayList<Integer> createdPointIDs = new ArrayList<>();

    
        @Before
        public void setUp() throws SQLException {

            //Connect to MySQL
            daoFactory = new DAOFactory("tas.jdbc");

            //Get the shared connection
            Connection conn = daoFactory.getConnection();

            //Create the table during the test
            AttendancePointDatabase.initialize(conn);

            //Get our AttendancePointDAO
            pointDAO = daoFactory.getAttendancePointDAO();

            //Find an existing employee
            String query =
                    "SELECT id FROM employee ORDER BY id LIMIT 1";

            try (PreparedStatement ps =
                    conn.prepareStatement(query);

                 ResultSet rs = ps.executeQuery()) {

                assertTrue(
                        "Employee table must contain an employee.",
                        rs.next());

                employeeID = rs.getInt("id");
            }
        }

    /** Create and track a test record so @After can safely remove it. */
    private int createTestPoint(String reason, String points) {
        AttendancePoint point = new AttendancePoint(
                null,
                employeeID,
                LocalDate.of(2026, 11, 19),
                reason,
                new BigDecimal(points),
                "Created by AttendancePointDAOTest");

        int generatedID = pointDAO.create(point);
        createdPointIDs.add(generatedID);
        return generatedID;
    }

    @Test
    public void testCreateAttendancePoint() {
        int generatedID = createTestPoint("Late Arrival", "0.50");

        assertTrue("MySQL should generate a positive record ID.",
                generatedID > 0);
    }

    @Test
    public void testListAttendancePoints() {
        int generatedID = createTestPoint("Early Departure", "0.75");

        // The employee may already have points, so find our specific record.
        AttendancePoint found = null;
        for (AttendancePoint point : pointDAO.list(employeeID)) {
            if (point.getId() != null && point.getId() == generatedID) {
                found = point;
                break;
            }
        }

        assertNotNull("The new point must appear in list(employeeID).", found);
        assertEquals(employeeID, found.getEmployeeID());
        assertEquals(LocalDate.of(2026, 11, 19), found.getEventDate());
        assertEquals("Early Departure", found.getReason());
        assertEquals(0, new BigDecimal("0.75").compareTo(found.getPoints()));
        assertEquals("Created by AttendancePointDAOTest", found.getNotes());
    }

    @Test
    public void testGetTotalPoints() {
        BigDecimal totalBefore = pointDAO.getTotalPoints(employeeID);

        createTestPoint("Late Arrival", "0.50");
        createTestPoint("Unexcused Absence", "2.00");

        BigDecimal expectedTotal = totalBefore.add(new BigDecimal("2.50"));
        BigDecimal totalAfter = pointDAO.getTotalPoints(employeeID);

        assertEquals("Total points should increase by exactly 2.50.",
                0, expectedTotal.compareTo(totalAfter));
    }

   
@After
public void tearDown() throws SQLException {

    if (daoFactory == null) {
        return;
    }

    Connection conn = daoFactory.getConnection();

    try {

        if (!conn.isClosed() && !createdPointIDs.isEmpty()) {

            String query =
                    "DELETE FROM attendancepoints "
                    + "WHERE id = ? AND employeeid = ?";

            try (PreparedStatement ps =
                    conn.prepareStatement(query)) {

                for (int pointID : createdPointIDs) {

                    ps.setInt(1, pointID);
                    ps.setInt(2, employeeID);

                    ps.executeUpdate();
                }
            }
        }

        } finally {

        if (!conn.isClosed()) {
            conn.close();
        }
    }
}

} 
