package org.zaproxy.zap.view.table;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;

public class AlertRiskTableCellItem implements Comparable<AlertRiskTableCellItem> {

    private static final Map<Integer, AlertRiskTableCellItem> values;

    static {
        Map<Integer, AlertRiskTableCellItem> temp = new HashMap<>();

        AlertRiskTableCellItem alertCellItem =
                new AlertRiskTableCellItem(
                        Alert.RISK_INFO,
                        Constant.messages.getString("view.href.table.cell.alert.risk.label.info"));
        temp.put(alertCellItem.getRisk(), alertCellItem);

        alertCellItem =
                new AlertRiskTableCellItem(
                        Alert.RISK_LOW,
                        Constant.messages.getString("view.href.table.cell.alert.risk.label.low"));
        temp.put(alertCellItem.getRisk(), alertCellItem);

        alertCellItem =
                new AlertRiskTableCellItem(
                        Alert.RISK_MEDIUM,
                        Constant.messages.getString(
                                "view.href.table.cell.alert.risk.label.medium"));
        temp.put(alertCellItem.getRisk(), alertCellItem);

        alertCellItem =
                new AlertRiskTableCellItem(
                        Alert.RISK_HIGH,
                        Constant.messages.getString("view.href.table.cell.alert.risk.label.high"));
        temp.put(alertCellItem.getRisk(), alertCellItem);

        values = Collections.unmodifiableMap(temp);
    }

    public static final AlertRiskTableCellItem NO_RISK_CELL_ITEM =
            new AlertRiskTableCellItem(-1, "");

    public static final AlertRiskTableCellItem UNDEFINED_RISK_CELL_ITEM =
            new AlertRiskTableCellItem(
                    -2,
                    Constant.messages.getString("view.href.table.cell.alert.risk.label.undefined"));

    private final int risk;

    private final String description;

    private AlertRiskTableCellItem(final int risk, final String description) {
        super();
        this.risk = risk;
        this.description = description;
    }

    public int getRisk() {
        return risk;
    }

    @Override
    public int hashCode() {
        return 31 + risk;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null) {
            return false;
        }
        if (getClass() != object.getClass()) {
            return false;
        }
        AlertRiskTableCellItem other = (AlertRiskTableCellItem) object;
        if (risk != other.risk) {
            return false;
        }
        return true;
    }

    @Override
    public int compareTo(AlertRiskTableCellItem o) {
        final int otherRisk = o.risk;
        if (risk < otherRisk) {
            return -1;
        } else if (risk > otherRisk) {
            return 1;
        }
        return 0;
    }

    @Override
    public String toString() {
        return description;
    }

    public static AlertRiskTableCellItem getItemForRisk(final int risk) {
        if (risk == -1) {
            return NO_RISK_CELL_ITEM;
        }

        AlertRiskTableCellItem alertCelLItem = values.get(risk);
        if (alertCelLItem == null) {
            return UNDEFINED_RISK_CELL_ITEM;
        }
        return alertCelLItem;
    }
}
