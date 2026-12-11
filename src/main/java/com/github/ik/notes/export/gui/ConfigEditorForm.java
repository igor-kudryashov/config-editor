package com.github.ik.notes.export.gui;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.github.ik.notes.export.ConfigurationWriter;
import com.github.ik.notes.export.ExportLogManager;
import com.github.ik.notes.export.gui.dialogs.FieldEditDialog;
import com.github.ik.notes.export.gui.dialogs.KeyEditDialog;
import com.github.ik.notes.export.gui.tableModels.FieldTableModel;
import com.github.ik.notes.export.gui.tableModels.KeyTableModel;
import com.github.ik.notes.export.gui.utils.GridBagHelper;
import com.github.ik.notes.export.models.Configuration;
import com.github.ik.notes.export.models.Field;
import com.github.ik.notes.export.models.Key;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The main class for the configuration editor.
 */
public class ConfigEditorForm extends JFrame {

    private Configuration configuration;
    private KeyTableModel keyTableModel;
    private FieldTableModel fieldTableModel;

    private JTextField serverField;
    private JTextField databaseField;
    private JTextField viewField;
    private JTextField searchFormulaField;
    private JTextField outputFilenameField;
    private JTable keyTable;
    private JTable fieldTable;

    private JButton keyAddButton;
    private JButton keyDeleteButton;
    private JButton keyMoveUpButton;
    private JButton keyMoveDownButton;
    private JButton fieldAddButton;
    private JButton fieldDeleteButton;
    private JButton fieldMoveUpButton;
    private JButton fieldMoveDownButton;

    private JPanel keyPanel;

    private File currentFile;
    private boolean modified = false;

    private static final int BIG_SIZE_ICON = 24;
    private static final int SMALL_SIZE_ICON = 18;
    private static final String DEFAULT_FILE_BASE_NAME = "config";

    private static final Logger LOGGER = ExportLogManager.getLogger(ConfigEditorForm.class);

    /**
     * Constructs a new ConfigEditorFrame.
     *
     * @param filename the path to the configuration file to load at startup, or null to start empty
     */
    public ConfigEditorForm(String filename) {
        LOGGER.info("Creating ConfigEditor, file: " + filename);
        setTitle("Config Editor");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        configuration = new Configuration();
        if (filename != null) {
            currentFile = new File(filename);
            configuration = getConfigData(filename);
        }
        keyTableModel = new KeyTableModel(configuration.getKeys());
        fieldTableModel = new FieldTableModel(configuration.getFields());

        initMenuBar();
        initToolBar();
        initMainPanel();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                closeAction();
            }
        });

        loadConfigData();
    }


    /**
     * Reads and parses the configuration from the given XML file.
     *
     * @param filename the path to the configuration file
     * @return the parsed configuration, or an empty configuration if the file name is not specified
     * @throws RuntimeException if the file cannot be parsed as a valid configuration
     */
    private Configuration getConfigData(String filename) {
        LOGGER.info("Loading configuration from file: " + filename);
        Configuration data = new Configuration();
        if (filename == null || filename.isEmpty()) {
            LOGGER.warning("Configuration file name not specified.");
            return data;
        }
        File file = new File(filename);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(null, "File " + filename + "' not found.", "Error", JOptionPane.ERROR_MESSAGE);
            LOGGER.severe("File " + filename + "' not found.");
        }
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            data = (Configuration) unmarshaller.unmarshal(file);
            LOGGER.info("Configuration loaded successfully");
        } catch (JAXBException e) {
            String message = "Failed to parse XML configuration in '" + filename + ".";
            JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, message, e);
            throw new RuntimeException(e);
        }
        return data;
    }

    /**
     * Initializes the menu bar of the application.
     */
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem newItem = new JMenuItem("New");
        newItem.setIcon(new FlatSVGIcon("icons/open.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        newItem.addActionListener(e -> newAction());
        fileMenu.add(newItem);

        JMenuItem openItem = new JMenuItem("Open");
        openItem.setIcon(new FlatSVGIcon("icons/folder-open.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        openItem.addActionListener(e -> openAction());
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("Save");

        saveItem.setIcon(new FlatSVGIcon("icons/save.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask()));
        saveItem.addActionListener(e -> saveAction());
        fileMenu.add(saveItem);
        fileMenu.addSeparator();

        // Create the Close menu item for Windows and Linux
        if (!System.getProperty("os.name").toLowerCase().contains("mac")) {
            JMenuItem closeItem = new JMenuItem("Close");
            closeItem.setIcon(new FlatSVGIcon("icons/exit.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                closeItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, KeyEvent.ALT_DOWN_MASK));
            } else if (System.getProperty("os.name").toLowerCase().contains("linux")) {
                closeItem.setAccelerator(KeyStroke.getKeyStroke('Q', KeyEvent.CTRL_DOWN_MASK));
            } else {
                closeItem.setAccelerator(KeyStroke.getKeyStroke('W', KeyEvent.CTRL_DOWN_MASK));
            }

            closeItem.addActionListener(e -> closeAction());
            fileMenu.add(closeItem);
        }
        menuBar.add(fileMenu);

        // Run Menu
        JMenu runMenu = new JMenu("Run");
        runMenu.setMnemonic(KeyEvent.VK_R);

        JMenuItem runNowItem = new JMenuItem("Run now");
        runNowItem.setIcon(new FlatSVGIcon("icons/play.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
        runNowItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask() | KeyEvent.SHIFT_DOWN_MASK));
        runNowItem.addActionListener(e -> runNowAction());
        runMenu.add(runNowItem);

        menuBar.add(runMenu);

        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setIcon(new FlatSVGIcon("icons/about.svg", SMALL_SIZE_ICON, SMALL_SIZE_ICON));
        aboutItem.addActionListener(e -> showAboutDialog());

        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Initializes the toolbar of the application.
     */
    private void initToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setRollover(true);

        JButton newBtn = createToolbarButton(new FlatSVGIcon("icons/open.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "New (Ctrl+N)");
        newBtn.addActionListener(e -> newAction());
        toolBar.add(newBtn);

        JButton openBtn = createToolbarButton(new FlatSVGIcon("icons/folder-open.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Open (Ctrl+O)");
        openBtn.addActionListener(e -> openAction());
        toolBar.add(openBtn);

        JButton saveBtn = createToolbarButton(new FlatSVGIcon("icons/save.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Save (Ctrl+S)");
        saveBtn.addActionListener(e -> saveAction());
        toolBar.add(saveBtn);

        toolBar.addSeparator();

        String toolTipText = "Close (Ctrl + W)";
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            toolTipText = "Close (Alt + F4)";
        } else if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            toolTipText = "Close (Command + Q)";
        } else if (System.getProperty("os.name").toLowerCase().contains("linux")) {
            toolTipText = "Close (Ctrl + Q)";
        }

        JButton closeBtn = createToolbarButton(new FlatSVGIcon("icons/exit.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), toolTipText);
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            closeBtn.setMnemonic(KeyEvent.VK_F4);
        } else if (System.getProperty("os.name").toLowerCase().contains("linux")) {
            closeBtn.setMnemonic('Q');
        } else {
            closeBtn.setMnemonic('W');
        }

        closeBtn.addActionListener(e -> closeAction());
        toolBar.add(closeBtn);

        toolBar.addSeparator();

        JButton runBtn = createToolbarButton(new FlatSVGIcon("icons/play.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Run now (Ctrl+Shift+R)");

        runBtn.addActionListener(e -> runNowAction());
        toolBar.add(runBtn);

        add(toolBar, BorderLayout.NORTH);
    }

    /**
     * Initializes the main panel of the application.
     */
    private void initMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel configTab = createConfigTab();
        tabbedPane.addTab("Configuration", configTab);

        JPanel fieldsTab = createFieldsTab();
        tabbedPane.addTab("Fields", fieldsTab);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        getContentPane().add(mainPanel, BorderLayout.CENTER);
    }

    /**
     * Creates the configuration tab panel.
     *
     * @return the created panel
     */
    private JPanel createConfigTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagHelper helper = new GridBagHelper(panel);

        serverField = new JTextField();
        serverField.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateFieldsState));
        helper.addRow("Server:", serverField);

        databaseField = new JTextField();
        databaseField.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateFieldsState));
        helper.addRow("Database:", databaseField);

        viewField = new JTextField();
        viewField.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateFieldsState));
        helper.addRow("View:", viewField);

        searchFormulaField = new JTextField();
        searchFormulaField.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateFieldsState));
        helper.addRow("Search formula:", searchFormulaField);

        outputFilenameField = new JTextField();
        helper.addRow("Output filename:", outputFilenameField);

        keyPanel = createKeyPanel();
        helper.addFullWidth(keyPanel, 1.0);

        return panel;
    }

    /**
     * Creates the key panel.
     *
     * @return the created panel
     */
    private JPanel createKeyPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Keys"));

        keyTable = new JTable(keyTableModel);
        keyTable.setShowGrid(true);
        keyTable.setRowHeight(25);
        keyTable.getTableHeader().setReorderingAllowed(false);
        keyTable.getSelectionModel().addListSelectionListener(e -> updateFieldsState());

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        keyTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        keyTable.getColumnModel().getColumn(0).setPreferredWidth(75);

        JScrollPane scrollPane = new JScrollPane(keyTable);
        scrollPane.setPreferredSize(new Dimension(0, 150));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keyAddButton = createToolbarButton(new FlatSVGIcon("icons/plus-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Add key");
        keyDeleteButton = createToolbarButton(new FlatSVGIcon("icons/minus-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Delete key");
        keyMoveUpButton = createToolbarButton(new FlatSVGIcon("icons/arrow-up-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Move key up");
        keyMoveDownButton = createToolbarButton(new FlatSVGIcon("icons/arrow-down-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Move key down");

        keyAddButton.addActionListener(e -> addKeyAction());
        keyDeleteButton.addActionListener(e -> deleteKeyAction());
        keyMoveUpButton.addActionListener(e -> moveKeyUpAction());
        keyMoveDownButton.addActionListener(e -> moveKeyDownAction());

        buttonPanel.add(keyAddButton);
        buttonPanel.add(keyDeleteButton);
        buttonPanel.add(keyMoveUpButton);
        buttonPanel.add(keyMoveDownButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the fields tab panel.
     *
     * @return the created panel
     */
    private JPanel createFieldsTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagHelper helper = new GridBagHelper(panel);

        JPanel fieldPanel = new JPanel(new BorderLayout(5, 5));
        fieldPanel.setBorder(BorderFactory.createTitledBorder("Fields"));

        fieldTable = new JTable(fieldTableModel);
        fieldTable.setShowGrid(true);
        fieldTable.setRowHeight(25);
        fieldTable.getTableHeader().setReorderingAllowed(false);
        fieldTable.getSelectionModel().addListSelectionListener(e -> updateFieldsState());

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        fieldTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        fieldTable.getColumnModel().getColumn(0).setPreferredWidth(75);

        JScrollPane scrollPane = new JScrollPane(fieldTable);
        fieldPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fieldAddButton = createToolbarButton(new FlatSVGIcon("icons/plus-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Add field");
        fieldDeleteButton = createToolbarButton(new FlatSVGIcon("icons/minus-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Delete field");
        fieldMoveUpButton = createToolbarButton(new FlatSVGIcon("icons/arrow-up-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Move field up");
        fieldMoveDownButton = createToolbarButton(new FlatSVGIcon("icons/arrow-down-circle.svg", BIG_SIZE_ICON, BIG_SIZE_ICON), "Move field down");

        fieldAddButton.addActionListener(e -> addFieldAction());
        fieldDeleteButton.addActionListener(e -> deleteFieldAction());
        fieldMoveUpButton.addActionListener(e -> moveFieldUpAction());
        fieldMoveDownButton.addActionListener(e -> moveFieldDownAction());

        buttonPanel.add(fieldAddButton);
        buttonPanel.add(fieldDeleteButton);
        buttonPanel.add(fieldMoveUpButton);
        buttonPanel.add(fieldMoveDownButton);

        fieldPanel.add(buttonPanel, BorderLayout.SOUTH);

        helper.addFullWidth(fieldPanel, 1.0);

        return panel;
    }

    /**
     * Creates a toolbar button with the specified icon and tooltip.
     *
     * @param icon    the icon to be displayed on the button
     * @param tooltip the tooltip text for the button
     * @return the created button
     */
    private JButton createToolbarButton(Icon icon, String tooltip) {
        JButton button = new JButton(icon);
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Enables or disables the components of the panel based on the current state of the fields.
     */
    private void updateFieldsState() {
        boolean serverDbFilled = !serverField.getText().trim().isEmpty() &&
                !databaseField.getText().trim().isEmpty();

        String view = viewField.getText().trim();
        boolean viewFilled = !view.isEmpty();

        String searchFormula = searchFormulaField.getText().trim();
        boolean searchFilled = !searchFormula.isEmpty();

        boolean editable = serverDbFilled;
        boolean viewEnabled = editable && !searchFilled;
        boolean searchEnabled = editable && !viewFilled;
        boolean keysEnabled = editable && viewFilled && !searchFilled;
        boolean viewRequiredForKeys = viewFilled && !searchFilled;

        viewField.setEditable(viewEnabled);
        searchFormulaField.setEnabled(searchEnabled);

        keyTable.setEnabled(keysEnabled && viewRequiredForKeys);
        int keySelectedRow = keyTable.getSelectedRow();
        keyAddButton.setEnabled(keysEnabled && viewRequiredForKeys);
        keyDeleteButton.setEnabled(keysEnabled && viewRequiredForKeys && keySelectedRow >= 0);
        keyMoveUpButton.setEnabled(keysEnabled && viewRequiredForKeys && keySelectedRow > 0);
        keyMoveDownButton.setEnabled(keysEnabled && viewRequiredForKeys &&
                keySelectedRow >= 0 &&
                keySelectedRow < keyTable.getRowCount() - 1);

        if (!viewFilled || searchFilled) {
            keyPanel.setBorder(BorderFactory.createTitledBorder("Keys"));
        } else {
            keyPanel.setBorder(BorderFactory.createTitledBorder("Keys*"));
        }

        int fieldSelectedRow = fieldTable.getSelectedRow();
        fieldTable.setEnabled(editable);
        fieldAddButton.setEnabled(editable);
        fieldDeleteButton.setEnabled(editable && fieldSelectedRow >= 0);
        fieldMoveUpButton.setEnabled(editable && fieldSelectedRow > 0);
        fieldMoveDownButton.setEnabled(editable &&
                fieldSelectedRow >= 0 &&
                fieldSelectedRow < fieldTable.getRowCount() - 1);
    }

    // Actions

    /**
     * Opens a file and loads its content into the editor.
     */
    private void openAction() {
        if (!checkSaveBeforeClose()) return;
        LOGGER.info("Opening configuration file");

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Config files", "xml"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            LOGGER.info("Selected file: " + selectedFile.getAbsolutePath());
            try {
                JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                configuration = (Configuration) unmarshaller.unmarshal(selectedFile);
                currentFile = selectedFile;
                loadConfigData();
                modified = false;
                setTitle("Config Editor - " + currentFile.getName());
                LOGGER.info("File loaded successfully: " + currentFile.getName());
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to load file: " + selectedFile, e);
                JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            LOGGER.fine("File open cancelled by the user");
        }
    }


    /**
     * Saves the current content of the editor to a file. If the configuration has never been
     * saved to disk, the user is asked for a file name first.
     *
     * @return true if the configuration was saved, false if saving was cancelled or failed
     */
    private boolean saveAction() {
        if (currentFile == null || !currentFile.exists()) {
            LOGGER.info("Configuration has no file on disk, asking for a file name");
            return saveAsAction();
        }
        return writeConfigTo(currentFile);
    }

    /**
     * Saves the current content of the editor to a new file. The file chooser starts with a
     * generated name that is guaranteed not to exist yet.
     *
     * @return true if the configuration was saved, false if saving was cancelled or failed
     */
    private boolean saveAsAction() {
        File defaultFile = generateDefaultConfigFile();

        JFileChooser fileChooser = new JFileChooser(defaultFile.getAbsoluteFile().getParentFile());
        fileChooser.setDialogTitle("Save configuration as");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Config files", "xml"));
        fileChooser.setSelectedFile(defaultFile);
        if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            LOGGER.fine("File save cancelled by the user");
            return false;
        }
        return writeConfigTo(fileChooser.getSelectedFile());
    }

    /**
     * Generates the default file name offered when saving a configuration for the first time.
     * {@code config.xml} is used while it is not taken on disk, otherwise the trailing number is
     * incremented ({@code config-1.xml}, {@code config-2.xml}, ...) until a free name is found.
     *
     * @return a file in the current working directory whose name is not used yet
     */
    private File generateDefaultConfigFile() {
        String extension = "xml";
        File candidate = new File(DEFAULT_FILE_BASE_NAME + "." + extension);
        int index = 1;
        while (candidate.exists()) {
            candidate = new File(DEFAULT_FILE_BASE_NAME + "-" + index + "." + extension);
            index++;
        }
        return candidate;
    }

    /**
     * Writes the current configuration into the given file and remembers it as the current one.
     *
     * @param file the destination file
     * @return true if the file was written successfully, false otherwise
     */
    private boolean writeConfigTo(File file) {
        saveConfigData();
        LOGGER.info("Saving configuration to file: " + file.getAbsolutePath());
        ConfigurationWriter writer = new ConfigurationWriter().withConfigData(configuration).withFilename(file.getAbsolutePath());
        LOGGER.info("File saved successfully: " + file.getName());
        try {
            writer.write();
        } catch (JAXBException e) {
            LOGGER.log(Level.SEVERE, "Failed to save file: " + file, e);
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public boolean requestClose() {
        LOGGER.info("Application close requested");
        if (checkSaveBeforeClose()) {
            LOGGER.info("Application close approved");
            return true;
        }
        LOGGER.fine("Close cancelled by the user");
        return false;
    }

    /**
     * Closes the application.
     */
    public void closeAction() {
        if (requestClose()) {
            dispose();
            System.exit(0);
        }
    }

    /**
     * Runs the current configuration by launching the platform-specific launcher
     * script ({@code run.cmd} on Windows, {@code run.sh} on Linux/macOS) in a
     * separate terminal window, passing the current configuration file as a
     * parameter. All console output of the export process is shown in that window.
     */
    private void runNowAction() {
        LOGGER.info("Running configuration (Run now)");

        if (!validateConfig()) {
            LOGGER.warning("Configuration failed validation");
            return;
        }

        // The launcher script needs an existing configuration file on disk
        if (currentFile == null || !currentFile.exists()) {
            LOGGER.info("Configuration has no file on disk, asking for a file name");
            if (!saveAsAction()) {
                LOGGER.fine("Run cancelled: configuration was not saved");
                return;
            }
        } else if (modified && !saveAction()) {
            LOGGER.fine("Run cancelled: configuration was not saved");
            return;
        }

        final File configFile = currentFile;
        final String osName = System.getProperty("os.name").toLowerCase();
        final boolean isWindows = osName.contains("win");
        final boolean isMac = osName.contains("mac");
        final String scriptName = isWindows ? "run.cmd" : "run.sh";
        final File script = findLauncherScript(scriptName);

        if (script == null) {
            String message = "Launcher script '" + scriptName + "' was not found.\n" +
                    "Please make sure it is located next to the application.";
            LOGGER.severe(message);
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Ensure the shell script is executable
        if (!isWindows && !script.canExecute() && !script.setExecutable(true)) {
            LOGGER.warning("Could not make launcher script executable: " + script);
        }

        LOGGER.info("Launching " + script.getAbsolutePath()
                + " with config " + configFile.getAbsolutePath());

        try {
            if (isWindows) {
                launchInNewWindowWindows(script, configFile);
            } else if (isMac) {
                launchInNewWindowMac(script, configFile);
            } else {
                launchInNewWindowLinux(script, configFile);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to launch export", e);
            JOptionPane.showMessageDialog(this,
                    "Failed to launch export:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Opens {@code run.cmd} in a new console window (Windows).
     * {@code start} is a cmd built-in; the first quoted argument is the window title.
     */
    private void launchInNewWindowWindows(File script, File configFile) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                "cmd.exe", "/c", "start", "Export to Excel",
                script.getAbsolutePath(),
                configFile.getAbsolutePath());
        pb.directory(script.getParentFile());
        pb.start();
    }

    /**
     * Tells the macOS Terminal to run {@code run.sh} in a new window.
     */
    private void launchInNewWindowMac(File script, File configFile) throws IOException {
        String cmd = "cd " + shellQuote(script.getParentFile().getAbsolutePath())
                + " && " + shellQuote(script.getAbsolutePath())
                + " " + shellQuote(configFile.getAbsolutePath());

        // Escape for the AppleScript string literal
        String escaped = cmd.replace("\\", "\\\\").replace("\"", "\\\"");

        new ProcessBuilder(
                "osascript",
                "-e", "tell application \"Terminal\" to do script \"" + escaped + "\"",
                "-e", "tell application \"Terminal\" to activate"
        ).start();
    }

    /**
     * Tries common terminal emulators on Linux until one succeeds.
     */
    private void launchInNewWindowLinux(File script, File configFile) throws IOException {
        String cmd = "cd " + shellQuote(script.getParentFile().getAbsolutePath())
                + " && " + shellQuote(script.getAbsolutePath())
                + " " + shellQuote(configFile.getAbsolutePath());

        String[][] terminals = {
                {"x-terminal-emulator", "-e", "sh", "-c", cmd},
                {"gnome-terminal", "--", "sh", "-c", cmd},
                {"konsole", "-e", "sh", "-c", cmd},
                {"mate-terminal", "-e", "sh", "-c", cmd},
                {"lxterminal", "-e", "sh", "-c", cmd},
                {"xfce4-terminal", "-x", "sh", "-c", cmd},
                {"xterm", "-e", "sh", "-c", cmd}
        };

        for (String[] t : terminals) {
            try {
                new ProcessBuilder(t).start();
                LOGGER.info("Launched export via " + t[0]);
                return;
            } catch (IOException e) {
                LOGGER.log(Level.FINE, "Terminal emulator not available: " + t[0], e);
            }
        }
        throw new IOException("No supported terminal emulator was found. " +
                "Install one of: x-terminal-emulator, gnome-terminal, konsole, " +
                "mate-terminal, lxterminal, xfce4-terminal, xterm.");
    }

    /**
     * Quotes a string for safe inclusion in a POSIX shell command.
     */
    private static String shellQuote(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }

    /**
     * Locates the launcher script for the current platform. Searches first
     * next to the application jar, then in the current working directory.
     *
     * @param scriptName the file name of the launcher script
     *                   (e.g. {@code run.cmd} or {@code run.sh})
     * @return the located script file, or {@code null} if it was not found
     */
    private File findLauncherScript(String scriptName) {
        // 1. Next to the running jar
        try {
            URL location = ConfigEditorForm.class.getProtectionDomain()
                    .getCodeSource().getLocation();
            if (location != null) {
                File jarOrDir = new File(location.toURI());
                File dir = jarOrDir.isDirectory() ? jarOrDir : jarOrDir.getParentFile();
                if (dir != null) {
                    File candidate = new File(dir, scriptName);
                    if (candidate.isFile()) {
                        return candidate;
                    }
                }
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            LOGGER.log(Level.WARNING, "Failed to resolve the application directory", e);
        }

        // 2. Current working directory
        File cwd = new File(System.getProperty("user.dir", "."));
        File candidate = new File(cwd, scriptName);
        if (candidate.isFile()) {
            return candidate;
        }

        return null;
    }

    /**
     * Shows the About dialog.
     */
    private void showAboutDialog() {
        String aboutText = "<html><head><style>body{font-family:'Inter', sans-serif;}</style>x</head>" +
                "<body><h2 style='margin:0'>Config Editor</h2><br></br>Version 1.0<br></br>" +
                "<p style='width: 350px;margin-top:10px'>A GUI editor for modifying the config.xml configuration file<br></br>" +
                "for the 'Exporting data from Lotus Notes to Microsoft Excel' application. " +
                "<a href='https://github.com/igor-kudryashov/notes-data-to-excel'>See GitHub repository</a></p></body></html>";

        JEditorPane pane = new JEditorPane("text/html", aboutText);
        pane.setFont(new Font(FlatInterFont.FAMILY, Font.PLAIN, 13));
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);

        pane.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED
                    && Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                try {
                    URI uri = e.getURL() != null ? e.getURL().toURI() : new URI(e.getDescription());
                    Desktop.getDesktop().browse(uri);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Unable to open the link: " + ex.getMessage());
                }
            }
        });
        JOptionPane.showMessageDialog(this, pane, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Adds a new key to the editor.
     */
    private void addKeyAction() {
        KeyEditDialog dialog = new KeyEditDialog(this, null, keyTableModel.getNextPosition());
        dialog.setVisible(true);
        Key result = dialog.getResult();
        if (result != null) {
            keyTableModel.addKey(result);
            modified = true;
            updateFieldsState();
            LOGGER.info("Added key: " + result);
        }
    }

    /**
     * Deletes the currently selected key.
     */
    private void deleteKeyAction() {
        int selectedRow = keyTable.getSelectedRow();
        if (selectedRow >= 0) {
            if (JOptionPane.showConfirmDialog(this, "Delete selected key?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                LOGGER.info("Deleting key at position " + selectedRow);
                keyTableModel.removeKey(selectedRow);
                modified = true;
                updateFieldsState();
            }
        }
    }

    /**
     * Moves the currently selected key up.
     */
    private void moveKeyUpAction() {
        int selectedRow = keyTable.getSelectedRow();
        if (selectedRow > 0) {
            keyTableModel.moveUp(selectedRow);
            keyTable.setRowSelectionInterval(selectedRow - 1, selectedRow - 1);
            modified = true;
            updateFieldsState();
        }
    }

    /**
     * Moves the currently selected key down.
     */
    private void moveKeyDownAction() {
        int selectedRow = keyTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < keyTable.getRowCount() - 1) {
            keyTableModel.moveDown(selectedRow);
            keyTable.setRowSelectionInterval(selectedRow + 1, selectedRow + 1);
            modified = true;
            updateFieldsState();
        }
    }

    /**
     * Adds a new field to the editor.
     */
    private void addFieldAction() {
        FieldEditDialog dialog = new FieldEditDialog(this, null, fieldTableModel.getNextPosition());
        dialog.setVisible(true);
        Field result = dialog.getResult();
        if (result != null) {
            fieldTableModel.addField(result);
            modified = true;
            updateFieldsState();
        }
    }

    /**
     * Deletes the currently selected field.
     */
    private void deleteFieldAction() {
        int selectedRow = fieldTable.getSelectedRow();
        if (selectedRow >= 0) {
            if (JOptionPane.showConfirmDialog(this, "Delete selected field?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                fieldTableModel.removeField(selectedRow);
                modified = true;
                updateFieldsState();
            }
        }
    }

    /**
     * Moves the currently selected field up.
     */
    private void moveFieldUpAction() {
        int selectedRow = fieldTable.getSelectedRow();
        if (selectedRow > 0) {
            fieldTableModel.moveUp(selectedRow);
            fieldTable.setRowSelectionInterval(selectedRow - 1, selectedRow - 1);
            modified = true;
            updateFieldsState();
        }
    }

    /**
     * Moves the currently selected field down.
     */
    private void moveFieldDownAction() {
        int selectedRow = fieldTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < fieldTable.getRowCount() - 1) {
            fieldTableModel.moveDown(selectedRow);
            fieldTable.setRowSelectionInterval(selectedRow + 1, selectedRow + 1);
            modified = true;
            updateFieldsState();
        }
    }

    /**
     * Creates a new configuration.
     */
    private void newAction() {
        if (!checkSaveBeforeClose()) return;

        Configuration newConfigData = new Configuration();
        configuration = newConfigData;
        keyTableModel = new KeyTableModel(newConfigData.getKeys());
        fieldTableModel = new FieldTableModel(newConfigData.getFields());
        applyTableModels();

        serverField.setText("");
        databaseField.setText("");
        viewField.setText("");

        searchFormulaField.setText("");
        outputFilenameField.setText("");

        currentFile = null;
        modified = false;
        setTitle("Config Editor");
        updateFieldsState();
    }

    // Helper methods

    /**
     * Checks if the current configuration is valid.
     *
     * @return true if the configuration is valid, false otherwise
     */
    private boolean validateConfig() {
        if (serverField.getText().trim().isEmpty() || databaseField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Server and Database must be filled",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String view = (viewField != null ? viewField.getText().trim() : "");
        if (!view.isEmpty() && keyTableModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "At least one key must be specified when View is filled",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * Loads a new configuration into the editor.
     */
    private void loadConfigData() {
        serverField.setText(configuration.getServer());
        databaseField.setText(configuration.getFilename());
        viewField.setText(configuration.getView());
        searchFormulaField.setText(configuration.getSearch());
        outputFilenameField.setText(configuration.getOutput());

        keyTableModel = new KeyTableModel(configuration.getKeys());
        fieldTableModel = new FieldTableModel(configuration.getFields());
        applyTableModels();

        updateFieldsState();
    }

    /**
     * Attaches the current table models to the keys and fields tables.
     * Must be called whenever the models are replaced, otherwise the tables keep showing stale rows.
     */
    private void applyTableModels() {
        keyTable.setModel(keyTableModel);
        fieldTable.setModel(fieldTableModel);
    }

    /**
     * Saves the current configuration into a separate data structure.
     */
    private void saveConfigData() {
        configuration.setServer(serverField.getText().trim());
        configuration.setFilename(databaseField.getText().trim());
        configuration.setView(viewField.getText().trim());
        configuration.setSearch(searchFormulaField.getText().trim());
        configuration.setOutput(outputFilenameField.getText().trim());
        configuration.setKeys(keyTableModel.getKeys());
        configuration.setFields(fieldTableModel.getFields());
    }

    /**
     * Checks if the current configuration needs to be saved before the application can be closed.
     *
     * @return true if the configuration can be safely closed, false otherwise
     */
    private boolean checkSaveBeforeClose() {
        if (modified) {
            int result = JOptionPane.showConfirmDialog(this,
                    "File has been modified. Save changes?",
                    "Save Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                return saveAction();
            } else return result == JOptionPane.NO_OPTION;
        }
        return true;
    }

    /**
     * A {@link javax.swing.event.DocumentListener} that invokes a callback on any document change.
     */
    private static class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable callback;

        public SimpleDocumentListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }
    }
}