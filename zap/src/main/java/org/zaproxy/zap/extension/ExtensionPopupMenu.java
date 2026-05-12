package org.zaproxy.zap.extension;

import java.awt.Component;
import javax.swing.JMenu;
import org.parosproxy.paros.control.Control;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuComponent;
import org.zaproxy.zap.view.popup.MenuWeights;
import org.zaproxy.zap.view.popup.PopupMenuUtils;

public class ExtensionPopupMenu extends JMenu implements ExtensionPopupMenuComponent {

    private int weight = MenuWeights.MENU_DEFAULT_WEIGHT;
    private static final long serialVersionUID = 1925623776527543421L;

    public ExtensionPopupMenu() {
        super();
    }

    public ExtensionPopupMenu(String text) {
        super(text);
    }

    @Deprecated(since = "2.15.0")
    public void setOrderChildren(boolean orderChildren) {}

    @Deprecated(since = "2.15.0")
    public boolean isOrderChildren() {
        return false;
    }

    @Override
    public boolean isEnableForComponent(Component invoker) {
        return processExtensionPopupChildren(PopupMenuUtils.getPopupMenuInvokerWrapper(invoker));
    }

    protected boolean processExtensionPopupChildren(
            PopupMenuUtils.PopupMenuInvokerWrapper invokerWrapper) {
        boolean childEnable = false;
        Control.Mode mode = Control.getSingleton().getMode();
        for (int i = 0; i < getMenuComponentCount(); ++i) {
            Component menuComponent = getMenuComponent(i);
            if (PopupMenuUtils.isExtensionPopupMenuComponent(menuComponent)) {
                ExtensionPopupMenuComponent extensionMenuComponent =
                        (ExtensionPopupMenuComponent) menuComponent;
                boolean enable = invokerWrapper.isEnable(extensionMenuComponent);

                if (enable && !extensionMenuComponent.isSafe() && mode.equals(Control.Mode.safe)) {
                    menuComponent.setEnabled(false);
                    continue;
                }

                if (enable) {
                    childEnable = true;
                }
                menuComponent.setVisible(enable);
            }
        }

        PopupMenuUtils.removeTopAndBottomSeparators(this);

        return childEnable;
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
    public int getParentMenuIndex() {
        return -1;
    }

    public int getParentWeight() {
        return MenuWeights.MENU_DEFAULT_WEIGHT;
    }

    public boolean isSubMenu() {
        return false;
    }

    @Override
    @Deprecated(since = "2.15.0")
    public boolean precedeWithSeparator() {
        return false;
    }

    @Override
    @Deprecated(since = "2.15.0")
    public boolean succeedWithSeparator() {
        return false;
    }

    @Override
    public boolean isSafe() {
        return true;
    }

    @Override
    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    @Override
    public void dismissed(ExtensionPopupMenuComponent selectedMenuComponent) {
        for (int i = 0; i < getMenuComponentCount(); ++i) {
            Component menuComponent = getMenuComponent(i);
            if (PopupMenuUtils.isExtensionPopupMenuComponent(menuComponent)) {
                ((ExtensionPopupMenuComponent) menuComponent).dismissed(selectedMenuComponent);
            }
        }
    }
}
