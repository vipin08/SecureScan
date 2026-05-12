package org.zaproxy.zap.extension.stdmenus;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JMenuItem;
import org.apache.logging.log4j.LogManager;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.users.ContextUserAuthManager;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuMessageContainer;

@SuppressWarnings("serial")
public abstract class PopupUserMenuItemHolder extends ExtensionPopupMenuMessageContainer {

    private static final long serialVersionUID = 4454384312614225721L;

    private String parentName;

    private List<ExtensionPopupMenuItem> subMenuItems = null;

    private boolean visibleItself;

    private ExtensionUserManagement extensionUserAuth;

    public PopupUserMenuItemHolder(String label, String parentName) {
        super(label);
        this.parentName = parentName;
        this.visibleItself = true;

        extensionUserAuth =
                Control.getSingleton()
                        .getExtensionLoader()
                        .getExtension(ExtensionUserManagement.class);
        if (extensionUserAuth == null || !extensionUserAuth.isEnabled()) {
            LogManager.getLogger(PopupUserMenuItemHolder.class)
                    .warn(
                            "{} is not enabled but is required for getting info about Users.",
                            ExtensionUserManagement.class);
            extensionUserAuth = null;
        }
    }

    public PopupUserMenuItemHolder(String parentName) {
        super("UserMenuItemHolder");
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

        if (extensionUserAuth == null) {
            return false;
        }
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
            ContextUserAuthManager manager =
                    extensionUserAuth.getContextUserAuthManager(context.getId());

            for (User user : manager.getUsers()) {
                ExtensionPopupMenuItem piicm;
                if (visibleItself) {
                    piicm = getPopupUserMenu(context, user, this.getText());
                    this.add(piicm);
                } else {
                    piicm = getPopupUserMenu(context, user, this.parentName);
                    mainPopupMenuItems.add(piicm);
                    subMenuItems.add(piicm);
                }
            }
        }
    }

    public abstract PopupUserMenu getPopupUserMenu(Context context, User user, String parentName);
}
