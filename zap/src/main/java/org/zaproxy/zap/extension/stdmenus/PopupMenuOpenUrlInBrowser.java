package org.zaproxy.zap.extension.stdmenus;

import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.utils.DesktopUtils;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.popup.PopupMenuItemHttpMessageContainer;

public class PopupMenuOpenUrlInBrowser extends PopupMenuItemHttpMessageContainer {

    private static final long serialVersionUID = 1L;
    private boolean disabledToolTipSet = false;

    public PopupMenuOpenUrlInBrowser(String label) {
        super(label);
    }

    @Override
    public void performAction(HttpMessage msg) {
        if (!DesktopUtils.openUrlInBrowser(msg.getRequestHeader().getURI())) {
            View.getSingleton()
                    .showWarningDialog(Constant.messages.getString("history.browser.warning"));
        }
    }

    @Override
    protected boolean isButtonEnabledForSelectedMessages(List<HttpMessage> httpMessages) {
        if (Constant.isInContainer()
                && !Model.getSingleton()
                        .getOptionsParam()
                        .getViewParam()
                        .isAllowAppIntegrationInContainers()) {
            if (!disabledToolTipSet) {
                this.setToolTipText(Constant.messages.getString("history.browser.disabled"));
                disabledToolTipSet = true;
            }
            return false;
        }
        if (disabledToolTipSet) {
            this.setToolTipText("");
            disabledToolTipSet = false;
        }
        return super.isButtonEnabledForSelectedMessages(httpMessages);
    }

    @Override
    public boolean isEnableForInvoker(Invoker invoker, HttpMessageContainer httpMessageContainer) {
        return DesktopUtils.canOpenUrlInBrowser();
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
