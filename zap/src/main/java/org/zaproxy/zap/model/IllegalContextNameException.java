package org.zaproxy.zap.model;

public class IllegalContextNameException extends IllegalArgumentException {

    private static final long serialVersionUID = 3303985594197846509L;

    public enum Reason {

        EMPTY_NAME,

        DUPLICATED_NAME
    }

    private final Reason reason;

    public IllegalContextNameException(Reason reason) {
        this(reason, null);
    }

    public IllegalContextNameException(Reason reason, String message) {
        super(message);

        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
