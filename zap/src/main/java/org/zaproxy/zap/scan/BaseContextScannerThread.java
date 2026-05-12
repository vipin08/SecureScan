package org.zaproxy.zap.scan;

import java.util.LinkedHashSet;
import java.util.Set;
import org.zaproxy.zap.model.Context;

public abstract class BaseContextScannerThread<
                StartOptions extends ScanStartOptions, Listener extends ScanListener>
        extends BaseScannerThread<StartOptions> {

    protected Set<Listener> listeners;
    protected int contextId;

    public BaseContextScannerThread(int contextId) {
        super();
        this.contextId = contextId;
        this.listeners = new LinkedHashSet<>();
    }

    public void addScanListener(Listener l) {
        listeners.add(l);
    }

    public void removeScanListener(Listener l) {
        listeners.remove(l);
    }

    protected void notifyScanStarted() {
        for (ScanListener l : listeners) l.scanStarted(contextId);
    }

    protected void notifyScanFinished() {
        for (ScanListener l : listeners) l.scanFinished(contextId);
    }

    protected void notifyScanProgress() {
        for (ScanListener l : listeners)
            l.scanProgress(contextId, getScanProgress(), getScanMaximumProgress());
    }

    @Override
    public void setScanProgress(int progress) {
        super.setScanProgress(progress);
        notifyScanProgress();
    }
}
