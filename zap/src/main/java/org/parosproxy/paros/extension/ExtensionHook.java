package org.parosproxy.paros.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.core.proxy.ConnectRequestProxyListener;
import org.parosproxy.paros.core.proxy.OverrideMessageProxyListener;
import org.parosproxy.paros.core.proxy.ProxyListener;
import org.parosproxy.paros.core.scanner.ScannerHook;
import org.parosproxy.paros.core.scanner.Variant;
import org.parosproxy.paros.model.Model;
import org.zaproxy.zap.PersistentConnectionListener;
import org.zaproxy.zap.extension.AddOnInstallationStatusListener;
import org.zaproxy.zap.extension.AddonFilesChangedListener;
import org.zaproxy.zap.extension.api.ApiImplementor;
import org.zaproxy.zap.model.ContextDataFactory;
import org.zaproxy.zap.network.HttpSenderListener;
import org.zaproxy.zap.view.HrefTypeInfo;
import org.zaproxy.zap.view.SiteMapListener;

public class ExtensionHook {

    private ExtensionHookMenu hookMenu;

    private ExtensionHookView hookView;

    private Model model = null;
    private Vector<OptionsChangedListener> optionsListenerList = new Vector<>();

    private Vector<ProxyListener> proxyListenerList = new Vector<>();

    private List<OverrideMessageProxyListener> overrideMessageProxyListenersList;

    private List<ConnectRequestProxyListener> connectRequestProxyListeners;

    private Vector<SessionChangedListener> sessionListenerList = new Vector<>();
    private Vector<AbstractParam> optionsParamSetList = new Vector<>();

    private Vector<SiteMapListener> siteMapListenerList = new Vector<>();

    private Vector<ScannerHook> scannerHookList = new Vector<>();
    private Vector<PersistentConnectionListener> persistentConnectionListenerList = new Vector<>();
    private List<AddonFilesChangedListener> addonFilesChangedListenerList = new ArrayList<>();

    private List<ContextDataFactory> contextDataFactories;

    private List<AddOnInstallationStatusListener> addOnInstallationStatusListeners;

    private List<ApiImplementor> apiImplementors;

    private List<HttpSenderListener> httpSenderListeners;

    private List<Class<? extends Variant>> variants;

    private List<HrefTypeInfo> hrefsTypeInfo;

    private ViewDelegate view = null;
    private CommandLineArgument[] arg = new CommandLineArgument[0];

    public ExtensionHook(Model model, ViewDelegate view) {
        this.view = view;
        this.model = model;
    }

    public void addOptionsChangedListener(OptionsChangedListener listener) {
        optionsListenerList.add(listener);
    }

    public void addOptionsParamSet(AbstractParam paramSet) {
        optionsParamSetList.add(paramSet);
    }

    public void addProxyListener(ProxyListener listener) {
        proxyListenerList.add(listener);
    }

    public void addConnectionRequestProxyListener(ConnectRequestProxyListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Parameter listener must not be null.");
        }

        if (connectRequestProxyListeners == null) {
            connectRequestProxyListeners = new ArrayList<>();
        }
        connectRequestProxyListeners.add(listener);
    }

    List<ConnectRequestProxyListener> getConnectRequestProxyListeners() {
        if (connectRequestProxyListeners == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(connectRequestProxyListeners);
    }

    public void addSessionListener(SessionChangedListener listener) {
        sessionListenerList.add(listener);
    }

    @Deprecated
    public void addSiteMapListner(SiteMapListener listener) {
        siteMapListenerList.add(listener);
    }

    public void addSiteMapListener(SiteMapListener listener) {
        siteMapListenerList.add(listener);
    }

    public void addScannerHook(ScannerHook hook) {
        scannerHookList.add(hook);
    }

    public void addPersistentConnectionListener(PersistentConnectionListener listener) {
        persistentConnectionListenerList.add(listener);
    }

    public void addCommandLine(CommandLineArgument[] arg) {
        this.arg = arg;
    }

    public void addAddonFilesChangedListener(AddonFilesChangedListener listener) {
        addonFilesChangedListenerList.add(listener);
    }

    public void addAddOnInstallationStatusListener(AddOnInstallationStatusListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Parameter listener must not be null.");
        }

        if (addOnInstallationStatusListeners == null) {
            addOnInstallationStatusListeners = new ArrayList<>();
        }
        addOnInstallationStatusListeners.add(listener);
    }

    List<AddOnInstallationStatusListener> getAddOnInstallationStatusListeners() {
        if (addOnInstallationStatusListeners == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(addOnInstallationStatusListeners);
    }

    public ExtensionHookMenu getHookMenu() {
        if (hookMenu == null) {
            hookMenu = new ExtensionHookMenu();
        }
        return hookMenu;
    }

    ExtensionHookMenu getHookMenuNoInit() {
        return hookMenu;
    }

    public ExtensionHookView getHookView() {
        if (hookView == null) {
            hookView = new ExtensionHookView();
        }
        return hookView;
    }

    ExtensionHookView getHookViewNoInit() {
        return hookView;
    }

    public Model getModel() {
        return model;
    }

    public Vector<OptionsChangedListener> getOptionsChangedListenerList() {
        return optionsListenerList;
    }

    public Vector<AbstractParam> getOptionsParamSetList() {
        return optionsParamSetList;
    }

    public Vector<ProxyListener> getProxyListenerList() {
        return proxyListenerList;
    }

    public Vector<SessionChangedListener> getSessionListenerList() {
        return sessionListenerList;
    }

    public Vector<SiteMapListener> getSiteMapListenerList() {
        return siteMapListenerList;
    }

    public Vector<ScannerHook> getScannerHookList() {
        return scannerHookList;
    }

    public Vector<PersistentConnectionListener> getPersistentConnectionListener() {
        return persistentConnectionListenerList;
    }

    public ViewDelegate getView() {
        return view;
    }

    public CommandLineArgument[] getCommandLineArgument() {
        return arg;
    }

    public List<AddonFilesChangedListener> getAddonFilesChangedListener() {
        return addonFilesChangedListenerList;
    }

    public void addOverrideMessageProxyListener(
            OverrideMessageProxyListener overrideMessageProxyListener) {
        getOverrideMessageProxyListenerList().add(overrideMessageProxyListener);
    }

    public List<OverrideMessageProxyListener> getOverrideMessageProxyListenerList() {
        if (overrideMessageProxyListenersList == null) {
            overrideMessageProxyListenersList = new ArrayList<>();
        }
        return overrideMessageProxyListenersList;
    }

    public void addContextDataFactory(ContextDataFactory contextDataFactory) {
        if (contextDataFactories == null) {
            contextDataFactories = new ArrayList<>();
        }
        contextDataFactories.add(contextDataFactory);
    }

    List<ContextDataFactory> getContextDataFactories() {
        if (contextDataFactories == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(contextDataFactories);
    }

    public void addApiImplementor(ApiImplementor apiImplementor) {
        if (apiImplementor == null) {
            throw new IllegalArgumentException("Parameter apiImplementor must not be null.");
        }

        if (apiImplementors == null) {
            apiImplementors = new ArrayList<>();
        }
        apiImplementors.add(apiImplementor);
    }

    List<ApiImplementor> getApiImplementors() {
        if (apiImplementors == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(apiImplementors);
    }

    public void addHttpSenderListener(HttpSenderListener httpSenderListener) {
        if (httpSenderListener == null) {
            throw new IllegalArgumentException("Parameter httpSenderListener must not be null.");
        }

        if (httpSenderListeners == null) {
            httpSenderListeners = new ArrayList<>();
        }
        httpSenderListeners.add(httpSenderListener);
    }

    List<HttpSenderListener> getHttpSenderListeners() {
        if (httpSenderListeners == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(httpSenderListeners);
    }

    public void addVariant(Class<? extends Variant> variant) {
        if (variant == null) {
            throw new IllegalArgumentException("Parameter variant must not be null.");
        }

        if (variants == null) {
            variants = new ArrayList<>();
        }
        variants.add(variant);
    }

    List<Class<? extends Variant>> getVariants() {
        if (variants == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(variants);
    }

    public void addHrefType(HrefTypeInfo hrefTypeInfo) {
        if (hrefsTypeInfo == null) {
            hrefsTypeInfo = new ArrayList<>(1);
        }
        hrefsTypeInfo.add(hrefTypeInfo);
    }

    List<HrefTypeInfo> getHrefsTypeInfo() {
        if (hrefsTypeInfo == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(hrefsTypeInfo);
    }
}
