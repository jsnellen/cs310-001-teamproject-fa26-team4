
package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;
import com.github.cliftonlabs.json_simple.*;

/**
 * <p>This will be used for all of the Employee reports</p>
 *
 * @author Rodney Hicks
 */
public class ReportDAO {
    
    
    private final DAOFactory daoFactory;
    
    ReportDAO(DAOFactory daoFactory){
        this.daoFactory = daoFactory;
}
    
    
    public String getBadgeSummary(Integer departmentID){
        //this is where the bage information will be gotten from
        JsonArray badges = new JsonArray();
        
        //Get the bad information
        String query = 
                "SELECT b.description AS name,"+
                "b.id AS badgeid,"+
                "d.description AS department, " +
                "e.employeetypeid " +
                "FROM employee e " +
                "INNER JOIN badge b ON e.badgeid = b.id " +
                "INNER JOIN department d ON e.departmentid = d.id " +
                "WHERE e.inactive IS NULL ";

        //Check whether a department was selected
    if (departmentID != null){

        query += "AND e.departmentid = ? ";

    }

    //Sort employee names alphabetically
    query += "ORDER BY b.description ASC";

        //Conectioning to the database
        Connection conn = daoFactory.getConnection();

        try(PreparedStatement ps = conn.prepareStatement(query)){

        //Check for the department 
        if (departmentID != null){

            ps.setInt(1, departmentID);
}
        try(ResultSet rs = ps.executeQuery()){

            while (rs.next()) {

    //Get the employee's name
    String name = rs.getString("name");

    //Get their badge ID
    String badgeID = rs.getString("badgeid");

    //Get their department
    String department = rs.getString("department");

    //Get their employee type ID
    int employeeTypeID = rs.getInt("employeetypeid");

    //Convert the employee type ID into a description
    String employeeType;

    if (employeeTypeID == 0) {

        employeeType = "Temporary Employee";

    } else {

        employeeType = "Full-Time Employee";

    }

    //Create a new JSON object for the employee
    JsonObject employeeJSON = new JsonObject();

    //Add the employee information
    employeeJSON.put("name", name);

    employeeJSON.put("badgeid", badgeID);

    employeeJSON.put("department", department);

    employeeJSON.put("type", employeeType);

    //Add the employee to the JSON array
    badges.add(employeeJSON);
            }

        }
} catch (SQLException e) {

    throw new DAOException(e.getMessage());

}
 return Jsoner.serialize(badges);

}
}
