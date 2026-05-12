package org.zaproxy.zap.utils;

import java.util.concurrent.ExecutorService;

public interface PausableExecutorService extends ExecutorService {

    void pause();

    void resume();

    void addExecutorTerminatedListener(ExecutorTerminatedListener listener);

    void removeExecutorTerminatedListener(ExecutorTerminatedListener listener);
}
