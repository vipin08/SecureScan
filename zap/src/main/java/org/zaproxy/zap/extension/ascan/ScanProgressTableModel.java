package org.zaproxy.zap.extension.ascan;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.HostProcess;
import org.parosproxy.paros.core.scanner.Plugin;

@SuppressWarnings("serial")
public class ScanProgressTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] columnNames = {
        "",
        Constant.messages.getString("ascan.policy.table.strength"),
        Constant.messages.getString("ascan.progress.table.progress"),
        Constant.messages.getString("ascan.progress.table.time"),
        Constant.messages.getString("ascan.progress.table.reqs"),
        Constant.messages.getString("ascan.progress.table.alerts"),
        Constant.messages.getString("ascan.progress.table.status"),
    };

    private HostProcess hp;
    private List<ScanProgressItem> values;
    private ScanProgressActionIcon focusedAction;
    private String totRequests;
    private String totTime;

    public ScanProgressTableModel() {
        super();
        values = new ArrayList<>();
        focusedAction = null;
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public int getRowCount() {
        if (values == null) {
            return 0;
        }

        return values.size() + 5;
    }

    @Override
    public Object getValueAt(int row, int col) {

        if (row == 0) {
            switch (col) {
                case 0:
                    return Constant.messages.getString("ascan.progress.table.analyser");
                case 3:
                    return hp != null ? getElapsedTimeLabel(hp.getAnalyser().getRunningTime()) : "";
                case 4:
                    return hp != null ? String.valueOf(hp.getAnalyser().getRequestCount()) : "";
                default:
                    return null;
            }
        } else if (row == 1) {
            return null;
        } else if (row == 2) {
            return col == 0 ? Constant.messages.getString("ascan.progress.table.name") : null;
        }

        row -= 3;

        if (row < values.size()) {

            final ScanProgressItem item = values.get(row);
            switch (col) {
                case 0:
                    return item.getNameLabel();

                case 1:
                    return item.getAttackStrengthLabel();

                case 2:
                    if (item.isCompleted() || item.isRunning() || item.isSkipped()) {
                        return item;

                    } else {
                        return null;
                    }

                case 3:
                    return getElapsedTimeLabel(item.getElapsedTime());

                case 4:
                    return item.getReqCount();

                case 5:
                    return item.getAlertCount();
                case 6:
                    return item.getProgressAction();

                default:
                    return null;
            }

        } else if (row == values.size()) {

            return null;

        } else if (row == (values.size() + 1)) {

            switch (col) {
                case 0:
                    return Constant.messages.getString("ascan.progress.label.totals");

                case 3:
                    return totTime;

                case 4:
                    return totRequests;
                case 5:
                    return hp != null ? hp.getAlertCount() : 0;

                default:
                    return null;
            }
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    @Override
    public Class<?> getColumnClass(int c) {
        switch (c) {
            case 0:
                return String.class;

            case 1:
                return String.class;

            case 2:
                return ScanProgressItem.class;

            case 3:
                return String.class;

            case 4:
                return ScanProgressActionIcon.class;
        }

        return null;
    }

    public List<ScanProgressItem> getValues() {
        return values;
    }

    public void setFocusedAction(ScanProgressActionIcon actionIcon) {
        focusedAction = actionIcon;
    }

    public ScanProgressActionIcon getFocusedAction() {
        return focusedAction;
    }

    public void updateValues(ActiveScan scan, HostProcess hp) {
        setHostProcess(hp);

        Date end = (scan.getTimeFinished() == null) ? new Date() : scan.getTimeFinished();
        long elapsed = end.getTime() - scan.getTimeStarted().getTime();
        totTime = getElapsedTimeLabel(elapsed);
        totRequests = Integer.toString(scan.getTotalRequests());

        this.fireTableDataChanged();
    }

    private void setHostProcess(HostProcess hp) {
        if (this.hp == hp) {
            for (ScanProgressItem spi : values) {
                spi.refresh();
            }
            return;
        }

        this.hp = hp;
        values.clear();

        for (Plugin plugin : hp.getCompleted()) {
            values.add(new ScanProgressItem(hp, plugin, ScanProgressItem.STATUS_COMPLETED));
        }

        for (Plugin plugin : hp.getRunning()) {
            values.add(new ScanProgressItem(hp, plugin, ScanProgressItem.STATUS_RUNNING));
        }

        for (Plugin plugin : hp.getPending()) {
            values.add(new ScanProgressItem(hp, plugin, ScanProgressItem.STATUS_PENDING));
        }
    }

    private String getElapsedTimeLabel(long elapsed) {
        return (elapsed >= 0)
                ? String.format(
                        "%02d:%02d.%03d",
                        elapsed / 60000, (elapsed % 60000) / 1000, (elapsed % 1000))
                : null;
    }
}
