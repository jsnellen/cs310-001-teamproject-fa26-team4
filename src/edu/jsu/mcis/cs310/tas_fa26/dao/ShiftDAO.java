package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>Data access object responsible for querying shift schedule definitions 
 * from the database.</p>
 *
 * @author Rylee Moore, Chandler Long
 */
public class ShiftDAO {
    
    //Find a shift using the numeric ID
    private static final String QUERY_FIND = "SELECT shift.id, shift.description, ds.shiftstart, ds.shiftstop, ds.roundinterval, " + 
            "ds.graceperiod, ds.dockpenalty, ds.lunchstart, ds.lunchstop, ds.lunchthreshold FROM shift JOIN dailyschedule ds ON " +
            "shift.dailyscheduleid = ds.id WHERE shift.id = ?";
    
    //Find an employee's shift ID using their badge ID
    private static final String QUERY_FIND_BY_BADGE = "SELECT shiftID FROM employee WHERE badgeID = ?";
    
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
    
}

