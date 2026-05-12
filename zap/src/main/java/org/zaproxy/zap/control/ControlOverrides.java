package org.zaproxy.zap.control;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ControlOverrides {
    private int proxyPort = -1;
    private String proxyHost = null;
    private Map<String, String> configs = new LinkedHashMap<>();
    private boolean experimentalDb = false;

    public int getProxyPort() {
        return proxyPort;
    }

    public void setProxyPort(int proxyPort) {
        this.proxyPort = proxyPort;
    }

    public String getProxyHost() {
        if (proxyHost != null && proxyHost.length() == 0) {

            return "0.0.0.0";
        }
        return proxyHost;
    }

    public void setProxyHost(String proxyHost) {
        this.proxyHost = proxyHost;
    }

    public Map<String, String> getOrderedConfigs() {
        return configs;
    }

    public void setOrderedConfigs(Map<String, String> configs) {
        this.configs = configs;
    }

    public boolean isExperimentalDb() {
        return experimentalDb;
    }

    public void setExperimentalDb(boolean experimentalDb) {
        this.experimentalDb = experimentalDb;
    }

    public List<String> getMandatoryAddOns() {
        return Arrays.asList("callhome", "network");
    }
}
