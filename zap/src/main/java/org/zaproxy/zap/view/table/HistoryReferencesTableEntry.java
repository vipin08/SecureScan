package org.zaproxy.zap.view.table;

import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.view.table.HistoryReferencesTableModel.Column;

public interface HistoryReferencesTableEntry {

    HistoryReference getHistoryReference();

    Object getValue(Column column);
}
