package org.zaproxy.zap.extension.params;

import java.awt.Component;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;

@SuppressWarnings("serial")
public class PopupMenuParamSearch extends ExtensionPopupMenuItem {

    private static final long serialVersionUID = 1L;

    private ExtensionParams extension;

    public PopupMenuParamSearch() {
        super(Constant.messages.getString("params.search.popup"));
        this.addActionListener(
                new java.awt.event.ActionListener() {

                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        extension.searchForSelectedParam();
                    }
                });
    }

    public void setExtension(ExtensionParams extension) {
        this.extension = extension;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        if (invoker.getName() != null && invoker.getName().equals(ParamsPanel.PANEL_NAME)) {
            this.setEnabled(extension.getParamsPanel().isOnlyOneParamSelected());
            return true;
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
