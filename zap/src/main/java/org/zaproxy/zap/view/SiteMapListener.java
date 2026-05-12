package org.zaproxy.zap.view;

import org.parosproxy.paros.model.SiteNode;

public interface SiteMapListener {

    void nodeSelected(SiteNode node);

    void onReturnNodeRendererComponent(
            SiteMapTreeCellRenderer component, boolean leaf, SiteNode value);
}
