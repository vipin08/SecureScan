package org.parosproxy.paros.network;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpResponseHeaderUnitTest {

    @Test
    void shouldBeEmptyIfNoContents() {

        HttpResponseHeader header = new HttpResponseHeader();

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEmptyIfItHasStatusLine() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(false)));
    }

    @Test
    void shouldNotBeEmptyIfItHasStatusAndHeaders() throws Exception {

        HttpResponseHeader header =
                new HttpResponseHeader("HTTP/1.1 200 OK\r\nX-Header: value\r\n\r\n");

        boolean empty = header.isEmpty();

        assertThat(empty, is(equalTo(false)));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "HTTP/0.9",
                "HTTP/1.0",
                "HTTP/1.1",
                "HTTP/1.2",
                "HTTP/2",
                "HTTP/3.0",
                "HTTP/4.5"
            })
    void shouldParseWithArbitraryHttpVersions(String version) throws Exception {

        HttpResponseHeader header = new HttpResponseHeader(version + " 200 OK\r\n\r\n");

        String parsedVersion = header.getVersion();

        assertThat(parsedVersion, is(equalTo(version)));
    }

    @Test
    void shouldSetValidStatusCode() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        header.setStatusCode(100);

        assertThat(header.getStatusCode(), is(equalTo(100)));
        assertThat(header.getPrimeHeader(), is(equalTo("HTTP/1.1 100 OK")));
    }

    @Test
    void shouldFailToSetNegative3DigitStatusCode() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> header.setStatusCode(-200));

        assertThat(e.getMessage(), containsString("positive"));
    }

    @Test
    void shouldFailToSet2DigitStatusCode() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> header.setStatusCode(99));

        assertThat(e.getMessage(), containsString("3 digit number"));
    }

    @Test
    void shouldFailToSet4DigitStatusCode() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> header.setStatusCode(1000));

        assertThat(e.getMessage(), containsString("3 digit number"));
    }

    @Test
    void shouldSetReasonPhrase() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        header.setReasonPhrase("So So");

        assertThat(header.getReasonPhrase(), is(equalTo("So So")));
        assertThat(header.getPrimeHeader(), is(equalTo("HTTP/1.1 200 So So")));
    }

    @Test
    void shouldSetEmptyReasonPhraseIfNull() throws Exception {

        HttpResponseHeader header = new HttpResponseHeader("HTTP/1.1 200 OK\r\n\r\n");

        header.setReasonPhrase(null);

        assertThat(header.getReasonPhrase(), is(equalTo("")));
        assertThat(header.getPrimeHeader(), is(equalTo("HTTP/1.1 200")));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "text/html", 
                "image/png", 
                "teXt/hTmL", 
                "text/html; charset=UTF-8", 
                "text/html;charset=UTF-8", 
                "charset=UTF-8; text/html" 
            })
    void isCssShouldReturnFalseWhenContentTypeDoesNotIndicateCss(String contentType) {

        HttpResponseHeader hrh = createResponseHeader(contentType);

        assertFalse(hrh.isCss());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "text/css", 
                "teXt/cSs", 
                "text/css; charset=UTF-8", 
                "text/css;charset=UTF-8", 
                "charset=UTF-8; text/css" 
            })
    void isCssShouldReturnTrueWhenContentTypeIndicatesCss(String contentType) {

        HttpResponseHeader hrh = createResponseHeader(contentType);

        assertTrue(hrh.isCss());
    }

    private static HttpResponseHeader createResponseHeader(String contentType) {
        HttpResponseHeader hrh = new HttpResponseHeader();
        hrh.setHeader(HttpHeader.CONTENT_TYPE, contentType);
        return hrh;
    }
}
