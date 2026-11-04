
package edu.jsu.mcis.cs310.tas_fa26;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOUtility;

//Create the class for Department

/**
 * <p>Represents a specific department within the organization.</p>
 *
 * @author Rodney Hicks
 */
public class Department {
    
    //Making the varibles
    private int id;
    private String description;
    private int terminalid;
    
    //Making the varibles public and not priavte

    /**
     * <p>Constructs a new Department instance.</p>
     *
     * @param id          the unique identifier for the department
     * @param description the name or description of the department
     * @param terminalid  the identifier of the primary punch terminal for this department
     */
    public Department(int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
        
    }

    // Getter for ID

    /**
     * <p>Retrieves the department identifier.</p>
     *
     * @return the department ID
     */
    public int getId(){
        return id;
    }

    //Getter for Description

    /**
     * <p>Retrieves the department name or description.</p>
     *
     * @return the department description
     */
    public String getDescription(){
        return description;
    }

    //Getter for TerminlID

    /**
     * <p>Retrieves the terminal identifier associated with the department.</p>
     *
     * @return the terminal ID
     */
    public int getTerminlid(){
        return terminalid;
    }

    //To override of the Stringbuilder to form the ID, Description, TerminID

    /**
     * <p>Returns a formatted string representation of the department.</p>
     *
     * @return a string containing the department ID, description, and terminal ID
     */
 @Override
    public String toString() {

        StringBuilder s = new StringBuilder();
        
        s.append('#').append(id).append(' ');
        
        s.append('(').append(description).append(')');
        
        s.append(", Terminal ID: ").append(terminalid);

        return s.toString();
        
    }
        //Convert the Department into JSON using DAOUtility
    public String toJson() {

        return DAOUtility.departmentToJSON(this);

    }
}
