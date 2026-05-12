package org.parosproxy.paros.extension;

import java.awt.Component;
import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.CommandLine;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.control.Control.Mode;
import org.parosproxy.paros.core.proxy.ConnectRequestProxyListener;
import org.parosproxy.paros.core.proxy.OverrideMessageProxyListener;
import org.parosproxy.paros.core.proxy.ProxyListener;
import org.parosproxy.paros.core.scanner.Scanner;
import org.parosproxy.paros.core.scanner.ScannerHook;
import org.parosproxy.paros.core.scanner.Variant;
import org.parosproxy.paros.db.Database;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.DatabaseUnsupportedException;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.OptionsParam;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpSender;
import org.parosproxy.paros.view.AbstractParamDialog;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.parosproxy.paros.view.MainMenuBar;
import org.parosproxy.paros.view.SiteMapPanel;
import org.parosproxy.paros.view.View;
import org.parosproxy.paros.view.WorkbenchPanel;
import org.zaproxy.zap.PersistentConnectionListener;
import org.zaproxy.zap.control.AddOn;
import org.zaproxy.zap.extension.AddOnInstallationStatusListener;
import org.zaproxy.zap.extension.AddonFilesChangedListener;
import org.zaproxy.zap.extension.api.API;
import org.zaproxy.zap.extension.api.ApiImplementor;
import org.zaproxy.zap.extension.httppanel.DisplayedMessageChangedListener;
import org.zaproxy.zap.model.ContextDataFactory;
import org.zaproxy.zap.network.HttpSenderListener;
import org.zaproxy.zap.view.ContextPanelFactory;
import org.zaproxy.zap.view.HrefTypeInfo;
import org.zaproxy.zap.view.MainToolbarPanel;
import org.zaproxy.zap.view.SiteMapListener;

public class ExtensionLoader {

    private final List<Extension> extensionList = new ArrayList<>();
    private final Map<Class<? extends Extension>, Extension> extensionsMap = new HashMap<>();
    private final Map<Extension, ExtensionHook> extensionHooks = new HashMap<>();
    private Model model = null;

    private View view = null;
    private CommandLine cmdLine;
    private static final Logger LOGGER = LogManager.getLogger(ExtensionLoader.class);

    @SuppressWarnings("deprecation")
    private List<org.parosproxy.paros.core.proxy.ProxyServer> proxyServers;

    public ExtensionLoader(Model model, View view) {
        this.model = model;
        this.view = view;

        this.proxyServers = new ArrayList<>();
    }

    public void addExtension(Extension extension) {
        extensionList.add(extension);
        extensionsMap.put(extension.getClass(), extension);
    }

    public void destroyAllExtension() {
        for (int i = 0; i < getExtensionCount(); i++) {
            try {
                getExtension(i).destroy();

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public Extension getExtension(int i) {
        return extensionList.get(i);
    }

    public Extension getExtension(String name) {
        if (name != null) {
            for (int i = 0; i < extensionList.size(); i++) {
                Extension p = getExtension(i);
                if (p.getName().equalsIgnoreCase(name)) {
                    return p;
                }
            }
        }

        return null;
    }

    public Extension getExtensionByClassName(String name) {
        if (name != null) {
            for (int i = 0; i < extensionList.size(); i++) {
                Extension p = getExtension(i);
                if (p.getClass().getName().equals(name)) {
                    return p;
                }
            }
        }

        return null;
    }

    public <T extends Extension> T getExtension(Class<T> clazz) {
        if (clazz != null) {
            Extension extension = extensionsMap.get(clazz);
            if (extension != null) {
                return clazz.cast(extension);
            }
        }
        return null;
    }

    public boolean isExtensionEnabled(String extensionName) {
        if (extensionName == null) {
            throw new IllegalArgumentException("Parameter extensionName must not be null.");
        }

        Extension extension = getExtension(extensionName);
        if (extension == null) {
            return false;
        }

        return extension.isEnabled();
    }

    public int getExtensionCount() {
        return extensionList.size();
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void addProxyServer(org.parosproxy.paros.core.proxy.ProxyServer proxyServer) {
        proxyServers.add(proxyServer);
        extensionHooks.values().forEach(extHook -> hookProxyServer(extHook, proxyServer));
    }

    @SuppressWarnings("deprecation")
    private static void hookProxyServer(
            ExtensionHook extHook, org.parosproxy.paros.core.proxy.ProxyServer proxyServer) {
        process(extHook.getProxyListenerList(), proxyServer::addProxyListener);
        process(
                extHook.getOverrideMessageProxyListenerList(),
                proxyServer::addOverrideMessageProxyListener);
        process(
                extHook.getPersistentConnectionListener(),
                proxyServer::addPersistentConnectionListener);
        process(
                extHook.getConnectRequestProxyListeners(),
                proxyServer::addConnectRequestProxyListener);
    }

    private static <T> void process(List<T> elements, Consumer<T> action) {
        try {
            elements.stream().filter(Objects::nonNull).forEach(action);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @SuppressWarnings("deprecation")
    private void hookProxies(ExtensionHook extHook) {
        for (org.parosproxy.paros.core.proxy.ProxyServer proxyServer : proxyServers) {
            hookProxyServer(extHook, proxyServer);
        }
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void removeProxyServer(org.parosproxy.paros.core.proxy.ProxyServer proxyServer) {
        proxyServers.remove(proxyServer);
        extensionHooks.values().forEach(extHook -> unhookProxyServer(extHook, proxyServer));
    }

    @SuppressWarnings("deprecation")
    private void unhookProxyServer(
            ExtensionHook extHook, org.parosproxy.paros.core.proxy.ProxyServer proxyServer) {
        process(extHook.getProxyListenerList(), proxyServer::removeProxyListener);
        process(
                extHook.getOverrideMessageProxyListenerList(),
                proxyServer::removeOverrideMessageProxyListener);
        process(
                extHook.getPersistentConnectionListener(),
                proxyServer::removePersistentConnectionListener);
        process(
                extHook.getConnectRequestProxyListeners(),
                proxyServer::removeConnectRequestProxyListener);
    }

    @SuppressWarnings("deprecation")
    private void unhookProxies(ExtensionHook extHook) {
        for (org.parosproxy.paros.core.proxy.ProxyServer proxyServer : proxyServers) {
            unhookProxyServer(extHook, proxyServer);
        }
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void hookProxyListener(org.parosproxy.paros.control.Proxy proxy) {
        for (ExtensionHook hook : extensionHooks.values()) {
            hookProxyListeners(proxy, hook.getProxyListenerList());
        }
    }

    @SuppressWarnings("deprecation")
    private static void hookProxyListeners(
            org.parosproxy.paros.control.Proxy proxy, List<ProxyListener> listeners) {
        for (ProxyListener listener : listeners) {
            try {
                if (listener != null) {
                    proxy.addProxyListener(listener);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void hookOverrideMessageProxyListener(org.parosproxy.paros.control.Proxy proxy) {
        for (ExtensionHook hook : extensionHooks.values()) {
            hookOverrideMessageProxyListeners(proxy, hook.getOverrideMessageProxyListenerList());
        }
    }

    @SuppressWarnings("deprecation")
    private static void hookOverrideMessageProxyListeners(
            org.parosproxy.paros.control.Proxy proxy,
            List<OverrideMessageProxyListener> listeners) {
        for (OverrideMessageProxyListener listener : listeners) {
            try {
                if (listener != null) {
                    proxy.addOverrideMessageProxyListener(listener);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void hookConnectRequestProxyListeners(org.parosproxy.paros.control.Proxy proxy) {
        for (ExtensionHook hook : extensionHooks.values()) {
            hookConnectRequestProxyListeners(proxy, hook.getConnectRequestProxyListeners());
        }
    }

    @SuppressWarnings("deprecation")
    private static void hookConnectRequestProxyListeners(
            org.parosproxy.paros.control.Proxy proxy, List<ConnectRequestProxyListener> listeners) {
        for (ConnectRequestProxyListener listener : listeners) {
            proxy.addConnectRequestProxyListener(listener);
        }
    }

    @Deprecated(since = "2.13.0", forRemoval = true)
    public void hookPersistentConnectionListener(org.parosproxy.paros.control.Proxy proxy) {
        for (ExtensionHook hook : extensionHooks.values()) {
            hookPersistentConnectionListeners(proxy, hook.getPersistentConnectionListener());
        }
    }

    @SuppressWarnings("deprecation")
    private static void hookPersistentConnectionListeners(
            org.parosproxy.paros.control.Proxy proxy,
            List<PersistentConnectionListener> listeners) {
        for (PersistentConnectionListener listener : listeners) {
            try {
                if (listener != null) {
                    proxy.addPersistentConnectionListener(listener);
                }
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public void hookSiteMapListener(SiteMapPanel siteMapPanel) {
        for (ExtensionHook hook : extensionHooks.values()) {
            hookSiteMapListeners(siteMapPanel, hook.getSiteMapListenerList());
        }
    }

    private static void hookSiteMapListeners(
            SiteMapPanel siteMapPanel, List<SiteMapListener> listeners) {
        for (SiteMapListener listener : listeners) {
            try {
                if (listener != null) {
                    siteMapPanel.addSiteMapListener(listener);
                }
            } catch (Exception e) {

                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void removeSiteMapListener(ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        SiteMapPanel siteMapPanel = view.getSiteTreePanel();
        List<SiteMapListener> listenerList = hook.getSiteMapListenerList();
        for (SiteMapListener listener : listenerList) {
            try {
                if (listener != null) {
                    siteMapPanel.removeSiteMapListener(listener);
                }

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private boolean hasView() {
        return view != null;
    }

    public void hookScannerHook(Scanner scan) {
        Iterator<ExtensionHook> iter = extensionHooks.values().iterator();
        while (iter.hasNext()) {
            ExtensionHook hook = iter.next();
            if (hook == null) {
                continue;
            }
            List<ScannerHook> scannerHookList = hook.getScannerHookList();

            for (ScannerHook scannerHook : scannerHookList) {
                try {
                    scan.addScannerHook(scannerHook);

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void optionsChangedAllPlugin(OptionsParam options) {
        for (ExtensionHook hook : extensionHooks.values()) {
            List<OptionsChangedListener> listenerList = hook.getOptionsChangedListenerList();
            for (OptionsChangedListener listener : listenerList) {
                try {
                    if (listener != null) {
                        listener.optionsChanged(options);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void runCommandLine() {
        Extension ext;
        for (int i = 0; i < getExtensionCount(); i++) {
            ext = getExtension(i);
            if (ext instanceof CommandLineListener) {
                CommandLineListener listener = (CommandLineListener) ext;
                listener.preExecute(extensionHooks.get(ext).getCommandLineArgument());
            }
        }
        for (int i = 0; i < getExtensionCount(); i++) {
            ext = getExtension(i);
            if (ext instanceof CommandLineListener) {
                CommandLineListener listener = (CommandLineListener) ext;
                listener.execute(extensionHooks.get(ext).getCommandLineArgument());
            }
        }
    }

    public void sessionChangedAllPlugin(Session session) {
        LOGGER.debug("sessionChangedAllPlugin");
        for (ExtensionHook hook : extensionHooks.values()) {
            List<SessionChangedListener> listenerList = hook.getSessionListenerList();
            for (SessionChangedListener listener : listenerList) {
                try {
                    if (listener != null) {
                        listener.sessionChanged(session);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void databaseOpen(Database db) {
        Extension ext;
        for (int i = 0; i < getExtensionCount(); i++) {
            ext = getExtension(i);
            try {
                ext.databaseOpen(db);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public void sessionAboutToChangeAllPlugin(Session session) {
        LOGGER.debug("sessionAboutToChangeAllPlugin");
        for (ExtensionHook hook : extensionHooks.values()) {
            List<SessionChangedListener> listenerList = hook.getSessionListenerList();
            for (SessionChangedListener listener : listenerList) {
                try {
                    if (listener != null) {
                        listener.sessionAboutToChange(session);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void sessionScopeChangedAllPlugin(Session session) {
        LOGGER.debug("sessionScopeChangedAllPlugin");
        for (ExtensionHook hook : extensionHooks.values()) {
            List<SessionChangedListener> listenerList = hook.getSessionListenerList();
            for (SessionChangedListener listener : listenerList) {
                try {
                    if (listener != null) {
                        listener.sessionScopeChanged(session);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void sessionModeChangedAllPlugin(Mode mode) {
        LOGGER.debug("sessionModeChangedAllPlugin");
        for (ExtensionHook hook : extensionHooks.values()) {
            List<SessionChangedListener> listenerList = hook.getSessionListenerList();
            for (SessionChangedListener listener : listenerList) {
                try {
                    if (listener != null) {
                        listener.sessionModeChanged(mode);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void sessionPropertiesChangedAllPlugin(Session session) {
        LOGGER.debug("sessionPropertiesChangedAllPlugin");
        for (ExtensionHook hook : extensionHooks.values()) {
            for (SessionChangedListener listener : hook.getSessionListenerList()) {
                try {
                    if (listener != null) {
                        listener.sessionPropertiesChanged(session);
                    }

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void addonFilesAdded() {
        for (ExtensionHook hook : extensionHooks.values()) {
            List<AddonFilesChangedListener> listenerList = hook.getAddonFilesChangedListener();
            for (AddonFilesChangedListener listener : listenerList) {
                try {
                    listener.filesAdded();

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void addonFilesRemoved() {
        for (ExtensionHook hook : extensionHooks.values()) {
            List<AddonFilesChangedListener> listenerList = hook.getAddonFilesChangedListener();
            for (AddonFilesChangedListener listener : listenerList) {
                try {
                    listener.filesRemoved();

                } catch (Exception e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }
    }

    public void addOnStatusUpdate(AddOnInstallationStatusListener.StatusUpdate statusUpdate) {
        for (ExtensionHook hook : extensionHooks.values()) {
            for (AddOnInstallationStatusListener listener :
                    hook.getAddOnInstallationStatusListeners()) {
                try {
                    listener.update(statusUpdate);
                } catch (Exception e) {
                    LOGGER.error(
                            "An error occurred while notifying: {}",
                            listener.getClass().getCanonicalName(),
                            e);
                }
            }
        }
    }

    @SuppressWarnings("removal")
    @Deprecated(since = "2.15.0", forRemoval = true)
    public void addOnInstalled(AddOn addOn) {
        for (ExtensionHook hook : extensionHooks.values()) {
            for (AddOnInstallationStatusListener listener :
                    hook.getAddOnInstallationStatusListeners()) {
                try {
                    listener.addOnInstalled(addOn);
                } catch (Exception e) {
                    LOGGER.error(
                            "An error occurred while notifying: {}",
                            listener.getClass().getCanonicalName(),
                            e);
                }
            }
        }
    }

    @SuppressWarnings("removal")
    @Deprecated(since = "2.15.0", forRemoval = true)
    public void addOnSoftUninstalled(AddOn addOn, boolean successfully) {
        for (ExtensionHook hook : extensionHooks.values()) {
            for (AddOnInstallationStatusListener listener :
                    hook.getAddOnInstallationStatusListeners()) {
                try {
                    listener.addOnSoftUninstalled(addOn, successfully);
                } catch (Exception e) {
                    LOGGER.error(
                            "An error occurred while notifying: {}",
                            listener.getClass().getCanonicalName(),
                            e);
                }
            }
        }
    }

    @SuppressWarnings("removal")
    @Deprecated(since = "2.15.0", forRemoval = true)
    public void addOnUninstalled(AddOn addOn, boolean successfully) {
        for (ExtensionHook hook : extensionHooks.values()) {
            for (AddOnInstallationStatusListener listener :
                    hook.getAddOnInstallationStatusListeners()) {
                try {
                    listener.addOnUninstalled(addOn, successfully);
                } catch (Exception e) {
                    LOGGER.error(
                            "An error occurred while notifying: {}",
                            listener.getClass().getCanonicalName(),
                            e);
                }
            }
        }
    }

    public void startAllExtension(double progressFactor) {
        double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            Extension extension = getExtension(i);
            try {
                extension.start();
                if (hasView()) {
                    view.addSplashScreenLoadingCompletion(factorPerc);
                }

            } catch (Exception e) {
                logExtensionInitError(extension, e);
            }
        }
    }

    public void startLifeCycle() {

        if (hasView()) {
            view.setSplashScreenLoadingCompletion(0.0);
        }

        initAllExtension(5.0);

        initModelAllExtension(model, 0.0);

        initXMLAllExtension(model.getSession(), model.getOptionsParam(), 0.0);

        initViewAllExtension(view, 10.0);

        hookAllExtension(75.0);

        startAllExtension(10.0);

        this.cmdLine = null;
    }

    public void startLifeCycle(Extension ext)
            throws DatabaseException, DatabaseUnsupportedException {
        setExtensionAdaptorView(ext);

        ext.init();
        ext.databaseOpen(model.getDb());
        ext.initModel(model);
        ext.initXML(model.getSession(), model.getOptionsParam());

        if (hasView()) {
            ext.initView(view);
        }

        ExtensionHook extHook = new ExtensionHook(model, view);
        extensionHooks.put(ext, extHook);
        try {
            ext.hook(extHook);

            if (cmdLine != null) {

                CommandLineArgument[] arg = extHook.getCommandLineArgument();

                if (arg.length > 0 && ext instanceof CommandLineListener) {
                    List<CommandLineArgument[]> allCommandLineList = new ArrayList<>();
                    Map<String, CommandLineListener> extMap = new HashMap<>();
                    allCommandLineList.add(arg);

                    CommandLineListener cli = (CommandLineListener) ext;
                    List<String> extensions = cli.getHandledExtensions();
                    if (extensions != null) {
                        for (String extension : extensions) {
                            extMap.put(extension, cli);
                        }
                    }
                    cmdLine.resetArgs();
                    cmdLine.parse(allCommandLineList, extMap, false);
                }
            }

            hookContextDataFactories(ext, extHook);
            hookApiImplementors(ext, extHook);
            hookHttpSenderListeners(ext, extHook);
            hookVariant(ext, extHook);
            hookHrefTypeInfo(ext, extHook);

            if (hasView()) {

                hookView(ext, view, extHook);
                hookMenu(view, extHook);
            }

            hookOptions(extHook);
            hookProxies(extHook);
            ext.optionsLoaded();
            ext.postInit();
        } catch (Exception e) {
            logExtensionInitError(ext, e);
        }

        ext.start();

        if (hasView()) {
            hookSiteMapListeners(view.getSiteTreePanel(), extHook.getSiteMapListenerList());
        }
    }

    private void setExtensionAdaptorView(Extension extension) {
        if (hasView() && extension instanceof ExtensionAdaptor) {
            ((ExtensionAdaptor) extension).setView(view);
        }
    }

    public void stopAllExtension() {
        for (int i = 0; i < getExtensionCount(); i++) {
            try {
                getExtension(i).stop();

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void addParamPanel(
            List<ExtensionHookView.AbstractParamPanelEntry> panelList, AbstractParamDialog dialog) {
        for (ExtensionHookView.AbstractParamPanelEntry entry : panelList) {
            try {
                dialog.addParamPanel(entry.getParents(), entry.getPanel(), true);

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void removeParamPanel(
            List<ExtensionHookView.AbstractParamPanelEntry> panelList, AbstractParamDialog dialog) {
        for (ExtensionHookView.AbstractParamPanelEntry entry : panelList) {
            try {
                dialog.removeParamPanel(entry.getPanel());

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        dialog.revalidate();
    }

    private void hookAllExtension(double progressFactor) {
        final double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            final Extension ext = getExtension(i);
            try {
                LOGGER.info("Initializing {} - {}", ext.getUIName(), ext.getDescription());
                final ExtensionHook extHook = new ExtensionHook(model, view);
                extensionHooks.put(ext, extHook);
                ext.hook(extHook);

                hookContextDataFactories(ext, extHook);
                hookApiImplementors(ext, extHook);
                hookHttpSenderListeners(ext, extHook);
                hookVariant(ext, extHook);
                hookHrefTypeInfo(ext, extHook);

                if (hasView()) {
                    EventQueue.invokeAndWait(
                            () -> {

                                hookView(ext, view, extHook);
                                hookMenu(view, extHook);
                                view.addSplashScreenLoadingCompletion(factorPerc);
                            });
                }

                hookOptions(extHook);
                hookProxies(extHook);
                ext.optionsLoaded();

            } catch (Throwable e) {

                logExtensionInitError(ext, e);
            }
        }

        for (int i = 0; i < getExtensionCount(); i++) {
            Extension extension = getExtension(i);
            try {
                extension.postInit();
            } catch (Throwable e) {

                logExtensionInitError(extension, e);
            }
        }

        if (hasView()) {
            try {
                EventQueue.invokeAndWait(
                        () -> {
                            view.getMainFrame().getMainMenuBar().validate();
                            view.getMainFrame().validate();
                        });
            } catch (InvocationTargetException | InterruptedException e) {
                LOGGER.warn("An error occurred while updating the UI:", e);
            }
        }
    }

    private static void logExtensionInitError(Extension extension, Throwable e) {
        StringBuilder strBuilder = new StringBuilder(150);
        strBuilder.append("Failed to initialise extension ");
        strBuilder.append(extension.getClass().getCanonicalName());
        AddOn addOn = extension.getAddOn();
        if (addOn != null) {
            strBuilder.append(" (from add-on ").append(addOn).append(')');
        }
        strBuilder.append(", cause: ");
        strBuilder.append(ExceptionUtils.getRootCauseMessage(e));
        LOGGER.error(strBuilder, e);
    }

    private void hookContextDataFactories(Extension extension, ExtensionHook extHook) {
        for (ContextDataFactory contextDataFactory : extHook.getContextDataFactories()) {
            try {
                model.addContextDataFactory(contextDataFactory);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding a ContextDataFactory from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }
    }

    private void hookApiImplementors(Extension extension, ExtensionHook extHook) {
        for (ApiImplementor apiImplementor : extHook.getApiImplementors()) {
            try {
                API.getInstance().registerApiImplementor(apiImplementor);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding an ApiImplementor from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }
    }

    private void hookHttpSenderListeners(Extension extension, ExtensionHook extHook) {
        for (HttpSenderListener httpSenderListener : extHook.getHttpSenderListeners()) {
            try {
                HttpSender.addListener(httpSenderListener);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding an HttpSenderListener from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }
    }

    private void hookVariant(Extension extension, ExtensionHook extHook) {
        for (Class<? extends Variant> variant : extHook.getVariants()) {
            try {

                variant.getDeclaredConstructor().newInstance();
                Model.getSingleton().getVariantFactory().addVariant(variant);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding a Variant from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }
    }

    private void hookHrefTypeInfo(Extension extension, ExtensionHook extHook) {
        for (HrefTypeInfo hrefTypeInfo : extHook.getHrefsTypeInfo()) {
            try {
                HrefTypeInfo.addType(hrefTypeInfo);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding a HrefTypeInfo from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }
    }

    public void hookCommandLineListener(CommandLine cmdLine) throws Exception {

        this.cmdLine = cmdLine;
        List<CommandLineArgument[]> allCommandLineList = new ArrayList<>();
        Map<String, CommandLineListener> extMap = new HashMap<>();
        for (Map.Entry<Extension, ExtensionHook> entry : extensionHooks.entrySet()) {
            ExtensionHook hook = entry.getValue();
            CommandLineArgument[] arg = hook.getCommandLineArgument();
            if (arg.length > 0) {
                allCommandLineList.add(arg);
            }

            Extension extension = entry.getKey();
            if (extension instanceof CommandLineListener) {
                CommandLineListener cli = (CommandLineListener) extension;
                List<String> exts = cli.getHandledExtensions();
                if (exts != null) {
                    for (String ext : exts) {
                        extMap.put(ext, cli);
                    }
                }
            }
        }

        cmdLine.parse(allCommandLineList, extMap);
    }

    private void hookMenu(View view, ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        ExtensionHookMenu hookMenu = hook.getHookMenuNoInit();
        if (hookMenu == null) {
            return;
        }

        MainMenuBar menuBar = view.getMainFrame().getMainMenuBar();

        addMenuHelper(menuBar, hookMenu.getNewMenus(), 2);

        addMenuHelper(menuBar.getMenuFile(), hookMenu.getFile(), 2);
        addMenuHelper(menuBar.getMenuTools(), hookMenu.getTools(), 2);
        addMenuHelper(menuBar.getMenuEdit(), hookMenu.getEdit());
        addMenuHelper(menuBar.getMenuView(), hookMenu.getView());
        addMenuHelper(menuBar.getMenuAnalyse(), hookMenu.getAnalyse());
        addMenuHelper(menuBar.getMenuHelp(), hookMenu.getHelpMenus());
        addMenuHelper(menuBar.getMenuReport(), hookMenu.getReportMenus());
        addMenuHelper(menuBar.getMenuOnline(), hookMenu.getOnlineMenus());
        addMenuHelper(menuBar.getMenuImport(), hookMenu.getImport());

        addMenuHelper(view.getPopupList(), hookMenu.getPopupMenus());
    }

    private void addMenuHelper(JMenu menu, List<JMenuItem> items) {
        addMenuHelper(menu, items, 0);
    }

    private void addMenuHelper(JMenuBar menuBar, List<JMenuItem> items, int existingCount) {
        for (JMenuItem item : items) {
            if (item != null) {
                menuBar.add(item, menuBar.getMenuCount() - existingCount);
            }
        }
        menuBar.revalidate();
    }

    private void addMenuHelper(JMenu menu, List<JMenuItem> items, int existingCount) {
        for (JMenuItem item : items) {
            if (item != null) {
                if (item == ExtensionHookMenu.MENU_SEPARATOR) {
                    menu.addSeparator();
                    continue;
                }

                menu.add(item, menu.getItemCount() - existingCount);
            }
        }

        menu.revalidate();
    }

    private void addMenuHelper(List<JMenuItem> menuList, List<JMenuItem> items) {
        for (JMenuItem item : items) {
            if (item != null) {
                menuList.add(item);
            }
        }
    }

    private void removeMenu(View view, ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        ExtensionHookMenu hookMenu = hook.getHookMenuNoInit();
        if (hookMenu == null) {
            return;
        }

        MainMenuBar menuBar = view.getMainFrame().getMainMenuBar();

        removeMenuHelper(menuBar, hookMenu.getNewMenus());

        removeMenuHelper(menuBar.getMenuFile(), hookMenu.getFile());
        removeMenuHelper(menuBar.getMenuTools(), hookMenu.getTools());
        removeMenuHelper(menuBar.getMenuEdit(), hookMenu.getEdit());
        removeMenuHelper(menuBar.getMenuView(), hookMenu.getView());
        removeMenuHelper(menuBar.getMenuAnalyse(), hookMenu.getAnalyse());
        removeMenuHelper(menuBar.getMenuHelp(), hookMenu.getHelpMenus());
        removeMenuHelper(menuBar.getMenuReport(), hookMenu.getReportMenus());
        removeMenuHelper(menuBar.getMenuOnline(), hookMenu.getOnlineMenus());
        removeMenuHelper(menuBar.getMenuImport(), hookMenu.getImport());

        removeMenuHelper(view.getPopupList(), hookMenu.getPopupMenus());
    }

    private void removeMenuHelper(JMenuBar menuBar, List<JMenuItem> items) {
        for (JMenuItem item : items) {
            if (item != null) {
                menuBar.remove(item);
            }
        }
        menuBar.revalidate();
    }

    private void removeMenuHelper(JMenu menu, List<JMenuItem> items) {
        for (JMenuItem item : items) {
            if (item != null) {
                menu.remove(item);
            }
        }
        menu.revalidate();
    }

    private void removeMenuHelper(List<JMenuItem> menuList, List<JMenuItem> items) {
        for (JMenuItem item : items) {
            if (item != null) {
                menuList.remove(item);
            }
        }
    }

    private void hookOptions(ExtensionHook hook) {
        List<AbstractParam> list = hook.getOptionsParamSetList();

        for (AbstractParam paramSet : list) {
            try {
                model.getOptionsParam().addParamSet(paramSet);

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void unloadOptions(ExtensionHook hook) {
        List<AbstractParam> list = hook.getOptionsParamSetList();

        for (AbstractParam paramSet : list) {
            try {
                model.getOptionsParam().removeParamSet(paramSet);

            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    private void hookView(Extension extension, View view, ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        ExtensionHookView pv = hook.getHookViewNoInit();
        if (pv == null) {
            return;
        }

        for (ContextPanelFactory contextPanelFactory : pv.getContextPanelFactories()) {
            try {
                view.addContextPanelFactory(contextPanelFactory);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding a ContextPanelFactory from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        MainToolbarPanel mainToolBarPanel = view.getMainFrame().getMainToolbarPanel();
        for (Component component : pv.getMainToolBarComponents()) {
            try {
                mainToolBarPanel.addToolBarComponent(component);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while adding a component to the main tool bar panel, from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        view.getWorkbench().addPanels(pv.getSelectPanel(), WorkbenchPanel.PanelType.SELECT);
        view.getWorkbench().addPanels(pv.getWorkPanel(), WorkbenchPanel.PanelType.WORK);
        view.getWorkbench().addPanels(pv.getStatusPanel(), WorkbenchPanel.PanelType.STATUS);

        addParamPanel(pv.getSessionPanel(), view.getSessionDialog());
        addParamPanel(pv.getOptionsPanel(), view.getOptionsDialog(""));

        for (DisplayedMessageChangedListener changedListener :
                pv.getRequestPanelDisplayedMessageChangedListeners()) {
            view.getRequestPanel().addDisplayedMessageChangedListener(changedListener);
        }

        for (DisplayedMessageChangedListener changedListener :
                pv.getResponsePanelDisplayedMessageChangedListeners()) {
            view.getResponsePanel().addDisplayedMessageChangedListener(changedListener);
        }
    }

    private void removeView(Extension extension, View view, ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        ExtensionHookView pv = hook.getHookViewNoInit();
        if (pv == null) {
            return;
        }

        for (ContextPanelFactory contextPanelFactory : pv.getContextPanelFactories()) {
            try {
                view.removeContextPanelFactory(contextPanelFactory);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing a ContextPanelFactory from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        MainToolbarPanel mainToolBarPanel = view.getMainFrame().getMainToolbarPanel();
        for (Component component : pv.getMainToolBarComponents()) {
            try {
                mainToolBarPanel.removeToolBarComponent(component);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing a component from the main tool bar panel, from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        view.getWorkbench().removePanels(pv.getSelectPanel(), WorkbenchPanel.PanelType.SELECT);
        view.getWorkbench().removePanels(pv.getWorkPanel(), WorkbenchPanel.PanelType.WORK);
        view.getWorkbench().removePanels(pv.getStatusPanel(), WorkbenchPanel.PanelType.STATUS);

        if (!(pv.getSelectPanel().isEmpty()
                && pv.getWorkPanel().isEmpty()
                && pv.getStatusPanel().isEmpty())) {
            view.refreshTabViewMenus();
        }

        removeParamPanel(pv.getSessionPanel(), view.getSessionDialog());
        removeParamPanel(pv.getOptionsPanel(), view.getOptionsDialog(""));

        for (DisplayedMessageChangedListener changedListener :
                pv.getRequestPanelDisplayedMessageChangedListeners()) {
            view.getRequestPanel().removeDisplayedMessageChangedListener(changedListener);
        }

        for (DisplayedMessageChangedListener changedListener :
                pv.getResponsePanelDisplayedMessageChangedListeners()) {
            view.getResponsePanel().removeDisplayedMessageChangedListener(changedListener);
        }
    }

    public void removeStatusPanel(AbstractPanel panel) {
        if (!hasView()) {
            return;
        }

        view.getWorkbench().removePanel(panel, WorkbenchPanel.PanelType.STATUS);
    }

    public void removeOptionsPanel(AbstractParamPanel panel) {
        if (!hasView()) {
            return;
        }

        view.getOptionsDialog("").removeParamPanel(panel);
    }

    public void removeOptionsParamSet(AbstractParam params) {
        model.getOptionsParam().removeParamSet(params);
    }

    public void removeWorkPanel(AbstractPanel panel) {
        if (!hasView()) {
            return;
        }

        view.getWorkbench().removePanel(panel, WorkbenchPanel.PanelType.WORK);
    }

    public void removePopupMenuItem(ExtensionPopupMenuItem popupMenuItem) {
        if (!hasView()) {
            return;
        }

        view.getPopupList().remove(popupMenuItem);
    }

    public void removeFileMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuFile().remove(menuItem);
    }

    public void removeEditMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuEdit().remove(menuItem);
    }

    public void removeViewMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuView().remove(menuItem);
    }

    public void removeToolsMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuTools().remove(menuItem);
    }

    public void removeHelpMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuHelp().remove(menuItem);
    }

    public void removeReportMenuItem(JMenuItem menuItem) {
        if (!hasView()) {
            return;
        }

        view.getMainFrame().getMainMenuBar().getMenuReport().remove(menuItem);
    }

    private void initAllExtension(double progressFactor) {
        double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            Extension extension = getExtension(i);
            try {
                setExtensionAdaptorView(extension);

                extension.init();
                extension.databaseOpen(Model.getSingleton().getDb());
                if (hasView()) {
                    view.addSplashScreenLoadingCompletion(factorPerc);
                }

            } catch (Throwable e) {
                logExtensionInitError(extension, e);
            }
        }
    }

    private void initModelAllExtension(Model model, double progressFactor) {
        double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            Extension extension = getExtension(i);
            try {
                extension.initModel(model);
                if (hasView()) {
                    view.addSplashScreenLoadingCompletion(factorPerc);
                }

            } catch (Exception e) {
                logExtensionInitError(extension, e);
            }
        }
    }

    private void initViewAllExtension(final View view, double progressFactor) {
        if (!hasView()) {
            return;
        }

        final double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            final Extension extension = getExtension(i);
            try {
                EventQueue.invokeAndWait(
                        () -> {
                            extension.initView(view);
                            view.addSplashScreenLoadingCompletion(factorPerc);
                        });

            } catch (Exception e) {
                logExtensionInitError(extension, e);
            }
        }
    }

    private void initXMLAllExtension(Session session, OptionsParam options, double progressFactor) {
        double factorPerc = progressFactor / getExtensionCount();

        for (int i = 0; i < getExtensionCount(); i++) {
            Extension extension = getExtension(i);
            try {
                extension.initXML(session, options);
                if (hasView()) {
                    view.addSplashScreenLoadingCompletion(factorPerc);
                }

            } catch (Exception e) {
                logExtensionInitError(extension, e);
            }
        }
    }

    public void removeExtension(Extension extension) {
        extensionList.remove(extension);
        extensionsMap.remove(extension.getClass());

        extension.stop();
        unhook(extension);
        extension.destroy();
    }

    private void unhook(Extension extension) {
        ExtensionHook hook = extensionHooks.remove(extension);
        if (hook == null) {
            LOGGER.error(
                    "ExtensionHook not found for: {}", extension.getClass().getCanonicalName());
            return;
        }

        unloadOptions(hook);

        unhookProxies(hook);

        removeSiteMapListener(hook);

        for (ContextDataFactory contextDataFactory : hook.getContextDataFactories()) {
            try {
                model.removeContextDataFactory(contextDataFactory);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing a ContextDataFactory from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        for (ApiImplementor apiImplementor : hook.getApiImplementors()) {
            try {
                API.getInstance().removeApiImplementor(apiImplementor);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing an ApiImplementor from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        for (HttpSenderListener httpSenderListener : hook.getHttpSenderListeners()) {
            try {
                HttpSender.removeListener(httpSenderListener);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing an HttpSenderListener from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        for (Class<? extends Variant> variant : hook.getVariants()) {
            try {
                model.getVariantFactory().removeVariant(variant);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing a Variant from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        for (HrefTypeInfo hrefTypeInfo : hook.getHrefsTypeInfo()) {
            try {
                HrefTypeInfo.removeType(hrefTypeInfo);
            } catch (Exception e) {
                LOGGER.error(
                        "Error while removing a HrefTypeInfo from {}",
                        extension.getClass().getCanonicalName(),
                        e);
            }
        }

        removeViewInEDT(extension, hook);
    }

    private void removeViewInEDT(final Extension extension, final ExtensionHook hook) {
        if (!hasView()) {
            return;
        }

        if (EventQueue.isDispatchThread()) {
            removeView(extension, view, hook);
            removeMenu(view, hook);
        } else {
            EventQueue.invokeLater(() -> removeViewInEDT(extension, hook));
        }
    }

    public List<String> getUnsavedResources() {
        return collectMessages(Extension::getUnsavedResources);
    }

    private List<String> collectMessages(Function<Extension, List<String>> function) {
        return extensionList.stream()
                .map(
                        e -> {
                            try {
                                List<String> messages = function.apply(e);
                                if (messages != null) {
                                    return messages;
                                }
                            } catch (Throwable ex) {
                                LOGGER.error(
                                        "Error while getting messages from {}",
                                        e.getClass().getCanonicalName(),
                                        ex);
                            }
                            return Collections.<String>emptyList();
                        })
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    public List<String> getActiveActions() {
        return collectMessages(Extension::getActiveActions);
    }
}
