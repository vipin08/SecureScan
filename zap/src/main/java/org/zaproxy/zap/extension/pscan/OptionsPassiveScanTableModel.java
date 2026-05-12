package org.zaproxy.zap.extension.pscan;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.view.AbstractMultipleOptionsTableModel;

@SuppressWarnings({"removal", "serial"})
@Deprecated(forRemoval = true, since = "2.16.0")
public class OptionsPassiveScanTableModel
        extends AbstractMultipleOptionsTableModel<
                org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("pscan.options.table.header.enabled"),
        Constant.messages.getString("pscan.options.table.header.name"),
        Constant.messages.getString("pscan.options.table.header.configuration")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> defns =
            new ArrayList<>(5);

    public OptionsPassiveScanTableModel() {
        super();
    }

    public void setScanDefns(
            List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> defns) {
        this.defns = new ArrayList<>(defns.size());

        for (org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner def : defns) {
            this.defns.add(new org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner(def));
        }

        fireTableDataChanged();
    }

    @Override
    public List<org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner> getElements() {
        return defns;
    }

    @Override
    public int getColumnCount() {
        return COLUMN_COUNT;
    }

    @Override
    public String getColumnName(int col) {
        return COLUMN_NAMES[col];
    }

    @Override
    public int getRowCount() {
        return defns.size();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0) {
            return Boolean.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0:
                return getElement(rowIndex).isEnabled();
            case 1:
                return getElement(rowIndex).getName();
            case 2:
                return getElement(rowIndex).getConf();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0) {
            if (aValue instanceof Boolean) {
                getElement(rowIndex).setEnabled((Boolean) aValue);
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return (columnIndex == 0);
    }
}
