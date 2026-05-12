package org.zaproxy.zap.extension.pscan;

import java.util.List;

public interface PassiveScanRuleManager {

    boolean add(PassiveScanner scanRule);

    PassiveScanner getScanRule(int id);

    List<PassiveScanner> getScanRules();

    List<PluginPassiveScanner> getPluginScanRules();

    boolean remove(PassiveScanner scanRule);

    boolean remove(String className);
}
