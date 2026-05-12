package org.parosproxy.paros.extension.history;

import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.table.HistoryReferencesTable;

class HistoryTable extends HistoryReferencesTable {

    private static final long serialVersionUID = 1L;

    public HistoryTable() {
        super(new HistoryTableModel());

        setAutoCreateColumnsFromModel(false);

        setName("History Table");
        super.loadColumnConfiguration("HistoryTable");
        if (this.config == null) {
            this.applyDefaultColumnConfigurations();
        }
    }

    @Override
    protected void applyDefaultColumnConfigurations() {
        getColumnExt(Constant.messages.getString("view.href.table.header.timestamp.response"))
                .setVisible(false);
        getColumnExt(Constant.messages.getString("view.href.table.header.size.requestheader"))
                .setVisible(false);
        getColumnExt(Constant.messages.getString("view.href.table.header.size.requestbody"))
                .setVisible(false);
        getColumnExt(Constant.messages.getString("view.href.table.header.size.responseheader"))
                .setVisible(false);
        getColumnExt(Constant.messages.getString("view.href.table.header.hostname"))
                .setVisible(false);
        getColumnExt(Constant.messages.getString("view.href.table.header.pathandquery"))
                .setVisible(false);
    }

    void setDisplaySelectedMessage(boolean display) {
        getDefaultSelectionListener().setEnabled(display);
    }
}
