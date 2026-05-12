package org.zaproxy.zap.scan;

import java.util.Collection;

public interface ScannerThreadManager<ScannerThread extends BaseScannerThread<?>, ScanTarget> {

    public ScannerThread getScannerThread(ScanTarget scanTarget);

    public ScannerThread recreateScannerThreadIfHasRun(ScanTarget scanTarget);

    public Collection<ScannerThread> getAllThreads();

    public void clearThreads();

    public void stopAllScannerThreads();
}
