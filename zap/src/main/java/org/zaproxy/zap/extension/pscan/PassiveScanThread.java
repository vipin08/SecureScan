package org.zaproxy.zap.extension.pscan;

import java.util.Set;
import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.extension.history.ProxyListenerLog;
import org.parosproxy.paros.model.HistoryReference;

@SuppressWarnings("removal")
@Deprecated(forRemoval = true, since = "2.12.0")
public class PassiveScanThread extends Thread {

    public static final int PROXY_LISTENER_ORDER = ProxyListenerLog.PROXY_LISTENER_ORDER + 1;

    private PassiveScanTaskHelper helper;

    private HistoryReference href = null;

    private String currentRuleName = "";
    private String currentUrl = "";
    private long currentRuleStartTime = 0;

    public PassiveScanThread(PassiveScanTaskHelper helper, HistoryReference href) {
        if (helper == null) {
            throw new IllegalArgumentException("Parameter helper must not be null.");
        }

        this.helper = helper;
        this.href = href;
    }

    @Override
    public void run() {

    }

    public void raiseAlert(int id, Alert alert) {
        helper.raiseAlert(href, alert);
    }

    @Deprecated
    public void addTag(int id, String tag) {
        addTag(tag);
    }

    public void addTag(String tag) {
        helper.addHistoryTag(href, tag);
    }

    public static void addApplicableHistoryType(int type) {
        PassiveScanTaskHelper.addApplicableHistoryType(type);
    }

    public static void removeApplicableHistoryType(int type) {
        PassiveScanTaskHelper.removeApplicableHistoryType(type);
    }

    public static Set<Integer> getOptedInHistoryTypes() {
        return PassiveScanTaskHelper.getOptedInHistoryTypes();
    }

    public static Set<Integer> getApplicableHistoryTypes() {
        return PassiveScanTaskHelper.getApplicableHistoryTypes();
    }

    public String getCurrentRuleName() {
        return currentRuleName;
    }

    public String getCurrentUrl() {
        return currentUrl;
    }

    public long getCurrentRuleStartTime() {
        return currentRuleStartTime;
    }
}
