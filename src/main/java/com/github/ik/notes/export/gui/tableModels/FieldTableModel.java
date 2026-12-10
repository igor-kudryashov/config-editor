// tableModels/FieldTableModel.java
package com.github.ik.notes.export.gui.tableModels;


import com.github.ik.notes.export.models.Field;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class FieldTableModel extends AbstractTableModel {
    private final List<Field> fields;
    private final String[] columnNames = {"Position", "Title", "Value", "Comment"};
    private final Class[] columnClasses = {Integer.class, String.class, String.class, String.class};

    public FieldTableModel() {
        this.fields = new ArrayList<>();
    }

    public FieldTableModel(List<Field> fields) {
        this.fields = fields != null ? fields : new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return fields.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnClasses[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Field field = fields.get(rowIndex);
        switch (columnIndex) {
            case 0: return field.getPosition();
            case 1: return field.getTitle();
            case 2: return field.getValue();
            case 3: return field.getComment();
            default: return null;
        }
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        Field field = fields.get(rowIndex);
        switch (columnIndex) {
            case 0:
                field.setPosition((Integer) value);
                break;
            case 1:
                field.setTitle((String) value);
                break;
            case 2:
                field.setValue((String) value);
                break;
            case 3:
                field.setComment((String) value);
                break;
        }
        fireTableCellUpdated(rowIndex, columnIndex);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void addField(Field field) {
        fields.add(field);
        fireTableRowsInserted(fields.size() - 1, fields.size() - 1);
    }

    public void removeField(int index) {
        if (index >= 0 && index < fields.size()) {
            fields.remove(index);
            fireTableRowsDeleted(index, index);
            renumberPositions();
        }
    }

    public void moveUp(int index) {
        if (index > 0 && index < fields.size()) {
            Field temp = fields.get(index);
            fields.set(index, fields.get(index - 1));
            fields.set(index - 1, temp);
            fireTableRowsUpdated(index - 1, index);
            renumberPositions();
        }
    }

    public void moveDown(int index) {
        if (index >= 0 && index < fields.size() - 1) {
            Field temp = fields.get(index);
            fields.set(index, fields.get(index + 1));
            fields.set(index + 1, temp);
            fireTableRowsUpdated(index, index + 1);
            renumberPositions();
        }
    }

    public void renumberPositions() {
        for (int i = 0; i < fields.size(); i++) {
            fields.get(i).setPosition(i + 1);
        }
        fireTableDataChanged();
    }

    public List<Field> getFields() {
        return fields;
    }

    public Field getFieldAt(int index) {
        return fields.get(index);
    }

    public int getNextPosition() {
        return fields.size() + 1;
    }
}