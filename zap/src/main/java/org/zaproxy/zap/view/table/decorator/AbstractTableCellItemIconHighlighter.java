package org.zaproxy.zap.view.table.decorator;

import java.awt.Component;
import javax.swing.Icon;
import javax.swing.JLabel;
import org.jdesktop.swingx.decorator.AbstractHighlighter;
import org.jdesktop.swingx.decorator.ComponentAdapter;
import org.jdesktop.swingx.decorator.HighlightPredicate;
import org.jdesktop.swingx.renderer.IconAware;

public abstract class AbstractTableCellItemIconHighlighter extends AbstractHighlighter {

    private final int columnIndex;

    public AbstractTableCellItemIconHighlighter(final int columnIndex) {
        super();
        setHighlightPredicate(new TableCellItemHighlightPredicate());
        this.columnIndex = columnIndex;
    }

    @Override
    protected Component doHighlight(final Component component, final ComponentAdapter adapter) {
        final Icon icon = getIcon(adapter.getValue(columnIndex));

        if (icon != null) {
            if (component instanceof IconAware) {
                ((IconAware) component).setIcon(icon);
            } else if (component instanceof JLabel) {
                ((JLabel) component).setIcon(icon);
            }
        } else {
            if (component instanceof JLabel) {
                ((JLabel) component).setText("");
            }
        }
        return component;
    }

    protected abstract Icon getIcon(final Object cellItem);

    protected abstract boolean isHighlighted(final Object cellItem);

    @Override
    protected boolean canHighlight(final Component component, final ComponentAdapter adapter) {
        return component instanceof IconAware || component instanceof JLabel;
    }

    private class TableCellItemHighlightPredicate implements HighlightPredicate {

        @Override
        public boolean isHighlighted(final Component renderer, final ComponentAdapter adapter) {
            return AbstractTableCellItemIconHighlighter.this.isHighlighted(
                    adapter.getValue(columnIndex));
        }
    }
}
