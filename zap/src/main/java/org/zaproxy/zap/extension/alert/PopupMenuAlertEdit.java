package org.zaproxy.zap.extension.alert;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.Alert;

@SuppressWarnings("serial")
public class PopupMenuAlertEdit extends PopupMenuItemAlert {

    private static final long serialVersionUID = 1L;

    private final ExtensionAlert extension;

    public PopupMenuAlertEdit(ExtensionAlert extension) {
        super(Constant.messages.getString("scanner.edit.popup"));

        this.extension = extension;
    }

    @Override
    protected void performAction(Alert alert) {
        extension.showAlertEditDialog(alert);
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
