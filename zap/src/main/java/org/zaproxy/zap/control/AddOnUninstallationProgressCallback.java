package org.zaproxy.zap.control;

public interface AddOnUninstallationProgressCallback {

    void uninstallingAddOn(AddOn addOn, boolean updating);

    void activeScanRulesWillBeRemoved(int numberOfRules);

    void activeScanRuleRemoved(String name);

    void passiveScanRulesWillBeRemoved(int numberOfRules);

    void passiveScanRuleRemoved(String name);

    void filesWillBeRemoved(int numberOfFiles);

    void fileRemoved();

    void extensionsWillBeRemoved(int numberOfExtensions);

    void extensionRemoved(String name);

    void addOnUninstalled(boolean uninstalled);
}
