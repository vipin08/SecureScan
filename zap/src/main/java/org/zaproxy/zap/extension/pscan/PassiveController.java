package org.zaproxy.zap.extension.pscan;

public interface PassiveController {

    int getRecordsToScan();

    void clearQueue();
}
