package edu.jsu.mcis.cs310.tas_fa26.dao;
import edu.jsu.mcis.cs310.tas_fa26.AttendancePoint;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
public class AttendancePointDAO {
    //Where it can look for the information that it needs
    private static final String QUERY_CREATE =
            "INSERT INTO attendancepoints "
            + "(employeeid, eventdate, reason, points, notes) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String QUERY_LIST =
            "SELECT * FROM attendancepoints "
            + "WHERE employeeid = ? "
            + "ORDER BY eventdate, id";

    private static final String QUERY_TOTAL =
            "SELECT COALESCE(SUM(points), 0) AS total "
            + "FROM attendancepoints WHERE employeeid = ?";


    private final DAOFactory daoFactory;

    AttendancePointDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }
    //To add things to the attendancePoint so it is not left blank

    public int create(AttendancePoint attendancePoint) {

   Connection conn = daoFactory.getConnection();

    try (PreparedStatement ps = conn.prepareStatement(
        QUERY_CREATE, Statement.RETURN_GENERATED_KEYS)) {
        //Set the employee ID
        ps.setInt(1, attendancePoint.getEmployeeID());

        //Set the date of the violation
        ps.setDate(2, Date.valueOf(
                attendancePoint.getEventDate()));

        //Set the reason for the penalty
        ps.setString(3, attendancePoint.getReason());

        //Set the number of points
        ps.setBigDecimal(4, attendancePoint.getPoints());

        //Set any additional notes
        ps.setString(5, attendancePoint.getNotes());

        //Insert the record into MySQL
        ps.executeUpdate();

        //Retrieve the automatically generated ID
        try (ResultSet rs = ps.getGeneratedKeys()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (SQLException e) {

        throw new DAOException(e.getMessage());

    }

    throw new DAOException("Attendance point ID not generated.");
}
    
    public ArrayList<AttendancePoint> list(int employeeID) {

    ArrayList<AttendancePoint> points = new ArrayList<>();

   Connection conn = daoFactory.getConnection();

    try (PreparedStatement ps =
        conn.prepareStatement(QUERY_LIST)) {

        ps.setInt(1, employeeID);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");

                LocalDate eventDate =
                        rs.getDate("eventdate").toLocalDate();

                String reason = rs.getString("reason");

                BigDecimal penaltyPoints =
                        rs.getBigDecimal("points");

                String notes = rs.getString("notes");

                AttendancePoint attendancePoint =
                        new AttendancePoint(
                                id,
                                employeeID,
                                eventDate,
                                reason,
                                penaltyPoints,
                                notes);

                points.add(attendancePoint);
            }
        }

    } catch (SQLException e) {

        throw new DAOException(e.getMessage());

    }

    return points;
}
    //For get the total points for an employee
    public BigDecimal getTotalPoints(int employeeID) {

    BigDecimal total = BigDecimal.ZERO;

    Connection conn = daoFactory.getConnection();

    try (PreparedStatement ps =
            conn.prepareStatement(QUERY_TOTAL)) {

        ps.setInt(1, employeeID);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                total = rs.getBigDecimal("total");

            }
        }

    } catch (SQLException e) {

        throw new DAOException(e.getMessage());

    }

    return total;
}
}
