package org.zaproxy.zap.extension.brk;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuEditBreak extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionBreak extension;

    public PopupMenuEditBreak() {
        super(Constant.messages.getString("brk.edit.popup"));
        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        extension.editUiSelectedBreakpoint();
                    }
                });
    }

    public void setExtension(ExtensionBreak extension) {
        this.extension = extension;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker.getName() != null && invoker.getName().equals(BreakpointsPanel.PANEL_NAME)) {
            return true;
        }
        return false;
    }
}
