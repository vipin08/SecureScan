package org.zaproxy.zap.extension.proxies;

import java.awt.Dialog;
import org.parosproxy.paros.Constant;

@Deprecated
class DialogModifyProxy extends DialogAddProxy {

    private static final long serialVersionUID = 6675509994290748494L;

    private static final String DIALOG_TITLE =
            Constant.messages.getString("options.proxy.dialog.proxy.modify.title");

    private static final String CONFIRM_BUTTON_LABEL =
            Constant.messages.getString("options.proxy.dialog.proxy.modify.button.confirm");

    protected DialogModifyProxy(Dialog owner, ExtensionProxies extension) {
        super(owner, DIALOG_TITLE, extension);
        setConfirmButtonEnabled(true);
    }

    @Override
    protected String getConfirmButtonLabel() {
        return CONFIRM_BUTTON_LABEL;
    }

    public void setProxy(ProxiesParamProxy paramProxy) {
        this.proxy = paramProxy;
        this.proxyPanel.setProxy(proxy);
    }

    @Override
    protected boolean validateFields() {
        ProxiesParamProxy testProxy = proxyPanel.getProxy();
        if (ExtensionProxies.isSameAddress(testProxy.getAddress(), proxy.getAddress())
                && testProxy.getPort() == proxy.getPort()) {

            return true;
        }
        return super.validateFields();
    }

    @Override
    protected void init() {
        this.setProxy(proxy);
    }
}
