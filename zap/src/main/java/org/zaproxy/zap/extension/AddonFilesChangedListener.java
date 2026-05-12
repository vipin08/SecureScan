package org.zaproxy.zap.extension;

public interface AddonFilesChangedListener {

    void filesAdded();

    void filesRemoved();
}
