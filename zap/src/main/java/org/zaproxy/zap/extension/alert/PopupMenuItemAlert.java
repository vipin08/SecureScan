package org.zaproxy.zap.extension.alert;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Set;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public abstract class PopupMenuItemAlert extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;
    private final boolean multiSelect;
    private final ExtensionAlert extAlert;

    private static final Logger LOGGER = LogManager.getLogger(PopupMenuItemAlert.class);

    public PopupMenuItemAlert(String label) {
        this(label, false);
    }

    public PopupMenuItemAlert(String label, boolean multiSelect) {
        super(label);
        this.multiSelect = multiSelect;
        addActionListener(new PerformActionsActionListener());
        this.extAlert =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionAlert.class);
    }

    public final boolean isMultiSelect() {
        return multiSelect;
    }

    private Set<Alert> getAlertNodes() {
        if (!isMultiSelect()) {
            return extAlert.getAlertPanel().getSelectedAlert();
        }
        return extAlert.getAlertPanel().getSelectedAlerts();
    }

    protected abstract void performAction(Alert alert);

    protected void performActions(Set<Alert> alerts) {
        for (Alert alert : alerts) {
            performAction(alert);
        }
    }

    protected boolean isButtonEnabledForNumberOfSelectedAlerts(int count) {
        if (count == 0) {
            return false;
        } else if (!isMultiSelect() && count > 1) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (this.extAlert == null) {
            return false;
        }
        if ("treeAlert".equals(invoker.getName())) {
            setEnabled(
                    !this.extAlert.getAlertPanel().getTreeAlert().isRowSelected(0)
                            && isButtonEnabledForNumberOfSelectedAlerts(
                                    getNumberOfSelectedAlerts()));
            return true;
        }
        return false;
    }

    private int getNumberOfSelectedAlerts() {
        JTree treeAlert = this.extAlert.getAlertPanel().getTreeAlert();
        int count = treeAlert.getSelectionCount();
        if (count == 0) {
            return 0;
        }

        if (count == 1) {
            DefaultMutableTreeNode alertNode =
                    (DefaultMutableTreeNode) treeAlert.getSelectionPath().getLastPathComponent();
            if (alertNode.getChildCount() == 0 || !isMultiSelect()) {
                return 1;
            }
            return alertNode.getChildCount();
        }

        count = 0;
        TreePath[] paths = treeAlert.getSelectionPaths();
        for (TreePath nodePath : paths) {
            int childCount =
                    ((DefaultMutableTreeNode) nodePath.getLastPathComponent()).getChildCount();
            count +=
                    childCount != 0
                            ? childCount
                            : (treeAlert.isPathSelected(nodePath.getParentPath()) ? 0 : 1);
        }
        return count;
    }

    protected ExtensionAlert getExtensionAlert() {
        return extAlert;
    }

    private class PerformActionsActionListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent evt) {
            try {
                Set<Alert> alerts = getAlertNodes();
                performActions(alerts);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }
}
