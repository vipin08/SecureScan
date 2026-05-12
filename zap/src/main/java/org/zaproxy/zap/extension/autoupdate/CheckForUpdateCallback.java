package org.zaproxy.zap.extension.autoupdate;

import org.zaproxy.zap.control.AddOnCollection;

public interface CheckForUpdateCallback {

    void gotLatestData(AddOnCollection aoc);

    void insecureUrl(String url, Exception cause);
}
