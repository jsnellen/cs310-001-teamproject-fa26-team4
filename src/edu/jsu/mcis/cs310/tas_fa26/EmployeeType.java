
package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>Defines the classification of an employee's employment status.</p>
 *
 * @author 
 */
public enum EmployeeType {

    /**
     * <p>Temporary or part-time employment designation.</p>
     */
    PART_TIME("Temporary / Part-Time"),

    /**
     * <p>Full-time employment designation.</p>
     */
    FULL_TIME("Full-Time");
    private final String description;

    /**
     * <p>Constructs an EmployeeType value with a formatted description.</p>
     *
     * @param description the human-readable description of the employment type
     */
    private EmployeeType(String d) {
        description = d;
    }

    /**
     * <p>Returns the human-readable string representation of the employee type.</p>
     *
     * @return the employee type description
     */
    @Override
    public String toString() {
        return description;
    }
    
}
