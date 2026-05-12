package org.zaproxy.zap.view.table;

import javax.swing.table.TableModel;
import org.parosproxy.paros.model.HistoryReference;

public interface HistoryReferencesTableModel<T extends HistoryReferencesTableEntry>
        extends TableModel {

    public enum Column {
        HREF_ID,
        REQUEST_TIMESTAMP,
        RESPONSE_TIMESTAMP,
        HREF_TYPE,
        HREF_TYPE_INFO,
        METHOD,
        URL,
        HOSTNAME,
        PATH_AND_QUERY,
        STATUS_CODE,
        STATUS_REASON,
        RTT,
        SIZE_MESSAGE,
        SIZE_REQUEST_HEADER,
        SIZE_REQUEST_BODY,
        SIZE_RESPONSE_HEADER,
        SIZE_RESPONSE_BODY,
        SESSION_ID,
        HIGHEST_ALERT,
        NOTE,
        TAGS,

        CUSTOM
    }

    Column[] getColumns();

    Column getColumn(int columnIndex);

    int getColumnIndex(Column column);

    boolean isColumnEnabled(Column column);

    Object getPrototypeValue(int columnIndex);

    void addEntry(T entry);

    void refreshEntryRow(int historyReferenceId);

    void removeEntry(int historyReferenceId);

    T getEntry(int rowIndex);

    T getEntryWithHistoryId(int historyReferenceId);

    int getEntryRowIndex(int historyReferenceId);

    void clear();
}
