package org.zaproxy.zap.extension.api;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.network.DomainMatcher;

class DialogModifyPermittedAddress extends DialogAddPermittedAddress {

    private static final long serialVersionUID = -4031122965844883255L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("api.options.addr.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("api.options.addr.modify.button.confirm");

    protected DialogModifyPermittedAddress(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setAddress(DomainMatcher addr) {
        this.address = addr;
    }

    @Override
    protected void init() {
        getAddressTextField().setText(address.getValue());
        getAddressTextField().discardAllEdits();

        getRegexCheckBox().setSelected(address.isRegex());

        getEnabledCheckBox().setSelected(address.isEnabled());
    }
}
