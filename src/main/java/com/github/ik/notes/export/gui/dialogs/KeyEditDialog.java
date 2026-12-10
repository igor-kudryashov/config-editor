// dialogs/KeyEditDialog.java
package com.github.ik.notes.export.gui.dialogs;

import com.github.ik.notes.export.gui.utils.GridBagHelper;
import com.github.ik.notes.export.models.Key;

import javax.swing.*;
import java.awt.*;

public class KeyEditDialog extends JDialog {
    private JTextField positionField;
    private JComboBox<String> typeField; // Используем JComboBox вместо JTextField
    private JTextField valueField;
    private JTextField commentField;
    private Key result;
    private final int nextPosition;

    public KeyEditDialog(Frame owner, Key key, int nextPosition) {
        super(owner, key == null ? "Add Key" : "Edit Key", true);
        this.nextPosition = nextPosition;
        this.result = null;
        initUI(key);
    }

    private void initUI(Key key) {
        setLayout(new GridBagLayout());
        GridBagHelper helper = new GridBagHelper(this);

        // Position (нередактируемое)
        positionField = new JTextField(15);
        positionField.setEditable(false);
        positionField.setText(String.valueOf(key == null ? nextPosition : key.getPosition()));
        helper.addDialogRow("Position:", positionField);

        // Type
        typeField = new JComboBox<>(new String[]{"Integer", "Double", "String", "DateTime", "DateRange"});
        if (key != null) typeField.setSelectedItem(key.getType()); // Устанавливаем выбранный тип
        helper.addDialogRow("Type:", typeField);

        // Value
        valueField = new JTextField(15);
        if (key != null) valueField.setText(key.getValue());
        helper.addDialogRow("Value:", valueField);

        // Comment
        commentField = new JTextField(15);
        if (key != null) commentField.setText(key.getValue());
        helper.addDialogRow("Comment:", commentField);

        // Кнопки
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            String selectedType = (String) typeField.getSelectedItem();
            if (isFieldsValid()) {
                result = new Key(
                        Integer.parseInt(positionField.getText()),
                        selectedType,
                        valueField.getText(),
                        commentField.getText()
                );
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Please fill in the required fields: Position, Type, and Value.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> {
            result = null;
            dispose();
        });

        helper.addButtonRow(okButton, cancelButton);

        // Настройка диалога
        setSize(400, 220);
        setLocationRelativeTo(getOwner());
        getRootPane().setDefaultButton(okButton);
    }

    private boolean isFieldsValid() {
        return !positionField.getText().trim().isEmpty() &&
                typeField.getSelectedItem() != null &&
                !valueField.getText().trim().isEmpty();
    }

    public Key getResult() {
        return result;
    }
}