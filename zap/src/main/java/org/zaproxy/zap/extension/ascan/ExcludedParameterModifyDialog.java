package org.zaproxy.zap.extension.ascan;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.core.scanner.ScannerParamFilter;

class ExcludedParameterModifyDialog extends ExcludedParameterAddDialog {

    private static final long serialVersionUID = 1L;
    private static final String DIALOG_TITLE =
            Constant.messages.getString("variant.options.excludedparam.dialog.token.modify.title");
    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString(
                    "variant.options.excludedparam.dialog.token.modify.button.confirm");

    protected ExcludedParameterModifyDialog(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setToken(ScannerParamFilter token) {
        this.token = token;
    }

    @Override
    protected boolean validateName(String tokenName) {
        if (token.getParamName().equals(tokenName)) {
            return true;
        }

        return super.validateName(tokenName);
    }

    @Override
    protected void init() {
        getNameTextField().setText(token.getParamName());
        getNameTextField().discardAllEdits();
        getUrlTextField().setText(token.getWildcardedUrl());
        getUrlTextField().discardAllEdits();
        getWhereComboField().setSelectedItem(token.getTypeString());
    }
}
