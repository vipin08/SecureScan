package org.zaproxy.zap.extension.stdmenus;

import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.SiteNode;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.popup.PopupMenuItemIncludeInContext;

class PopupMenuItemIncludeSiteInContext extends PopupMenuItemIncludeInContext {

    private static final long serialVersionUID = 1L;

    PopupMenuItemIncludeSiteInContext() {
        super();
    }

    PopupMenuItemIncludeSiteInContext(Context context) {
        super(context);
    }

    @Override
    public String getParentMenuName() {
        return Constant.messages.getString("context.includesite.popup");
    }

    @Override
    protected String createRegex(SiteNode sn) throws DatabaseException {
        while (sn.getParent().getParent() != null) {
            sn = sn.getParent();
        }
        return super.createRegex(sn);
    }
}
