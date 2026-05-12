package org.parosproxy.paros.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.extension.ExtensionPopupMenu;
import org.zaproxy.zap.view.ZapMenuItem;

public class ExtensionHookMenu {

    public static final JMenuItem MENU_SEPARATOR;
    public static final ExtensionPopupMenuItem POPUP_MENU_SEPARATOR;

    private List<JMenuItem> newMenuList;

    private List<JMenuItem> fileMenuItemList;

    private List<JMenuItem> editMenuItemList;

    private List<JMenuItem> viewMenuItemList;

    private List<JMenuItem> analyseMenuItemList;

    private List<JMenuItem> toolsMenuItemList;

    private List<JMenuItem> importMenuItemList;

    private List<JMenuItem> popupMenuList;

    private List<JMenuItem> helpMenuList;

    private List<JMenuItem> reportMenuList;

    private List<JMenuItem> onlineMenuList;

    static {

        if (View.isInitialised()) {
            MENU_SEPARATOR = new JMenuItem();
            POPUP_MENU_SEPARATOR = new ExtensionPopupMenuItem();
        } else {
            MENU_SEPARATOR = null;
            POPUP_MENU_SEPARATOR = null;
        }
    }

    List<JMenuItem> getNewMenus() {
        return unmodifiableList(newMenuList);
    }

    List<JMenuItem> getFile() {
        return unmodifiableList(fileMenuItemList);
    }

    List<JMenuItem> getEdit() {
        return unmodifiableList(editMenuItemList);
    }

    List<JMenuItem> getView() {
        return unmodifiableList(viewMenuItemList);
    }

    List<JMenuItem> getAnalyse() {
        return unmodifiableList(analyseMenuItemList);
    }

    List<JMenuItem> getTools() {
        return unmodifiableList(toolsMenuItemList);
    }

    List<JMenuItem> getImport() {
        return unmodifiableList(importMenuItemList);
    }

    List<JMenuItem> getPopupMenus() {
        return unmodifiableList(popupMenuList);
    }

    List<JMenuItem> getHelpMenus() {
        return unmodifiableList(helpMenuList);
    }

    List<JMenuItem> getReportMenus() {
        return unmodifiableList(reportMenuList);
    }

    List<JMenuItem> getOnlineMenus() {
        return unmodifiableList(onlineMenuList);
    }

    @Deprecated
    public void addFileMenuItem(JMenuItem menuItem) {
        addFileMenuItemImpl(menuItem);
    }

    public void addFileSubMenu(JMenu menu) {
        addFileMenuItemImpl(menu);
    }

    private void addFileMenuItemImpl(JMenuItem menuItem) {
        if (fileMenuItemList == null) {
            fileMenuItemList = createList();
        }
        fileMenuItemList.add(menuItem);
    }

    @Deprecated
    public void addEditMenuItem(JMenuItem menuItem) {
        addEditMenuItemImpl(menuItem);
    }

    public void addEditSubMenu(JMenu menu) {
        addEditMenuItemImpl(menu);
    }

    private void addEditMenuItemImpl(JMenuItem menuItem) {
        if (editMenuItemList == null) {
            editMenuItemList = createList();
        }
        editMenuItemList.add(menuItem);
    }

    @Deprecated
    public void addViewMenuItem(JMenuItem menuItem) {
        addViewMenuItemImpl(menuItem);
    }

    public void addViewSubMenu(JMenu menu) {
        addViewMenuItemImpl(menu);
    }

    private void addViewMenuItemImpl(JMenuItem menuItem) {
        if (viewMenuItemList == null) {
            viewMenuItemList = createList();
        }
        viewMenuItemList.add(menuItem);
    }

    @Deprecated
    public void addAnalyseMenuItem(JMenuItem menuItem) {
        addAnalyseMenuItemImpl(menuItem);
    }

    public void addAnalyseSubMenu(JMenu menu) {
        addAnalyseMenuItemImpl(menu);
    }

    private void addAnalyseMenuItemImpl(JMenuItem menuItem) {
        if (analyseMenuItemList == null) {
            analyseMenuItemList = createList();
        }
        analyseMenuItemList.add(menuItem);
    }

    @Deprecated
    public void addToolsMenuItem(JMenuItem menuItem) {
        addToolsMenuItemImpl(menuItem);
    }

    public void addToolsSubMenu(JMenu menu) {
        addToolsMenuItemImpl(menu);
    }

    private void addToolsMenuItemImpl(JMenuItem menuItem) {
        if (toolsMenuItemList == null) {
            toolsMenuItemList = createList();
        }
        toolsMenuItemList.add(menuItem);
    }

    public void addFileMenuItem(ZapMenuItem menuItem) {
        addFileMenuItemImpl(menuItem);
    }

    public void addEditMenuItem(ZapMenuItem menuItem) {
        addEditMenuItemImpl(menuItem);
    }

    public void addViewMenuItem(ZapMenuItem menuItem) {
        addViewMenuItemImpl(menuItem);
    }

    public void addAnalyseMenuItem(ZapMenuItem menuItem) {
        addAnalyseMenuItemImpl(menuItem);
    }

    public void addToolsMenuItem(ZapMenuItem menuItem) {
        addToolsMenuItemImpl(menuItem);
    }

    public void addImportSubMenu(JMenu menu) {
        addImportMenuItemImpl(menu);
    }

    public void addImportMenuItem(ZapMenuItem menuItem) {
        addImportMenuItemImpl(menuItem);
    }

    private void addImportMenuItemImpl(JMenuItem menuItem) {
        if (importMenuItemList == null) {
            importMenuItemList = createList();
        }
        importMenuItemList.add(menuItem);
    }

    public void addNewMenu(JMenu menu) {
        if (newMenuList == null) {
            newMenuList = createList();
        }
        newMenuList.add(menu);
    }

    public void addPopupMenuItem(ExtensionPopupMenuItem menuItem) {
        addPopupMenuImpl(menuItem);
    }

    private void addPopupMenuImpl(JMenuItem menu) {
        if (popupMenuList == null) {
            popupMenuList = createList();
        }
        popupMenuList.add(menu);
    }

    public void addPopupMenuItem(ExtensionPopupMenu menu) {
        addPopupMenuImpl(menu);
    }

    @Deprecated
    public void addHelpMenuItem(JMenuItem menuItem) {
        addHelpMenuItemImpl(menuItem);
    }

    public void addHelpSubMenu(JMenu menu) {
        addHelpMenuItemImpl(menu);
    }

    private void addHelpMenuItemImpl(JMenuItem menuItem) {
        if (helpMenuList == null) {
            helpMenuList = createList();
        }
        helpMenuList.add(menuItem);
    }

    @Deprecated
    public void addReportMenuItem(JMenuItem menuItem) {
        addReportMenuItemImpl(menuItem);
    }

    public void addReportSubMenu(JMenu menu) {
        addReportMenuItemImpl(menu);
    }

    private void addReportMenuItemImpl(JMenuItem menuItem) {
        if (reportMenuList == null) {
            reportMenuList = createList();
        }
        reportMenuList.add(menuItem);
    }

    public void addHelpMenuItem(ZapMenuItem menuItem) {
        addHelpMenuItemImpl(menuItem);
    }

    public void addReportMenuItem(ZapMenuItem menuItem) {
        addReportMenuItemImpl(menuItem);
    }

    public void addOnlineSubMenu(JMenu menu) {
        addOnlineMenuItemImpl(menu);
    }

    public void addOnlineMenuItem(ZapMenuItem menuItem) {
        addOnlineMenuItemImpl(menuItem);
    }

    private void addOnlineMenuItemImpl(JMenuItem menuItem) {
        if (onlineMenuList == null) {
            onlineMenuList = createList();
        }
        onlineMenuList.add(menuItem);
    }

    public JMenuItem getMenuSeparator() {
        return MENU_SEPARATOR;
    }

    public ExtensionPopupMenuItem getPopupMenuSeparator() {
        return POPUP_MENU_SEPARATOR;
    }

    private static <T> List<T> createList() {
        return new ArrayList<>(1);
    }

    private static <T> List<T> unmodifiableList(List<T> list) {
        if (list == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(list);
    }
}
