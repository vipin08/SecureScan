package org.zaproxy.zap.extension.autoupdate;

public class InvalidCfuUrlException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidCfuUrlException(String url) {
        super(url);
    }
}
