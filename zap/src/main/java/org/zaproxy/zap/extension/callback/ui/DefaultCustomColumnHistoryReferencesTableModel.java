package org.zaproxy.zap.extension.callback.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.zaproxy.zap.view.table.DefaultHistoryReferencesTableEntry;
import org.zaproxy.zap.view.table.DefaultHistoryReferencesTableModel;

@Deprecated
@SuppressWarnings("serial")
public class DefaultCustomColumnHistoryReferencesTableModel<
                T extends DefaultHistoryReferencesTableEntry>
        extends DefaultHistoryReferencesTableModel {

    private static final long serialVersionUID = 1L;
    private Map<Integer, CustomColumn<T>> customColumns;
    private Class<T> type;

    public DefaultCustomColumnHistoryReferencesTableModel(
            final Column[] columns, final ArrayList<CustomColumn<T>> customColumns, Class<T> type) {
        super(columns);
        this.type = type;
        this.customColumns = createCustomColumnMap(columns, customColumns);
    }

    private Map<Integer, CustomColumn<T>> createCustomColumnMap(
            Column[] columns, ArrayList<CustomColumn<T>> customColumns) {
        Map<Integer, CustomColumn<T>> customColumnMap = new HashMap<>();

        int customColumnIndex = 0;
        for (int i = 0; i < columns.length; i++) {
            if (columns[i] == Column.CUSTOM) {
                CustomColumn<T> customColumn =
                        getCustomColumnIfExists(customColumns, customColumnIndex);
                customColumnMap.put(i, customColumn);
                customColumnIndex++;
            }
        }

        return customColumnMap;
    }

    private CustomColumn<T> getCustomColumnIfExists(
            ArrayList<CustomColumn<T>> customColumns, Integer index) {
        if (index < customColumns.size()) {
            return customColumns.get(index);
        }
        return emptyColumn();
    }

    private CustomColumn<T> emptyColumn() {
        return new CustomColumn<>(String.class, "") {

            @Override
            public Object getValue(T model) {
                return "";
            }
        };
    }

    private CustomColumn<T> getCustomColumn(int columnIndex) {
        return customColumns.get(columnIndex);
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (isCustomColumn(columnIndex)) {
            return getCustomColumn(columnIndex).getColumnClass();
        }

        return super.getColumnClass(getColumn(columnIndex));
    }

    @Override
    public String getColumnName(int columnIndex) {
        if (isCustomColumn(columnIndex)) {
            return getCustomColumn(columnIndex).getName();
        }

        return super.getColumnName(columnIndex);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (isCustomColumn(columnIndex)) {
            if (rowIndex >= getRowCount()) {
                return null;
            }

            DefaultHistoryReferencesTableEntry entry = getEntry(rowIndex);
            return getCustomColumn(columnIndex).getValue(uncheckedCast(entry));
        }

        return super.getValueAt(rowIndex, columnIndex);
    }

    @SuppressWarnings({"unchecked"})
    private T uncheckedCast(DefaultHistoryReferencesTableEntry entry) {
        if (!type.isInstance(entry)) {
            return null;
        }

        try {
            return (T) entry;
        } catch (ClassCastException e) {
            return null;
        }
    }

    @Override
    public Object getPrototypeValue(int columnIndex) {
        if (isCustomColumn(columnIndex)) {
            return getCustomColumn(columnIndex).getPrototypeValue();
        }

        return super.getPrototypeValue(columnIndex);
    }
}
