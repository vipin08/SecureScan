package org.zaproxy.zap.extension.pscan;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;

@SuppressWarnings("removal")
@Deprecated(forRemoval = true, since = "2.16.0")
class DialogModifyAutoTagScanner extends DialogAddAutoTagScanner {

    private static final long serialVersionUID = 6536266615593275432L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("pscan.options.dialog.scanner.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("pscan.options.dialog.scanner.modify.button.confirm");

    protected DialogModifyAutoTagScanner(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setApp(org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner app) {
        this.scanner = app;
    }

    @Override
    protected boolean validateName(String name) {
        if (scanner.getName().equals(name)) {
            return true;
        }
        return super.validateName(name);
    }

    @Override
    protected void init() {
        getNameTextField().setText(scanner.getName());
        getNameTextField().discardAllEdits();

        getConfigurationTextField().setText(scanner.getConf());
        getConfigurationTextField().discardAllEdits();

        getRequestUrlRegexTextField().setText(scanner.getRequestUrlRegex());
        getRequestUrlRegexTextField().discardAllEdits();

        getRequestHeaderRegexTextField().setText(scanner.getRequestHeaderRegex());
        getRequestHeaderRegexTextField().discardAllEdits();

        getResponseHeaderRegexTextField().setText(scanner.getResponseHeaderRegex());
        getResponseHeaderRegexTextField().discardAllEdits();

        getResponseBodyRegexTextField().setText(scanner.getResponseBodyRegex());
        getResponseBodyRegexTextField().discardAllEdits();

        getEnabledCheckBox().setSelected(scanner.isEnabled());
    }
}
