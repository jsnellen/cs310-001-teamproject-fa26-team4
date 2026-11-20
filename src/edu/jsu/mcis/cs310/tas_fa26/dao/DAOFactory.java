
package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;

/**
 * <p>Factory class responsible for establishing database connections 
 * and instantiating specific DAOs.</p>
 *
 * @author 
 */
public final class DAOFactory {

    private static final String PROPERTY_URL = "url";
    private static final String PROPERTY_USERNAME = "username";
    private static final String PROPERTY_PASSWORD = "password";

    private final String url, username, password;
    
    private Connection conn = null;

    /**
     * <p>Constructs a new DAOFactory and initializes the database connection.</p>
     *
     * @param prefix the prefix used to locate the specific database properties in the configuration file
     */
    public DAOFactory(String prefix) {

        DAOProperties properties = new DAOProperties(prefix);

        this.url = properties.getProperty(PROPERTY_URL);
        this.username = properties.getProperty(PROPERTY_USERNAME);
        this.password = properties.getProperty(PROPERTY_PASSWORD);

        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

    }

   public  Connection getConnection() {
        return conn;
    }

    /**
     * <p>Generates a new BadgeDAO instance.</p>
     *
     * @return a configured BadgeDAO object
     */
    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }

    /**
     * <p>Generates a new EmployeeDAO instance.</p>
     *
     * @return a configured EmployeeDAO object
     */
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
    
    /**
     * <p>Generates a new DepartmentDAO instance.</p>
     *
     * @return a configured DepartmentDAO object
     */
    public DepartmentDAO getDepartmentDAO(){
        return new DepartmentDAO(this);
    }
    
    /**
     * <p>Generates a new ShiftDAO instance.</p>
     *
     * @return a configured ShiftDAO object
     */
    public ShiftDAO getShiftDAO(){
        return new ShiftDAO(this);
    }
    
    /**
     * <p>Generates a new PunchDAO instance.</p>
     *
     * @return a configured PunchDAO object
     */
    public PunchDAO getPunchDAO(){
        return new PunchDAO(this);
    }
    
    /**
     * <p>Generates a new AbsenteeismDAO instance.</p>
     *
     * @return a configured AbsenteeismDAO object
     */
    public AbsenteeismDAO getAbsenteeismDAO() {
        return new AbsenteeismDAO(this);
    }
    
    /**
     * <p>Generates a new ShiftAssignmentDAO instance.</p>
     *
     * @return a configured ShiftAssignmentDAO object
     */
    public ShiftAssignmentDAO getShiftAssignmentDAO() {
        return new ShiftAssignmentDAO(this);
    }

    public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }
    
public AttendancePointDAO getAttendancePointDAO() {
    return new AttendancePointDAO(this);

}
}

/*<<<<<<< Updated upstream

// Create a DAO for PTO and VTO requests
public TimeOffDAO getTimeOffDAO() {
return new TimeOffDAO(this);
}


=======

>>>>>>> Stashed changes
}*/