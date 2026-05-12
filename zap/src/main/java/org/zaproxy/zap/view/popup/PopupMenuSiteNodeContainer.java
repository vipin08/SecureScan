package org.zaproxy.zap.view.popup;

import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;

public class PopupMenuSiteNodeContainer extends PopupMenuHistoryReferenceContainer {

    private static final long serialVersionUID = -7761982452884675034L;

    public PopupMenuSiteNodeContainer(String label) {
        super(label);
    }

    public PopupMenuSiteNodeContainer(String label, boolean multiSelect) {
        super(label, multiSelect);
    }

    @Override
    protected boolean isButtonEnabledForHistoryReference(HistoryReference historyReference) {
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
}
