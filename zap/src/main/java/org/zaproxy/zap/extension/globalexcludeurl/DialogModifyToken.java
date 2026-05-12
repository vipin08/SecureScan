package org.zaproxy.zap.extension.globalexcludeurl;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;

@SuppressWarnings("removal")
@Deprecated(since = "2.13.0", forRemoval = true)
class DialogModifyToken extends DialogAddToken {

    private static final long serialVersionUID = 6675509994290748494L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("options.globalexcludeurl.dialog.token.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString(
                    "options.globalexcludeurl.dialog.token.modify.button.confirm");

    protected DialogModifyToken(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setToken(GlobalExcludeURLParamToken token) {
        this.token = token;
    }

    @Override
    protected boolean validateFields() {
        if (token.getRegex().equals(getRegexTextField().getText())) {
            return true;
        }
        return super.validateFields();
    }

    @Override
    protected void init() {
        getRegexTextField().setText(token.getRegex());
        getRegexTextField().discardAllEdits();

        getEnabledCheckBox().setSelected(token.isEnabled());
        getDescTextField().setText(token.getDescription());
        getDescTextField().discardAllEdits();
    }
}
