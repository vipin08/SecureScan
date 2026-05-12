package org.zaproxy.zap.scan;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.zaproxy.zap.model.Context;

public abstract class BaseScannerThreadManager<ScannerThread extends BaseScannerThread<?>>
        implements ScannerThreadManager<ScannerThread, Integer> {

    private Map<Integer, ScannerThread> threadsMap;

    public BaseScannerThreadManager() {
        this.threadsMap = new HashMap<>();
    }

    @Override
    public ScannerThread getScannerThread(Integer contextId) {
        ScannerThread thread = threadsMap.get(contextId);
        if (thread == null) {
            thread = createNewScannerThread(contextId);
            threadsMap.put(contextId, thread);
        }
        return thread;
    }

    @Override
    public ScannerThread recreateScannerThreadIfHasRun(Integer contextId) {
        ScannerThread thread = threadsMap.get(contextId);
        if (thread.hasRun()) {
            thread = createNewScannerThread(contextId);
            threadsMap.put(contextId, thread);
        }
        return thread;
    }

    @Override
    public Collection<ScannerThread> getAllThreads() {
        return threadsMap.values();
    }

    @Override
    public void clearThreads() {
        threadsMap.clear();
    }

    @Override
    public void stopAllScannerThreads() {
        for (ScannerThread scanner : getAllThreads()) {
            scanner.stopScan();
        }

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {

        }

        clearThreads();
    }

    public abstract ScannerThread createNewScannerThread(int contextId);
}
