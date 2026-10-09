package edu.jsu.mcis.cs310.tas_fa26.dao;

//All of the imports I used
import edu.jsu.mcis.cs310.tas_fa26.Department;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

//This is creating the Department DAO Class
public class DepartmentDAO {
     private static final String QUERY_FIND = "SELECT * FROM department WHERE id = ?";
     
     private static final String QUERY_FIND_BY_DESCRIPTION = 
             "SELECT * FROM department WHERE description = ?";

    private final DAOFactory daoFactory;

    DepartmentDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    // Find by department ID
    public Department find(int id) {
        return runQuery(QUERY_FIND, String.valueOf(id), true);
    }

    // Find by dapartment
    public Department find(Department department) {
        return runQuery(QUERY_FIND_BY_DESCRIPTION, department.getDescription(), false);
    }
    //Tring to find and pull the dapartments into the code
    private Department runQuery(String query, String param, boolean numeric) {

        Department department = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(query);

                if (numeric) {
                    ps.setInt(1, Integer.parseInt(param));
                } else {
                    ps.setString(1, param);
                }

                rs = ps.executeQuery();

                if (rs.next()) {
                    int id = rs.getInt("id");
                    String description = rs.getString("description");
                    int terminalid = rs.getInt("terminalid");
                    department = new Department(id, description, terminalid);
                }

            }
            //This is to make sure that noting was kept that could harm the code
        }catch (SQLException e) {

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
        //Final step is to return the dapartment
        return department;
    }
}