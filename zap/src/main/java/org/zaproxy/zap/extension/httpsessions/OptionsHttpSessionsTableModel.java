package org.zaproxy.zap.extension.httpsessions;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.AbstractMultipleOptionsTableModel;

@SuppressWarnings("serial")
public class OptionsHttpSessionsTableModel
        extends AbstractMultipleOptionsTableModel<HttpSessionToken> {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("httpsessions.options.table.header.enabled"),
        Constant.messages.getString("httpsessions.options.table.header.token")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private List<HttpSessionToken> tokens = new ArrayList<>(0);

    public OptionsHttpSessionsTableModel() {
        super();
    }

    @Override
    public List<HttpSessionToken> getElements() {
        return tokens;
    }

    public List<HttpSessionToken> getTokens() {
        return tokens;
    }

    public void setTokens(List<HttpSessionToken> tokens) {
        this.tokens = new ArrayList<>(tokens.size());

        for (HttpSessionToken token : tokens) {
            this.tokens.add(new HttpSessionToken(token));
        }

        fireTableDataChanged();
    }

    @Override
    public String getColumnName(int col) {
        return COLUMN_NAMES[col];
    }

    @Override
    public int getColumnCount() {
        return COLUMN_COUNT;
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == 0) {
            return Boolean.class;
        }
        return String.class;
    }

    @Override
    public int getRowCount() {
        return tokens.size();
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return (columnIndex == 0);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0:
                return getElement(rowIndex).isEnabled();
            case 1:
                return getElement(rowIndex).getName();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0) {
            if (aValue instanceof Boolean) {
                tokens.get(rowIndex).setEnabled((Boolean) aValue);
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }
    }
}
