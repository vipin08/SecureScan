package org.zaproxy.zap.view.table;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.swing.event.TableModelEvent;
import org.parosproxy.paros.model.HistoryReference;

@SuppressWarnings("serial")
public class DefaultHistoryReferencesTableModel
        extends AbstractHistoryReferencesTableModel<DefaultHistoryReferencesTableEntry> {

    private static final long serialVersionUID = -8628528927411108669L;

    private static final Column[] DEFAULT_COLUMNS =
            new Column[] {
                Column.HREF_ID,
                Column.REQUEST_TIMESTAMP,
                Column.METHOD,
                Column.URL,
                Column.STATUS_CODE,
                Column.STATUS_REASON,
                Column.RTT,
                Column.SIZE_RESPONSE_BODY,
                Column.HIGHEST_ALERT,
                Column.NOTE,
                Column.TAGS
            };

    public static Column[] getDefaultColumns() {
        return Arrays.copyOf(DEFAULT_COLUMNS, DEFAULT_COLUMNS.length);
    }

    private ArrayList<DefaultHistoryReferencesTableEntry> hrefList;

    private SortedMap<Integer, RowIndex> historyIdToRow;
    private SortedSet<RowIndex> rowIndexes;

    public DefaultHistoryReferencesTableModel() {
        this(getDefaultColumns());
    }

    public DefaultHistoryReferencesTableModel(final Column[] columns) {
        super(columns);
        this.hrefList = new ArrayList<>();
        this.historyIdToRow = new TreeMap<>();
        this.rowIndexes = new TreeSet<>();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return DefaultHistoryReferencesTableEntry.getColumnClass(getColumn(columnIndex));
    }

    public Class<?> getColumnClass(Column column) {
        return DefaultHistoryReferencesTableEntry.getColumnClass(column);
    }

    @Override
    public int getRowCount() {
        return hrefList.size();
    }

    @Override
    public Object getPrototypeValue(int columnIndex) {
        return DefaultHistoryReferencesTableEntry.getPrototypeValue(getColumn(columnIndex));
    }

    public Object getPrototypeValue(Column column) {
        return DefaultHistoryReferencesTableEntry.getPrototypeValue(column);
    }

    @Override
    public void addEntry(final DefaultHistoryReferencesTableEntry historyReference) {
        hrefList.add(historyReference);
        RowIndex rowIndex = new RowIndex(hrefList.size() - 1);
        historyIdToRow.put(historyReference.getHistoryReference().getHistoryId(), rowIndex);
        rowIndexes.add(rowIndex);
        fireTableRowsInserted(rowIndex.getValue(), rowIndex.getValue());
    }

    @Override
    public void refreshEntryRow(final int historyReferenceId) {
        final DefaultHistoryReferencesTableEntry entry = getEntryWithHistoryId(historyReferenceId);

        if (entry != null) {
            int rowIndex = getEntryRowIndex(historyReferenceId);
            getEntryWithHistoryId(historyReferenceId).refreshCachedValues();

            fireTableRowsUpdated(rowIndex, rowIndex);
        }
    }

    public void refreshEntryRows() {
        if (hrefList.isEmpty()) {
            return;
        }

        for (DefaultHistoryReferencesTableEntry entry : hrefList) {
            entry.refreshCachedValues();
        }

        fireTableChanged(new TableModelEvent(this, 0, hrefList.size() - 1));
    }

    @Override
    public void removeEntry(final int historyReferenceId) {
        Integer key = historyReferenceId;
        RowIndex rowIndex = historyIdToRow.get(key);
        if (rowIndex != null) {
            hrefList.remove(rowIndex.getValue());
            historyIdToRow.remove(key);
            rowIndexes.remove(rowIndex);
            decreaseRowIndexes(rowIndex);

            fireTableRowsDeleted(rowIndex.getValue(), rowIndex.getValue());
        }
    }

    private void decreaseRowIndexes(RowIndex fromRowIndex) {
        RowIndex[] indexes = removeRowIndexes(fromRowIndex);
        for (RowIndex rowIndex : indexes) {
            rowIndex.decreaseValue();
        }
        rowIndexes.addAll(Arrays.asList(indexes));
    }

    private RowIndex[] removeRowIndexes(RowIndex fromRowIndex) {
        SortedSet<RowIndex> indexes = rowIndexes.tailSet(fromRowIndex);
        RowIndex[] removedIndexes = new RowIndex[indexes.size()];
        removedIndexes = indexes.toArray(removedIndexes);
        indexes.clear();
        return removedIndexes;
    }

    @Override
    public void clear() {
        hrefList.clear();
        hrefList.trimToSize();

        historyIdToRow = new TreeMap<>();
        rowIndexes = new TreeSet<>();

        fireTableDataChanged();
    }

    @Override
    public int getEntryRowIndex(final int historyReferenceId) {
        final RowIndex rowIndex = historyIdToRow.get(historyReferenceId);
        if (rowIndex != null) {
            return rowIndex.getValue();
        }
        return -1;
    }

    @Override
    public DefaultHistoryReferencesTableEntry getEntryWithHistoryId(final int historyId) {
        final int row = getEntryRowIndex(historyId);
        if (row != -1) {
            return hrefList.get(row);
        }
        return null;
    }

    @Override
    public DefaultHistoryReferencesTableEntry getEntry(final int rowIndex) {
        return hrefList.get(rowIndex);
    }

    public void addHistoryReference(HistoryReference historyReference) {
        addEntry(new DefaultHistoryReferencesTableEntry(historyReference, getColumns()));
    }

    public void removeHistoryReference(HistoryReference historyReference) {
        if (historyReference == null) {
            return;
        }
        removeEntry(historyReference.getHistoryId());
    }

    public HistoryReference getHistoryReference(int historyReferenceId) {
        DefaultHistoryReferencesTableEntry entry = getEntryWithHistoryId(historyReferenceId);
        if (entry != null) {
            return entry.getHistoryReference();
        }
        return null;
    }

    private static class RowIndex implements Comparable<RowIndex> {

        private int value;

        public RowIndex(int value) {
            this.value = value;
        }

        public void decreaseValue() {
            this.value -= 1;
        }

        public int getValue() {
            return value;
        }

        @Override
        public int compareTo(RowIndex other) {
            if (other == null) {
                return 1;
            }

            if (value > other.value) {
                return 1;
            } else if (value < other.value) {
                return -1;
            }
            return 0;
        }
    }
}
