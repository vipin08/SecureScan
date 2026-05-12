package org.zaproxy.zap.extension.history;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.history.ExtensionHistory;
import org.parosproxy.paros.model.HistoryReference;
import org.zaproxy.zap.view.popup.PopupMenuItemHistoryReferenceContainer;

@SuppressWarnings("serial")
public class PopupMenuTag extends PopupMenuItemHistoryReferenceContainer {

    private static final long serialVersionUID = 1L;

    private final ExtensionHistory extension;

    public PopupMenuTag(ExtensionHistory extension) {
        super(Constant.messages.getString("history.tags.popup"));

        this.extension = extension;
    }

    @Override
    protected boolean isButtonEnabledForHistoryReference(HistoryReference historyReference) {
        return !HistoryReference.getTemporaryTypes().contains(historyReference.getHistoryType());
    }

    @Override
    public void performAction(HistoryReference href) {
        extension.showManageTagsDialog(href, href.getTags());
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
