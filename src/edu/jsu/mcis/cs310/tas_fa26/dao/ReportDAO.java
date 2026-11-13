
package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;
import com.github.cliftonlabs.json_simple.*;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;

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
    public String getEmployeeSummary(Integer departmentID){
        String query =
                "SELECT e.firstname, "+
                "e.middlename, "+
                "e.lastname, "+
                "b.id AS badgeid, "+
                "e.active AS startdate, " +
                "d.description AS department, "+
                "s.description AS shift, "+
                "et.description AS type " +
                "FROM employee e " +
               "INNER JOIN badge b ON e.badgeid = b.id " +
               "INNER JOIN department d ON e.departmentid = d.id " +
               "INNER JOIN shift s ON e.shiftid = s.id " +
               "INNER JOIN employeetype et ON e.employeetypeid = et.id ";
        
        if(departmentID != null){
            query += "WHERE e.departmentid = ? ";
        }
            query += "ORDER BY d.description, " +
             "e.firstname, " +
             "e.lastname, " +
             "e.middlename";
        
        JsonArray employees = new JsonArray();
        
          //Get the database connection
        Connection conn = daoFactory.getConnection();

        try (PreparedStatement ps =
                conn.prepareStatement(query)) {

            //Set the department filter if needed
            if (departmentID != null) {

                ps.setInt(1, departmentID);

            }

            //Execute the SQL query
            try (ResultSet rs = ps.executeQuery()) {

                //Go through each employee
                while (rs.next()) {

                    //Create an employee JSON object
                    JsonObject employeeJSON = new JsonObject();

                    //Get the employee's name
                    employeeJSON.put("firstname",
                            rs.getString("firstname"));

                    employeeJSON.put("middlename",
                            rs.getString("middlename"));

                    employeeJSON.put("lastname",
                            rs.getString("lastname"));

                    //Get the badge ID
                    employeeJSON.put("badgeid",
                            rs.getString("badgeid"));

                    //Format the employee's starting date
                    java.sql.Date activeDate =
                            rs.getDate("startdate");

                    String formattedDate =
                            activeDate.toLocalDate().format(
                                    java.time.format.DateTimeFormatter
                                            .ofPattern("MM/dd/yyyy"));

                    employeeJSON.put("active", formattedDate);

                    //Get the descriptions
                    employeeJSON.put("department",
                            rs.getString("department"));

                    employeeJSON.put("employeetype",
                            rs.getString("type"));

                    employeeJSON.put("shift",
                            rs.getString("shift"));

                    //Add this employee to the report
                    employees.add(employeeJSON);

                }
            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        }
        
        return Jsoner.serialize(employees);
        
    }
    
    public String getHoursSummary(LocalDate date, Integer departmentID, EmployeeType employeeType){
         //Create the JSON array for the report
        JsonArray employees = new JsonArray();

        //Find the Sunday of the pay period
        LocalDate begin = date.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        //Find the Saturday of the pay period
        LocalDate end = begin.plusDays(6);

        //Get employee information from the database
        String query =
                "SELECT e.id, " +
                "e.firstname, " + 
                "e.middlename, " +
                "e.lastname, " +
                "d.description AS department, " +
                "et.description AS type, " +
                "s.description AS shift " +
                "FROM employee e " +
                "INNER JOIN department d ON e.departmentid = d.id " +
                "INNER JOIN employeetype et ON e.employeetypeid = et.id " +
                "INNER JOIN shift s ON e.shiftid = s.id " +
                "WHERE 1 = 1 ";

        //Filter by department if one was selected
        if (departmentID != null) {

            query += "AND e.departmentid = ? ";

        }

        //Sort employees by last name, first name, middle name
        query += "ORDER BY e.lastname, e.firstname, e.middlename";

        //Connect to the database
        try (Connection conn = daoFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            //Set the selected department
            if (departmentID != null) {

                ps.setInt(1, departmentID);

            }

            //Execute the SQL query
            try (ResultSet rs = ps.executeQuery()) {

                //Go through every employee
                while (rs.next()) {

                    //Get the employee ID
                    int employeeID = rs.getInt("id");

                    //Get the employee object
                    Employee employee =
                            daoFactory.getEmployeeDAO().find(employeeID);

                    //Get their employee type description
                    String typeDescription = rs.getString("type");

                    //Check the employee type filter
                    if (employeeType != null) {

                        String requestedType;

                        if (employeeType == EmployeeType.FULL_TIME) {

                            requestedType = "Full-Time Employee";

                        } else {

                            requestedType = "Temporary Employee";

                        }

                        //Skip employees of the wrong type
                        if (!requestedType.equals(typeDescription)) {

                            continue;

                        }
                    }

                    //Get the employee's assigned shift
                   Shift shift = daoFactory.getShiftDAO().find(
                    employee.getBadge(), date);

                    //Get punches for the selected pay period
                    ArrayList<Punch> punchlist =
                            daoFactory.getPunchDAO().list(
                                    employee.getBadge(), begin, end);

                    //Adjust each punch using the shift rules
                    for (Punch punch : punchlist) {

                        punch.adjust(shift);

                    }

                    //Calculate the total worked minutes
                    int totalMinutes =
                            DAOUtility.calculateTotalMinutes(
                                    punchlist, shift);

                    //Do not allow negative worked time
                    totalMinutes = Math.max(0, totalMinutes);

                    //40 hours = 2400 minutes
                    int regularLimit = 40 * 60;

                    //Calculate regular minutes
                    int regularMinutes =
                            Math.min(totalMinutes, regularLimit);

                    //Calculate overtime minutes
                    int overtimeMinutes =
                            Math.max(0, totalMinutes - regularLimit);

                    //Only include employees with regular hours
                    if (regularMinutes <= 0) {

                        continue;

                    }

                    //Convert regular minutes to hours
                    BigDecimal regularHours =
                            BigDecimal.valueOf(regularMinutes)
                                    .divide(BigDecimal.valueOf(60),
                                            2, RoundingMode.HALF_UP);

                    //Convert overtime minutes to hours
                    BigDecimal overtimeHours =
                            BigDecimal.valueOf(overtimeMinutes)
                                    .divide(BigDecimal.valueOf(60),
                                            2, RoundingMode.HALF_UP);

                    //Create the employee's JSON object
                    JsonObject employeeJSON = new JsonObject();

                    employeeJSON.put("employeetype",
                            rs.getString("type"));
                    
                    employeeJSON.put("overtime", 
                            overtimeHours.toPlainString());
                    
                    //Add employee information
                    employeeJSON.put("name",
                            employee.getBadge().getDescription());

                    employeeJSON.put("middlename",
                            rs.getString("middlename"));

                    employeeJSON.put("lastname",
                            rs.getString("lastname"));

                    employeeJSON.put("department",
                            rs.getString("department"));

                    employeeJSON.put("shift",
                            rs.getString("shift"));

                    //Add regular and overtime hours
                    employeeJSON.put("regular", 
                            regularHours.toPlainString());

                    

                    //Add the employee to the JSON array
                    employees.add(employeeJSON);

                } //End while loop

            } //End ResultSet

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        }
            //Check the pay period
       System.err.println("PAY PERIOD: " + begin + " to " + end);

       //Check how many employees were found
       System.err.println("EMPLOYEES FOUND: " + employees.size());

       //Print the first three employees
       for (int i = 0; i < Math.min(3, employees.size()); i++) {

           System.err.println("ACTUAL EMPLOYEE " + i + ":");

           System.err.println(
                   Jsoner.prettyPrint(
                           Jsoner.serialize(employees.get(i))));
    }

        //Return the completed Hours Summary Report
        return Jsoner.serialize(employees);
    }
    
}

