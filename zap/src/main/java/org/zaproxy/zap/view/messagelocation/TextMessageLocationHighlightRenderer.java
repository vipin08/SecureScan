package org.zaproxy.zap.view.messagelocation;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.TableCellRenderer;

@SuppressWarnings("serial")
public class TextMessageLocationHighlightRenderer extends JLabel implements TableCellRenderer {

    private static final long serialVersionUID = -2552011824130705284L;

    private Border unselectedBorder;
    private Border selectedBorder;

    public TextMessageLocationHighlightRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object color, boolean isSelected, boolean hasFocus, int row, int column) {
        Color newColor = ((TextMessageLocationHighlight) color).getColor();
        setBackground(newColor);

        if (isSelected) {
            if (selectedBorder == null) {
                selectedBorder =
                        BorderFactory.createMatteBorder(2, 5, 2, 5, table.getSelectionBackground());
            }
            setBorder(selectedBorder);
        } else {
            if (unselectedBorder == null) {
                unselectedBorder =
                        BorderFactory.createMatteBorder(2, 5, 2, 5, table.getBackground());
            }
            setBorder(unselectedBorder);
        }
        return this;
    }
}
