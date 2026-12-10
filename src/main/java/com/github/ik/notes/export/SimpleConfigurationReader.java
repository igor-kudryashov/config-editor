package com.github.ik.notes.export;

import com.github.ik.notes.export.models.Configuration;
import com.github.ik.notes.export.models.Field;
import com.github.ik.notes.export.models.Key;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamSource;
import java.io.File;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ConfigurationReader is responsible for reading the configuration from a file or a string.
 * It provides methods for getting various configuration parameters such as server name, database file name,
 * output file name, view name, search expression, and fields to export.
 *
 * @author Igor Kudryashov
 */
public class SimpleConfigurationReader {

    private static final Logger LOGGER = ExportLogManager.getLogger(ConfigEditor.class);
    private Configuration config;


    /**
     * Constructs a new ConfigurationReader for the specified session and file.
     *
     * @param file The file to read the configuration from
     */
    public SimpleConfigurationReader(File file) {
        if (file != null && file.exists()) {
            try {
                JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                config = (Configuration) unmarshaller.unmarshal(file);
            } catch (JAXBException e) {
                LOGGER.log(Level.SEVERE, "Error reading configuration file", e);
            }
        }
    }

    /**
     * Constructs a new ConfigurationReader for the specified session and string.
     *
     * @param source The string to read the configuration from
     */
    public SimpleConfigurationReader(String source) {
        if (source != null && !source.isEmpty()) {
            try {
                JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                config = (Configuration) unmarshaller.unmarshal(new StreamSource(new StringReader(source)));
            } catch (JAXBException e) {
                LOGGER.log(Level.SEVERE, "Error reading configuration from string", e);
            }
        }
    }

    /**
     * Gets the server name from the configuration.
     *
     * @return The server name
     */
    public String getServer() {
        return config.getServer();
    }

    /**
     * Gets the database file name from the configuration.
     *
     * @return The database file name
     */
    public String getFilename() {
        return config.getFilename();
    }

    /**
     * Gets the output file name from the configuration.
     *
     * @return The output file name
     */
    public String getOutput() {
        return config.getOutput();
    }

    /**
     * Gets the view name from the configuration.
     *
     * @return The view name
     */
    public String getView() {
        return config.getView();
    }

    /**
     * Gets the key from the configuration.
     *
     * @return The key as a Vector
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public Vector getKey() {
        Vector v = new Vector();
        List<Key> keyList = config.getKeys();
        if (keyList != null && !keyList.isEmpty()) {
            Collections.sort(keyList);
            for (Key key : keyList) {
                v.add(key.getValue());
            }
        }
        return v;
    }

    /**
     * Gets the search expression from the configuration.
     *
     * @return The search expression
     */
    public String getSearch() {
        return config.getSearch();
    }

    /**
     * Gets the fields to export from the configuration.
     *
     * @return The list of fields to export
     */
    public List<Field> getFields() {
        List<Field> fields = config.getFields();
        Collections.sort(fields);
        return fields;
    }

}
