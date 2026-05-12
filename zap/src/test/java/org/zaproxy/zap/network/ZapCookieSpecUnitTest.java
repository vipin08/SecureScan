package org.zaproxy.zap.network;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.apache.commons.httpclient.Cookie;
import org.apache.commons.httpclient.cookie.CookieSpec;
import org.apache.commons.httpclient.cookie.MalformedCookieException;
import org.junit.jupiter.api.Test;

class ZapCookieSpecUnitTest {

    private static final String HOST = "example.com";
    private static final int PORT = 8443;
    private static final String PATH = "/path/file";
    private static final boolean SECURE = true;

    @Test
    void shouldThrowWhenValidatingWithNullHost() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        String host = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> cookieSpec.validate(host, PORT, PATH, SECURE, new Cookie()));
    }

    @Test
    void shouldThrowWhenValidatingWithEmptyHost() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        String host = "";

        assertThrows(
                IllegalArgumentException.class,
                () -> cookieSpec.validate(host, PORT, PATH, SECURE, new Cookie()));
    }

    @Test
    void shouldThrowWhenValidatingWithNegativePort() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        int port = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> cookieSpec.validate(HOST, port, PATH, SECURE, new Cookie()));
    }

    @Test
    void shouldThrowWhenValidatingWithNullPath() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        String path = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> cookieSpec.validate(HOST, PORT, path, SECURE, new Cookie()));
    }

    @Test
    void shouldThrowWhenValidatingWithNullCookie() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        Cookie cookie = null;

        assertThrows(
                NullPointerException.class,
                () -> cookieSpec.validate(HOST, PORT, PATH, SECURE, cookie));
    }

    @Test
    void shouldThrowWhenValidatingWithNullCookieDomain() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        Cookie cookie = new Cookie(null, "name", "value");

        assertThrows(
                NullPointerException.class,
                () -> cookieSpec.validate(HOST, PORT, PATH, SECURE, cookie));
    }

    @Test
    void shouldBeMalformedWhenValidatingWithNegativeCookieVersion()
            throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        Cookie cookie = new Cookie(HOST, "name", "value");
        cookie.setVersion(-1);

        assertThrows(
                MalformedCookieException.class,
                () -> cookieSpec.validate(HOST, PORT, PATH, SECURE, cookie));
    }

    @Test
    void shouldBeValidEvenIfCookiePathIsDifferentThanOrigin() throws MalformedCookieException {

        CookieSpec cookieSpec = createCookieSpec();
        Cookie cookie = new Cookie(HOST, "name", "value");
        cookie.setPath("/other/path/");

        assertDoesNotThrow(() -> cookieSpec.validate(HOST, PORT, PATH, SECURE, cookie));
    }

    @SuppressWarnings("deprecation")
    private static CookieSpec createCookieSpec() {
        return new ZapCookieSpec();
    }
}
