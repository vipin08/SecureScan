package org.zaproxy.zap.view.table.decorator;

import javax.swing.Icon;
import org.zaproxy.zap.view.HrefTypeInfo;

public class HrefTypeInfoIconHighlighter extends AbstractTableCellItemIconHighlighter {

    public HrefTypeInfoIconHighlighter(int columnIndex) {
        super(columnIndex);
    }

    @Override
    protected Icon getIcon(Object cellItem) {
        return ((HrefTypeInfo) cellItem).getIcon();
    }

    @Override
    protected boolean isHighlighted(Object cellItem) {
        return ((HrefTypeInfo) cellItem).getIcon() != null;
    }
}
