package org.zaproxy.zap.network;

import org.apache.commons.httpclient.Cookie;
import org.apache.commons.httpclient.cookie.CookieSpecBase;
import org.apache.commons.httpclient.cookie.MalformedCookieException;

@Deprecated
public class ZapCookieSpec extends CookieSpecBase {

    @Override
    public void validate(String host, int port, String path, boolean secure, Cookie cookie)
            throws MalformedCookieException {
        LOG.trace("enter CookieSpecBase.validate(" + "String, port, path, boolean, Cookie)");
        if (host == null) {
            throw new IllegalArgumentException("Host of origin may not be null");
        }
        if (host.trim().equals("")) {
            throw new IllegalArgumentException("Host of origin may not be blank");
        }
        if (port < 0) {
            throw new IllegalArgumentException("Invalid port: " + port);
        }
        if (path == null) {
            throw new IllegalArgumentException("Path of origin may not be null.");
        }
        host = host.toLowerCase();

        if (cookie.getVersion() < 0) {
            throw new MalformedCookieException("Illegal version number " + cookie.getValue());
        }

        if (host.indexOf(".") >= 0) {

            if (!host.endsWith(cookie.getDomain())) {
                String s = cookie.getDomain();
                if (s.startsWith(".")) {
                    s = s.substring(1, s.length());
                }
                if (!host.equals(s)) {
                    throw new MalformedCookieException(
                            "Illegal domain attribute \""
                                    + cookie.getDomain()
                                    + "\". Domain of origin: \""
                                    + host
                                    + "\"");
                }
            }
        } else {
            if (!host.equals(cookie.getDomain())) {
                throw new MalformedCookieException(
                        "Illegal domain attribute \""
                                + cookie.getDomain()
                                + "\". Domain of origin: \""
                                + host
                                + "\"");
            }
        }
    }
}
