package org.parosproxy.paros.extension.option;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.network.DomainMatcher;

@Deprecated
class DialogModifyProxyExcludedDomain extends DialogAddProxyExcludedDomain {

    private static final long serialVersionUID = -4031122965844883255L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("conn.options.proxy.excluded.domain.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("conn.options.proxy.excluded.domain.modify.button.confirm");

    protected DialogModifyProxyExcludedDomain(Dialog owner) {
        super(owner, DIALOG_TITLE);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setProxyExcludedDomain(DomainMatcher excludedDomain) {
        this.proxyExcludedDomain = excludedDomain;
    }

    @Override
    protected void init() {
        getDomainTextField().setText(proxyExcludedDomain.getValue());
        getDomainTextField().discardAllEdits();

        getRegexCheckBox().setSelected(proxyExcludedDomain.isRegex());

        getEnabledCheckBox().setSelected(proxyExcludedDomain.isEnabled());
    }
}
