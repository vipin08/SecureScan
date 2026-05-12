package org.parosproxy.paros.extension.option;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.network.DomainMatcher;
import org.zaproxy.zap.view.AbstractMultipleOptionsTableModel;

@Deprecated
@SuppressWarnings("serial")
public class ProxyExcludedDomainsTableModel
        extends AbstractMultipleOptionsTableModel<DomainMatcher> {

    private static final long serialVersionUID = -5411351965957264957L;

    private static final String[] COLUMN_NAMES = {
        Constant.messages.getString("conn.options.proxy.excluded.domain.table.header.enabled"),
        Constant.messages.getString("conn.options.proxy.excluded.domain.table.header.regex"),
        Constant.messages.getString("conn.options.proxy.excluded.domain.table.header.value")
    };

    private static final int COLUMN_COUNT = COLUMN_NAMES.length;

    private List<DomainMatcher> excludedDomains = new ArrayList<>(5);

    public ProxyExcludedDomainsTableModel() {
        super();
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
    public int getRowCount() {
        return excludedDomains.size();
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
                return getElement(rowIndex).isRegex();
            case 2:
                return getElement(rowIndex).getValue();
        }
        return null;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0 && aValue instanceof Boolean) {
            excludedDomains.get(rowIndex).setEnabled((Boolean) aValue);
            fireTableCellUpdated(rowIndex, columnIndex);
        }
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == 0 || c == 1) {
            return Boolean.class;
        }
        return String.class;
    }

    public List<DomainMatcher> getExcludedDomains() {
        return excludedDomains;
    }

    public void setExcludedDomains(List<DomainMatcher> excludedDomains) {
        this.excludedDomains = new ArrayList<>(excludedDomains.size());

        for (DomainMatcher excludedDomain : excludedDomains) {
            this.excludedDomains.add(new DomainMatcher(excludedDomain));
        }

        fireTableDataChanged();
    }

    @Override
    public List<DomainMatcher> getElements() {
        return excludedDomains;
    }
}
