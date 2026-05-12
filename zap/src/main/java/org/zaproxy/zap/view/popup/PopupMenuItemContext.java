package org.zaproxy.zap.view.popup;

import org.parosproxy.paros.Constant;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.messagecontainer.http.HttpMessageContainer;

@SuppressWarnings("serial")
public abstract class PopupMenuItemContext extends PopupMenuItemSiteNodeContainer {

    private static final long serialVersionUID = 2282358266003940700L;

    private Context context;
    private String parentMenu;

    public PopupMenuItemContext() {
        super(Constant.messages.getString("context.new.title"), true);
        this.context = null;
    }

    public PopupMenuItemContext(Context context, String parentMenu, String name) {
        super(name, true);
        this.context = context;
        this.parentMenu = parentMenu;
    }

    @Override
    public String getParentMenuName() {
        return parentMenu;
    }

    @Override
    public boolean isSubMenu() {
        return true;
    }

    @Override
    protected boolean isEnableForInvoker(
            Invoker invoker, HttpMessageContainer httpMessageContainer) {
        if (invoker == Invoker.SITES_PANEL || invoker == Invoker.HISTORY_PANEL) {
            return true;
        }
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }

    protected Context getContext() {
        return this.context;
    }
}
