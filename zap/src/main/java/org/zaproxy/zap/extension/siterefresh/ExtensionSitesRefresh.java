package org.zaproxy.zap.extension.siterefresh;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;

public class ExtensionSitesRefresh extends ExtensionAdaptor {

    private static final String NAME = "ExtensionSitesRefresh";

    private PopupMenuSitesRefresh popupMenuSitesRefresh = null;

    public ExtensionSitesRefresh() {
        super(NAME);
        this.setOrder(1000); 
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);
        if (getView() != null) {
            extensionHook.getHookMenu().addPopupMenuItem(getPopupMenuSitesRefresh());
        }
    }

    private PopupMenuSitesRefresh getPopupMenuSitesRefresh() {
        if (popupMenuSitesRefresh == null) {
            popupMenuSitesRefresh = new PopupMenuSitesRefresh();
        }
        return popupMenuSitesRefresh;
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("siterefresh.name");
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("siterefresh.desc");
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
