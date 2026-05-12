package org.zaproxy.zap.extension.pscan;

import net.htmlparser.jericho.Source;
import org.parosproxy.paros.core.scanner.Plugin.AlertThreshold;
import org.parosproxy.paros.network.HttpMessage;

public interface PassiveScanner {

    default void scanHttpRequestSend(HttpMessage msg, int id) {}

    default void scanHttpResponseReceive(HttpMessage msg, int id, Source source) {}

    default void setPassiveScanActions(PassiveScanActions actions) {}

    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true, since = "2.12.0")
    default void setParent(PassiveScanThread parent) {}

    String getName();

    void setEnabled(boolean enabled);

    boolean isEnabled();

    @Deprecated
    default AlertThreshold getLevel() {
        return AlertThreshold.MEDIUM;
    }

    @Deprecated
    default void setLevel(AlertThreshold level) {}

    boolean appliesToHistoryType(int historyType);

    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true, since = "2.16.0")
    default void setTaskHelper(PassiveScanTaskHelper helper) {}

    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true, since = "2.16.0")
    default PassiveScanTaskHelper getTaskHelper() {
        return null;
    }
}
