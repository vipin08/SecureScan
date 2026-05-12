package org.parosproxy.paros.model;

import java.io.File;

public interface SessionListener {

    void sessionOpened(File file, Exception e);

    void sessionSaved(Exception e);

    void sessionSnapshot(Exception e);
}
