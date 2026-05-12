package org.zaproxy.zap.extension.params;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.network.HtmlParameter;

@SuppressWarnings("serial")
public class PopupMenuAddSession extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionParams extension;

    public PopupMenuAddSession() {
        super(Constant.messages.getString("params.session.add.popup"));
        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {

                        extension.addSessionToken();
                    }
                });
    }

    public void setExtension(ExtensionParams extension) {
        this.extension = extension;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker.getName() != null && invoker.getName().equals(ParamsPanel.PANEL_NAME)) {
            if (!extension.getParamsPanel().isOnlyOneParamSelected()) {
                this.setEnabled(false);
                return true;
            }

            HtmlParameterStats item = extension.getParamsPanel().getSelectedParam();

            if (item != null) {
                if (HtmlParameter.Type.cookie.equals(item.getType())) {
                    if (!item.getFlags().contains(HtmlParameter.Flags.session.name())) {
                        this.setEnabled(true);
                        return true;
                    }
                    return false;
                }
                this.setEnabled(false);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
