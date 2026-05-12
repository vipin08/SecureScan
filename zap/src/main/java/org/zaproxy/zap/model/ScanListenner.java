package org.zaproxy.zap.model;

public interface ScanListenner {

    void scanFinshed(String host);

    void scanProgress(String host, int progress, int maximum);
}
