package org.parosproxy.paros.view;

import java.awt.Component;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.extension.ExtensionHookMenu;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.zaproxy.zap.extension.ExtensionPopupMenu;
import org.zaproxy.zap.extension.history.PopupMenuPurgeSites;
import org.zaproxy.zap.view.messagecontainer.MessageContainer;
import org.zaproxy.zap.view.popup.ExtensionPopupMenuComponent;
import org.zaproxy.zap.view.popup.MenuWeights;
import org.zaproxy.zap.view.popup.PopupMenuUtils;
import org.zaproxy.zap.view.popup.PopupMenuUtils.PopupMenuInvokerWrapper;

@SuppressWarnings("serial")
public class MainPopupMenu extends JPopupMenu {

    private static final long serialVersionUID = -3021348328961418293L;

    private List<JMenuItem> itemList = null;
    private PopupMenuPurgeSites popupMenuPurgeSites = null;

    Map<String, ExtensionPopupMenu> superMenus = new HashMap<>();
    View view = null;
    private static final Logger LOGGER = LogManager.getLogger(MainPopupMenu.class);

    private MenuSelectionChangeListener menuSelectionChangeListener;

    private MenuElement[] pathSelectedMenu;

    public MainPopupMenu(View view) {
        super();
        initialize();
        this.view = view;
    }

    public MainPopupMenu(String arg0, View view) {
        super(arg0);
        this.view = view;
    }

    public MainPopupMenu(List<JMenuItem> itemList, View view) {
        this(view);
        this.itemList = itemList;
        Collections.sort(this.itemList, (o1, o2) -> Integer.compare(getWeight(o2), getWeight(o1)));
    }

    private static int getWeight(Component component) {
        if (component instanceof ExtensionPopupMenuComponent) {
            return ((ExtensionPopupMenuComponent) component).getWeight();
        }
        return MenuWeights.MENU_DEFAULT_WEIGHT;
    }

    private void initialize() {

        this.add(getPopupMenuPurgeSites(MenuWeights.MENU_DELETE_WEIGHT));

        this.menuSelectionChangeListener = new MenuSelectionChangeListener();
        addPopupMenuListener(new MenuSelectionListenerInstaller());
    }

    public void show(final MessageContainer<?> invoker, final int x, final int y) {
        showImpl(PopupMenuUtils.getPopupMenuInvokerWrapper(invoker), x, y);
    }

    @Override
    public synchronized void show(Component invoker, int x, int y) {
        showImpl(PopupMenuUtils.getPopupMenuInvokerWrapper(invoker), x, y);
    }

    private synchronized void showImpl(PopupMenuInvokerWrapper invoker, final int x, final int y) {
        for (int i = 0; i < getComponentCount(); i++) {
            final Component component = getComponent(i);
            try {
                if (component != null && component instanceof ExtensionPopupMenuItem) {
                    ExtensionPopupMenuItem menuItem = (ExtensionPopupMenuItem) component;
                    menuItem.setVisible(invoker.isEnable(menuItem));

                    if (Control.getSingleton().getMode().equals(Mode.safe) && !menuItem.isSafe()) {

                        menuItem.setEnabled(false);
                    }
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        for (int i = 0; i < itemList.size(); i++) {
            final JMenuItem menuItem = itemList.get(i);
            if (menuItem instanceof ExtensionPopupMenuItem) {
                handleMenuItem(invoker, (ExtensionPopupMenuItem) menuItem);
            } else if (menuItem instanceof ExtensionPopupMenu) {
                ExtensionPopupMenu item = (ExtensionPopupMenu) menuItem;
                handleMenu(invoker, item);
            }
        }

        int lastWeight = 0;
        for (int i = getComponentCount() - 1; i >= 1; i--) {
            Component c = this.getComponent(i);
            int thisWeight = getWeight(c) / 100;
            if (lastWeight != thisWeight) {
                add(new JPopupMenu.Separator(), i + 1);
                lastWeight = thisWeight;
            }
        }
        PopupMenuUtils.removeTopAndBottomSeparators(this);

        if (PopupMenuUtils.isAtLeastOneChildComponentVisible(this)) {
            super.show(invoker.getComponent(), x, y);
        }
    }

    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
        if (!b) {
            ExtensionPopupMenuComponent selectedMenuComponent = null;
            if (pathSelectedMenu != null) {
                MenuElement selectedMenuElement = pathSelectedMenu[pathSelectedMenu.length - 1];
                if (PopupMenuUtils.isExtensionPopupMenuComponent(selectedMenuElement)) {
                    selectedMenuComponent = (ExtensionPopupMenuComponent) selectedMenuElement;
                }
                pathSelectedMenu = null;
            }

            for (int i = 0; i < getComponentCount(); i++) {
                Component component = getComponent(i);
                if (PopupMenuUtils.isExtensionPopupMenuComponent(component)) {
                    ((ExtensionPopupMenuComponent) component).dismissed(selectedMenuComponent);
                }
            }
        }
    }

    private void handleMenuItem(
            PopupMenuInvokerWrapper popupMenuInvoker, ExtensionPopupMenuItem menuItem) {
        try {
            if (menuItem == ExtensionHookMenu.POPUP_MENU_SEPARATOR) {

            } else {
                if (popupMenuInvoker.isEnable(menuItem)) {
                    if (menuItem.isSubMenu()) {
                        final JMenu superMenu =
                                getSuperMenu(
                                        menuItem.getParentMenuName(), menuItem.getParentWeight());
                        if (menuItem.isDummyItem()) {

                            superMenu.setEnabled(false);
                        } else {
                            superMenu.add(menuItem);
                            superMenu.setEnabled(true);
                        }

                    } else {
                        addMenuItem(menuItem, menuItem.getWeight());
                    }
                }
            }
            if (Control.getSingleton().getMode().equals(Mode.safe) && !menuItem.isSafe()) {

                menuItem.setEnabled(false);
            }

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    private void handleMenu(PopupMenuInvokerWrapper popupMenuInvoker, ExtensionPopupMenu menu) {
        try {
            if (popupMenuInvoker.isEnable(menu)) {
                if (menu.isSubMenu()) {
                    final JMenu superMenu =
                            getSuperMenu(menu.getParentMenuName(), menu.getParentWeight());
                    superMenu.add(menu);

                } else {
                    addMenuItem(menu, menu.getWeight());
                }
                if (Control.getSingleton().getMode().equals(Mode.safe) && !menu.isSafe()) {

                    menu.setEnabled(false);
                }
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    private ExtensionPopupMenu getSuperMenu(String name, int weight) {
        ExtensionPopupMenu superMenu = superMenus.get(name);
        if (superMenu == null) {

            superMenu =
                    new ExtensionPopupMenu(name) {

                        private static final long serialVersionUID = 6825880451078204378L;

                        @Override
                        public boolean isEnableForComponent(Component invoker) {
                            return true;
                        }
                    };
            superMenus.put(name, superMenu);
            superMenu.setWeight(weight);
            addMenuItem(superMenu, weight);
        }
        return superMenu;
    }

    private void addMenuItem(JMenuItem menuItem, int weight) {
        int newIndex = -1;
        if (weight > 0) {
            for (int i = 0; i < getComponentCount(); i++) {
                Component c = this.getComponent(i);
                if (weight > getWeight(c)) {
                    newIndex = i;
                    break;
                }
            }
        }
        add(menuItem, newIndex);
    }

    private PopupMenuPurgeSites getPopupMenuPurgeSites(int weight) {
        if (popupMenuPurgeSites == null) {
            popupMenuPurgeSites = new PopupMenuPurgeSites();
            popupMenuPurgeSites.setWeight(weight);
        }
        return popupMenuPurgeSites;
    }

    public void addMenu(ExtensionPopupMenuItem menu) {
        itemList.add(menu);
    }

    public void removeMenu(ExtensionPopupMenuItem menu) {
        itemList.remove(menu);
    }

    public void addMenu(ExtensionPopupMenu menu) {
        itemList.add(menu);
    }

    public void removeMenu(ExtensionPopupMenu menu) {
        itemList.remove(menu);
    }

    private class MenuSelectionChangeListener implements ChangeListener {

        @Override
        public void stateChanged(ChangeEvent e) {
            pathSelectedMenu = MenuSelectionManager.defaultManager().getSelectedPath();
        }
    }

    private class MenuSelectionListenerInstaller implements PopupMenuListener {

        @Override
        public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            MenuSelectionManager.defaultManager().addChangeListener(menuSelectionChangeListener);
        }

        @Override
        public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
            MenuSelectionManager.defaultManager().removeChangeListener(menuSelectionChangeListener);
        }

        @Override
        public void popupMenuCanceled(PopupMenuEvent e) {
            pathSelectedMenu = null;
        }
    }
}
