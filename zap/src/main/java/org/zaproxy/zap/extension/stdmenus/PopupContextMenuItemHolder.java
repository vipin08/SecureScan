package org.zaproxy.zap.extension.stdmenus;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JMenuItem;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuMessageContainer;
import org.zaproxy.zap.view.popup.PopupMenuItemContext;

@SuppressWarnings("serial")
public abstract class PopupContextMenuItemHolder extends ExtensionPopupMenuMessageContainer {

    private static final long serialVersionUID = 2976582263073602339L;

    private String parentName;

    private List<ExtensionPopupMenuItem> subMenuItems = null;

    private boolean visibleItself;

    public PopupContextMenuItemHolder(String label, String parentName) {
        super(label);
        this.parentName = parentName;
        this.visibleItself = true;
    }

    public PopupContextMenuItemHolder(String parentName) {
        super("ContextMenuItemHolder");
        this.parentName = parentName;
        this.visibleItself = false;
    }

    @Override
    public String getParentMenuName() {
        return this.parentName;
    }

    @Override
    public boolean isSubMenu() {
        return true;
    }

    private List<ExtensionPopupMenuItem> getSubmenuItems() {
        if (subMenuItems == null) subMenuItems = new ArrayList<>();
        return subMenuItems;
    }

    @Override
    public boolean isEnableForMessageContainer(MessageContainer<?> invoker) {
        resetMenu();

        if (visibleItself) {
            return super.isEnableForMessageContainer(invoker);
        }
        return false;
    }

    private void resetMenu() {
        final List<JMenuItem> mainPopupMenuItems = View.getSingleton().getPopupList();

        if (visibleItself) this.removeAll();
        else {
            for (ExtensionPopupMenuItem menu : getSubmenuItems()) {
                mainPopupMenuItems.remove(menu);
            }
            subMenuItems.clear();
        }

        Session session = Model.getSingleton().getSession();
        List<Context> contexts = session.getContexts();
        for (Context context : contexts) {
            ExtensionPopupMenuItem piicm;
            if (visibleItself) {
                piicm = getPopupContextMenu(context, this.getText());
                this.add(piicm);
            } else {
                piicm = getPopupContextMenu(context, this.parentName);
                mainPopupMenuItems.add(piicm);
                subMenuItems.add(piicm);
            }
        }
    }

    public abstract ExtensionPopupMenuItem getPopupContextMenu(Context context, String parentName);
}
