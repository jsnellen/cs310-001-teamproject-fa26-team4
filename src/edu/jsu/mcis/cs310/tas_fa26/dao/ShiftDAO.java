package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import edu.jsu.mcis.cs310.tas_fa26.DailySchedule;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;


/**
 * <p>Data access object responsible for querying shift schedule definitions 
 * from the database.</p>
 *
 * @author Rylee Moore, Chandler Long, Rodney Hicks
 */
public class ShiftDAO {
    
    //Find a shift using the numeric ID
    private static final String QUERY_FIND = "SELECT shift.id, shift.description, ds.shiftstart, ds.shiftstop, ds.roundinterval, " + 
            "ds.graceperiod, ds.dockpenalty, ds.lunchstart, ds.lunchstop, ds.lunchthreshold FROM shift JOIN dailyschedule ds ON " +
            "shift.dailyscheduleid = ds.id WHERE shift.id = ?";
    
    //Find an employee's shift ID using their badge ID
    private static final String QUERY_FIND_BY_BADGE = "SELECT shiftID FROM employee WHERE badgeID = ?";
    
    //Find the schedule after the overrides for an employee
    private static final String QUERY_FIND_OVERRIDES =  "SELECT so.`day` AS scheduleday, " + "so.`start` AS overridestart, " +
          "so.`end` AS overrideend, " + "ds.shiftstart, ds.shiftstop, ds.roundinterval, " + "ds.graceperiod, ds.dockpenalty, " +
        "ds.lunchstart, ds.lunchstop, ds.lunchthreshold " + "FROM scheduleoverride so " + "JOIN dailyschedule ds ON so.dailyscheduleid = ds.id " +
        "WHERE (so.badgeid IS NULL OR so.badgeid = ?) " + "AND so.`start` < ? " + "AND (so.`end` IS NULL OR so.`end` >= ?) " + "ORDER BY " +
        "CASE WHEN so.`end` IS NULL THEN 0 ELSE 1 END, " + "CASE WHEN so.badgeid IS NULL THEN 0 ELSE 1 END, " + "so.`start`, so.id";
    
    
    //Provide the database connection
    private final DAOFactory daofactory;
    
    //Create a ShiftDAO using DAOFactory
    ShiftDAO(DAOFactory daofactory){
        this.daofactory = daofactory;
    }
    
    //Find the Shift using its databaseID

    /**
     * <p>Retrieves a shift record using its numeric identifier.</p>
     *
     * @param id the numeric ID of the shift schedule to query
     * @return the matching Shift object, or null if no record exists
     */
    public Shift find(int id){
        
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try{
            
            //Get database connection
            Connection conn = daofactory.getConnection();
            
            if(conn.isValid(0)){
                
                //Prepare the SQL query
                ps = conn.prepareStatement(QUERY_FIND);
                
                //Put the shiftID into the query's ? placeholder
                ps.setInt(1, id);
                
                //Execute the query
                boolean hasResults = ps.execute();
                
                if(hasResults){
                    
                    //Get the row returned in the query
                    rs = ps.getResultSet();
                    
                    if(rs.next()){
                        
                        //Store the database values in a Map for the Shift constructor
                        Map<String, String> values = new HashMap<>();
                        
                        values.put("id", String.valueOf(rs.getInt("id")));
                        
                        values.put("description", rs.getString("description"));
                        
                        values.put("shiftStart", rs.getTime("shiftstart").toLocalTime().toString());
                        
                        values.put("shiftStop", rs.getTime("shiftstop").toLocalTime().toString());
                        
                        values.put("roundInterval", String.valueOf(rs.getInt("roundinterval")));
                        
                        values.put("gracePeriod", String.valueOf(rs.getInt("graceperiod")));
                        
                        values.put("dockPenalty", String.valueOf(rs.getInt("dockpenalty")));
                        
                        values.put("lunchStart", rs.getTime("lunchstart").toLocalTime().toString());
                        
                        values.put("lunchStop", rs.getTime("lunchstop").toLocalTime().toString());
                        
                        values.put("lunchThreshold", String.valueOf(rs.getInt("lunchthreshold")));
                        
                        //Create the Shift object using the database values
                        shift = new Shift(values);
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
        
        return shift;
    }
    
    
    //Find the shift assigned to employee's badge

    /**
     * <p>Retrieves the default shift schedule assigned to a specific employee's badge.</p>
     *
     * @param badge the Badge object assigned to the employee
     * @return the assigned Shift object, or null if no record exists
     */
    public Shift find(Badge badge){

        Shift shift = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try{

            //Get the database connection
            Connection conn = daofactory.getConnection();

            if(conn.isValid(0)){

                //Prepare the query that finds the employee's shift ID
                ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);

                //Use the Badge ID as the query parameter
                ps.setString(1, badge.getId());

                //Execute the query
                boolean hasResults = ps.execute();

                if(hasResults){

                    rs = ps.getResultSet();

                    if(rs.next()){

                        //Get the shift ID assigned to this employee
                        int shiftid = rs.getInt("shiftID");
                        
                        shift = find(shiftid);
                    }
                }
            }

        } catch(SQLException e){
            
            //Convert the SQL error into DAOException
            throw new DAOException(e.getMessage());
            
        } finally{

            //Close the ResultSet
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

            //Close the PreparedStatement
            if (ps != null){
                try{
                    ps.close();
                } catch (SQLException e){
                    throw new DAOException(e.getMessage());
                }
                
            }
            
        }

        return shift;
    }
    //Find the employee's shift and apply schedule overrides
public Shift find(Badge badge, LocalDate date) {

    //Make sure the arguments are valid
    if (badge == null || date == null) {
        throw new IllegalArgumentException(
                "Badge and date cannot be null");
    }

    //Get the employee's default shift
    Shift shift = find(badge);

    //Return null if no shift was found
    if (shift == null) {
        return null;
    }

    //Find the Sunday at the beginning of the pay period
    LocalDate payPeriodStart = date.with(
            TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

    //Find the first day of the next pay period
    LocalDate nextPayPeriod = payPeriodStart.plusDays(7);

    try {

        //Get the database connection
        Connection conn = daofactory.getConnection();

        if (conn.isValid(0)) {

            //Prepare the override query
            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_FIND_OVERRIDES)) {

                //Find overrides for this employee or everyone
                ps.setString(1, badge.getId());

                //Set the ending boundary for the search
                ps.setTimestamp(2, Timestamp.valueOf(
                        nextPayPeriod.atStartOfDay()));

                //Set the starting boundary for the search
                ps.setTimestamp(3, Timestamp.valueOf(
                        payPeriodStart.atStartOfDay()));

                //Execute the query
                try (ResultSet rs = ps.executeQuery()) {

                    //Go through the overrides in priority order
                    while (rs.next()) {

                        //Get the day of the week
                        int dayNumber = rs.getInt("scheduleday");

                        DayOfWeek day = DayOfWeek.of(dayNumber);

                        //Find this weekday's date in the pay period
                        LocalDate workDate = payPeriodStart.plusDays(
                                dayNumber % 7);

                        //Get the override's start and end dates
                        Timestamp start =
                                rs.getTimestamp("overridestart");

                        Timestamp end =
                                rs.getTimestamp("overrideend");

                        //Check whether the override applies
                        //to this specific workday
                        if (workDate.isBefore(
                                start.toLocalDateTime().toLocalDate())) {
                            continue;
                        }

                        if (end != null && workDate.isAfter(
                                end.toLocalDateTime().toLocalDate())) {
                            continue;
                        }

                        //Create the replacement daily schedule
                        DailySchedule schedule =
                                createDailySchedule(rs);

                        //Replace the original schedule for this day
                        shift.setDailySchedule(day, schedule);
                    }
                }
            }
        }

    } catch (SQLException e) {

        //Convert the SQL error into DAOException
        throw new DAOException(e.getMessage());
    }

    //Return the shift with its updated daily schedules
    return shift;
}
    //Create a DailySchedule using values from the database
private DailySchedule createDailySchedule(ResultSet rs)
        throws SQLException {

    //Create a Map to store the schedule values
    Map<String, String> values = new HashMap<>();

    //Get the shift start and stop times
    values.put("shiftStart",
            rs.getTime("shiftstart").toLocalTime().toString());

    values.put("shiftStop",
            rs.getTime("shiftstop").toLocalTime().toString());

    //Get the rounding and penalty rules
    values.put("roundInterval",
            String.valueOf(rs.getInt("roundinterval")));

    values.put("gracePeriod",
            String.valueOf(rs.getInt("graceperiod")));

    values.put("dockPenalty",
            String.valueOf(rs.getInt("dockpenalty")));

    //Get the lunch start and stop times
    Time lunchStart = rs.getTime("lunchstart");
    Time lunchStop = rs.getTime("lunchstop");

    values.put("lunchStart",
            lunchStart == null ? "00:00"
                    : lunchStart.toLocalTime().toString());

    values.put("lunchStop",
            lunchStop == null ? "00:00"
                    : lunchStop.toLocalTime().toString());

    //Get the lunch threshold
    values.put("lunchThreshold",
            String.valueOf(rs.getInt("lunchthreshold")));

    //Create and return the schedule
    return new DailySchedule(values);
}
    
}

