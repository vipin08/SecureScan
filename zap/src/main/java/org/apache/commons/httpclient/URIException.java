package org.apache.commons.httpclient;

@SuppressWarnings("deprecation")
public class URIException extends HttpException {

    private static final long serialVersionUID = 1L;

    public URIException() {
    }

    public URIException(int reasonCode) {
        this.reasonCode = reasonCode;
    }

    public URIException(int reasonCode, String reason) {
        super(reason); 
        this.reason = reason;
        this.reasonCode = reasonCode;
    }

    public URIException(String reason) {
        super(reason); 
        this.reason = reason;
        this.reasonCode = UNKNOWN;
    }

    public static final int UNKNOWN = 0;

    public static final int PARSING = 1;

    public static final int UNSUPPORTED_ENCODING = 2;

    public static final int ESCAPING = 3;

    public static final int PUNYCODE = 4;

    protected int reasonCode;

    protected String reason;

}
