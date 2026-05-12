package org.zaproxy.zap.extension.stdmenus;

import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;
import org.zaproxy.zap.view.popup.PopupMenuItemSiteNodeContainer;

@SuppressWarnings("serial")
public abstract class PopupUserMenu extends PopupMenuItemSiteNodeContainer {

    private static final long serialVersionUID = 1608127089952566119L;

    private User user;

    private String parentMenuName;

    private Context context;

    public PopupUserMenu(Context context, User user, String parentMenu) {
        super(context.getName() + ": " + user.getName(), true);
        this.user = user;
        this.parentMenuName = parentMenu;
        this.context = context;
        if (!user.isEnabled()) this.setText(this.getText() + " (disabled)");
    }

    @Override
    protected boolean isButtonEnabledForSiteNode(SiteNode siteNode) {
        return this.user.isEnabled() && context.isInContext(siteNode);
    }

    @Override
    public String getParentMenuName() {
        return parentMenuName;
    }

    @Override
    public boolean isSubMenu() {
        return true;
    }

    @Override
    protected boolean isEnableForInvoker(
            Invoker invoker, HttpMessageContainer httpMessageContainer) {
        switch (invoker) {
            case ALERTS_PANEL:
            case ACTIVE_SCANNER_PANEL:
            case FORCED_BROWSE_PANEL:
            case FUZZER_PANEL:
                return false;
            case HISTORY_PANEL:
            case SITES_PANEL:
            case SEARCH_PANEL:
            default:
                return true;
        }
    }

    @Override
    public boolean isSafe() {
        return true;
    }

    public User getUser() {
        return user;
    }

    public Context getContext() {
        return context;
    }
}
