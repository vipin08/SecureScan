package org.zaproxy.zap.extension.pscan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.view.StatusUI;

@SuppressWarnings("serial")
public class PolicyPassiveScanTableModel extends DefaultTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] columnNames = {
        Constant.messages.getString("ascan.policy.table.testname"),
        Constant.messages.getString("ascan.policy.table.threshold"),
        Constant.messages.getString("ascan.policy.table.status")
    };

    private static final int STATUS_COLUMN_IDX = 2;

    private List<ScannerWrapper> listScanners = new ArrayList<>();
    private Map<String, String> i18nToStr = null;

    public PolicyPassiveScanTableModel() {}

    public void addScanner(PluginPassiveScanner scanner) {
        listScanners.add(
                new ScannerWrapper(scanner, View.getSingleton().getStatusUI(scanner.getStatus())));
        fireTableDataChanged();
    }

    public void persistChanges() {
        for (ScannerWrapper ss : this.listScanners) {
            ss.persistChanges();
        }
    }

    public void reset() {
        for (ScannerWrapper ss : this.listScanners) {
            ss.reset();
        }
    }

    public void applyThreshold(AlertThreshold threshold, String status) {
        if (listScanners.isEmpty()) {
            return;
        }

        for (ScannerWrapper ss : this.listScanners) {
            if (status.equals(ss.getStatus().toString())) {
                ss.setThreshold(threshold);
            }
        }
        this.fireTableRowsUpdated(0, getRowCount() - 1);
    }

    public void applyThresholdToAll(AlertThreshold threshold) {
        if (listScanners.isEmpty()) {
            return;
        }

        for (ScannerWrapper ss : this.listScanners) {
            ss.setThreshold(threshold);
        }
        this.fireTableRowsUpdated(0, getRowCount() - 1);
    }

    public void removeScanner(PluginPassiveScanner scanner) {
        for (int i = 0; i < listScanners.size(); i++) {
            if (scanner.equals(listScanners.get(i).getScanner())) {
                listScanners.remove(i);
                fireTableRowsDeleted(i, i);
                break;
            }
        }
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == STATUS_COLUMN_IDX) {
            return StatusUI.class;
        }
        return String.class;
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        if (columnIndex == 1) {
            return true;
        }
        return false;
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        ScannerWrapper test = listScanners.get(row);

        switch (col) {
            case 0:
                break;

            case 1:
                AlertThreshold af = AlertThreshold.valueOf(i18nToStr((String) value));
                test.setThreshold(af);
                fireTableCellUpdated(row, col);
                break;
        }
    }

    private String strToI18n(String str) {

        return Constant.messages.getString("ascan.policy.level." + str.toLowerCase(Locale.ROOT));
    }

    private String i18nToStr(String str) {

        if (i18nToStr == null) {
            i18nToStr = new HashMap<>();
            for (AlertThreshold at : AlertThreshold.values()) {
                i18nToStr.put(this.strToI18n(at.name()), at.name());
            }
        }

        return i18nToStr.get(str);
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public int getRowCount() {
        if (listScanners == null) {
            return 0;
        }
        return listScanners.size();
    }

    @Override
    public Object getValueAt(int row, int col) {
        ScannerWrapper test = listScanners.get(row);
        Object result = null;
        switch (col) {
            case 0: 
                result = test.getName();
                break;

            case 1: 
                result = strToI18n(test.getThreshold().name());
                break;

            case STATUS_COLUMN_IDX:
                result = test.getStatus();
                break;

            default:
                result = "";
        }
        return result;
    }

    private static class ScannerWrapper {
        private final PluginPassiveScanner scanner;
        private final StatusUI status;
        private AlertThreshold threshold;

        public ScannerWrapper(PluginPassiveScanner scanner, StatusUI status) {
            this.scanner = scanner;
            this.status = status;
            reset();
        }

        public PluginPassiveScanner getScanner() {
            return scanner;
        }

        public void reset() {
            this.threshold = scanner.getAlertThreshold();
        }

        public void persistChanges() {
            this.scanner.setAlertThreshold(threshold);
            this.scanner.setEnabled(!AlertThreshold.OFF.equals(threshold));
            this.scanner.save();
        }

        public String getName() {
            return scanner.getDisplayName();
        }

        public AlertThreshold getThreshold() {
            return threshold;
        }

        public void setThreshold(AlertThreshold threshold) {
            this.threshold = threshold;
        }

        public StatusUI getStatus() {
            return status;
        }
    }
}
