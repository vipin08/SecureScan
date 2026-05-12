package org.parosproxy.paros.core.scanner;

import org.parosproxy.paros.network.HttpMessage;

public interface ScannerHook {

    void scannerComplete();

    void beforeScan(HttpMessage msg, AbstractPlugin plugin, Scanner scanner);

    void afterScan(HttpMessage msg, AbstractPlugin plugin, Scanner scanner);
}
