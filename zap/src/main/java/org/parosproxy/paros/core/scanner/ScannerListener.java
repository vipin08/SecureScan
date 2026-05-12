package org.parosproxy.paros.core.scanner;

import org.parosproxy.paros.network.HttpMessage;

public interface ScannerListener {

    void scannerComplete(int id);

    void hostNewScan(int id, String hostAndPort, HostProcess hostThread);

    void hostProgress(int id, String hostAndPort, String msg, int percentage);

    void hostComplete(int id, String hostAndPort);

    void alertFound(Alert alert);

    void notifyNewMessage(HttpMessage msg);

    default void filteredMessage(HttpMessage msg, String reason) {}
}
