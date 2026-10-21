
package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>Represents an employee security or identification badge.</p>
 *
 * @author 
 */
public class Badge {

    private final String id, description;

    /**
     * <p>Constructs a new Badge instance.</p>
     *
     * @param id          the unique alphanumeric identifier for the badge
     * @param description the physical description or color associated with the badge
     */ 
    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }

    /**
     * <p>Retrieves the badge identifier.</p>
     *
     * @return the badge ID
     */
    public String getId() {
        return id;
    }

    /**
     * <p>Retrieves the badge description.</p>
     *
     * @return the badge description
     */
    public String getDescription() {
        return description;
    }

    /**
     * <p>Returns a formatted string representation of the badge.</p>
     *
     * @return a string containing the badge ID and its description
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');

        return s.toString();

    }

}
