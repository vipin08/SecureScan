package org.zaproxy.zap.extension.httpsessions;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuSetActiveSession extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionHttpSessions extension;

    public PopupMenuSetActiveSession() {
        super(Constant.messages.getString("httpsessions.popup.session.active.set"));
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

                        HttpSession item = panel.getSelectedSession();
                        site.setActiveSession(item);
                    }
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {

        if (invoker.getName() != null && invoker.getName().equals(HttpSessionsPanel.PANEL_NAME)) {
            HttpSession item = extension.getHttpSessionsPanel().getSelectedSession();
            if (item != null) {
                if (item.isActive()) return false;
                else return true;
            }
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
