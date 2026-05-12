package org.zaproxy.zap.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.table.AbstractTableModel;

@SuppressWarnings("serial")
public class SingleColumnTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private String[] columnNames = null;

    private List<String> lines = new ArrayList<>();
    private boolean editable = true;

    public SingleColumnTableModel(String columnName) {
        super();
        this.columnNames = new String[] {columnName};
    }

    @Override
    public int getColumnCount() {
        return 1;
    }

    @Override
    public int getRowCount() {
        return lines.size();
    }

    @Override
    public Object getValueAt(int row, int col) {
        return lines.get(row);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return this.editable;
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        if (editable) {
            lines.set(row, (String) value);
            checkAndAppendNewRow();
            fireTableCellUpdated(row, col);
        }
    }

    public List<String> getLines() {
        List<String> newList = new ArrayList<>(lines);
        Iterator<String> it = newList.iterator();
        while (it.hasNext()) if (it.next().equals("")) it.remove();
        return newList;
    }

    public void setLines(List<String> lines) {
        if (lines == null) {
            this.lines = new ArrayList<>();
        } else {
            this.lines = new ArrayList<>(lines);
        }
        if (this.editable) {
            checkAndAppendNewRow();
        }
        fireTableDataChanged();
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    private void checkAndAppendNewRow() {
        String auth = null;
        if (lines.size() > 0) {
            auth = lines.get(lines.size() - 1);
            if (!auth.equals("")) {
                auth = "";
                lines.add(auth);
            }
        } else {
            auth = "";
            lines.add(auth);
        }
    }

    @Override
    public Class<String> getColumnClass(int c) {
        return String.class;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }
}
