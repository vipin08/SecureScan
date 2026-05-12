package org.zaproxy.zap.scan;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public abstract class BaseScannerThread<StartOptions extends ScanStartOptions> extends Thread {

    private StartOptions startOptions;
    private int progress = 0;
    private int maximumProgress = 100;
    private boolean paused;
    private boolean running;

    private ReentrantLock pauseLock = new ReentrantLock();

    private Condition pausedCondition = pauseLock.newCondition();

    public StartOptions getStartOptions() {
        return startOptions;
    }

    public void setStartOptions(StartOptions startOptions) {
        this.startOptions = startOptions;
    }

    public int getScanProgress() {
        return progress;
    }

    public void setScanProgress(int progress) {
        this.progress = progress;
    }

    public void setScanMaximumProgress(int maximumProgress) {
        this.maximumProgress = maximumProgress;
    }

    public int getScanMaximumProgress() {
        return maximumProgress;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isRunning() {
        return running;
    }

    public void setPaused(boolean paused) {

        pauseLock.lock();
        this.paused = paused;

        if (!this.paused) pausedCondition.signalAll();
        pauseLock.unlock();
    }

    protected void checkPausedAndWait() {
        pauseLock.lock();

        while (paused) {
            try {
                pausedCondition.await();
            } catch (InterruptedException e) {
            }
        }

        pauseLock.unlock();
    }

    public void setRunningState(boolean running) {
        this.running = running;
    }

    public boolean hasRun() {
        return getState() != State.NEW;
    }

    @Override
    public void run() {
        this.startScan();
    }

    public void pauseScan() {
        setPaused(true);
    }

    public void resumeScan() {
        setPaused(false);
    }

    public void stopScan() {
        setPaused(false);
        setRunningState(false);
    }

    public void startScan() {
        setRunningState(true);
        this.scan();
    }

    @Override
    public synchronized void start() {

        if (startOptions == null) {
            throw new IllegalStateException(
                    "No scan start options have been set for the Scanner thread.");
        }
        super.start();
    }

    protected abstract void scan();
}
