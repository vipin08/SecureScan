package org.parosproxy.paros.common;

public class ThreadPool {

    private Thread[] pool = null;
    private final String threadsBaseName;

    public ThreadPool(int maxThreadCount) {
        this(maxThreadCount, null);
    }

    public ThreadPool(int maxThreadCount, String threadsBaseName) {
        pool = new Thread[maxThreadCount];
        this.threadsBaseName = threadsBaseName;
    }

    public synchronized Thread getFreeThreadAndRun(Runnable runnable) {

        for (int i = 0; i < pool.length; i++) {
            if (pool[i] == null || !pool[i].isAlive()) {
                pool[i] = new Thread(runnable);
                if (threadsBaseName != null) {
                    pool[i].setName(threadsBaseName + i);
                }
                pool[i].setDaemon(true);
                pool[i].start();
                return pool[i];
            }
        }
        return null;
    }

    public void waitAllThreadComplete(int waitInMillis) {
        for (int i = 0; i < pool.length; i++) {
            if (pool[i] != null && pool[i].isAlive()) {
                try {
                    pool[i].join(waitInMillis);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    public boolean isAllThreadComplete() {
        for (int i = 0; i < pool.length; i++) {
            if (pool[i] != null && pool[i].isAlive()) {
                return false;
            }
        }
        return true;
    }
}
