package com.github.ik.notes.export.gui.tableModels;

import com.github.ik.notes.export.models.Key;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class KeyTableModel extends AbstractTableModel {
    private final List<Key> keys;
    private final String[] columnNames = {"Position", "Value", "Type","Comment"};
    private final Class[] columnClasses = {Integer.class, String.class, String.class, String.class};

    public KeyTableModel() {
        this.keys = new ArrayList<>();
    }

    public KeyTableModel(List<Key> keys) {
        this.keys = keys != null ? keys : new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return keys.size();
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
        Key key = keys.get(rowIndex);
        switch (columnIndex) {
            case 0: return key.getPosition();
            case 1: return key.getValue();
            case 2: return key.getType();
            case 3: return key.getComment();
            default: return null;
        }
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        Key key = keys.get(rowIndex);
        switch (columnIndex) {
            case 0:
                key.setPosition((Integer) value);
                break;
            case 1:
                key.setValue((String) value);
                break;
            case 2:
                key.setType((String) value);
                break;
            case 3:
                key.setComment((String) value);
                break;
        }
        fireTableCellUpdated(rowIndex, columnIndex);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void addKey(Key key) {
        keys.add(key);
        fireTableRowsInserted(keys.size() - 1, keys.size() - 1);
    }

    public void removeKey(int index) {
        if (index >= 0 && index < keys.size()) {
            keys.remove(index);
            fireTableRowsDeleted(index, index);
            renumberPositions();
        }
    }

    public void moveUp(int index) {
        if (index > 0 && index < keys.size()) {
            Key temp = keys.get(index);
            keys.set(index, keys.get(index - 1));
            keys.set(index - 1, temp);
            fireTableRowsUpdated(index - 1, index);
            renumberPositions();
        }
    }

    public void moveDown(int index) {
        if (index >= 0 && index < keys.size() - 1) {
            Key temp = keys.get(index);
            keys.set(index, keys.get(index + 1));
            keys.set(index + 1, temp);
            fireTableRowsUpdated(index, index + 1);
            renumberPositions();
        }
    }

    public void renumberPositions() {
        for (int i = 0; i < keys.size(); i++) {
            keys.get(i).setPosition(i + 1);
        }
        fireTableDataChanged();
    }

    public List<Key> getKeys() {
        return keys;
    }

    public Key getKeyAt(int index) {
        return keys.get(index);
    }

    public int getNextPosition() {
        return keys.size() + 1;
    }

    public boolean isEmpty() {
        return keys.isEmpty();
    }
}