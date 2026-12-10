// utils/GridBagHelper.java
package com.github.ik.notes.export.gui.utils;

import javax.swing.*;
import java.awt.*;

public class GridBagHelper {
    private final Container container;
    private final GridBagConstraints gbc;
    private int row = 0;

    public GridBagHelper(Container container) {
        this(container, new Insets(5, 5, 5, 5));
    }

    public GridBagHelper(Container container, Insets insets) {
        this.container = container;
        this.gbc = new GridBagConstraints();
        this.gbc.insets = insets;
        this.gbc.fill = GridBagConstraints.HORIZONTAL;
        this.gbc.anchor = GridBagConstraints.WEST;
    }

    /**
     * Добавление строки с меткой и полем (для форм)
     */
    public GridBagHelper addRow(String label, JComponent field) {
        // Метка
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weighty = 0;
        container.add(new JLabel(label), gbc);

        // Поле
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weighty = 0;
        container.add(field, gbc);

        row++;
        return this;
    }

    /**
     * Добавление строки с меткой и полем (для диалогов, метка слева)
     */
    public GridBagHelper addDialogRow(String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weighty = 0;
        container.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weighty = 0;
        container.add(field, gbc);

        row++;
        return this;
    }

    /**
     * Добавление компонента во всю ширину
     */
    public GridBagHelper addFullWidth(Component comp, double weighty) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = weighty;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        container.add(comp, gbc);

        row++;
        return this;
    }

    /**
     * Добавление компонента во всю ширину без вертикального веса
     */
    public GridBagHelper addFullWidth(Component comp) {
        return addFullWidth(comp, 0);
    }

    /**
     * Добавление компонента в указанную позицию
     */
    public GridBagHelper addAt(Component comp, int x, int y,
                               int width, double weightx, double weighty,
                               int fill, int anchor) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = width;
        gbc.weightx = weightx;
        gbc.weighty = weighty;
        gbc.fill = fill;
        gbc.anchor = anchor;
        container.add(comp, gbc);
        return this;
    }

    /**
     * Добавление кнопок в ряд
     */
    public GridBagHelper addButtonRow(Component... buttons) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        for (Component btn : buttons) {
            buttonPanel.add(btn);
        }
        return addFullWidth(buttonPanel);
    }

    /**
     * Добавление кнопок с выравниванием влево
     */
    public GridBagHelper addLeftAlignedButtons(Component... buttons) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        for (Component btn : buttons) {
            buttonPanel.add(btn);
        }
        return addFullWidth(buttonPanel);
    }

    /**
     * Добавление пустой строки
     */
    public GridBagHelper addSpacer(int height) {
        JPanel spacer = new JPanel();
        spacer.setPreferredSize(new Dimension(0, height));
        return addFullWidth(spacer);
    }

    /**
     * Переход к следующей строке
     */
    public GridBagHelper nextRow() {
        row++;
        return this;
    }

    public int getRow() {
        return row;
    }

    public GridBagHelper setRow(int row) {
        this.row = row;
        return this;
    }
}