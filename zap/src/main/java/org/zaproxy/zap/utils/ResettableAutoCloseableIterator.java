package org.zaproxy.zap.utils;

public interface ResettableAutoCloseableIterator<E> extends ResettableIterator<E>, AutoCloseable {

    @Override
    void close();
}
