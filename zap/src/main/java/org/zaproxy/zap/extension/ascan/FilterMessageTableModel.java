package org.zaproxy.zap.extension.ascan;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import org.parosproxy.paros.Constant;

@SuppressWarnings("serial")
class FilterMessageTableModel extends AbstractTableModel {

    private static final long serialVersionUID = -6380136823410869457L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("ascan.filter.table.header.url"),
        Constant.messages.getString("ascan.filter.table.header.reason")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private List<FilteredMessageResult> filteredMessageResults;

    public FilterMessageTableModel() {
        filteredMessageResults = new ArrayList<>();
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public int getColumnCount() {
        return COLUMN_COUNT;
    }

    @Override
    public int getRowCount() {
        return filteredMessageResults.size();
    }

    @Override
    public Object getValueAt(int row, int col) {
        FilteredMessageResult result = filteredMessageResults.get(row);
        switch (col) {
            case 0:
                return result.url;
            case 1:
                return result.reason;
            default:
                return null;
        }
    }

    public void addResult(String url, String reason) {
        FilteredMessageResult result = new FilteredMessageResult(url, reason);
        filteredMessageResults.add(result);
        fireTableRowsInserted(filteredMessageResults.size() - 1, filteredMessageResults.size() - 1);
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    private static class FilteredMessageResult {

        protected String url;

        protected String reason;

        protected FilteredMessageResult(String url, String reason) {
            super();
            this.url = url;
            this.reason = reason;
        }
    }
}
