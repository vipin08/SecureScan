package org.zaproxy.zap.tasks;

public class BuildException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BuildException() {}

    public BuildException(String message) {
        super(message);
    }

    public BuildException(Throwable cause) {
        super(cause);
    }

    public BuildException(String message, Throwable cause) {
        super(message, cause);
    }

    public BuildException(
            String message,
            Throwable cause,
            boolean enableSuppression,
            boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
