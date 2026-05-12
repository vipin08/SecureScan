package org.zaproxy.zap.utils;

public final class EmptyResettableIterator<E> implements ResettableIterator<E> {

    private static final EmptyResettableIterator<?> EMPTY_ITERATOR =
            new EmptyResettableIterator<>();

    private EmptyResettableIterator() {}

    public static <T> EmptyResettableIterator<T> emptyIterator() {
        @SuppressWarnings("unchecked")
        EmptyResettableIterator<T> iterator = (EmptyResettableIterator<T>) EMPTY_ITERATOR;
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
}
