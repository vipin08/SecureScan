package org.apache.commons.httpclient;

import java.io.IOException;

@Deprecated
public class HttpException extends IOException {

    private static final long serialVersionUID = 1L;

    public HttpException() {
        super();
    }

    public HttpException(String message) {
        super(message);
    }

    public HttpException(String message, Throwable cause) {
        super(message, cause);
    }
}
