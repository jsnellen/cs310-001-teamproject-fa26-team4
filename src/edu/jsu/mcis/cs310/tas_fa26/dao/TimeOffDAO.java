/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;
import edu.jsu.mcis.cs310.tas_fa26.TimeOffRequest;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import edu.jsu.mcis.cs310.tas_fa26.TimeOffStatus;
import java.sql.ResultSet;
import java.sql.Statement;
import java.math.BigDecimal;

/**
 *
 * @author paris
 */
public class TimeOffDAO {

    private static final String QUERY_CREATE =
            "INSERT INTO timeoffrequest " +
            "(employeeid, requestdate, hours, type, status) " +
            "VALUES (?, ?, ?, ?, ?)";

    private final DAOFactory daofactory;

    // Use the team's existing database connection
    TimeOffDAO(DAOFactory daofactory) {
        this.daofactory = daofactory;
    }

    // Save a PTO or VTO request
    public boolean create(TimeOffRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Time-off request cannot be null");
        }

        try {
            Connection conn = daofactory.getConnection();

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_CREATE)) {

                ps.setInt(1, request.getEmployeeId());
                ps.setDate(2, Date.valueOf(request.getDate()));
                ps.setDouble(3, request.getHours());
                ps.setString(4, request.getType().name());
                ps.setString(5, request.getStatus().name());

                return ps.executeUpdate() == 1;
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }


    // Find the status of a saved time-off request
    public String findStatus(int requestId) {

        String query =
                "SELECT status FROM timeoffrequest WHERE id = ?";

        try {
            Connection conn = daofactory.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(query)) {

                ps.setInt(1, requestId);

                try (java.sql.ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getString("status");
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }



public boolean updateStatus(int requestId, TimeOffStatus status) {

    if (requestId <= 0 || status == null ||
            status == TimeOffStatus.PENDING) {
        throw new IllegalArgumentException("Invalid request or status");
    }

    String findQuery = "SELECT employeeid, hours, type "
            + "FROM timeoffrequest "
            + "WHERE id = ? AND status = 'PENDING' FOR UPDATE";

    String balanceQuery = "UPDATE ptobalance "
            + "SET availablehours = availablehours - ? "
            + "WHERE employeeid = ? AND availablehours >= ?";

    String statusQuery = "UPDATE timeoffrequest SET status = ? "
            + "WHERE id = ? AND status = 'PENDING'";

    Connection conn = daofactory.getConnection();

    try {
        boolean originalAutoCommit = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            int employeeId;
            BigDecimal hours;
            String type;

            try (PreparedStatement ps =
                    conn.prepareStatement(findQuery)) {

                ps.setInt(1, requestId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    employeeId = rs.getInt("employeeid");
                    hours = rs.getBigDecimal("hours");
                    type = rs.getString("type");
                }
            }

            if (status == TimeOffStatus.APPROVED
                    && "PTO".equals(type)) {

                try (PreparedStatement ps =
                        conn.prepareStatement(balanceQuery)) {

                    ps.setBigDecimal(1, hours);
                    ps.setInt(2, employeeId);
                    ps.setBigDecimal(3, hours);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(statusQuery)) {

                ps.setString(1, status.name());
                ps.setInt(2, requestId);

                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;

        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }

    } catch (SQLException e) {
        throw new DAOException(e.getMessage());
    }
}


    // Save a request and return its database ID
    public int createAndGetId(TimeOffRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Time-off request cannot be null");
        }

        try {
            Connection conn = daofactory.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(
                    QUERY_CREATE, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, request.getEmployeeId());
                ps.setDate(2, Date.valueOf(request.getDate()));
                ps.setDouble(3, request.getHours());
                ps.setString(4, request.getType().name());
                ps.setString(5, request.getStatus().name());

                if (ps.executeUpdate() == 1) {

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            return rs.getInt(1);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        throw new DAOException(
                "Could not save time-off request or retrieve its ID");
    }


    // Get an employee's available PTO hours
    public BigDecimal getPTOBalance(int employeeId) {

        String query = "SELECT availablehours FROM ptobalance "
                + "WHERE employeeid = ?";

        try {
            Connection conn = daofactory.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(query)) {

                ps.setInt(1, employeeId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getBigDecimal("availablehours");
                    }
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

}
