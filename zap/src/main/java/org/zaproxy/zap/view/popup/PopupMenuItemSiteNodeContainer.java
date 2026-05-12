package org.zaproxy.zap.view.popup;

import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;

public abstract class PopupMenuItemSiteNodeContainer
        extends PopupMenuItemHistoryReferenceContainer {

    private static final long serialVersionUID = 4148503304180003730L;

    public PopupMenuItemSiteNodeContainer(String label) {
        this(label, false);
    }

    public PopupMenuItemSiteNodeContainer(String label, boolean multiSelect) {
        super(label, multiSelect);
    }

    @Override
    protected final boolean isButtonEnabledForHistoryReference(HistoryReference historyReference) {
        final SiteNode siteNode = getSiteNode(historyReference);
        if (siteNode != null && !isButtonEnabledForSiteNode(siteNode)) {
            return false;
        }
        return true;
    }

    protected static SiteNode getSiteNode(HistoryReference historyReference) {
        SiteNode sn = historyReference.getSiteNode();
        if (sn == null) {
            sn =
                    Model.getSingleton()
                            .getSession()
                            .getSiteTree()
                            .getSiteNode(historyReference.getHistoryId());
        }
        return sn;
    }

    protected boolean isButtonEnabledForSiteNode(SiteNode siteNode) {
        return true;
    }

    @Override
    protected final void performAction(HistoryReference historyReference) {
        final SiteNode siteNode = getSiteNode(historyReference);
        if (siteNode != null) {
            performAction(siteNode);
        }
    }

    protected abstract void performAction(SiteNode siteNode);
}
