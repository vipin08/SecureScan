package org.zaproxy.zap.extension.alert;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.network.HttpMalformedHeaderException;

public class PopupMenuAlertSetFalsePositive extends PopupMenuItemAlert {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LogManager.getLogger(PopupMenuAlertSetFalsePositive.class);

    public PopupMenuAlertSetFalsePositive() {
        super(Constant.messages.getString("scanner.false.positive.popup"), true);
    }

    @Override
    protected void performAction(Alert alert) {
        Alert newAlert = alert.newInstance();
        newAlert.setAlertId(alert.getAlertId());
        newAlert.setConfidence(Alert.CONFIDENCE_FALSE_POSITIVE);
        try {
            getExtensionAlert().updateAlert(newAlert);
        } catch (HttpMalformedHeaderException | DatabaseException e) {
            LOGGER.error("Unable to update confidence for alert: {}", alert.getAlertId(), e);
        }
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
