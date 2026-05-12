package org.zaproxy.zap.view.table;

import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.table.AbstractTableModel;
import org.parosproxy.paros.Constant;

@SuppressWarnings("serial")
public abstract class AbstractHistoryReferencesTableModel<T extends HistoryReferencesTableEntry>
        extends AbstractTableModel implements HistoryReferencesTableModel<T> {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("view.href.table.header.hrefid"),
        Constant.messages.getString("view.href.table.header.timestamp.request"),
        Constant.messages.getString("view.href.table.header.timestamp.response"),
        Constant.messages.getString("view.href.table.header.hreftype"),
        Constant.messages.getString("view.href.table.header.hreftype.name"),
        Constant.messages.getString("view.href.table.header.method"),
        Constant.messages.getString("view.href.table.header.url"),
        Constant.messages.getString("view.href.table.header.hostname"),
        Constant.messages.getString("view.href.table.header.pathandquery"),
        Constant.messages.getString("view.href.table.header.code"),
        Constant.messages.getString("view.href.table.header.reason"),
        Constant.messages.getString("view.href.table.header.rtt"),
        Constant.messages.getString("view.href.table.header.size.message"),
        Constant.messages.getString("view.href.table.header.size.requestheader"),
        Constant.messages.getString("view.href.table.header.size.requestbody"),
        Constant.messages.getString("view.href.table.header.size.responseheader"),
        Constant.messages.getString("view.href.table.header.size.responsebody"),
        Constant.messages.getString("view.href.table.header.sessionid"),
        Constant.messages.getString("view.href.table.header.highestalert"),
        Constant.messages.getString("view.href.table.header.note"),
        Constant.messages.getString("view.href.table.header.tags")
    };

    private final Column[] columns;

    private final Map<Column, Integer> cacheColumnToColumnIdx;

    public AbstractHistoryReferencesTableModel(Column[] columns) {
        super();

        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException("Parameter columns must not be null.");
        }

        this.columns = Arrays.copyOf(columns, columns.length);
        this.cacheColumnToColumnIdx = buildCacheColumnToColumnIdx(columns);
    }

    private Map<Column, Integer> buildCacheColumnToColumnIdx(Column[] columns) {
        Map<Column, Integer> cache = new TreeMap<>();
        for (int i = 0; i < columns.length; i++) {
            cache.put(columns[i], i);
        }
        return cache;
    }

    protected boolean isCustomColumn(int columnIndex) {
        return isCustomColumn(columns, columnIndex);
    }

    @Override
    public abstract Class<?> getColumnClass(int columnIndex);

    @Override
    public Column[] getColumns() {
        return Arrays.copyOf(columns, columns.length);
    }

    @Override
    public Column getColumn(int columnIndex) {
        return columns[columnIndex];
    }

    @Override
    public int getColumnIndex(Column column) {
        Integer idx = cacheColumnToColumnIdx.get(column);
        if (idx != null) {
            return idx;
        }
        return -1;
    }

    @Override
    public boolean isColumnEnabled(Column column) {
        return getColumnIndex(column) != -1;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return COLUMN_NAMES[this.columns[columnIndex].ordinal()];
    }

    @Override
    public int getColumnCount() {
        return this.columns.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return getEntry(rowIndex).getValue(getColumn(columnIndex));
    }

    protected static boolean isCustomColumn(final Column[] columns, final int columnIndex) {
        return (columns[columnIndex] == Column.CUSTOM);
    }
}
