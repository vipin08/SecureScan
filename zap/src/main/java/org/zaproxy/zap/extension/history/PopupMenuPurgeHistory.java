package org.zaproxy.zap.extension.history;

import java.util.List;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.popup.PopupMenuItemHistoryReferenceContainer;

@SuppressWarnings("serial")
public class PopupMenuPurgeHistory extends PopupMenuItemHistoryReferenceContainer {

    private static final long serialVersionUID = -155358408946131183L;

    private final ExtensionHistory extension;

    public PopupMenuPurgeHistory(ExtensionHistory extension) {
        super(Constant.messages.getString("history.purge.popup"), true);

        this.extension = extension;
        setAccelerator(extension.getView().getDefaultDeleteKeyStroke());
    }

    @Override
    public boolean isEnableForInvoker(Invoker invoker, HttpMessageContainer httpMessageContainer) {
        return (invoker == Invoker.HISTORY_PANEL);
    }

    @Override
    public void performHistoryReferenceActions(List<HistoryReference> hrefs) {
        extension.purgeHistory(hrefs);
    }

    @Override
    public void performAction(HistoryReference href) {

    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
