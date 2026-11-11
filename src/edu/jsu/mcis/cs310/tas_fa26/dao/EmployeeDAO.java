
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.*;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * <p>Data access object responsible for querying employee records and assembling 
 * full Employee objects (including their Badge, Department, and Shift).</p>
 *
 * @author paris
 */
public class EmployeeDAO {
    
    // SQL queries used to find employees by ID or badge
    
    private static final String QUERY_FIND = 
            "Select * FROM employee WHERE id = ?";
    
    private static final String QUERY_FIND_BY_BADGE =
            "Select id FROM employee WHERE badgeid = ?";
     private final DAOFactory daoFactory;

    EmployeeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;
        
    } 


    // Finds an employee in the database using the employee's ID

    /**
     * <p>Retrieves an employee record using their numeric identifier.</p>
     *
     * @param id the numeric ID of the employee to query
     * @return the fully assembled Employee object, or null if no record exists
     */
    
    public Employee find(int id) {
    Employee employee = null;
    
    PreparedStatement ps =null; 
    ResultSet rs = null; 
    
    try {
        Connection conn = daoFactory.getConnection();
        
        if (conn.isValid(0)) {
            ps = conn.prepareStatement(QUERY_FIND);
            ps.setInt(1, id);
            
            boolean hasResults = ps.execute(); 
            
            if (hasResults) {
                
                rs = ps.getResultSet();
                
                if (rs.next()) {
                    
                    // Gets the employee's information from the database result
                    
                    String firstname = rs.getString("firstname");
                    String middlename = rs.getString("middlename");
                    String lastname = rs.getString("lastname");
                    
                    Timestamp timestamp = rs.getTimestamp("active");
                    LocalDateTime active = timestamp.toLocalDateTime();
                    
                    int employeeTypeID = rs.getInt("employeetypeid");
                    
                    EmployeeType type;
                    
                    if (employeeTypeID == 0) {
			type = EmployeeType.PART_TIME;
		    }
		    else if (employeeTypeID == 1) {
			type = EmployeeType.FULL_TIME;
		    }
		    else {
			throw new IllegalArgumentException("Unknown employee type ID: " + employeeTypeID);
		    }
		    
                        String badgeId = rs.getString("badgeid");
                        int departmentId = rs.getInt("departmentid");
                        int shiftId = rs.getInt("shiftid");
                        
                        
        // Gets the employee's related badge, department, and shift information
                        
                        
                        Badge badge = daoFactory.getBadgeDAO().find(badgeId);
      Department department = daoFactory.getDepartmentDAO().find(departmentId);
    Shift shift = daoFactory.getShiftDAO().find(shiftId);

employee = new Employee(id, firstname, middlename, lastname,
        active, badge, department, shift, type);
                    }
                }
            }
        
    } catch (SQLException e) {
        
        throw new DAOException(e.getMessage());
    } 
    
    finally {

        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                throw new DAOException(e.getMessage());
            }
        }

        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                throw new DAOException(e.getMessage());
            }
        }
    }

    return employee;
}

        // Finds an employee by badge, then uses the employee ID to retrieve the full employee

    /**
     * <p>Retrieves an employee record using their associated badge.</p>
     *
     * @param badge the Badge object assigned to the employee
     * @return the fully assembled Employee object, or null if no record exists
     */
    public Employee find(Badge badge) {

    Employee employee = null;
    
    PreparedStatement ps = null;
    ResultSet rs = null;
    
    try {
        Connection conn = daoFactory.getConnection();
        
        if (conn.isValid(0)) {
            
            ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
            ps.setString(1, badge.getId());
            
            boolean hasResults = ps.execute();
            
            if (hasResults) {
                rs = ps. getResultSet();
                
                if (rs.next()) {
                    int employeeId = rs.getInt("id");
                    employee = find(employeeId);
                }
            }
        }
    } catch (SQLException e) {
        throw new DAOException(e.getMessage());
        
    } finally {
        if (rs != null) {
            try { 
                rs.close();
            
            } catch (SQLException e) {
                throw new DAOException(e.getMessage());
            }
        }
        
        if (ps != null) {
            
            try {
               ps.close();
            } catch (SQLException e) {
                throw new DAOException(e.getMessage());
            }
        }
    }
    return employee; 
}
}