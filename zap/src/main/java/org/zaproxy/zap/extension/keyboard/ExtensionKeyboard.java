package org.zaproxy.zap.extension.keyboard;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import org.apache.commons.collections.map.ReferenceMap;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.view.MainMenuBar;
import org.zaproxy.zap.utils.DesktopUtils;
import org.zaproxy.zap.view.ZapMenuItem;

public class ExtensionKeyboard extends ExtensionAdaptor {

    private static final Logger LOGGER = LogManager.getLogger(ExtensionKeyboard.class);

    public static final String NAME = "ExtensionKeyboard";

    private OptionsKeyboardShortcutPanel optionsKeyboardPanel = null;
    private KeyboardParam keyboardParam = null;
    private ReferenceMap map = new ReferenceMap();
    private KeyboardAPI api = null;

    private List<String> menusDupDefaultAccelerator;

    public ExtensionKeyboard() {
        super(NAME);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("keyboard.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        if (getView() != null) {

            extensionHook.addOptionsParamSet(getKeyboardParam());
            extensionHook.getHookView().addOptionPanel(getOptionsKeyboardPanel());

            api = new KeyboardAPI(this);
            extensionHook.addApiImplementor(api);
        }
    }

    protected KeyboardParam getKeyboardParam() {
        if (keyboardParam == null) {
            keyboardParam = new KeyboardParam();
        }
        return keyboardParam;
    }

    @Override
    public void postInit() {
        if (hasView()) {
            LOGGER.info("Initializing keyboard shortcuts");
            processMainMenuBarMenus(this::initAllMenuItems);
        }
    }

    private void processMainMenuBarMenus(Consumer<JMenu> action) {
        MainMenuBar mainMenuBar = getView().getMainFrame().getMainMenuBar();
        for (int i = 0; i < mainMenuBar.getMenuCount(); i++) {
            JMenu menu = mainMenuBar.getMenu(i);
            if (menu != null) {
                action.accept(menu);
            }
        }
    }

    public void registerMenuItem(ZapMenuItem zme) {
        String identifier = zme.getIdentifier();
        if (identifier != null) {
            validateDefaultAccelerator(zme);
            setConfiguredAccelerator(zme);
            this.map.put(identifier, new KeyboardMapping(zme));
        } else {
            LOGGER.warn("ZapMenuItem \"{}\" has a null identifier.", zme.getName());
        }
    }

    private void validateDefaultAccelerator(ZapMenuItem zme) {
        KeyStroke ks = zme.getDefaultAccelerator();
        if (ks == null) {
            return;
        }

        if (isIdentifierWithDuplicatedAccelerator(zme.getIdentifier())) {
            return;
        }

        for (Object obj : map.values()) {
            KeyboardMapping km = (KeyboardMapping) obj;
            if (isIdentifierWithDuplicatedAccelerator(km.getIdentifier())) {
                continue;
            }

            if (hasSameDefaultAccelerator(km, ks)
                    && !zme.getIdentifier().equals(km.getIdentifier())) {
                String msg =
                        String.format(
                                "Menus %s and %s use the same default accelerator: %s",
                                zme.getIdentifier(), km.getIdentifier(), ks);
                LOGGER.log(Constant.isDevMode() ? Level.ERROR : Level.WARN, msg);
                if (menusDupDefaultAccelerator == null) {
                    menusDupDefaultAccelerator = new ArrayList<>();
                }
                menusDupDefaultAccelerator.add(zme.getIdentifier());
                if (zme.getDefaultAccelerator().equals(zme.getAccelerator())) {
                    zme.setAccelerator(null);
                }
            }
        }
    }

    private static boolean hasSameDefaultAccelerator(KeyboardMapping km, KeyStroke ks) {
        KeyStroke kmKs = km.getDefaultKeyStroke();
        if (kmKs == null) {
            return false;
        }
        return kmKs.getKeyCode() == ks.getKeyCode() && kmKs.getModifiers() == ks.getModifiers();
    }

    private boolean isIdentifierWithDuplicatedAccelerator(String identifier) {
        return menusDupDefaultAccelerator != null
                && menusDupDefaultAccelerator.contains(identifier);
    }

    private void initAllMenuItems(JMenu menu) {
        for (Component c : menu.getMenuComponents()) {
            if (c instanceof ZapMenuItem) {
                this.registerMenuItem((ZapMenuItem) c);

            } else if (c instanceof JMenu) {
                initAllMenuItems((JMenu) c);

            } else if (c instanceof JMenuItem) {
                JMenuItem menuItem = (JMenuItem) c;
                LOGGER.debug("Unable to set accelerators on menu {}", menuItem.getText());
            }
        }
    }

    private void setConfiguredAccelerator(ZapMenuItem menuItem) {
        KeyStroke ks = this.getKeyboardParam().getShortcut(menuItem.getIdentifier());
        if (ks == null) {
            return;
        }

        if (ks.getKeyCode() == 0) {

            LOGGER.debug("Cleaning menu {} accelerator", menuItem.getIdentifier());
            ks = null;
        } else {
            LOGGER.debug("Setting menu {} accelerator to {}", menuItem.getIdentifier(), ks);
        }
        menuItem.setAccelerator(ks);
    }

    public List<KeyboardShortcut> getShortcuts() {
        return this.getShortcuts(false);
    }

    public List<KeyboardShortcut> getShortcuts(boolean reset) {
        if (hasView()) {
            List<KeyboardShortcut> kss = new ArrayList<>();
            processMainMenuBarMenus(menu -> addAllMenuItems(kss, menu, reset));
            return kss;
        }
        return null;
    }

    private void addAllMenuItems(List<KeyboardShortcut> kss, JMenu menu, boolean reset) {
        for (Component c : menu.getMenuComponents()) {
            if (c instanceof ZapMenuItem) {
                kss.add(menuToShortcut((ZapMenuItem) c, reset));

            } else if (c instanceof JMenu) {
                addAllMenuItems(kss, (JMenu) c, reset);

            } else if (c instanceof JMenuItem) {
                JMenuItem menuItem = (JMenuItem) c;
                LOGGER.debug("Unable to set accelerators on menu {}", menuItem.getText());
            }
        }
    }

    private KeyboardShortcut menuToShortcut(ZapMenuItem menuItem, boolean reset) {
        if (reset) {
            return new KeyboardShortcut(
                    menuItem.getIdentifier(), menuItem.getText(), getDefaultAccelerator(menuItem));
        }

        setConfiguredAccelerator(menuItem);
        return new KeyboardShortcut(
                menuItem.getIdentifier(), menuItem.getText(), menuItem.getAccelerator());
    }

    private KeyStroke getDefaultAccelerator(ZapMenuItem menuItem) {
        if (isIdentifierWithDuplicatedAccelerator(menuItem.getIdentifier())) {
            return null;
        }
        return menuItem.getDefaultAccelerator();
    }

    public KeyStroke getShortcut(String identifier) {
        KeyboardMapping mapping = (KeyboardMapping) this.map.get(identifier);
        if (mapping == null) {
            return null;
        }
        return mapping.getKeyStroke();
    }

    public void setShortcut(String identifier, KeyStroke ks) {
        KeyboardMapping mapping = (KeyboardMapping) this.map.get(identifier);
        if (mapping == null) {
            LOGGER.error("No mapping found for keyboard shortcut: {}", identifier);
            return;
        }
        mapping.setKeyStroke(ks);
        this.getKeyboardParam().setShortcut(identifier, ks);
    }

    private OptionsKeyboardShortcutPanel getOptionsKeyboardPanel() {
        if (optionsKeyboardPanel == null) {
            optionsKeyboardPanel = new OptionsKeyboardShortcutPanel(this);
        }
        return optionsKeyboardPanel;
    }

    public void displayCheatsheetSortedByAction() {
        try {
            DesktopUtils.openUrlInBrowser(api.getCheatSheetActionURI());
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void displayCheatsheetSortedByKey() {
        try {
            DesktopUtils.openUrlInBrowser(api.getCheatSheetKeyURI());
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("keyboard.desc");
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
