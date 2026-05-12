package org.parosproxy.paros.extension.history;

import org.zaproxy.zap.view.table.DefaultHistoryReferencesTableModel;

class HistoryTableModel extends DefaultHistoryReferencesTableModel {

    private static final long serialVersionUID = 1L;

    public HistoryTableModel() {
        super(
                new Column[] {
                    Column.HREF_ID,
                    Column.HREF_TYPE_INFO,
                    Column.REQUEST_TIMESTAMP,
                    Column.RESPONSE_TIMESTAMP,
                    Column.METHOD,
                    Column.URL,
                    Column.HOSTNAME,
                    Column.PATH_AND_QUERY,
                    Column.STATUS_CODE,
                    Column.STATUS_REASON,
                    Column.RTT,
                    Column.SIZE_REQUEST_HEADER,
                    Column.SIZE_REQUEST_BODY,
                    Column.SIZE_RESPONSE_HEADER,
                    Column.SIZE_RESPONSE_BODY,
                    Column.HIGHEST_ALERT,
                    Column.NOTE,
                    Column.TAGS
                });
    }
}
