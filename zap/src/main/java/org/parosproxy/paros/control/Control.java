package org.parosproxy.paros.control;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.extension.ExtensionLoader;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.model.SessionListener;
import org.parosproxy.paros.view.View;
import org.parosproxy.paros.view.WaitMessageDialog;
import org.zaproxy.zap.control.AddOnLoader;
import org.zaproxy.zap.control.ControlOverrides;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.utils.ErrorUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;

public class Control extends AbstractControl implements SessionListener {

    public enum Mode {
        safe,
        protect,
        standard,
        attack
    }

    private static final Logger LOGGER = LogManager.getLogger(Control.class);

    private static Control control = null;
    private MenuFileControl menuFileControl = null;
    private MenuToolsControl menuToolsControl = null;
    private SessionListener lastCallback = null;
    private Mode mode = null;
    private int exitStatus = 0;

    private Control(Model model, View view) {
        super(model, view);

    }

    private Control() {
        super(null, null);
    }

    private boolean init(ControlOverrides overrides) {
        AddOnLoader addOnLoader =
                ExtensionFactory.getAddOnLoader(
                        model.getOptionsParam().getCheckForUpdatesParam().getAddonDirectories());
        if (overrides != null) {
            addOnLoader.getAddOnCollection().setMandatoryAddOns(overrides.getMandatoryAddOns());
        }

        loadExtension();

        if (hasView()) {

            getExtensionLoader().hookSiteMapListener(view.getSiteTreePanel());
        }

        model.postInit();

        return false;
    }

    private boolean hasView() {
        return view != null;
    }

    @Deprecated
    public Proxy getProxy() {
        return this.getProxy(null);
    }

    @Deprecated
    public Proxy getProxy(ControlOverrides overrides) {
        return new Proxy(model, overrides);
    }

    @Override
    protected void addExtension() {
        ExtensionFactory.loadAllExtension(getExtensionLoader(), model.getOptionsParam());
    }

    public MenuFileControl getMenuFileControl() {
        if (menuFileControl == null) {
            menuFileControl = new MenuFileControl(model, view, this);
        }

        return menuFileControl;
    }

    public MenuToolsControl getMenuToolsControl() {
        if (menuToolsControl == null) {
            menuToolsControl = new MenuToolsControl(model, view, this);
        }
        return menuToolsControl;
    }

    @Override
    public void shutdown(boolean compact) {
        try {
            if (hasView()) {
                view.getRequestPanel().saveConfig(model.getOptionsParam().getConfig());
                view.getResponsePanel().saveConfig(model.getOptionsParam().getConfig());
            }

            super.shutdown(compact);
        } finally {

            saveConfigurations();
        }
    }

    private void saveConfigurations() {
        try {
            model.getOptionsParam().getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error("Error saving configurations:", e);
        }
    }

    public void exit(boolean noPrompt, final File openOnExit) {
        boolean isNewState = model.getSession().isNewState();
        int rootCount = 0;
        if (!Constant.isLowMemoryOptionSet()) {
            rootCount =
                    model.getSession()
                            .getSiteTree()
                            .getChildCount(model.getSession().getSiteTree().getRoot());
        }
        boolean askOnExit =
                hasView()
                        && Model.getSingleton()
                                        .getOptionsParam()
                                        .getViewParam()
                                        .getAskOnExitOption()
                                > 0;
        boolean sessionUnsaved = isNewState && rootCount > 0;

        if (!noPrompt) {
            List<String> list = getExtensionLoader().getUnsavedResources();
            if (sessionUnsaved && askOnExit) {
                list.add(
                        0,
                        Constant.messages.getString("menu.file.exit.message.sessionResNotSaved"));
            }

            String message = null;
            String activeActions = wrapEntriesInLiTags(getExtensionLoader().getActiveActions());
            if (list.size() > 0) {
                String unsavedResources = wrapEntriesInLiTags(list);

                if (activeActions.isEmpty()) {
                    message =
                            Constant.messages.getString(
                                    "menu.file.exit.message.resourcesNotSaved", unsavedResources);
                } else {
                    message =
                            Constant.messages.getString(
                                    "menu.file.exit.message.resourcesNotSavedAndActiveActions",
                                    unsavedResources,
                                    activeActions);
                }
            } else if (!activeActions.isEmpty()) {
                message =
                        Constant.messages.getString(
                                "menu.file.exit.message.activeActions", activeActions);
            }

            if (message != null
                    && view.showConfirmDialog(new ZapHtmlLabel(message)) != JOptionPane.OK_OPTION) {
                return;
            }
        }

        if (sessionUnsaved) {
            control.discardSession();
        }

        Thread t =
                new Thread(
                        new Runnable() {
                            @Override
                            public void run() {

                                try {
                                    control.shutdown(
                                            Model.getSingleton()
                                                    .getOptionsParam()
                                                    .getDatabaseParam()
                                                    .isCompactDatabase());
                                    LOGGER.info("{} terminated.", Constant.PROGRAM_TITLE);

                                    if (openOnExit != null && Desktop.isDesktopSupported()) {
                                        try {
                                            LOGGER.info(
                                                    "Opening file {}",
                                                    openOnExit.getAbsolutePath());
                                            Desktop.getDesktop().open(openOnExit);
                                        } catch (IOException e) {
                                            LOGGER.error(
                                                    "Failed to open file {}",
                                                    openOnExit.getAbsolutePath(),
                                                    e);
                                        }
                                    }
                                } catch (Throwable e) {
                                    LOGGER.error("An error occurred while shutting down:", e);
                                } finally {
                                    System.exit(exitStatus);
                                }
                            }
                        },
                        "ZAP-Shutdown");

        if (hasView()) {
            WaitMessageDialog dialog =
                    view.getWaitMessageDialog(
                            Constant.messages.getString("menu.file.shuttingDown")); 
            t.start();
            dialog.setVisible(true);
        } else {
            t.start();
        }
    }

    public void setExitStatus(int exitStatus, String logMessage) {
        this.exitStatus = exitStatus;
        LOGGER.info(logMessage);
    }

    public int getExitStatus() {
        return exitStatus;
    }

    private static String wrapEntriesInLiTags(List<String> entries) {
        if (entries.isEmpty()) {
            return "";
        }

        StringBuilder strBuilder = new StringBuilder(entries.size() * 15);
        for (String entry : entries) {
            strBuilder.append("<li>");
            strBuilder.append(entry);
            strBuilder.append("</li>");
        }
        return strBuilder.toString();
    }

    public void exitAndDeleteSession(String sessionName) {
        shutdown(false);
        Model.getSingleton().getDb().deleteSession(sessionName);

        LOGGER.info("{} terminated.", Constant.PROGRAM_TITLE);
        System.exit(this.getExitStatus());
    }

    public static Control getSingleton() {

        return control;
    }

    public static boolean initSingletonWithView(ControlOverrides overrides) {
        control = new Control(Model.getSingleton(), View.getSingleton());
        return control.init(overrides);
    }

    public static boolean initSingletonWithoutView(ControlOverrides overrides) {
        control = new Control(Model.getSingleton(), null);
        return control.init(overrides);
    }

    @Deprecated
    public static void initSingletonWithoutViewAndProxy(ControlOverrides overrides) {
        initSingletonWithoutView(overrides);
    }

    public static void initSingletonForTesting() {
        control = new Control();
    }

    public static void initSingletonForTesting(Model model) {
        control = new Control(model, null);
    }

    public static void setSingletonForTesting(Control control) {
        Control.control = control;
    }

    public static void initSingletonForTesting(Model model, ExtensionLoader extensionLoader) {
        initSingletonForTesting(model);
        control.loader = extensionLoader;
    }

    public void runCommandLine() throws Exception {
        LOGGER.debug("runCommand");
        getExtensionLoader().runCommandLine();
    }

    public void runCommandLineNewSession(String fileName) throws Exception {
        LOGGER.debug("runCommandLineNewSession {}", fileName);
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);

        model.createAndOpenUntitledDb();
        final Session session = createNewSession();
        model.saveSession(fileName);

        if (hasView()) {
            SwingUtilities.invokeLater(
                    new Runnable() {

                        @Override
                        public void run() {
                            view.getSiteTreePanel().getTreeSite().setModel(session.getSiteTree());

                            view.getOutputPanel().clear();
                        }
                    });
        }

        LOGGER.info("New session file created: {}", Paths.get(fileName).toRealPath());
        control.getExtensionLoader().databaseOpen(model.getDb());
        control.getExtensionLoader().sessionChangedAllPlugin(session);
    }

    private Session createNewSession() {
        return model.newSession();
    }

    public void runCommandLineOpenSession(String fileName) throws Exception {
        LOGGER.debug("runCommandLineOpenSession {}", fileName);
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);

        Session session = Model.getSingleton().getSession();
        Model.getSingleton().openSession(fileName);
        LOGGER.info("Session file opened");
        control.getExtensionLoader().databaseOpen(model.getDb());
        control.getExtensionLoader().sessionChangedAllPlugin(session);
    }

    @Deprecated
    public void setExcludeFromProxyUrls(List<String> urls) {}

    public void openSession(final File file, final SessionListener callback) {
        LOGGER.info("Open Session");
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);
        lastCallback = callback;
        model.openSession(file, this);

    }

    public void openSession(final String fileName, final SessionListener callback) {
        LOGGER.info("Open Session");
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);
        lastCallback = callback;
        model.openSession(fileName, this);

    }

    public Session newSession() throws Exception {
        LOGGER.info("New Session");
        closeSessionAndCreateAndOpenUntitledDb();
        final Session session = createNewSession();
        getExtensionLoader().databaseOpen(model.getDb());
        getExtensionLoader().sessionChangedAllPlugin(session);

        if (hasView()) {
            SwingUtilities.invokeLater(
                    new Runnable() {
                        @Override
                        public void run() {
                            view.getSiteTreePanel().getTreeSite().setModel(session.getSiteTree());
                            view.getSiteTreePanel().reloadContextTree();
                        }
                    });

            view.getOutputPanel().clear();
        }

        try {
            model.getDb()
                    .getTableSession()
                    .insert(session.getSessionId(), session.getSessionName());
        } catch (DatabaseException e) {
            if (!ErrorUtils.handleDiskSpaceException(e)) {
                LOGGER.error(e.getMessage(), e);
            }
        }

        return session;
    }

    private void closeSessionAndCreateAndOpenUntitledDb() throws Exception {
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);
        model.closeSession();
        LOGGER.info("Create and Open Untitled Db");
        model.createAndOpenUntitledDb();
    }

    public void newSession(String fileName, final SessionListener callback) {
        LOGGER.info("New Session");
        try {
            closeSessionAndCreateAndOpenUntitledDb();
            lastCallback = callback;
            createNewSession();
            model.saveSession(fileName, this);
        } catch (Exception e) {
            if (lastCallback != null) {
                lastCallback.sessionSaved(e);
                lastCallback = null;
            }
        }
    }

    public void saveSession(final String fileName) {
        this.saveSession(fileName, null);
    }

    public void saveSession(final String fileName, final SessionListener callback) {
        LOGGER.info("Save Session");
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);
        lastCallback = callback;
        model.saveSession(fileName, this);

    }

    public void persistSessionProperties() throws Exception {
        model.persistSessionProperties();
        getExtensionLoader().sessionPropertiesChangedAllPlugin(model.getSession());
    }

    public void snapshotSession(final String fileName, final SessionListener callback) {
        LOGGER.info("Snapshot Session");
        lastCallback = callback;
        model.snapshotSession(fileName, this);

    }

    public void discardSession() {
        LOGGER.info("Discard Session");
        getExtensionLoader().sessionAboutToChangeAllPlugin(null);
        model.discardSession();
        getExtensionLoader().sessionChangedAllPlugin(null);
    }

    @Override
    public void sessionOpened(File file, Exception e) {
        notifyExtensionsSessionChanged(e);

        if (lastCallback != null) {
            lastCallback.sessionOpened(file, e);
            lastCallback = null;
        }
    }

    private void notifyExtensionsSessionChanged(Exception exception) {
        if (exception == null) {
            getExtensionLoader().databaseOpen(model.getDb());
            getExtensionLoader().sessionChangedAllPlugin(model.getSession());
        }
    }

    @Override
    public void sessionSaved(Exception e) {
        notifyExtensionsSessionChanged(e);

        if (lastCallback != null) {
            lastCallback.sessionSaved(e);
            lastCallback = null;
        }
    }

    @Override
    public void sessionSnapshot(Exception e) {
        if (lastCallback != null) {
            lastCallback.sessionSnapshot(e);
            lastCallback = null;
        }
    }

    public void sessionScopeChanged() {
        getExtensionLoader().sessionScopeChangedAllPlugin(model.getSession());
    }

    public Mode getMode() {
        if (mode == null) {
            mode = Mode.valueOf(model.getOptionsParam().getViewParam().getMode());
        }
        return mode;
    }

    public void setMode(Mode mode) {
        if (this.mode != mode) {
            this.mode = mode;
            getExtensionLoader().sessionModeChangedAllPlugin(mode);
            model.getOptionsParam().getViewParam().setMode(mode.name());
        }
    }
}
