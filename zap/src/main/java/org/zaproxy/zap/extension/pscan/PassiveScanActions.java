package org.zaproxy.zap.extension.pscan;

import org.parosproxy.paros.core.scanner.Alert;
import org.parosproxy.paros.model.HistoryReference;

public interface PassiveScanActions {

    void addHistoryTag(HistoryReference historyRef, String tag);

    void raiseAlert(HistoryReference historyRef, Alert alert);
}
