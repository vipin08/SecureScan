package org.zaproxy.zap.utils;

import javax.swing.JButton;
import javax.swing.JTable;

public class TableExportButton<T extends JTable> extends JButton {

    private static final long serialVersionUID = 3437613469695367668L;

    private final TableExportAction<T> action;

    public TableExportButton(T table) {
        this(new TableExportAction<>(table));
    }

    public TableExportButton(TableExportAction<T> exportAction) {
        super(exportAction);
        action = exportAction;
    }

    public void setTable(T table) {
        action.setTable(table);
    }
}
