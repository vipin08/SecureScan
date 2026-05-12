package org.parosproxy.paros.view;

import java.awt.Component;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.AbstractPanel;
import org.parosproxy.paros.extension.ExtensionHookMenu;
import org.parosproxy.paros.extension.ExtensionPopupMenuItem;
import org.parosproxy.paros.extension.ViewDelegate;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.control.AddOn.Status;
import org.zaproxy.zap.extension.ExtensionPopupMenu;
import org.zaproxy.zap.extension.help.ExtensionHelp;
import org.zaproxy.zap.extension.httppanel.HttpPanelRequest;
import org.zaproxy.zap.extension.httppanel.HttpPanelResponse;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.extension.keyboard.ExtensionKeyboard;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.utils.DisplayUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.utils.ZapLabel;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.ContextExcludePanel;
import org.zaproxy.zap.view.ContextGeneralPanel;
import org.zaproxy.zap.view.ContextIncludePanel;
import org.zaproxy.zap.view.ContextListPanel;
import org.zaproxy.zap.view.ContextPanelFactory;
import org.zaproxy.zap.view.ContextStructurePanel;
import org.zaproxy.zap.view.ContextTechnologyPanel;
import org.zaproxy.zap.view.SessionExcludeFromProxyPanel;
import org.zaproxy.zap.view.SessionExcludeFromScanPanel;
import org.zaproxy.zap.view.SessionExcludeFromSpiderPanel;
import org.zaproxy.zap.view.SplashScreen;
import org.zaproxy.zap.view.StatusUI;
import org.zaproxy.zap.view.ZapMenuItem;
import org.zaproxy.zap.view.messagelocation.MessageLocationHighlightRenderersEditors;
import org.zaproxy.zap.view.messagelocation.TextMessageLocationHighlight;
import org.zaproxy.zap.view.messagelocation.TextMessageLocationHighlightEditor;
import org.zaproxy.zap.view.messagelocation.TextMessageLocationHighlightRenderer;

public class View implements ViewDelegate {

    public static final int DISPLAY_OPTION_ICONNAMES = 0;
    public static final int DISPLAY_OPTION_ONLYICONS = 1;

    private static View view = null;
    private static boolean daemon = false;

    private SessionDialog sessionDialog = null;
    private OptionsDialog optionsDialog = null;

    private MainFrame mainFrame = null;
    private HttpPanelRequest requestPanel = null;
    private HttpPanelResponse responsePanel = null;
    private SiteMapPanel siteMapPanel = null;
    private OutputPanel outputPanel;
    private Vector<JMenuItem> popupList = new Vector<>();

    private JMenu menuShowTabs = null;

    private JCheckBox rememberCheckbox = null;
    private JCheckBox dontPromptCheckbox = null;

    private List<AbstractContextPropertiesPanel> contextPanels = new ArrayList<>();
    private List<ContextPanelFactory> contextPanelFactories = new ArrayList<>();

    private Map<ContextPanelFactory, List<AbstractContextPropertiesPanel>>
            contextPanelFactoriesPanels = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(View.class);

    private SplashScreen splashScreen = null;

    private Map<AddOn.Status, StatusUI> statusMap = new HashMap<>();

    private boolean postInitialisation;

    private KeyStroke defaultDeleteKeyStroke;

    private boolean canGetFocus = true;

    @Override
    public MainFrame getMainFrame() {
        return mainFrame;
    }

    public void init() {
        OptionsParam options = Model.getSingleton().getOptionsParam();
        mainFrame = new MainFrame(options, getRequestPanel(), getResponsePanel());
        mainFrame
                .getWorkbench()
                .addPanel(View.getSingleton().getSiteTreePanel(), WorkbenchPanel.PanelType.SELECT);

        MessageLocationHighlightRenderersEditors.getInstance()
                .addEditor(
                        TextMessageLocationHighlight.class,
                        new TextMessageLocationHighlightEditor());
        MessageLocationHighlightRenderersEditors.getInstance()
                .addRenderer(
                        TextMessageLocationHighlight.class,
                        new TextMessageLocationHighlightRenderer());

        String statusString;
        for (Status status : AddOn.Status.values()) {

            String i18nKey = "cfu.status." + status.toString();
            if (Constant.messages.containsKey(i18nKey)) {
                statusString = Constant.messages.getString(i18nKey);
            } else {
                statusString = status.toString();
            }
            statusMap.put(status, new StatusUI(status, statusString));
        }
    }

    public void postInit() {
        setOutputPanel(getOutputPanel());

        refreshTabViewMenus();

        JMenuItem showAllMenu = new JMenuItem(Constant.messages.getString("menu.view.tabs.show"));
        showAllMenu.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showAllTabs();
                    }
                });

        mainFrame.getMainMenuBar().getMenuView().add(showAllMenu);

        JMenuItem hideAllMenu = new JMenuItem(Constant.messages.getString("menu.view.tabs.hide"));
        hideAllMenu.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        hideAllTabs();
                    }
                });
        mainFrame.getMainMenuBar().getMenuView().add(hideAllMenu);

        JMenuItem pinAllMenu = new JMenuItem(Constant.messages.getString("menu.view.tabs.pin"));
        pinAllMenu.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        pinAllTabs();
                    }
                });
        mainFrame.getMainMenuBar().getMenuView().add(pinAllMenu);

        JMenuItem unpinAllMenu = new JMenuItem(Constant.messages.getString("menu.view.tabs.unpin"));
        unpinAllMenu.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        unpinAllTabs();
                    }
                });
        mainFrame.getMainMenuBar().getMenuView().add(unpinAllMenu);

        postInitialisation = true;
    }

    @Override
    public KeyStroke getDefaultDeleteKeyStroke() {
        if (defaultDeleteKeyStroke == null) {
            defaultDeleteKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0, false);
        }
        return defaultDeleteKeyStroke;
    }

    public void refreshTabViewMenus() {
        if (menuShowTabs == null) {
            menuShowTabs = new JMenu(Constant.messages.getString("menu.view.showtab"));
            mainFrame.getMainMenuBar().getMenuView().add(menuShowTabs);
        } else {
            menuShowTabs.removeAll();
        }

        ExtensionKeyboard extKey =
                Control.getSingleton().getExtensionLoader().getExtension(ExtensionKeyboard.class);

        for (AbstractPanel panel :
                getWorkbench().getSortedPanels(WorkbenchPanel.PanelType.SELECT)) {
            registerMenu(extKey, panel);
        }
        menuShowTabs.addSeparator();
        for (AbstractPanel panel : getWorkbench().getSortedPanels(WorkbenchPanel.PanelType.WORK)) {
            registerMenu(extKey, panel);
        }
        menuShowTabs.addSeparator();
        for (AbstractPanel panel :
                getWorkbench().getSortedPanels(WorkbenchPanel.PanelType.STATUS)) {
            registerMenu(extKey, panel);
        }
    }

    private void registerMenu(ExtensionKeyboard extKey, final AbstractPanel ap) {
        ZapMenuItem tabMenu =
                new ZapMenuItem(
                        ap.getClass().getName(),
                        Constant.messages.getString("menu.view.tab", ap.getName()),
                        ap.getDefaultAccelerator());
        tabMenu.setMnemonic(ap.getMnemonic());
        if (ap.getIcon() != null) {
            tabMenu.setIcon(DisplayUtils.getScaledIcon(ap.getIcon()));
        }
        tabMenu.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        getWorkbench().showPanel(ap);
                    }
                });

        menuShowTabs.add(tabMenu);
        if (extKey != null) {
            extKey.registerMenuItem(tabMenu);
        }
    }

    public void showAllTabs() {
        getWorkbench().setPanelsVisible(true);
    }

    public void hideAllTabs() {
        getWorkbench().setPanelsVisible(false);
    }

    public void pinAllTabs() {
        getWorkbench().pinVisiblePanels();
    }

    public void unpinAllTabs() {
        getWorkbench().unpinVisiblePanels();
    }

    public void showSplashScreen() {

        if (Model.getSingleton().getOptionsParam().getViewParam().isShowSplashScreen()) {

            splashScreen = new SplashScreen();
        }
    }

    public void hideSplashScreen() {
        if (splashScreen != null) {
            splashScreen.close();
            splashScreen = null;
        }
    }

    public void setSplashScreenLoadingCompletion(double percentage) {
        if (splashScreen != null) {
            splashScreen.setLoadingCompletion(percentage);
        }
    }

    public void addSplashScreenLoadingCompletion(double percentage) {
        if (splashScreen != null) {
            splashScreen.addLoadingCompletion(percentage);
        }
    }

    @Override
    public int showConfirmDialog(String msg) {
        return showConfirmDialog(getMainFrame(), msg);
    }

    public int showConfirmDialog(ZapHtmlLabel label) {
        return showConfirmDialog(getMainFrame(), label);
    }

    public int showConfirmDialog(JPanel parent, String msg) {
        return JOptionPane.showConfirmDialog(
                parent, msg, Constant.PROGRAM_NAME, JOptionPane.OK_CANCEL_OPTION);
    }

    public int showConfirmDialog(JPanel parent, ZapHtmlLabel label) {
        return JOptionPane.showConfirmDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.OK_CANCEL_OPTION);
    }

    public int showConfirmDialog(Window parent, String msg) {
        return JOptionPane.showConfirmDialog(
                parent, msg, Constant.PROGRAM_NAME, JOptionPane.OK_CANCEL_OPTION);
    }

    public int showConfirmDialog(Window parent, ZapHtmlLabel label) {
        return JOptionPane.showConfirmDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.OK_CANCEL_OPTION);
    }

    @Override
    public int showYesNoCancelDialog(String msg) {
        return showYesNoCancelDialog(getMainFrame(), msg);
    }

    public int showYesNoCancelDialog(ZapHtmlLabel label) {
        return showYesNoCancelDialog(getMainFrame(), label);
    }

    public int showYesNoCancelDialog(JPanel parent, String msg) {
        return JOptionPane.showConfirmDialog(
                parent, msg, Constant.PROGRAM_NAME, JOptionPane.YES_NO_CANCEL_OPTION);
    }

    public int showYesNoCancelDialog(JPanel parent, ZapHtmlLabel label) {
        return JOptionPane.showConfirmDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.YES_NO_CANCEL_OPTION);
    }

    public int showYesNoCancelDialog(Window parent, String msg) {
        return JOptionPane.showConfirmDialog(
                parent, msg, Constant.PROGRAM_NAME, JOptionPane.YES_NO_CANCEL_OPTION);
    }

    public int showYesNoCancelDialog(Window parent, ZapHtmlLabel label) {
        return JOptionPane.showConfirmDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.YES_NO_CANCEL_OPTION);
    }

    @Override
    public void showWarningDialog(String msg) {
        showWarningDialog(getMainFrame(), msg);
    }

    public void showWarningDialog(ZapHtmlLabel label) {
        showWarningDialog(getMainFrame(), label);
    }

    public void showWarningDialog(JPanel parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, new ZapLabel(msg), Constant.PROGRAM_NAME, JOptionPane.WARNING_MESSAGE);
    }

    public void showWarningDialog(JPanel parent, ZapHtmlLabel label) {
        JOptionPane.showMessageDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.WARNING_MESSAGE);
    }

    public void showWarningDialog(Window parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, new ZapLabel(msg), Constant.PROGRAM_NAME, JOptionPane.WARNING_MESSAGE);
    }

    public void showWarningDialog(Window parent, ZapHtmlLabel label) {
        JOptionPane.showMessageDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void showMessageDialog(String msg) {
        showMessageDialog(getMainFrame(), msg);
    }

    public void showMessageDialog(ZapHtmlLabel label) {
        showMessageDialog(getMainFrame(), label);
    }

    public void showMessageDialog(JPanel parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, new ZapLabel(msg), Constant.PROGRAM_NAME, JOptionPane.INFORMATION_MESSAGE);
    }

    public void showMessageDialog(JPanel parent, ZapHtmlLabel label) {
        JOptionPane.showMessageDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.INFORMATION_MESSAGE);
    }

    public void showMessageDialog(Window parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, new ZapLabel(msg), Constant.PROGRAM_NAME, JOptionPane.INFORMATION_MESSAGE);
    }

    public void showMessageDialog(Window parent, ZapHtmlLabel label) {
        JOptionPane.showMessageDialog(
                parent, label, Constant.PROGRAM_NAME, JOptionPane.INFORMATION_MESSAGE);
    }

    private JCheckBox getRememberCheckbox() {
        if (rememberCheckbox == null) {
            rememberCheckbox = new JCheckBox(Constant.messages.getString("view.dialog.remember"));
        }
        return rememberCheckbox;
    }

    public boolean isRememberLastDialogChosen() {
        return this.getRememberCheckbox().isSelected();
    }

    public int showYesNoRememberDialog(Window parent, String msg) {

        this.getRememberCheckbox().setSelected(false);
        return JOptionPane.showConfirmDialog(
                parent,
                new Object[] {msg + "\n", this.getRememberCheckbox()},
                Constant.PROGRAM_NAME,
                JOptionPane.YES_NO_OPTION);
    }

    public int showYesNoDialog(Window parent, Object[] objs) {
        return JOptionPane.showConfirmDialog(
                parent, objs, Constant.PROGRAM_NAME, JOptionPane.YES_NO_OPTION);
    }

    private JCheckBox getDontPromptCheckbox() {
        if (dontPromptCheckbox == null) {
            dontPromptCheckbox =
                    new JCheckBox(Constant.messages.getString("view.dialog.dontPrompt"));
        }
        return dontPromptCheckbox;
    }

    public boolean isDontPromptLastDialogChosen() {
        return this.getDontPromptCheckbox().isSelected();
    }

    public int showConfirmDontPromptDialog(Window parent, String msg) {

        this.getDontPromptCheckbox().setSelected(false);
        return JOptionPane.showConfirmDialog(
                parent,
                new Object[] {msg + "\n", this.getDontPromptCheckbox()},
                Constant.PROGRAM_NAME,
                JOptionPane.OK_CANCEL_OPTION);
    }

    public void showWarningDontPromptDialog(Window parent, String msg) {

        this.getDontPromptCheckbox().setSelected(false);
        JOptionPane.showMessageDialog(
                parent,
                new Object[] {msg + "\n", this.getDontPromptCheckbox()},
                Constant.PROGRAM_NAME,
                JOptionPane.WARNING_MESSAGE);
    }

    public void showWarningDontPromptDialog(String msg) {
        showWarningDontPromptDialog(getMainFrame(), msg);
    }

    public static synchronized View getSingleton() {
        if (view == null) {
            if (daemon) {
                Exception e = new Exception("Attempting to initialise View in daemon mode");
                LOGGER.error(e.getMessage(), e);
                return null;
            }

            LOGGER.info("Initialising View");
            view = new View();
            view.init();
        }

        return view;
    }

    public static boolean isInitialised() {
        return view != null;
    }

    public static void setDaemon(boolean daemon) {
        View.daemon = daemon;
    }

    @Override
    public SiteMapPanel getSiteTreePanel() {
        if (siteMapPanel == null) {
            siteMapPanel = new SiteMapPanel();
        }
        return siteMapPanel;
    }

    @Override
    public OutputPanel getOutputPanel() {
        if (outputPanel == null) {
            outputPanel = new OutputPanel();
            ExtensionHelp.enableHelpKey(outputPanel, "ui.tabs.output");
        }
        return outputPanel;
    }

    @Override
    public void setOutputPanel(OutputPanel outputPanel) {
        if (this.outputPanel != null) {
            mainFrame.getWorkbench().removePanel(this.outputPanel, WorkbenchPanel.PanelType.STATUS);
        }
        this.outputPanel = outputPanel;
        mainFrame.getWorkbench().addPanel(getOutputPanel(), WorkbenchPanel.PanelType.STATUS);
    }

    @Override
    public HttpPanelRequest getRequestPanel() {
        if (requestPanel == null) {

            requestPanel = new HttpPanelRequest(false, OptionsParamView.BASE_VIEW_KEY + ".main.");

            requestPanel.setIcon(
                    new ImageIcon(View.class.getResource("/resource/icon/16/105.png")));
            requestPanel.setName(
                    Constant.messages.getString("http.panel.request.title")); 
            requestPanel.setEnableViewSelect(true);
            requestPanel.loadConfig(Model.getSingleton().getOptionsParam().getConfig());
            requestPanel.setDefaultAccelerator(
                    getMenuShortcutKeyStroke(KeyEvent.VK_R, KeyEvent.SHIFT_DOWN_MASK, false));
            requestPanel.setMnemonic(Constant.messages.getChar("http.panel.request.mnemonic"));
        }
        return requestPanel;
    }

    @Override
    public HttpPanelResponse getResponsePanel() {
        if (responsePanel == null) {

            responsePanel = new HttpPanelResponse(false, OptionsParamView.BASE_VIEW_KEY + ".main.");

            responsePanel.setIcon(
                    new ImageIcon(View.class.getResource("/resource/icon/16/106.png")));
            responsePanel.setName(
                    Constant.messages.getString("http.panel.response.title")); 
            responsePanel.setEnableViewSelect(false);
            responsePanel.loadConfig(Model.getSingleton().getOptionsParam().getConfig());
            responsePanel.setDefaultAccelerator(
                    getMenuShortcutKeyStroke(
                            KeyEvent.VK_R,
                            KeyEvent.ALT_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK,
                            false));
            responsePanel.setMnemonic(Constant.messages.getChar("http.panel.response.mnemonic"));
        }
        return responsePanel;
    }

    @Override
    public SessionDialog getSessionDialog() {
        if (sessionDialog == null) {
            String[] ROOT = {};

            String propertiesTitle = Constant.messages.getString("session.properties.title");
            String dialogTitle = Constant.messages.getString("session.dialog.title");
            sessionDialog = new SessionDialog(getMainFrame(), true, propertiesTitle, dialogTitle);
            sessionDialog.addParamPanel(ROOT, new SessionGeneralPanel(), false);
            sessionDialog.addParamPanel(ROOT, new SessionExcludeFromProxyPanel(), false);
            sessionDialog.addParamPanel(ROOT, new SessionExcludeFromScanPanel(), false);
            sessionDialog.addParamPanel(ROOT, new SessionExcludeFromSpiderPanel(), false);
            sessionDialog.addParamPanel(ROOT, new ContextListPanel(), false);
        }

        return sessionDialog;
    }

    public void showSessionDialog(Session session, String panel) {
        showSessionDialog(session, panel, true, null);
    }

    public void showSessionDialog(Session session, String panel, boolean recreateUISharedContexts) {
        showSessionDialog(session, panel, recreateUISharedContexts, null);
    }

    public void showSessionDialog(
            Session session,
            String panel,
            boolean recreateUISharedContexts,
            Runnable postInitRunnable) {
        if (sessionDialog == null) {
            this.getSessionDialog();
        }

        if (recreateUISharedContexts) {
            sessionDialog.recreateUISharedContexts(session);
        }

        sessionDialog.initParam(session);
        if (postInitRunnable != null) {
            postInitRunnable.run();
        }

        sessionDialog.setTitle(Constant.messages.getString("session.properties.title"));
        sessionDialog.showDialog(false, panel);
    }

    public void addContext(Context c) {
        boolean expandContextNode = contextPanels.isEmpty();
        getSessionDialog().createUISharedContext(c);

        String contextsNodeName = Constant.messages.getString("context.list");
        ContextGeneralPanel contextGenPanel = new ContextGeneralPanel(c.getName(), c.getId());
        contextGenPanel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(new String[] {contextsNodeName}, contextGenPanel, false);
        this.contextPanels.add(contextGenPanel);

        String[] contextPanelPath = new String[] {contextsNodeName, contextGenPanel.getName()};
        ContextIncludePanel contextIncPanel = new ContextIncludePanel(c);
        contextIncPanel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(contextPanelPath, contextIncPanel, false);
        this.contextPanels.add(contextIncPanel);

        ContextExcludePanel contextExcPanel = new ContextExcludePanel(c);
        contextExcPanel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(contextPanelPath, contextExcPanel, false);
        this.contextPanels.add(contextExcPanel);

        ContextStructurePanel contextStructPanel = new ContextStructurePanel(c);
        contextStructPanel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(contextPanelPath, contextStructPanel, false);
        this.contextPanels.add(contextStructPanel);

        ContextTechnologyPanel contextTechPanel = new ContextTechnologyPanel(c);
        contextTechPanel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(contextPanelPath, contextTechPanel, false);
        this.contextPanels.add(contextTechPanel);

        for (ContextPanelFactory cpf : this.contextPanelFactories) {
            addPanelForContext(c, cpf, contextPanelPath);
        }
        this.getSiteTreePanel().reloadContextTree();

        if (expandContextNode) {
            getSessionDialog().expandParamPanelNode(contextGenPanel.getName());
        }
    }

    private void addPanelForContext(
            Context context, ContextPanelFactory contextPanelFactory, String[] panelPath) {
        AbstractContextPropertiesPanel panel = contextPanelFactory.getContextPanel(context);
        panel.setSessionDialog(getSessionDialog());
        getSessionDialog().addParamPanel(panelPath, panel, false);
        this.contextPanels.add(panel);

        List<AbstractContextPropertiesPanel> panels =
                contextPanelFactoriesPanels.get(contextPanelFactory);
        if (panels == null) {
            panels = new ArrayList<>();
            contextPanelFactoriesPanels.put(contextPanelFactory, panels);
        }
        panels.add(panel);
    }

    public void renameContext(Context c) {
        ContextGeneralPanel ctxPanel = getContextGeneralPanel(c);
        if (ctxPanel != null) {
            getSessionDialog().renamePanel(ctxPanel, c.getId() + ":" + c.getName());
        }
        this.getSiteTreePanel().reloadContextTree();
    }

    private ContextGeneralPanel getContextGeneralPanel(Context context) {
        for (AbstractParamPanel panel : contextPanels) {
            if (panel instanceof ContextGeneralPanel) {
                ContextGeneralPanel contextGeneralPanel = (ContextGeneralPanel) panel;
                if (contextGeneralPanel.getContextId() == context.getId()) {
                    return contextGeneralPanel;
                }
            }
        }
        return null;
    }

    public void changeContext(Context c) {
        this.getSiteTreePanel().contextChanged(c);
    }

    @Override
    public void addContextPanelFactory(ContextPanelFactory contextPanelFactory) {
        if (contextPanelFactory == null) {
            throw new IllegalArgumentException("Parameter contextPanelFactory must not be null.");
        }
        this.contextPanelFactories.add(contextPanelFactory);

        if (postInitialisation) {
            String contextsNodeName = Constant.messages.getString("context.list");
            for (Context context : Model.getSingleton().getSession().getContexts()) {
                ContextGeneralPanel contextGeneralPanel = getContextGeneralPanel(context);
                if (contextGeneralPanel != null) {
                    addPanelForContext(
                            context,
                            contextPanelFactory,
                            new String[] {contextsNodeName, contextGeneralPanel.getName()});
                }
            }
        }
    }

    @Override
    public void removeContextPanelFactory(ContextPanelFactory contextPanelFactory) {
        if (contextPanelFactory == null) {
            throw new IllegalArgumentException("Parameter contextPanelFactory must not be null.");
        }

        if (contextPanelFactories.remove(contextPanelFactory)) {
            contextPanelFactory.discardContexts();

            List<AbstractContextPropertiesPanel> panels =
                    contextPanelFactoriesPanels.remove(contextPanelFactory);
            if (panels != null) {
                for (AbstractContextPropertiesPanel panel : panels) {
                    getSessionDialog().removeParamPanel(panel);
                }
                contextPanels.removeAll(panels);
            }
        }
    }

    public void deleteContext(Context c) {
        List<AbstractContextPropertiesPanel> removedPanels = new ArrayList<>();
        for (Iterator<AbstractContextPropertiesPanel> it = contextPanels.iterator();
                it.hasNext(); ) {
            AbstractContextPropertiesPanel panel = it.next();
            if (panel.getContextId() == c.getId()) {
                getSessionDialog().removeParamPanel(panel);
                it.remove();
                removedPanels.add(panel);
            }
        }
        for (ContextPanelFactory cpf : this.contextPanelFactories) {
            cpf.discardContext(c);
            List<AbstractContextPropertiesPanel> panels = contextPanelFactoriesPanels.get(cpf);
            if (panels != null) {
                panels.removeAll(removedPanels);
            }
        }
        this.getSiteTreePanel().reloadContextTree();
    }

    public void discardContexts() {
        for (AbstractParamPanel panel : contextPanels) {
            getSessionDialog().removeParamPanel(panel);
        }
        for (ContextPanelFactory cpf : this.contextPanelFactories) {
            cpf.discardContexts();
            contextPanelFactoriesPanels.remove(cpf);
        }
        contextPanels.clear();
        this.getSiteTreePanel().reloadContextTree();
    }

    @Override
    public OptionsDialog getOptionsDialog() {
        return getOptionsDialog(null);
    }

    public OptionsDialog getOptionsDialog(String title) {

        if (optionsDialog == null) {
            optionsDialog = new OptionsDialog(getMainFrame(), true, title);
        }

        optionsDialog.setTitle(title);
        return optionsDialog;
    }

    public WorkbenchPanel getWorkbench() {
        return mainFrame.getWorkbench();
    }

    @Override
    public MainPopupMenu getPopupMenu() {
        MainPopupMenu popup = new MainPopupMenu(popupList, this);
        return popup;
    }

    public Vector<JMenuItem> getPopupList() {
        return popupList;
    }

    @Override
    public WaitMessageDialog getWaitMessageDialog(String s) {
        WaitMessageDialog dialog = new WaitMessageDialog(getMainFrame(), true);
        dialog.setText(s);
        dialog.centreDialog();
        return dialog;
    }

    public WaitMessageDialog getWaitMessageDialog(JFrame parent, String s) {
        WaitMessageDialog dialog = new WaitMessageDialog(parent, true);
        dialog.setText(s);
        dialog.centreDialog();
        return dialog;
    }

    public void addMainToolbarButton(JButton button) {
        this.getMainFrame().getMainToolbarPanel().addButton(button);
    }

    public void addMainToolbarSeparator() {
        this.getMainFrame().getMainToolbarPanel().addSeparator();
    }

    public void addMainToolbarButton(JToggleButton button) {
        this.getMainFrame().getMainToolbarPanel().addButton(button);
    }

    public void removeMainToolbarButton(JButton button) {
        this.getMainFrame().getMainToolbarPanel().removeButton(button);
    }

    public void removeMainToolbarButton(JToggleButton button) {
        this.getMainFrame().getMainToolbarPanel().removeButton(button);
    }

    public void addMainToolbarSeparator(JToolBar.Separator separator) {
        this.getMainFrame().getMainToolbarPanel().addSeparator(separator);
    }

    public void removeMainToolbarSeparator(JToolBar.Separator separator) {
        this.getMainFrame().getMainToolbarPanel().removeSeparator(separator);
    }

    public Component getSplashScreen() {
        return splashScreen;
    }

    public StatusUI getStatusUI(AddOn.Status status) {
        return statusMap.get(status);
    }

    public void setMainToolbarVisible(boolean visible) {
        getMainFrame().setMainToolbarVisible(visible);
    }

    @Override
    public void displayMessage(Message message) {
        if (message == null) {
            getRequestPanel().clearView(true);
            getResponsePanel().clearView(false);
            return;
        }

        if (!(message instanceof HttpMessage)) {
            LOGGER.warn("Unable to display message: {}", message.getClass().getCanonicalName());
            return;
        }

        HttpMessage httpMessage = (HttpMessage) message;
        if (httpMessage.getRequestHeader().isEmpty()) {
            getRequestPanel().clearView(true);
        } else {
            getRequestPanel().setMessage(httpMessage);
        }

        if (httpMessage.getResponseHeader().isEmpty()) {
            getResponsePanel().clearView(false);
        } else {
            getResponsePanel().setMessage(httpMessage, true);
        }
    }

    public boolean isCanGetFocus() {
        return canGetFocus;
    }

    public void setCanGetFocus(boolean canGetFocus) {
        this.canGetFocus = canGetFocus;
    }
}
