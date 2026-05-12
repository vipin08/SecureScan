package org.zaproxy.zap.extension.httppanel;

public class InvalidMessageDataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidMessageDataException(String message) {
        super(message);
    }

    public InvalidMessageDataException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidMessageDataException(Throwable cause) {
        super(cause != null ? cause.getLocalizedMessage() : null, cause);
    }

    protected InvalidMessageDataException(
            String message,
            Throwable cause,
            boolean enableSuppression,
            boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
