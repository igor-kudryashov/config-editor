
package com.github.ik.notes.export;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

/**
 * Utility class for configuring application logging.
 * <p>
 * Loads settings from the {@code logging.properties} file and configures
 * a Rolling File Appender based on {@link java.util.logging.FileHandler}.
 * </p>
 */
public final class ExportLogManager {

    private static final String LOGGING_PROPERTIES = "logging.properties";
    private static final String LOGS_DIR = "logs";
    private static final String DEFAULT_LOGGING_PROPERTIES =
            "# Connecting handlers: console and file\n" +
                    "handlers=java.util.logging.ConsoleHandler, java.util.logging.FileHandler\n\n" +
                    "# Default general logging level\n" +
                    ".level=INFO\n\n" +
                    "# Console settings\n" +
                    "java.util.logging.ConsoleHandler.level=INFO\n" +
                    "java.util.logging.ConsoleHandler.formatter=java.util.logging.SimpleFormatter\n\n" +
                    "# Settings for a file with rotation\n" +
                    "java.util.logging.FileHandler.level=INFO\n" +
                    "# %h — home directory, %g — file number during rotation (0, 1, 2...), %u — unique number\n" +
                    "java.util.logging.FileHandler.pattern=logs/config-editor-%g.log\n" +
                    "# Maximum size of a single file in bytes (here 5 MB)\n" +
                    "java.util.logging.FileHandler.limit=5242880\n" +
                    "# Number of files during rotation\n" +
                    "java.util.logging.FileHandler.count=5\n" +
                    "# Append to an existing file (true) or overwrite (false)\n" +
                    "java.util.logging.FileHandler.append=true\n" +
                    "java.util.logging.FileHandler.formatter=java.util.logging.SimpleFormatter\n\n" +
                    "# Format of a single log line (date, level, message, exception)\n" +
                    "java.util.logging.SimpleFormatter.format=%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS [%4$s] %3$s - %5$s%6$s%n";

    private ExportLogManager() {
        // Utility class
    }

    /**
     * Initializes logging. Must be called once at application startup.
     */
    public static void init() {
        // Create the logs directory if it does not exist
        File logsDir = new File(LOGS_DIR);
        if (!logsDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            logsDir.mkdirs();
        }

        // Load the configuration
        File configFile = new File(LOGGING_PROPERTIES);
        if (!configFile.exists()) {
            System.out.println(LOGGING_PROPERTIES + " not found, using default settings");
            saveDefaultProperties(configFile);
        }

        try (InputStream is = Files.newInputStream(configFile.toPath())) {
            java.util.logging.LogManager.getLogManager().readConfiguration(is);
        } catch (IOException e) {
            System.err.println("Failed to load " + LOGGING_PROPERTIES
                    + ", falling back to default settings: " + e.getMessage());
            try (InputStream is = new ByteArrayInputStream(DEFAULT_LOGGING_PROPERTIES.getBytes(StandardCharsets.UTF_8))) {
                LogManager.getLogManager().readConfiguration(is);
            } catch (IOException ex) {
                throw new ExceptionInInitializerError(ex);
            }
        }


        // Install an uncaught exception handler so that all uncaught
        // exceptions are written to the log
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Logger.getLogger("UncaughtException")
                    .log(Level.SEVERE,
                            "Uncaught exception in thread " + thread.getName(),
                            throwable);
        });
    }


    /**
     * Returns a logger for the specified class.
     *
     * @param clazz the class for which the logger is requested
     * @return a {@link Logger} instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return Logger.getLogger(clazz.getName());
    }

    /**
     * Saves the default logging properties to the specified file.
     *
     * @param configFile the file to save the default properties to
     */
    private static void saveDefaultProperties(File configFile) {
        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            fos.write(DEFAULT_LOGGING_PROPERTIES.getBytes());
            System.out.println("Default " + LOGGING_PROPERTIES + " saved to " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save " + LOGGING_PROPERTIES + ": " + e.getMessage());
        }
    }
}
