package org.zaproxy.zap;

import org.parosproxy.paros.extension.CommandLineArgument;
import org.parosproxy.paros.extension.CommandLineListener;

public class ShutdownRequestedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ShutdownRequestedException() {
        super();
    }
}
