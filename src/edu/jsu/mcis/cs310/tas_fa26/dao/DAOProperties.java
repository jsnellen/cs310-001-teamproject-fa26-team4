
package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.io.*;
import java.util.Properties;

/**
 * <p>Utility class responsible for loading and retrieving database configuration 
 * settings from the properties file.</p>
 *
 * @author 
 */
public class DAOProperties {

    private static final String PROPERTIES_FILE = "dao.properties";
    private static final Properties PROPERTIES = new Properties();

    private final String prefix;

    static {

        try {

            InputStream file = DAOProperties.class.getResourceAsStream(PROPERTIES_FILE);
            PROPERTIES.load(file);

        } catch (IOException e) {
            throw new DAOException(e.getMessage());
        }

    }

    /**
     * <p>Constructs a new DAOProperties instance.</p>
     *
     * @param prefix the property prefix indicating which database configuration to target
     */
    public DAOProperties(String prefix) {

        this.prefix = prefix;

    }

    /**
     * <p>Retrieves the value of a specific property from the configuration file.</p>
     *
     * @param key the suffix of the property name to retrieve
     * @return the associated property value as a string, or null if not found
     */
    public String getProperty(String key) {

        String fullKey = prefix + "." + key;
        String property = PROPERTIES.getProperty(fullKey);

        if (property == null || property.trim().length() == 0) {
            property = null;
        }

        return property;

    }

}
