package org.zaproxy.zap.network;

import org.apache.commons.httpclient.URI;

public class DefaultHttpRedirectionValidator implements HttpRedirectionValidator {

    public static final DefaultHttpRedirectionValidator INSTANCE =
            new DefaultHttpRedirectionValidator();

    private DefaultHttpRedirectionValidator() {}

    @Override
    public boolean isValid(URI redirection) {
        return true;
    }
}
