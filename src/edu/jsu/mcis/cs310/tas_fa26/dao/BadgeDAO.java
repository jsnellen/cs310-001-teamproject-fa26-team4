
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

/**
 * <p>Data access object responsible for querying badge records from the database.</p>
 *
 * @author 
 */
public class BadgeDAO {

    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String QUERY_CREATE = "INSERT INTO badge (id, description) VALUES (?, ?)";
    private static final String QUERY_UPDATE = "UPDATE badge SET description = ? WHERE id = ?";
    private static final String QUERY_DELETE = "DELETE FROM badge WHERE id = ?";
            

    private final DAOFactory daoFactory;

    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * <p>Retrieves a badge record using its unique identifier.</p>
     *
     * @param id the unique alphanumeric identifier of the badge to query
     * @return the matching Badge object, or null if no record exists
     */
    public Badge find(String id) {

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

                    }

                }

            }

        } catch (SQLException e) {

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

        return badge;

    }
    /**
     * <p>Inserts a new badge record into the database.</p>
     *
     * @param badge the Badge object to create
     * @return true if exactly one row was inserted, false otherwise
     */
    public boolean create(Badge badge) {

        boolean result = false;
        PreparedStatement ps = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_CREATE);
                ps.setString(1, badge.getId());
                ps.setString(2, badge.getDescription());

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 1) {
                    result = true;
                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return result;

    }

    /**
     * <p>Updates an existing badge record's description in the database.</p>
     *
     * @param badge the Badge object containing updated information
     * @return true if exactly one row was updated, false otherwise
     */
    public boolean update(Badge badge) {

        boolean result = false;
        PreparedStatement ps = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_UPDATE);
                ps.setString(1, badge.getDescription());
                ps.setString(2, badge.getId());

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 1) {
                    result = true;
                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return result;

    }

    /**
     * <p>Deletes a badge record from the database using its unique identifier.</p>
     *
     * @param id the unique alphanumeric identifier of the badge to delete
     * @return true if exactly one row was deleted, false otherwise
     */
    public boolean delete(String id) {

        boolean result = false;
        PreparedStatement ps = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_DELETE);
                ps.setString(1, id);

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 1) {
                    result = true;
                }

            }

        } catch (SQLException e) {

            throw new DAOException(e.getMessage());

        } finally {

            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }

        }

        return result;

    }

}
