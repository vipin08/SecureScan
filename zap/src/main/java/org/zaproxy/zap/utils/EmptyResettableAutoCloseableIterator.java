package org.zaproxy.zap.utils;

public final class EmptyResettableAutoCloseableIterator<E>
        implements ResettableAutoCloseableIterator<E> {

    private static final EmptyResettableAutoCloseableIterator<?> EMPTY_ITERATOR =
            new EmptyResettableAutoCloseableIterator<>();

    private EmptyResettableAutoCloseableIterator() {}

    public static <T> EmptyResettableAutoCloseableIterator<T> emptyIterator() {
        @SuppressWarnings("unchecked")
        EmptyResettableAutoCloseableIterator<T> iterator =
                (EmptyResettableAutoCloseableIterator<T>) EMPTY_ITERATOR;
        return iterator;
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    @Override
    public E next() {
        return null;
    }

    @Override
    public void remove() {}

    @Override
    public void reset() {}

    @Override
    public void close() {}
}
