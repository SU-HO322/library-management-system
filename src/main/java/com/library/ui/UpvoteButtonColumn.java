package com.library.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.function.IntConsumer;

/**
 * Reusable interactive rounded button column for JTable upvote actions.
 */
public class UpvoteButtonColumn extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
    private final ModernComponents.RoundedButton renderButton = new ModernComponents.RoundedButton(
            "△ Upvote", Theme.RADIUS_SM, Theme.BG_SUBTLE, Theme.BORDER_LIGHT, Theme.TEXT_PRIMARY, Theme.BORDER_MED);
    private final ModernComponents.RoundedButton editButton = new ModernComponents.RoundedButton(
            "△ Upvote", Theme.RADIUS_SM, Theme.BG_SUBTLE, Theme.BORDER_LIGHT, Theme.TEXT_PRIMARY, Theme.BORDER_MED);
    private final JPanel renderWrap = new JPanel(new GridBagLayout());
    private final JPanel editWrap = new JPanel(new GridBagLayout());
    private int currentRow;

    public UpvoteButtonColumn(JTable table, int columnIndex, IntConsumer onRowClick) {
        renderButton.setFont(Theme.FONT_SMALL_BOLD);
        renderButton.setBorder(new EmptyBorder(4, 10, 4, 10));
        editButton.setFont(Theme.FONT_SMALL_BOLD);
        editButton.setBorder(new EmptyBorder(4, 10, 4, 10));

        renderWrap.setOpaque(true);
        renderWrap.add(renderButton);
        editWrap.setOpaque(true);
        editWrap.add(editButton);

        editButton.addActionListener(e -> {
            fireEditingStopped();
            onRowClick.accept(currentRow);
        });

        TableColumn column = table.getColumnModel().getColumn(columnIndex);
        column.setCellRenderer(this);
        column.setCellEditor(this);
        column.setPreferredWidth(116);
        column.setMinWidth(104);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        renderWrap.setBackground(isSelected ? table.getSelectionBackground() :
                (row % 2 == 0 ? Theme.BG_SURFACE : new Color(250, 251, 253)));
        styleButton(renderButton, value);
        return renderWrap;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected,
                                                 int row, int column) {
        this.currentRow = row;
        editWrap.setBackground(table.getSelectionBackground());
        styleButton(editButton, value);
        return editWrap;
    }

    @Override
    public Object getCellEditorValue() {
        return editButton.getText();
    }

    private void styleButton(ModernComponents.RoundedButton btn, Object value) {
        String text = value == null ? "△ Upvote" : value.toString();
        btn.setText(text);
        if (text.startsWith("▲")) {
            btn.updateColors(Theme.STUDENT_SOFT, new Color(204, 251, 241), Theme.STUDENT_PRIMARY, Theme.STUDENT_PRIMARY);
        } else {
            btn.updateColors(Theme.BG_SUBTLE, Theme.BORDER_LIGHT, Theme.TEXT_PRIMARY, Theme.BORDER_MED);
        }
    }
}
