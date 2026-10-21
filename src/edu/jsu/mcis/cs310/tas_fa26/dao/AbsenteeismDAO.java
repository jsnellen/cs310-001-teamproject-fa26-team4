
package edu.jsu.mcis.cs310.tas_fa26.dao;


import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.math.BigDecimal;

/**
 * <p>Data access object responsible for querying, creating, and updating 
 * absenteeism records in the database.</p>
 *
 * @author Chandler , paris
 */
public class AbsenteeismDAO {
    
    // SQL Queries
    private static final String QUERY_FIND = "SELECT * FROM absenteeism WHERE employeeid = ? AND payperiod = ?";
    private static final String QUERY_CREATE = "INSERT INTO absenteeism (employeeid, payperiod, percentage) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE percentage = ?";

    // DAO Factory
    private final DAOFactory daoFactory;

    /**
     * <p>Constructs a new AbsenteeismDAO instance.</p>
     *
     * @param daoFactory the factory providing database connectivity
     */
    public AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    // Retrieve a Record

    /**
     * <p>Retrieves an absenteeism record for a specific employee and pay period.</p>
     *
     * @param e         the employee whose absenteeism record is being queried
     * @param payPeriod a date within the pay period to query
     * @return the matching Absenteeism record, or null if no record exists
     */
    public Absenteeism find(Employee e, LocalDate payPeriod) {
        Absenteeism absenteeism = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, e.getID());
                
                LocalDate payPeriodStart = payPeriod.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
                ps.setDate(2, java.sql.Date.valueOf(payPeriodStart));

                boolean hasResults = ps.execute();

                if (hasResults) {
                    rs = ps.getResultSet();
                    if (rs.next()) {
                        double percentage = rs.getDouble("percentage");
                        absenteeism = new Absenteeism(e, payPeriodStart, BigDecimal.valueOf(percentage));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new DAOException(ex.getMessage());
        } finally {
            if (rs != null) { 
                try { rs.close(); } catch (SQLException ex) { throw new DAOException(ex.getMessage()); } 
            }
            if (ps != null) { 
                try { ps.close(); } catch (SQLException ex) { throw new DAOException(ex.getMessage()); } 
            }
        }
        
        return absenteeism;
    }

    // Create or Update a Record

    /**
     * <p>Creates a new absenteeism record in the database, or updates the existing 
     * percentage if a record for the employee and pay period already exists.</p>
     *
     * @param a the absenteeism record to save or update
     */
    public void create(Absenteeism a) {
        PreparedStatement ps = null;

        try {
            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {
                ps = conn.prepareStatement(QUERY_CREATE);
                ps.setInt(1, a.getEmployee().getID());
                ps.setDate(2, java.sql.Date.valueOf(a.getPayPeriodStart()));
                ps.setDouble(3, a.getPercentage().doubleValue());
                ps.setDouble(4, a.getPercentage().doubleValue());
                
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new DAOException(ex.getMessage());
        } finally {
            if (ps != null) { 
                try { ps.close(); } catch (SQLException ex) { throw new DAOException(ex.getMessage()); } 
            }
        }
    }
}