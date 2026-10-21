
package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;


/**
 * <p>The primary execution and testing class for the Time and Attendance System.</p>
 *
 * @author 
 */
public class Main {

    /**
     * <p>The main entry point for testing database connectivity and data access objects.</p>
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        
        // Test Database Connectivity.  First, get DAO objects ...

        DAOFactory daoFactory = new DAOFactory("tas.jdbc");
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        
        // ... then, attempt to find a badge ...

        Badge b = badgeDAO.find("C4F37EFF");
        
        // Output should be: "Test Badge: #C4F37EFF (Welch, Travis C)"
        
        System.err.println("Test Badge: " + b.toString());

    }

}
