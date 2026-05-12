package org.zaproxy.zap.extension.alert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.commons.httpclient.URI;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuComponent;
import org.zaproxy.zap.view.popup.PopupMenuHistoryReferenceContainer;

@SuppressWarnings("serial")
public class PopupMenuShowAlerts extends PopupMenuHistoryReferenceContainer {

    private static final long serialVersionUID = 1L;

    private final ExtensionAlert extension;

    public PopupMenuShowAlerts(String label, ExtensionAlert extension) {
        super(label);
        this.extension = extension;
        setProcessExtensionPopupChildren(false);
    }

    @Override
    public boolean isEnableForInvoker(Invoker invoker, HttpMessageContainer httpMessageContainer) {
        switch (invoker) {
            case SITES_PANEL:
            case SPIDER_PANEL:
            case HISTORY_PANEL:
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean isButtonEnabledForHistoryReference(HistoryReference href) {
        List<Alert> alerts;
        if (href.getSiteNode() != null) {
            alerts = href.getSiteNode().getAlerts();
        } else {
            alerts = href.getAlerts();
        }
        URI hrefURI = href.getURI();
        List<PopupMenuShowAlert> alertList = new ArrayList<>(alerts.size());
        for (Alert alert : alerts) {

            if (hrefURI != null && !alert.getUri().equals(hrefURI.toString())) {
                continue;
            }
            final PopupMenuShowAlert menuItem =
                    new PopupMenuShowAlert(alert.getName(), extension, alert);
            menuItem.setIcon(alert.getIcon());

            alertList.add(menuItem);
        }
        Collections.sort(alertList);

        for (PopupMenuShowAlert pmsa : alertList) {
            this.add(pmsa);
        }

        return (alertList.size() > 0);
    }

    @Override
    public void dismissed(ExtensionPopupMenuComponent selectedMenuComponent) {
        if (getMenuComponentCount() > 0) {
            removeAll();
        }
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
