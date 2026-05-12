package org.parosproxy.paros.extension;

import java.awt.Component;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JMenuItem;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuComponent;
import org.zaproxy.zap.view.popup.MenuWeights;

public class ExtensionPopupMenuItem extends JMenuItem implements ExtensionPopupMenuComponent {

    private static final long serialVersionUID = -5454473736753550528L;

    private int weight = MenuWeights.MENU_DEFAULT_WEIGHT;
    private int parentWeight = MenuWeights.MENU_DEFAULT_WEIGHT;

    @Deprecated(since = "2.15.0")
    public static final int ATTACK_MENU_INDEX = 0;

    @Deprecated(since = "2.15.0")
    public static final int EXCLUDE_MENU_INDEX = 1;

    @Deprecated(since = "2.15.0")
    public static final int CONTEXT_FLAG_MENU_INDEX = 1;

    @Deprecated(since = "2.15.0")
    public static final int FLAG_MENU_INDEX = 2;

    public ExtensionPopupMenuItem() {
        super();
    }

    public ExtensionPopupMenuItem(String text) {
        super(text);
    }

    public ExtensionPopupMenuItem(String text, Icon icon) {
        super(text, icon);
    }

    public ExtensionPopupMenuItem(Action action) {
        super(action);
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        return true;
    }

    @Override
    public boolean isEnableForMessageContainer(MessageContainer<?> invoker) {
        return isEnableForComponent(invoker.getComponent());
    }

    public String getParentMenuName() {
        return null;
    }

    @Override
    @Deprecated(since = "2.15.0")
    public int getMenuIndex() {
        return -1;
    }

    @Deprecated(since = "2.15.0")
    public void setMenuIndex(int menuIndex) {}

    @Override
    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getParentWeight() {
        return parentWeight;
    }

    public void setParentWeight(int parentWeight) {
        this.parentWeight = parentWeight;
    }

    @Deprecated(since = "2.15.0")
    public int getParentMenuIndex() {
        return -1;
    }

    @Deprecated(since = "2.15.0")

    public void setParentMenuIndex(int parentMenuIndex) {}

    public boolean isSubMenu() {
        return false;
    }

    public boolean isDummyItem() {
        return false;
    }

    @Override
    @Deprecated
    public boolean precedeWithSeparator() {
        return false;
    }

    @Deprecated
    public void setPrecedeWithSeparator(boolean precede) {}

    @Override
    @Deprecated
    public boolean succeedWithSeparator() {
        return false;
    }

    @Deprecated
    public void setSucceedWithSeparator(boolean succeed) {}

    @Override
    public boolean isSafe() {
        return false;
    }

    @Override
    public void dismissed(ExtensionPopupMenuComponent selectedMenuComponent) {}
}
