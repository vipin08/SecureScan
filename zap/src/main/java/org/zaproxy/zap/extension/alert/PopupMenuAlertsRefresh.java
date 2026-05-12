package org.zaproxy.zap.extension.alert;

import java.awt.Component;
import java.util.Set;
import javax.swing.tree.DefaultTreeModel;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;

public class PopupMenuAlertsRefresh extends PopupMenuItemAlert {

    private static final long serialVersionUID = 1L;

    public PopupMenuAlertsRefresh() {
        super(Constant.messages.getString("alerts.refresh.popup"), true);
    }

    @Override
    protected void performActions(Set<Alert> alerts) {
        ((DefaultTreeModel) getExtensionAlert().getAlertPanel().getTreeAlert().getModel()).reload();
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (super.isEnableForComponent(invoker)) {
            setEnabled(true);
            return true;
        }
        return false;
    }

    @Override
    protected void performAction(Alert alert) {

    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
