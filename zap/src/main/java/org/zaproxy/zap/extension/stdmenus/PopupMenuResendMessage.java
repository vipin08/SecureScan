package org.zaproxy.zap.extension.stdmenus;

import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.popup.PopupMenuItemHttpMessageContainer;

@Deprecated
@SuppressWarnings("serial")
public class PopupMenuResendMessage extends PopupMenuItemHttpMessageContainer {

    private static final long serialVersionUID = 1L;
    private final ExtensionHistory extension;

    public PopupMenuResendMessage(String label, ExtensionHistory extension) {
        super(label);
        this.extension = extension;
    }

    @Override
    public void performAction(HttpMessage msg) {
        org.parosproxy.paros.extension.manualrequest.ManualRequestEditorDialog dialog =
                extension.getResendDialog();

        dialog.setMessage(msg.cloneRequest());
        dialog.setVisible(true);
    }
}
