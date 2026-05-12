package org.zaproxy.zap.extension.httpsessions;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuUnsetActiveSession extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionHttpSessions extension;

    public PopupMenuUnsetActiveSession() {
        super(Constant.messages.getString("httpsessions.popup.session.active.unset"));
        initialize();
    }

    public void setExtension(ExtensionHttpSessions extension) {
        this.extension = extension;
    }

    private void initialize() {
        this.addActionListener(
                new java.awt.event.ActionListener() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {

                        HttpSessionsPanel panel = extension.getHttpSessionsPanel();
                        HttpSessionsSite site = panel.getCurrentHttpSessionSite();
                        if (site == null) return;

                        site.unsetActiveSession();
                    }
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {

        if (invoker.getName() != null && invoker.getName().equals(HttpSessionsPanel.PANEL_NAME)) {
            HttpSession item = extension.getHttpSessionsPanel().getSelectedSession();
            if (item != null) {
                if (item.isActive()) return true;
                else return false;
            }
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
