package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * <p>Data access object responsible for creating, validating, and querying 
 * employee time clock punches in the database.</p>
 *
 * @author Rylee Moore
 */
public class PunchDAO {
    
    //Finds a punch using its database ID
    private static final String QUERY_FIND = "SELECT * FROM event WHERE id = ?";
    
    //Retrieves the description for an event type
    private static final String QUERY_EVENT_TYPE = "SELECT description FROM eventType WHERE id = ?";
    
    //Creates a new punch in the event table
    private static final String QUERY_CREATE =
        "INSERT INTO event (terminalID, badgeID, timestamp, eventTypeID) VALUES (?, ?, ?, ?)";
    
    //Provides the database connection
    private final DAOFactory daofactory;
    
    //Creates a PunchDAO
    PunchDAO(DAOFactory daofactory){
        this.daofactory = daofactory;
    }
    
    //Finds an existing Punch using its database ID

    /**
     * <p>Retrieves a punch record using its unique database identifier.</p>
     *
     * @param id the numeric ID of the punch to query
     * @return the matching Punch object, or null if no record exists
     */
    public Punch find(int id){
        
        Punch punch = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            //Get database connection
            Connection conn = daofactory.getConnection();
            
            if(conn.isValid(0)){
                
                //Prepare the SQL query
                ps = conn.prepareStatement(QUERY_FIND);
                
                //Put the punch ID into the query
                ps.setInt(1, id);
                
                //Execute the query
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    rs = ps.getResultSet();
                    
                    if(rs.next()){
                       
                        //Get the terminal where the punch occured
                        int terminalID = rs.getInt("terminalID");
                        
                        //Get the badge ID
                        String badgeID = rs.getString("badgeID");
                        
                        //Get the original punch timestamp
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        
                        //Get the database event type ID
                        int eventTypeID = rs.getInt("eventTypeID");
                        
                        //Use BadgeDAO to retrieve the employee's badge
                        BadgeDAO badgeDAO = daofactory.getBadgeDAO();
                        
                        Badge badge = badgeDAO.find(badgeID);
                        
                        //Convert the database event type into an EventType enum
                        EventType punchType = findEventType(eventTypeID);
                        
                        punch = new Punch(id, terminalID, badge, timestamp.toLocalDateTime(), punchType);
                    }
                }
                
            }
            
        } catch(SQLException e){
            
            //Convert the SQL error into DAOException
            throw new DAOException(e.getMessage());
            
        } finally{
            
            //Close the ResultSet
            if(rs != null){
                try{
                    rs.close();
                } catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }  
                
            }
            
            //Close the PreparedStatment
            if(ps != null){
                try{
                    ps.close();
                } catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
                
            }
            
        }
        
        return punch;
        
    }
    
    //Convert an event type ID from the database into an EventType enum
    private EventType findEventType(int id){
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            //Get the databse connection
            Connection conn = daofactory.getConnection();
            
            if(conn.isValid(0)){
                
                //Prepare the event type query
                ps = conn.prepareStatement(QUERY_EVENT_TYPE);
                
                //Put the event type ID into the query
                ps.setInt(1, id);
                
                //Execute the query
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    rs = ps.getResultSet();
                    
                    if(rs.next()){
                        
                        //Get the event type description for the database
                        String description = rs.getString("description");
                        
                        //Normalize the databse description for comparison
                        String databaseDescription = description.replaceAll("[^A-Za-z]", "").toUpperCase();
                        
                        //Check each EventType enum vaule for a matching description
                        for(EventType type : EventType.values()){
                            
                            String enumDescription = type.toString().replaceAll("[^A-Za-z]", "").toUpperCase();
                            
                            //Return the matching EventType
                            if(databaseDescription.contains(enumDescription)){
                                
                                return type;
                                
                            }
                            
                        }
                        
                    }
                    
                }
                
            }
        } catch(SQLException e){
            
            //Convert the SQL error into DAOException
            throw new DAOException(e.getMessage());
            
        } finally{
            
            //Close the ResultSet when finished
            if(rs != null){
                try{
                    rs.close();
                } catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }  
                
            }
            
            //Close the PreparedStatment
            if(ps != null){
                try{
                    ps.close();
                } catch(SQLException e){
                    throw new DAOException(e.getMessage());
                }
                
            }
            
        }
        
        return null;
    }
    
    /**
     * <p>Records a new punch in the database if the terminal ID matches the 
     * employee's authorized department terminal.</p>
     *
     * @param punch the unrecorded Punch object to save
     * @return the newly generated database ID of the punch, or 0 if unauthorized/failed
     */
    public int create(Punch punch) {

    int punchID = 0;

    PreparedStatement ps = null;
    ResultSet rs = null;

    try {

        // Find the employee associated with this badge
        EmployeeDAO employeeDAO = daofactory.getEmployeeDAO();
        Employee employee = employeeDAO.find(punch.getBadge());

        // Check whether the punch is authorized
        boolean authorized = false;

        // Terminal ID 0 means manual/admin entry
        if (punch.getTerminalID() == 0) {
            authorized = true;
        }
        // Otherwise, the punch terminal must match the employee's department terminal
        else if (employee != null
                && employee.getDepartment() != null
                && punch.getTerminalID() == employee.getDepartment().getTerminlid()) {
            authorized = true;
        }

        // If the punch is not authorized, return 0
        if (!authorized) {
            return 0;
        }

        Connection conn = daofactory.getConnection();

        if (conn.isValid(0)) {

            ps = conn.prepareStatement(
                    QUERY_CREATE,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setInt(1, punch.getTerminalID());
            ps.setString(2, punch.getBadge().getId());
            ps.setTimestamp(
                    3,
                    Timestamp.valueOf(punch.getOriginalTimeStamp())
            );

            // EventType database IDs
            int eventTypeID;

            switch(punch.getPunchType()) {
                case CLOCK_IN:
                    eventTypeID = 1;
                    break;
                case CLOCK_OUT:
                    eventTypeID = 0;
                    break;
                default:
                    eventTypeID = 0;
            }

            ps.setInt(4, eventTypeID);

            int rowsInserted = ps.executeUpdate();

            if (rowsInserted > 0) {

                rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    punchID = rs.getInt(1);
                }
            }
        }

    } catch (SQLException e) {

        return 0;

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

    return punchID;
    }
    
    //Retrieve every punch for a badge on a particular date

    /**
     * <p>Retrieves a chronological list of all punches for a specific employee on a given date.</p>
     *
     * @param badge the employee's badge to query
     * @param date  the target date to retrieve punches for
     * @return an ArrayList of matching Punch objects
     */
    public ArrayList<Punch> list(Badge badge, LocalDate date) {

    //Store the matching punches in timestamp order
    ArrayList<Punch> punches = new ArrayList<>();

    String query = "SELECT * FROM event " + "WHERE badgeID = ? AND DATE(timestamp) = ? " + "ORDER BY timestamp, id";

    try (PreparedStatement ps = daofactory.getConnection().prepareStatement(query)) {

        //Set the badge ID and requested date
        ps.setString(1, badge.getId());
        ps.setDate(2, java.sql.Date.valueOf(date));

        try (ResultSet rs = ps.executeQuery()) {

            //Process every matching database row
            while (rs.next()) {

                int id = rs.getInt("id");
                int terminalID = rs.getInt("terminalID");
                String badgeID = rs.getString("badgeID");
                Timestamp timestamp = rs.getTimestamp("timestamp");
                int eventTypeID = rs.getInt("eventTypeID");

                //Retrieve the badge and convert the event type
                Badge punchBadge = daofactory.getBadgeDAO().find(badgeID);

                EventType punchType = findEventType(eventTypeID);

                //Build a Punch from the database values
                Punch punch = new Punch(id, terminalID, punchBadge, timestamp.toLocalDateTime(), punchType);

                punches.add(punch);
            }
        }
        
        } catch (SQLException e) {
        
            //Report database errors using the DAO exception
            throw new DAOException(e.getMessage());
        }
    
        return punches;
    
    }
        
    //Retrieve every punch for a badge between two dates, inclusive

    /**
     * <p>Retrieves a chronological list of all punches for a specific employee across a date range.</p>
     *
     * @param badge the employee's badge to query
     * @param begin the start date of the target range (inclusive)
     * @param end   the end date of the target range (inclusive)
     * @return an ArrayList of matching Punch objects within the time frame
     */
    public ArrayList<Punch> list(Badge badge, LocalDate begin, LocalDate end) {

        //Store punches in chronological order
        ArrayList<Punch> punches = new ArrayList<>();

        String query = "SELECT * FROM event " + "WHERE badgeID = ? " + "AND DATE(timestamp) BETWEEN ? AND ? " + "ORDER BY timestamp, id";

        try (PreparedStatement ps = daofactory.getConnection().prepareStatement(query)) {

            //Set the badge ID and inclusive date range
            ps.setString(1, badge.getId());
            ps.setDate(2, java.sql.Date.valueOf(begin));
            ps.setDate(3, java.sql.Date.valueOf(end));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("id");
                    int terminalID = rs.getInt("terminalID");
                    String badgeID = rs.getString("badgeID");
                    Timestamp timestamp = rs.getTimestamp("timestamp");
                    int eventTypeID = rs.getInt("eventTypeID");

                    //Retrieve the badge and punch type
                    Badge punchBadge = daofactory.getBadgeDAO().find(badgeID);

                    EventType punchType = findEventType(eventTypeID);

                    //Create the Punch object
                    Punch punch = new Punch(id, terminalID, punchBadge, timestamp.toLocalDateTime(), punchType);

                punches.add(punch);
            }
        }

        }catch (SQLException e) {
            
            //Report database errors using the DAO exception
            throw new DAOException(e.getMessage());
            
        }

        return punches;
    }

}