package org.zaproxy.zap.view.popup;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JMenuItem;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SiteNode;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.model.Context;

@SuppressWarnings("serial")
public class PopupMenuItemContextInclude extends PopupMenuItemSiteNodeContainer {

    private static final long serialVersionUID = 3790264690466717219L;

    private List<ExtensionPopupMenuItem> subMenus = new ArrayList<>();

    public PopupMenuItemContextInclude() {
        super("IncludeInContextX", true);
    }

    @Override
    public String getParentMenuName() {
        return Constant.messages.getString("context.include.popup");
    }

    @Override
    public boolean isSubMenu() {
        return true;
    }

    @Override
    public boolean isDummyItem() {
        return true;
    }

    @Override
    public void performAction(SiteNode sn) {

    }

    @Override
    public boolean isButtonEnabledForSiteNode(SiteNode sn) {
        reCreateSubMenu();

        return false;
    }

    protected void reCreateSubMenu() {
        final List<JMenuItem> mainPopupMenuItems = View.getSingleton().getPopupList();
        for (ExtensionPopupMenuItem menu : subMenus) {
            mainPopupMenuItems.remove(menu);
        }
        subMenus.clear();

        Session session = Model.getSingleton().getSession();
        List<Context> contexts = session.getContexts();
        for (Context context : contexts) {
            ExtensionPopupMenuItem piicm = createPopupIncludeInContextMenu(context);
            mainPopupMenuItems.add(piicm);
            this.subMenus.add(piicm);
        }

        ExtensionPopupMenuItem piicm = createPopupIncludeInContextMenu(this.getWeight());
        mainPopupMenuItems.add(piicm);
        this.subMenus.add(piicm);
    }

    @Deprecated(forRemoval = true, since = "2.16.0")
    protected ExtensionPopupMenuItem createPopupIncludeInContextMenu() {
        return new PopupMenuItemIncludeInContext();
    }

    protected ExtensionPopupMenuItem createPopupIncludeInContextMenu(int weight) {
        return new PopupMenuItemIncludeInContext(weight);
    }

    protected ExtensionPopupMenuItem createPopupIncludeInContextMenu(Context context) {
        return new PopupMenuItemIncludeInContext(context);
    }

    @Override
    public boolean isSafe() {
        return true;
    }
}
