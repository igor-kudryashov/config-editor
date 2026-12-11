package com.github.ik.notes.export;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.github.ik.notes.export.gui.ConfigEditorForm;
import com.github.ik.notes.export.gui.dialogs.ErrorDialog;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConfigEditor {

    private static final Logger LOGGER = ExportLogManager.getLogger(ConfigEditor.class);

    /**
     * The main entry point of the application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        // Initialize logging before anything else
        ExportLogManager.init();
        LOGGER.info("Starting Config Editor application");

        String osName = System.getProperty("os.name").toLowerCase();
        LOGGER.info("Operating system: " + osName);
        LOGGER.info("Java version: " + System.getProperty("java.version"));

        // Setup for macOS.
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("com.apple.mrj.application.apple.menu.about.name", "Config Editor");

        // Setting font.
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        UIManager.put("defaultFont", new javax.swing.plaf.FontUIResource(FlatInterFont.FAMILY, java.awt.Font.PLAIN, 13));
        Font base = UIManager.getFont("defaultFont");
        UIManager.put("TableHeader.font", base.deriveFont(Font.BOLD));

        // Setting LAF.
        FlatLightLaf.setup();

        // Determine the theme based on the operating system.
        boolean isDarkTheme = osName.contains("mac") ? isMacDarkTheme() : isWindowsDarkTheme();
        LOGGER.info("Theme: " + (isDarkTheme ? "dark" : "light"));

        // Set the FlatLaf theme
        try {
            if (osName.contains("mac")) {
                UIManager.setLookAndFeel(isDarkTheme ? new FlatMacDarkLaf() : new FlatMacLightLaf());
            } else {
                UIManager.setLookAndFeel(isDarkTheme ? new FlatDarkLaf() : new FlatLightLaf());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Critical error while setting the theme", e);
            ErrorDialog.showExceptionDialog(null, "Critical error", e);
        }

        // Starting the application.
        SwingUtilities.invokeLater(() -> {
            try {
                String configFile = args.length > 0 ? args[0] : null;
                if (configFile != null) {
                    LOGGER.info("Configuration file specified: " + configFile);
                    File file = new File(configFile);
                    if (!file.exists()) {
                        LOGGER.warning("The specified configuration file does not exist: " + configFile);
                        JOptionPane.showMessageDialog(null,
                                "The specified configuration file does not exist.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                }

                ConfigEditorForm frame = new ConfigEditorForm(configFile);
                FlatSVGIcon appIcon = new FlatSVGIcon("icons/changes.svg");
                frame.setIconImage(appIcon.getImage());
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                LOGGER.info("Main window displayed");

                // For macOS: registering quit handler for Cmd+Q.
                if (osName.contains("mac")) {
                    registerMacOSQuitHandler(frame);
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error while starting the main window", e);
                ErrorDialog.showExceptionDialog(null, "Startup error", e);
            }
        });
    }

    /**
     * Registers a quit handler for macOS.
     * <p>
     * The handler responds to the system quit request via {@code QuitResponse}:
     * {@code performQuit()} approves termination, {@code cancelQuit()} keeps the
     * application running (e.g. when the user cancels the save dialog).
     * </p>
     *
     * @param frame the main application frame
     */
    private static void registerMacOSQuitHandler(ConfigEditorForm frame) {
        try {
            Class<?> applicationClass = Class.forName("com.apple.eawt.Application");
            Object application = applicationClass.getMethod("getApplication").invoke(null);

            Class<?> quitHandlerInterface = Class.forName("com.apple.eawt.QuitHandler");

            Object quitHandler = Proxy.newProxyInstance(
                    quitHandlerInterface.getClassLoader(),
                    new Class[]{quitHandlerInterface},
                    (proxy, method, args) -> {
                        if (method.getName().equals("handleQuitRequestWith")) {
                            LOGGER.info("Received application quit request (Cmd+Q)");
                            final Object quitResponse = args[1];

                            SwingUtilities.invokeLater(() -> {
                                try {
                                    if (frame.requestClose()) {
                                        LOGGER.info("Quit approved");
                                        frame.dispose();
                                        quitResponse.getClass()
                                                .getMethod("performQuit")
                                                .invoke(quitResponse);
                                    } else {
                                        LOGGER.info("Quit cancelled by user");
                                        quitResponse.getClass()
                                                .getMethod("cancelQuit")
                                                .invoke(quitResponse);
                                    }
                                } catch (Exception e) {
                                    LOGGER.log(Level.WARNING, "Failed to handle quit response", e);
                                    try {
                                        quitResponse.getClass()
                                                .getMethod("cancelQuit")
                                                .invoke(quitResponse);
                                    } catch (Exception e2) {
                                        LOGGER.log(Level.WARNING, "Failed to cancel quit", e2);
                                    }
                                }
                            });
                            return null;
                        }
                        // Avoid recursion for Object methods (toString/hashCode/equals)
                        if (method.getDeclaringClass() == Object.class) {
                            return method.invoke(frame, args);
                        }
                        return null;
                    }
            );
            java.lang.reflect.Method setQuitHandlerMethod =
                    applicationClass.getMethod("setQuitHandler", quitHandlerInterface);
            setQuitHandlerMethod.invoke(application, quitHandler);
            LOGGER.info("Registered macOS quit handler");

        } catch (ClassNotFoundException e) {
            LOGGER.fine("MacOS Application API not available, using default quit handler");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not register MacOS quit handler", e);
        }
    }


    /**
     * Detects whether Windows is using a dark theme by querying the registry.
     *
     * @return {@code true} if dark theme is enabled, {@code false} otherwise
     */
    private static boolean isWindowsDarkTheme() {
        try {
            Process process = Runtime.getRuntime().exec(
                    "reg query \"HKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize\" /v AppsUseLightTheme"
            );
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("AppsUseLightTheme")) {
                        return line.contains("0x0");
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Failed to detect Windows theme", e);
        }
        return false;
    }

    /**
     * Detects whether macOS is using a dark theme via the {@code defaults} utility.
     *
     * @return {@code true} if dark theme is enabled, {@code false} otherwise
     */
    private static boolean isMacDarkTheme() {
        try {
            Process process = Runtime.getRuntime().exec("defaults read -g AppleInterfaceStyle");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String response = reader.readLine();
                if (response != null && response.trim().equalsIgnoreCase("Dark")) {
                    return true;
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Failed to detect macOS theme", e);
            return false;
        }
        return false;
    }
}