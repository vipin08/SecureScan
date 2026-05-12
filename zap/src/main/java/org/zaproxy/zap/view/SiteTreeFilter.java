package org.zaproxy.zap.view;

import org.parosproxy.paros.extension.history.HistoryFilter;
import org.parosproxy.paros.model.SiteNode;

public class SiteTreeFilter {

    private HistoryFilter historyFilter;
    private boolean inScope;

    public SiteTreeFilter(HistoryFilter historyFilter) {
        this.historyFilter = historyFilter;
    }

    public boolean isInScope() {
        return inScope;
    }

    public void setInScope(boolean inScope) {
        this.inScope = inScope;
    }

    public boolean matches(SiteNode node) {
        if (node.isRoot()) {
            return true;
        }

        if (inScope && !node.isIncludedInScope()) {
            return false;
        }

        if (historyFilter != null && node.getHistoryReference() != null) {
            return historyFilter.matches(node.getHistoryReference());
        }
        return false;
    }

    public String toShortString() {
        if (historyFilter != null) {
            return historyFilter.toShortString();
        }
        return "";
    }

    public String toLongString() {
        if (historyFilter != null) {
            return historyFilter.toLongString();
        }
        return "";
    }
}
