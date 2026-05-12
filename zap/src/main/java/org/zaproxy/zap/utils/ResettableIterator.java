package org.zaproxy.zap.utils;

import java.util.Iterator;

public interface ResettableIterator<E> extends Iterator<E> {

    void reset();
}
