package org.zaproxy.zap.extension.anticsrf;

import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.extension.api.API;
import org.zaproxy.zap.utils.DesktopUtils;
import org.zaproxy.zap.view.popup.PopupMenuItemHistoryReferenceContainer;

public class PopupMenuGenerateForm extends PopupMenuItemHistoryReferenceContainer {

    private static final long serialVersionUID = 1L;

    public PopupMenuGenerateForm(String label) {
        super(label);
    }

    @Override
    public void performAction(HistoryReference href) {

        DesktopUtils.openUrlInBrowser(AntiCsrfAPI.getAntiCsrfFormUrl(href.getHistoryId()));
    }

    @Override
    public boolean isButtonEnabledForHistoryReference(HistoryReference href) {
        if (API.getInstance().isEnabled() && DesktopUtils.canOpenUrlInBrowser()) {
            try {
                if (HttpRequestHeader.POST.equals(href.getMethod())
                        && href.getRequestBodyLength() > 0) {
                    return true;
                }
            } catch (Exception e) {

            }
        }
        return false;
    }
}
