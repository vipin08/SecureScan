package org.zaproxy.zap.extension.ascan;

import org.parosproxy.paros.core.scanner.ScannerParam;
import org.zaproxy.zap.extension.ascan.AttackModeScanner.AttackModeScannerThread;
import org.zaproxy.zap.extension.ruleconfig.RuleConfigParam;
import org.zaproxy.zap.model.Target;

public class AttackScan extends ActiveScan {

    private final AttackModeScannerThread attackModeScannerThread;

    @SuppressWarnings("deprecation")
    public AttackScan(
            String displayName,
            ScannerParam scannerParam,
            org.parosproxy.paros.network.ConnectionParam param,
            ScanPolicy scanPolicy,
            RuleConfigParam ruleConfigParam) {
        this(displayName, scannerParam, scanPolicy, ruleConfigParam, null);
    }

    AttackScan(
            String displayName,
            ScannerParam scannerParam,
            ScanPolicy scanPolicy,
            RuleConfigParam ruleConfigParam,
            AttackModeScannerThread attackModeScannerThread) {
        super(displayName, scannerParam, scanPolicy, ruleConfigParam);
        this.attackModeScannerThread = attackModeScannerThread;
    }

    @Override
    public void start(Target target) {

    }

    @Override
    public void stopScan() {}

    @Override
    public boolean isStopped() {
        return false;
    }

    @Override
    public int getProgress() {
        return 0;
    }

    @Override
    public int getMaximum() {
        return 100;
    }

    @Override
    public void pauseScan() {

    }

    @Override
    public void resumeScan() {

    }

    @Override
    public boolean isPaused() {
        return false;
    }

    @Override
    public boolean isRunning() {
        return true;
    }

    boolean isDone() {
        if (attackModeScannerThread == null) {
            return false;
        }
        return !attackModeScannerThread.isRunning() || !attackModeScannerThread.isActive();
    }
}
