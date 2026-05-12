package org.zaproxy.zap.extension.httpsessions;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuRemoveSession extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionHttpSessions extension;

    public PopupMenuRemoveSession() {
        super(Constant.messages.getString("httpsessions.popup.session.remove"));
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
                        site.removeHttpSession(item);
                    }
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (HttpSessionsPanel.PANEL_NAME.equals(invoker.getName())) {
            setEnabled(extension.getHttpSessionsPanel().getSelectedSession() != null);
            return true;
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
