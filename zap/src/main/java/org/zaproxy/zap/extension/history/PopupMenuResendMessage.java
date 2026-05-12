package org.zaproxy.zap.extension.history;

import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.view.popup.PopupMenuItemHttpMessageContainer;

@Deprecated
@SuppressWarnings("serial")
public class PopupMenuResendMessage extends PopupMenuItemHttpMessageContainer {

    private static final long serialVersionUID = 1L;
    private ExtensionHistory extension = null;

    public PopupMenuResendMessage(String label) {
        super(label);
    }

    @Override
    public void performAction(HttpMessage msg) {
        org.parosproxy.paros.extension.manualrequest.ManualRequestEditorDialog dialog =
                extension.getResendDialog();

        dialog.setMessage(msg.cloneRequest());
        dialog.setVisible(true);
    }

    public void setExtension(ExtensionHistory extension) {
        this.extension = extension;
    }
}
