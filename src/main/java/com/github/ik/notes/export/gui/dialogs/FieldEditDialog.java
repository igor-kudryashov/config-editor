// dialogs/FieldEditDialog.java
package com.github.ik.notes.export.gui.dialogs;

import com.github.ik.notes.export.gui.utils.GridBagHelper;
import com.github.ik.notes.export.models.Field;

import javax.swing.*;
import java.awt.*;

public class FieldEditDialog extends JDialog {
    private JTextField positionField;
    private JTextField titleField;
    private JTextField valueField;
    private JTextField commentField;
    private Field result;
    private final int nextPosition;

    public FieldEditDialog(Frame owner, Field field, int nextPosition) {
        super(owner, field == null ? "Add Field" : "Edit Field", true);
        this.nextPosition = nextPosition;
        this.result = null;
        initUI(field);
    }

    private void initUI(Field field) {
        setLayout(new GridBagLayout());
        GridBagHelper helper = new GridBagHelper(this);

        // Position (нередактируемое)
        positionField = new JTextField(15);
        positionField.setEditable(false);
        positionField.setText(String.valueOf(field == null ? nextPosition : field.getPosition()));
        helper.addDialogRow("Position:", positionField);

        // Title
        titleField = new JTextField(15);
        if (field != null) titleField.setText(field.getTitle());
        helper.addDialogRow("Title:", titleField);

        // Value
        valueField = new JTextField(15);
        if (field != null) valueField.setText(field.getValue());
        helper.addDialogRow("Value:", valueField);

        // Comment
        commentField = new JTextField(15);
        if (field != null) commentField.setText(field.getComment());
        helper.addDialogRow("Comment:", commentField);

        // Кнопки
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            result = new Field(
                    Integer.parseInt(positionField.getText()),
                    titleField.getText(),
                    valueField.getText(),
                    commentField.getText()
            );
            dispose();
        });

        cancelButton.addActionListener(e -> {
            result = null;
            dispose();
        });

        helper.addButtonRow(okButton, cancelButton);

        // Настройка диалога
        setSize(450, 280);
        setLocationRelativeTo(getOwner());
        getRootPane().setDefaultButton(okButton);
    }

    public Field getResult() {
        return result;
    }
}