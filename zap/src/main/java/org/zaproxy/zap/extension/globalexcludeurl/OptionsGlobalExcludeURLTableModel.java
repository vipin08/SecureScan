package org.zaproxy.zap.extension.globalexcludeurl;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.AbstractMultipleOptionsTableModel;

@SuppressWarnings({"removal", "serial"})
@Deprecated(since = "2.13.0", forRemoval = true)
public class OptionsGlobalExcludeURLTableModel
        extends AbstractMultipleOptionsTableModel<GlobalExcludeURLParamToken> {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("options.globalexcludeurl.table.header.enabled"),
        Constant.messages.getString("options.globalexcludeurl.table.header.description"),
        Constant.messages.getString("options.globalexcludeurl.table.header.token")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private List<GlobalExcludeURLParamToken> tokens = new ArrayList<>(0);

    public OptionsGlobalExcludeURLTableModel() {
        super();
    }

    @Override
    public List<GlobalExcludeURLParamToken> getElements() {
        return tokens;
    }

    public void setTokens(List<GlobalExcludeURLParamToken> tokens) {
        this.tokens = new ArrayList<>(tokens.size());

        for (GlobalExcludeURLParamToken token : tokens) {
            this.tokens.add(new GlobalExcludeURLParamToken(token));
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
                return getElement(rowIndex).getDescription();
            case 2:
                return getElement(rowIndex).getRegex();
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
