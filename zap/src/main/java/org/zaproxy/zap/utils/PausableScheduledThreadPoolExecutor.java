package org.zaproxy.zap.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class PausableScheduledThreadPoolExecutor extends ScheduledThreadPoolExecutor
        implements PausableExecutorService {

    private final ReentrantLock pauseLock = new ReentrantLock();
    private final Condition unpaused = pauseLock.newCondition();

    private boolean paused;

    private List<ExecutorTerminatedListener> listeners = new ArrayList<>(1);

    private long defaultDelayInMs;

    private boolean incrementalDefaultDelay;
    private AtomicInteger queuedTaskCount;

    public PausableScheduledThreadPoolExecutor(int corePoolSize) {
        super(corePoolSize);
    }

    public PausableScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory) {
        super(corePoolSize, threadFactory);
    }

    public PausableScheduledThreadPoolExecutor(int corePoolSize, RejectedExecutionHandler handler) {
        super(corePoolSize, handler);
    }

    public PausableScheduledThreadPoolExecutor(
            int corePoolSize, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
        super(corePoolSize, threadFactory, handler);
    }

    public void setDefaultDelay(long delay, TimeUnit unit) {
        if (delay < 0) {
            throw new IllegalArgumentException("Parameter delay must be greater or equal to zero.");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Parameter unit must not be null.");
        }
        this.defaultDelayInMs = unit.toMillis(delay);
    }

    public long getDefaultDelay(TimeUnit unit) {
        return unit.convert(defaultDelayInMs, TimeUnit.MILLISECONDS);
    }

    public void setIncrementalDefaultDelay(boolean incremental) {
        if (incrementalDefaultDelay == incremental) {
            return;
        }

        incrementalDefaultDelay = incremental;
        if (incrementalDefaultDelay) {
            queuedTaskCount = new AtomicInteger();
        } else {
            queuedTaskCount = null;
        }
    }

    public boolean isIncrementalDefaultDelay() {
        return incrementalDefaultDelay;
    }

    public void resetIncrementalDefaultDelay() {
        if (incrementalDefaultDelay) {
            queuedTaskCount = new AtomicInteger();
        }
    }

    @Override
    public void execute(Runnable command) {
        schedule(command, getDefaultDelayForTask(), TimeUnit.MILLISECONDS);
    }

    private long getDefaultDelayForTask() {
        if (incrementalDefaultDelay) {
            return queuedTaskCount.incrementAndGet() * defaultDelayInMs;
        }
        return defaultDelayInMs;
    }

    @Override
    public Future<?> submit(Runnable task) {
        return schedule(task, getDefaultDelayForTask(), TimeUnit.MILLISECONDS);
    }

    @Override
    public <T> Future<T> submit(Runnable task, T result) {
        return schedule(
                Executors.callable(task, result), getDefaultDelayForTask(), TimeUnit.MILLISECONDS);
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        return schedule(task, getDefaultDelayForTask(), TimeUnit.MILLISECONDS);
    }

    @Override
    protected void beforeExecute(Thread t, Runnable r) {
        super.beforeExecute(t, r);
        pauseLock.lock();
        try {
            while (paused) {
                unpaused.await();
            }
        } catch (InterruptedException ie) {
            t.interrupt();
        } finally {
            pauseLock.unlock();
        }
    }

    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        super.afterExecute(r, t);

        if (incrementalDefaultDelay) {
            queuedTaskCount.decrementAndGet();
        }
    }

    @Override
    public void pause() {
        pauseLock.lock();
        try {
            paused = true;
        } finally {
            pauseLock.unlock();
        }
    }

    @Override
    public void resume() {
        pauseLock.lock();
        try {
            if (!paused) {
                return;
            }
            paused = false;
            unpaused.signalAll();
        } finally {
            pauseLock.unlock();
        }
    }

    @Override
    public void shutdown() {
        resume();
        super.shutdown();
    }

    @Override
    public List<Runnable> shutdownNow() {
        resume();
        return super.shutdownNow();
    }

    @Override
    protected void terminated() {
        super.terminated();

        notifyListeners(new ArrayList<>(listeners));
    }

    private static void notifyListeners(List<ExecutorTerminatedListener> listeners) {
        for (ExecutorTerminatedListener listener : listeners) {
            listener.terminated();
        }
    }

    @Override
    public void addExecutorTerminatedListener(ExecutorTerminatedListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeExecutorTerminatedListener(ExecutorTerminatedListener listener) {
        listeners.remove(listener);
    }
}
