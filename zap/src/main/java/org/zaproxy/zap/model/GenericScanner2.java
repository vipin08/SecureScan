package org.zaproxy.zap.model;

public interface GenericScanner2 extends Runnable {

    void setScanId(int id);

    int getScanId();

    void setDisplayName(String name);

    String getDisplayName();

    void stopScan();

    boolean isStopped();

    int getProgress();

    int getMaximum();

    void pauseScan();

    void resumeScan();

    boolean isPaused();

    boolean isRunning();
}
