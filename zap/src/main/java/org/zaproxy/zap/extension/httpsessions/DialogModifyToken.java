package org.zaproxy.zap.extension.httpsessions;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;

class DialogModifyToken extends DialogAddToken {

    private static final long serialVersionUID = 182749232809064000L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("httpsessions.options.dialog.token.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("httpsessions.options.dialog.token.modify.button.confirm");

    protected DialogModifyToken(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setToken(HttpSessionToken token) {
        this.token = token;
    }

    @Override
    protected boolean validateFields() {
        if (token.getName().equals(getNormalisedName())) {
            return true;
        }
        return super.validateFields();
    }

    @Override
    protected void init() {
        getNameTextField().setText(token.getName());
        getNameTextField().discardAllEdits();

        getEnabledCheckBox().setSelected(token.isEnabled());
    }
}
