package org.parosproxy.paros.security;

@Deprecated
public class MissingRootCertificateException extends IllegalStateException {

    private static final long serialVersionUID = -9087082417871920302L;

    public MissingRootCertificateException() {
        super();
    }

    public MissingRootCertificateException(String message, Throwable cause) {
        super(message, cause);
    }

    public MissingRootCertificateException(String s) {
        super(s);
    }

    public MissingRootCertificateException(Throwable cause) {
        super(cause);
    }
}
