package org.zaproxy.zap.scan;

public interface ScanListener {

    void scanStarted(int contextId);

    void scanFinished(int contextId);

    void scanProgress(int contextId, int progress, int maximumProgress);
}
