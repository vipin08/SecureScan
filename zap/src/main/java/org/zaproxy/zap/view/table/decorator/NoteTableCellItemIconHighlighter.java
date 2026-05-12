package org.zaproxy.zap.view.table.decorator;

import javax.swing.Icon;
import javax.swing.ImageIcon;

public class NoteTableCellItemIconHighlighter extends AbstractTableCellItemIconHighlighter {

    private static final Icon NOTE_ICON =
            new ImageIcon(
                    NoteTableCellItemIconHighlighter.class.getResource(
                            "/resource/icon/16/022.png"));

    public NoteTableCellItemIconHighlighter(final int columnIndex) {
        super(columnIndex);
    }

    @Override
    protected Icon getIcon(final Object cellItem) {
        return getAlertIcon((Boolean) cellItem);
    }

    private static Icon getAlertIcon(final boolean hasNote) {
        if (hasNote) {
            return NOTE_ICON;
        }
        return null;
    }

    @Override
    protected boolean isHighlighted(final Object cellItem) {
        return (Boolean) cellItem;
    }
}
