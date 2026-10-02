package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.sql.*;


public class PunchDAO {
    
    //Finds a punch using its database ID
    private static final String QUERY_FIND = "SELECT * FROM event WHERE id = ?";
    
    //Retrieves the description for an event type
    private static final String QUERY_EVENT_TYPE = "SELECT description FROM eventType WHERE id = ?";
    
    //Provides the database connection
    private final DAOFactory daofactory;
    
    //Creates a PunchDAO
    PunchDAO(DAOFactory daofactory){
        this.daofactory = daofactory;
    }
    
    //Finds an existing Punch using its database ID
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
    
}