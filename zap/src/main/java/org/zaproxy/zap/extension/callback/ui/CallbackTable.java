package org.zaproxy.zap.extension.callback.ui;

import javax.swing.table.TableModel;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.table.HistoryReferencesTable;

@Deprecated
public class CallbackTable extends HistoryReferencesTable {

    private static final long serialVersionUID = 1L;

    public CallbackTable(CallbackTableModel model) {
        super(model);

        setAutoCreateColumnsFromModel(false);
        setName("Callback Table");
        getColumnExt(Constant.messages.getString("view.href.table.header.note")).setVisible(false);
    }

    @Override
    public void setModel(TableModel tableModel) {
        if (!(tableModel instanceof CallbackTableModel)) {
            throw new IllegalArgumentException(
                    "Parameter tableModel must be a CallbackTableModel.");
        }

        super.setModel(tableModel);
    }

    @Override
    public CallbackTableModel getModel() {
        return (CallbackTableModel) super.getModel();
    }
}
