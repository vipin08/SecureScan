package org.zaproxy.zap.extension.brk;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuRemove extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;
    private ExtensionBreak extension = null;

    public PopupMenuRemove() {
        super(Constant.messages.getString("brk.remove.popup"));

        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        extension.removeUiSelectedBreakpoint();
                    }
                });
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker.getName() != null && invoker.getName().equals(BreakpointsPanel.PANEL_NAME)) {
            this.setEnabled(true);
            return true;
        }
        return false;
    }

    void setExtension(ExtensionBreak extension) {
        this.extension = extension;
    }
}
