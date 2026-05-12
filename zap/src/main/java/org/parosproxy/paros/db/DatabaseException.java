package org.parosproxy.paros.db;

public class DatabaseException extends Exception {

    private static final long serialVersionUID = 1L;

    public DatabaseException(Exception cause) {
        super(cause);
    }

    public DatabaseException(String message, Exception cause) {
        super(message, cause);
    }

    public DatabaseException(String message) {
        super(message);
    }
}
