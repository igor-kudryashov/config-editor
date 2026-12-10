// dialogs/ErrorDialog.java
package com.github.ik.notes.export.gui.dialogs;


import com.github.ik.notes.export.ExportLogManager;

import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ErrorDialog {

    private static final Logger LOGGER = ExportLogManager.getLogger(ErrorDialog.class);

    /**
     * Displays an exception dialog and logs the exception.
     *
     * @param parent the parent component for the dialog
     * @param title  the dialog title
     * @param e      the exception to display and log
     */
    public static void showExceptionDialog(Component parent, String title, Throwable e) {
        LOGGER.log(Level.SEVERE, title, e);

        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();

        JTextArea textArea = new JTextArea(stackTrace);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(parent, scrollPane, title, JOptionPane.ERROR_MESSAGE);
    }
}