package org.zaproxy.zap.utils;

public interface OutOfDiskSpaceHandler {

    boolean handleDiskSpaceException(Exception e);

    boolean isOutOfSpace();

    boolean isExitOnOutOfSpace();

    void setExitOnOutOfSpace(boolean exitOnOutOfSpace);
}
