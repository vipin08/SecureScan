package org.zaproxy.zap.extension.help;

import java.awt.Component;
import java.awt.EventQueue;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.WeakHashMap;
import java.util.function.Function;
import javax.help.CSH;
import javax.help.HelpBroker;
import javax.help.HelpSet;
import javax.help.HelpSetException;
import javax.help.SwingHelpUtilities;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.extension.AddOnInstallationStatusListener;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.LocaleUtils;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.view.ZapMenuItem;

public class ExtensionHelp extends ExtensionAdaptor {

    private static final String HELP_SET_PROPERTY = "HelpSet";

    private static final String HELP_ID_PROPERTY = "HelpID";

    public static final String HELP_SET_FILE_NAME = "helpset";

    public static final String HELP_SET_FILE_EXTENSION = "hs";

    @Deprecated
    public static final ImageIcon HELP_ICON = View.isInitialised() ? getHelpIcon() : null;

    private static ImageIcon helpIcon;

    private static final String NAME = "ExtensionHelp";

    private ZapMenuItem menuHelpZap = null;
    private JButton helpButton = null;

    private static HelpSet hs = null;
    private static HelpBroker hb = null;

    private static ActionListener showHelpActionListener;

    private static WeakHashMap<JComponent, String> componentsWithHelp;

    private static Map<AddOn, List<HelpSet>> addOnHelpSets = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(ExtensionHelp.class);

    public ExtensionHelp() {
        super(NAME);
        this.setOrder(
                10000); 

    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("help.name");
    }

    @Override
    public void initView(ViewDelegate view) {
        SwingHelpUtilities.setContentViewerUI(BasicOnlineContentViewerUI.class.getCanonicalName());
        UIManager.getDefaults()
                .put(
                        "ZapHelpSearchNavigatorUI",
                        ZapBasicSearchNavigatorUI.class.getCanonicalName());
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        if (getView() != null) {
            extensionHook.getHookMenu().addHelpMenuItem(getMenuHelpZapUserGuide());

            extensionHook.getHookView().addMainToolBarComponent(new JToolBar.Separator());
            extensionHook.getHookView().addMainToolBarComponent(this.getHelpButton());

            enableHelpKey(this.getView().getSiteTreePanel(), "ui.tabs.sites");
            enableHelpKey(this.getView().getRequestPanel(), "ui.tabs.request");
            enableHelpKey(this.getView().getResponsePanel(), "ui.tabs.response");

            setHelpEnabled(getHelpBroker() != null);

            extensionHook.addAddOnInstallationStatusListener(
                    new AddOnInstallationStatusListenerImpl());
        }
    }

    public boolean isHelpAvailable() {
        return hb != null;
    }

    private void setHelpEnabled(boolean enabled) {
        if (getView() == null) {
            return;
        }

        JRootPane rootPane = getView().getMainFrame().getRootPane();
        if (enabled && findHelpSetUrl() != null) {
            createHelpBroker();

            loadAddOnHelpSets(
                    ExtensionFactory.getAddOnLoader().getAddOnCollection().getInstalledAddOns());

            getMenuHelpZapUserGuide().addActionListener(showHelpActionListener);
            getMenuHelpZapUserGuide().setToolTipText(null);
            getMenuHelpZapUserGuide().setEnabled(true);

            hb.enableHelpKey(rootPane, "zap.intro", hs, "javax.help.SecondaryWindow", null);

            for (Entry<JComponent, String> entry : componentsWithHelp.entrySet()) {
                hb.enableHelp(entry.getKey(), entry.getValue(), hs);
            }

            getHelpButton().setToolTipText(Constant.messages.getString("help.button.tooltip"));
            getHelpButton().setEnabled(true);

        } else {
            String toolTipNoHelp = Constant.messages.getString("help.error.nohelp");
            getMenuHelpZapUserGuide().setEnabled(false);
            getMenuHelpZapUserGuide().setToolTipText(toolTipNoHelp);
            getMenuHelpZapUserGuide().removeActionListener(showHelpActionListener);

            rootPane.unregisterKeyboardAction(KeyStroke.getKeyStroke(KeyEvent.VK_HELP, 0));
            rootPane.unregisterKeyboardAction(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
            removeHelpProperties(rootPane);

            for (JComponent component : componentsWithHelp.keySet()) {
                removeHelpProperties(component);
            }

            getHelpButton().setEnabled(false);
            getHelpButton().setToolTipText(toolTipNoHelp);

            hb = null;
            hs = null;
            showHelpActionListener = null;
        }
    }

    private static void loadAddOnHelpSets(List<AddOn> addOns) {
        addOns.forEach(ExtensionHelp::loadAddOnHelpSet);
    }

    private static void loadAddOnHelpSet(AddOn addOn) {
        addOn.getLoadedExtensions().forEach(ExtensionHelp::loadExtensionHelpSet);

        AddOn.HelpSetData helpSetData = addOn.getHelpSetData();
        if (helpSetData.isEmpty()) {
            return;
        }

        ClassLoader classLoader = addOn.getClassLoader();
        URL helpSetUrl =
                LocaleUtils.findResource(
                        helpSetData.getBaseName(),
                        HELP_SET_FILE_EXTENSION,
                        helpSetData.getLocaleToken(),
                        Constant.getLocale(),
                        classLoader::getResource);
        if (helpSetUrl == null) {
            LOGGER.error(
                    "Declared helpset not found for '{}' add-on, with base name: {} {}",
                    addOn.getId(),
                    helpSetData.getBaseName(),
                    (helpSetData.getLocaleToken().isEmpty()
                            ? ""
                            : " and locale token: " + helpSetData.getLocaleToken()));
            return;
        }

        try {
            LOGGER.debug("Loading help for '{}' add-on and merging with core help.", addOn.getId());
            addHelpSet(addOn, new HelpSet(classLoader, helpSetUrl));
        } catch (HelpSetException e) {
            LOGGER.error("An error occurred while adding help for '{}' add-on:", addOn.getId(), e);
        }
    }

    private static void addHelpSet(AddOn addOn, HelpSet helpSet) {
        hb.getHelpSet().add(helpSet);
        addOnHelpSets.computeIfAbsent(addOn, k -> new ArrayList<>()).add(helpSet);
    }

    private static void loadExtensionHelpSet(Extension ext) {
        URL helpSetUrl = getExtensionHelpSetUrl(ext);
        if (helpSetUrl != null) {
            try {
                LOGGER.debug(
                        "Load help files for extension '{}' and merge with core help.",
                        ext.getName());
                addHelpSet(
                        ext.getAddOn(), new HelpSet(ext.getClass().getClassLoader(), helpSetUrl));
            } catch (HelpSetException e) {
                LOGGER.error(
                        "An error occurred while adding help file of extension '{}': {}",
                        ext.getName(),
                        e.getMessage(),
                        e);
            }
        }
    }

    private static URL getExtensionHelpSetUrl(Extension extension) {
        Package extPackage = extension.getClass().getPackage();
        String extensionPackage = extPackage != null ? extPackage.getName() + "." : "";
        String localeToken = "%LC%";
        Function<String, URL> getResource = extension.getClass().getClassLoader()::getResource;
        URL helpSetUrl =
                LocaleUtils.findResource(
                        extensionPackage
                                + "resources.help"
                                + localeToken
                                + "."
                                + HELP_SET_FILE_NAME,
                        HELP_SET_FILE_EXTENSION,
                        localeToken,
                        Constant.getLocale(),
                        getResource);
        if (helpSetUrl == null) {

            helpSetUrl =
                    LocaleUtils.findResource(
                            extensionPackage
                                    + "resource.help"
                                    + localeToken
                                    + "."
                                    + HELP_SET_FILE_NAME,
                            HELP_SET_FILE_EXTENSION,
                            localeToken,
                            Constant.getLocale(),
                            getResource);
        }
        return helpSetUrl;
    }

    private void removeHelpProperties(JComponent component) {
        component.putClientProperty(HELP_ID_PROPERTY, null);
        component.putClientProperty(HELP_SET_PROPERTY, null);
    }

    public static HelpBroker getHelpBroker() {
        if (hb == null) {
            createHelpBroker();
        }
        return hb;
    }

    private static synchronized void createHelpBroker() {
        if (hb == null) {
            try {
                URL hsUrl = findHelpSetUrl();
                if (hsUrl != null) {
                    hs = new HelpSet(ExtensionFactory.getAddOnLoader(), hsUrl);
                    hb = hs.createHelpBroker();
                    showHelpActionListener = new CSH.DisplayHelpFromFocus(hb);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private static URL findHelpSetUrl() {
        return LocaleUtils.findResource(
                HELP_SET_FILE_NAME,
                HELP_SET_FILE_EXTENSION,
                Constant.getLocale(),
                r -> ExtensionFactory.getAddOnLoader().getResource(r));
    }

    public static void enableHelpKey(Component component, String id) {
        if (component instanceof JComponent) {
            JComponent jComponent = (JComponent) component;
            if (componentsWithHelp == null) {
                componentsWithHelp = new WeakHashMap<>();
            }
            componentsWithHelp.put(jComponent, id);
        }

        if (hb != null) {
            hb.enableHelp(component, id, hs);
        }
    }

    public static void showHelp() {
        showHelp("zap.intro");
    }

    public static void showHelp(String helpindex) {
        if (getHelpBroker() == null) {
            return;
        }

        try {
            getHelpBroker().showID(helpindex, "javax.help.SecondaryWindow", null);
        } catch (Exception e) {
            LOGGER.error("error loading help with index: {}", helpindex, e);
        }
    }

    private ZapMenuItem getMenuHelpZapUserGuide() {
        if (menuHelpZap == null) {
            menuHelpZap =
                    new ZapMenuItem(
                            "help.menu.guide", KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0, false));
        }
        return menuHelpZap;
    }

    private JButton getHelpButton() {
        if (helpButton == null) {
            helpButton = new JButton();
            helpButton.setIcon(getHelpIcon());

            helpButton.addActionListener(
                    new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            showHelp();
                            Stats.incCounter("stats.ui.maintoolbar.button.help");
                        }
                    });
        }
        return helpButton;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public String getDescription() {
        return Constant.messages.getString("help.desc");
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    private class AddOnInstallationStatusListenerImpl implements AddOnInstallationStatusListener {

        @Override
        public void update(StatusUpdate statusUpdate) {
            switch (statusUpdate.getStatus()) {
                case INSTALLED:
                    installed(statusUpdate.getAddOn());
                    break;

                case SOFT_UNINSTALLED:
                case UNINSTALLED:
                    uninstalled(statusUpdate.getAddOn());
                    break;

                default:
                    break;
            }
        }

        private void installed(AddOn addOn) {
            if (hb == null) {
                if (findHelpSetUrl() != null) {
                    setHelpEnabled(true);
                }
            } else {
                loadAddOnHelpSet(addOn);
            }
        }

        private void uninstalled(AddOn addOn) {
            HelpBroker hbLocal = hb;
            if (hbLocal == null) {
                return;
            }

            if (findHelpSetUrl() == null) {
                setHelpEnabled(false);
            } else {
                addOnHelpSets.computeIfPresent(
                        addOn,
                        (k, helpsets) -> {
                            EventQueue.invokeLater(
                                    () -> helpsets.forEach(hbLocal.getHelpSet()::remove));
                            return null;
                        });
            }
        }
    }

    public static ImageIcon getHelpIcon() {
        if (helpIcon == null) {
            helpIcon =
                    DisplayUtils.getScaledIcon(
                            new ImageIcon(
                                    ExtensionHelp.class.getResource("/resource/icon/16/201.png")));
        }
        return helpIcon;
    }
}
