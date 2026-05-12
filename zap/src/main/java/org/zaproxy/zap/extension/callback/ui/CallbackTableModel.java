package org.zaproxy.zap.extension.callback.ui;

import java.util.ArrayList;
import org.parosproxy.paros.Constant;

@Deprecated
public class CallbackTableModel
        extends DefaultCustomColumnHistoryReferencesTableModel<CallbackRequest> {

    private static final long serialVersionUID = 1L;
    public static final Column[] COLUMNS =
            new Column[] {
                Column.HREF_ID,
                Column.REQUEST_TIMESTAMP,
                Column.METHOD,
                Column.URL,
                Column.CUSTOM,
                Column.CUSTOM,
                Column.NOTE
            };

    private static final ArrayList<CustomColumn<CallbackRequest>> CUSTOM_COLUMNS;

    static {
        CUSTOM_COLUMNS = new ArrayList<>();
        CUSTOM_COLUMNS.add(createHandlerColumn());
        CUSTOM_COLUMNS.add(createRefererColumn());
    }

    public CallbackTableModel() {
        super(COLUMNS, CUSTOM_COLUMNS, CallbackRequest.class);
    }

    private static CustomColumn<CallbackRequest> createHandlerColumn() {
        return new CustomColumn<>(
                String.class, Constant.messages.getString("callback.panel.table.column.handler")) {

            @Override
            public Object getValue(CallbackRequest model) {
                return model.getHandler();
            }
        };
    }

    private static CustomColumn<CallbackRequest> createRefererColumn() {
        return new CustomColumn<>(
                String.class, Constant.messages.getString("callback.panel.table.column.referer")) {

            @Override
            public Object getValue(CallbackRequest model) {
                return model.getReferer();
            }
        };
    }
}
