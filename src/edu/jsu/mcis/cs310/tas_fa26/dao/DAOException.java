
package edu.jsu.mcis.cs310.tas_fa26.dao;

/**
 * <p>Custom runtime exception used to wrap SQL and database connectivity errors 
 * within the data access layer.</p>
 *
 * @author 
 */
public class DAOException extends RuntimeException {

    /**
     * <p>Constructs a new DAOException with the specified error message.</p>
     *
     * @param message the detailed error message explaining the failure
     */
    public DAOException(String message) {
        super(message);
    }

}
