package edu.jsu.mcis.cs310.tas_fa26;

//Create the class for Department
public class Department {
    
    //Makeing the varibles
    private int id;
    private String description;
    private int terminalid;
    
    //Makeing the varibles public and not priavte
    public Department(int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
        
    }

    // Getter for ID
    public int getId(){
        return id;
    }

    //Getter for Description
    public String getDescription(){
        return description;
    }

    //Getter for TerminlID
    public int getTerminlid(){
        return terminalid;
    }

    //To override of the Stringbuilder to form the ID, Description, TerminID
 @Override
    public String toString() {

        StringBuilder s = new StringBuilder();
        
        s.append('#').append(id).append(' ');
        
        s.append('(').append(description).append(')');
        
        s.append(", Terminal ID: ").append(terminalid);

        return s.toString();
        
    }
    
}
