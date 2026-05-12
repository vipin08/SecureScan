package org.zaproxy.zap.control;

class NullUninstallationProgressCallBack implements AddOnUninstallationProgressCallback {

    private static final NullUninstallationProgressCallBack SINGLETON =
            new NullUninstallationProgressCallBack();

    private NullUninstallationProgressCallBack() {}

    public static NullUninstallationProgressCallBack getSingleton() {
        return SINGLETON;
    }

    @Override
    public void uninstallingAddOn(AddOn addOn, boolean updating) {}

    @Override
    public void activeScanRulesWillBeRemoved(int numberOfRules) {}

    @Override
    public void activeScanRuleRemoved(String name) {}

    @Override
    public void passiveScanRulesWillBeRemoved(int numberOfRules) {}

    @Override
    public void passiveScanRuleRemoved(String name) {}

    @Override
    public void filesWillBeRemoved(int numberOfFiles) {}

    @Override
    public void fileRemoved() {}

    @Override
    public void extensionsWillBeRemoved(int numberOfExtensions) {}

    @Override
    public void extensionRemoved(String name) {}

    @Override
    public void addOnUninstalled(boolean uninstalled) {}
}
