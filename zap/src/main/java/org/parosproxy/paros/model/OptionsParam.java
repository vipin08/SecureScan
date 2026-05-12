package org.parosproxy.paros.model;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.lang3.SystemUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;
import org.parosproxy.paros.extension.option.DatabaseParam;
import org.parosproxy.paros.extension.option.OptionsParamView;
import org.zaproxy.zap.extension.anticsrf.AntiCsrfParam;
import org.zaproxy.zap.extension.api.OptionsParamApi;
import org.zaproxy.zap.extension.autoupdate.OptionsParamCheckForUpdates;
import org.zaproxy.zap.extension.ext.ExtensionParam;

public class OptionsParam extends AbstractParam {

    private static final Logger LOGGER = LogManager.getLogger(OptionsParam.class);

    private static final String USER_DIR = "userDir";

    @SuppressWarnings("deprecation")
    private org.parosproxy.paros.core.proxy.ProxyParam proxyParam =
            new org.parosproxy.paros.core.proxy.ProxyParam();

    @SuppressWarnings("deprecation")
    private org.parosproxy.paros.network.ConnectionParam connectionParam =
            new org.parosproxy.paros.network.ConnectionParam();

    private OptionsParamView viewParam = new OptionsParamView();

    private OptionsParamCheckForUpdates checkForUpdatesParam = new OptionsParamCheckForUpdates();
    private OptionsParamApi apiParam = new OptionsParamApi();

    @SuppressWarnings({"deprecation", "removal"})
    private org.zaproxy.zap.extension.globalexcludeurl.GlobalExcludeURLParam globalExcludeURLParam =
            new org.zaproxy.zap.extension.globalexcludeurl.GlobalExcludeURLParam() {

                @Override
                public List<String> getTokensNames() {
                    return List.of();
                }
            };

    private DatabaseParam databaseParam = new DatabaseParam();

    private ExtensionParam extensionParam = new ExtensionParam();

    private Vector<AbstractParam> paramSetList = new Vector<>();
    private Map<Class<? extends AbstractParam>, AbstractParam> abstractParamsMap = new HashMap<>();
    private boolean gui = true;
    private File userDirectory = SystemUtils.getUserHome();

    public OptionsParam() {}

    @Deprecated
    public org.parosproxy.paros.network.ConnectionParam getConnectionParam() {
        return connectionParam;
    }

    @Deprecated
    public org.parosproxy.paros.core.proxy.ProxyParam getProxyParam() {
        return proxyParam;
    }

    @Deprecated
    public void setProxyParam(org.parosproxy.paros.core.proxy.ProxyParam proxyParam) {
        this.proxyParam = proxyParam;
    }

    @Deprecated
    public void setConnectionParam(org.parosproxy.paros.network.ConnectionParam connectionParam) {
        this.connectionParam = connectionParam;
    }

    public void setViewParam(OptionsParamView viewParam) {
        this.viewParam = viewParam;
    }

    public OptionsParamView getViewParam() {
        return viewParam;
    }

    public OptionsParamCheckForUpdates getCheckForUpdatesParam() {
        return checkForUpdatesParam;
    }

    public void addParamSet(AbstractParam paramSet) {
        paramSetList.add(paramSet);
        abstractParamsMap.put(paramSet.getClass(), paramSet);
        paramSet.load(getConfig());
    }

    public void removeParamSet(AbstractParam paramSet) {
        paramSetList.remove(paramSet);
        abstractParamsMap.remove(paramSet.getClass());
    }

    public <T extends AbstractParam> T getParamSet(Class<T> clazz) {
        if (clazz != null) {
            AbstractParam abstractParam = abstractParamsMap.get(clazz);
            if (abstractParam != null) {
                return clazz.cast(abstractParam);
            }
        }
        return null;
    }

    @Override
    protected void parse() {
        getViewParam().load(getConfig());
        getCheckForUpdatesParam().load(getConfig());
        getApiParam().load(getConfig());
        getDatabaseParam().load(getConfig());
        getExtensionParam().load(getConfig());

        String userDir = null;
        try {
            userDir = getConfig().getString(USER_DIR);
            if (userDir != null) {
                this.userDirectory = new File(userDir);
            }
        } catch (Exception e) {

            try {
                File file = (File) getConfig().getProperty(USER_DIR);
                if (file != null && file.isDirectory()) {
                    this.userDirectory = file;
                }
            } catch (Exception e1) {
                LOGGER.error(e1.getMessage(), e1);
            }
        }
    }

    public void reloadConfigParamSets() {
        for (int i = 0; i < paramSetList.size(); i++) {
            paramSetList.get(i).load(getConfig());
        }
    }

    public void resetAll() {
        for (int i = 0; i < paramSetList.size(); i++) {
            paramSetList.get(i).reset();
        }
    }

    public boolean isGUI() {
        return gui;
    }

    public void setGUI(boolean gui) {
        this.gui = gui;
    }

    public File getUserDirectory() {
        return userDirectory;
    }

    public void setUserDirectory(File currentDirectory) {
        this.userDirectory = currentDirectory;

        getConfig().setProperty(USER_DIR, currentDirectory.getAbsolutePath());
        try {
            getConfig().save();
        } catch (ConfigurationException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Deprecated
    public AntiCsrfParam getAntiCsrfParam() {
        return getParamSet(AntiCsrfParam.class);
    }

    @SuppressWarnings("removal")
    @Deprecated(since = "2.13.0", forRemoval = true)
    public org.zaproxy.zap.extension.globalexcludeurl.GlobalExcludeURLParam
            getGlobalExcludeURLParam() {
        return globalExcludeURLParam;
    }

    public OptionsParamApi getApiParam() {
        return apiParam;
    }

    public DatabaseParam getDatabaseParam() {
        return databaseParam;
    }

    public ExtensionParam getExtensionParam() {
        return extensionParam;
    }
}
