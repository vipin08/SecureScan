package org.parosproxy.paros.network;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.apache.commons.httpclient.URI;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMessage.HttpEncodingsHandler;
import org.zaproxy.zap.extension.httpsessions.HttpSession;
import org.zaproxy.zap.network.HttpEncoding;
import org.zaproxy.zap.network.HttpEncodingDeflate;
import org.zaproxy.zap.network.HttpEncodingGzip;
import org.zaproxy.zap.network.HttpRequestBody;
import org.zaproxy.zap.network.HttpResponseBody;
import org.zaproxy.zap.testutils.Log4jTestAppender;
import org.zaproxy.zap.users.User;

class HttpMessageUnitTest {

    private Log4jTestAppender testAppender;

    @AfterEach
    void cleanUp() throws Exception {
        HttpMessage.setContentEncodingsHandler(null);
        HttpMessage.setCharsetProvider(null);
        HttpMessage.resetWarnedContentTypeValues();
        Configurator.reconfigure(getClass().getResource("/log4j2-test.properties").toURI());
    }

    @Test
    void shouldBeEventStreamIfRequestWithoutResponseAcceptsEventStream() throws Exception {

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader("GET / HTTP/1.1\r\nAccept: text/event-stream"));

        boolean eventStream = message.isEventStream();

        assertThat(eventStream, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEventStreamIfRequestWithoutResponseDoesNotAcceptJustEventStream()
            throws Exception {

        HttpMessage message =
                new HttpMessage(new HttpRequestHeader("GET / HTTP/1.1\r\nAccept: */*"));

        boolean eventStream = message.isEventStream();

        assertThat(eventStream, is(equalTo(false)));
    }

    @Test
    void shouldBeEventStreamIfResponseHasEventStreamContentType() throws Exception {

        HttpMessage message = newHttpMessage();
        message.getResponseHeader()
                .setHeader(HttpHeader.CONTENT_TYPE, "text/event-stream;charset=utf-8");

        boolean eventStream = message.isEventStream();

        assertThat(eventStream, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEventStreamIfResponseDoesNotHaveEventStreamContentType() throws Exception {

        HttpMessage message = newHttpMessage();
        message.getResponseHeader()
                .setHeader(HttpHeader.CONTENT_TYPE, "text/not-event-stream;charset=utf-8");

        boolean eventStream = message.isEventStream();

        assertThat(eventStream, is(equalTo(false)));
    }

    @Test
    void shouldCopyHttpMessage() throws Exception {

        HttpMessage message = newHttpMessage();

        HttpMessage copy = new HttpMessage(message);

        assertThat(copy.getRequestHeader(), is(not(sameInstance(message.getRequestHeader()))));
        assertThat(
                copy.getRequestHeader().toString(),
                is(equalTo(message.getRequestHeader().toString())));
        assertThat(copy.getRequestBody(), is(not(sameInstance(message.getRequestBody()))));
        assertThat(
                copy.getRequestBody().toString(), is(equalTo(message.getRequestBody().toString())));
        assertThat(copy.getResponseHeader(), is(not(sameInstance(message.getResponseHeader()))));
        assertThat(
                copy.getResponseHeader().toString(),
                is(equalTo(message.getResponseHeader().toString())));
        assertThat(copy.getResponseBody(), is(not(sameInstance(message.getResponseBody()))));
        assertThat(
                copy.getResponseBody().toString(),
                is(equalTo(message.getResponseBody().toString())));

        assertThat(copy.getUserObject(), is(sameInstance(message.getUserObject())));
        assertThat(copy.getTimeSentMillis(), is(equalTo(message.getTimeSentMillis())));
        assertThat(copy.getTimeElapsedMillis(), is(equalTo(message.getTimeElapsedMillis())));
        assertThat(copy.getNote(), is(equalTo(message.getNote())));
        assertThat(copy.getHistoryRef(), is(sameInstance(message.getHistoryRef())));
        assertThat(copy.getHttpSession(), is(sameInstance(message.getHttpSession())));
        assertThat(copy.getRequestingUser(), is(sameInstance(message.getRequestingUser())));
        assertThat(copy.isForceIntercept(), is(equalTo(message.isForceIntercept())));
        assertThat(
                copy.isResponseFromTargetHost(), is(equalTo(message.isResponseFromTargetHost())));
    }

    @Test
    void shouldCloneRequest() throws Exception {

        HttpMessage message = newHttpMessage();

        HttpMessage copy = message.cloneRequest();

        assertThat(copy.getRequestHeader(), is(not(sameInstance(message.getRequestHeader()))));
        assertThat(
                copy.getRequestHeader().toString(),
                is(equalTo(message.getRequestHeader().toString())));
        assertThat(copy.getRequestBody(), is(not(sameInstance(message.getRequestBody()))));
        assertThat(
                copy.getRequestBody().toString(), is(equalTo(message.getRequestBody().toString())));
        assertThat(copy.getResponseHeader(), is(not(sameInstance(message.getResponseHeader()))));
        assertThat(copy.getResponseHeader().isEmpty(), is(equalTo(true)));
        assertThat(copy.getResponseBody(), is(not(sameInstance(message.getResponseBody()))));
        assertThat(copy.getResponseBody().toString(), is(equalTo("")));

        assertThat(copy.getUserObject(), is(nullValue()));
        assertThat(copy.getTimeSentMillis(), is(equalTo(0L)));
        assertThat(copy.getTimeElapsedMillis(), is(equalTo(0)));
        assertThat(copy.getNote(), is(equalTo("")));
        assertThat(copy.getHistoryRef(), is(nullValue()));
        assertThat(copy.getHttpSession(), is(nullValue()));
        assertThat(copy.getRequestingUser(), is(nullValue()));
        assertThat(copy.isForceIntercept(), is(equalTo(false)));
        assertThat(copy.isResponseFromTargetHost(), is(equalTo(false)));
    }

    @Test
    void shouldCloneAll() throws Exception {

        HttpMessage message = newHttpMessage();

        HttpMessage copy = message.cloneAll();

        assertThat(copy.getRequestHeader(), is(not(sameInstance(message.getRequestHeader()))));
        assertThat(
                copy.getRequestHeader().toString(),
                is(equalTo(message.getRequestHeader().toString())));
        assertThat(copy.getRequestBody(), is(not(sameInstance(message.getRequestBody()))));
        assertThat(
                copy.getRequestBody().toString(), is(equalTo(message.getRequestBody().toString())));
        assertThat(copy.getResponseHeader(), is(not(sameInstance(message.getResponseHeader()))));
        assertThat(
                copy.getResponseHeader().toString(),
                is(equalTo(message.getResponseHeader().toString())));
        assertThat(copy.getResponseBody(), is(not(sameInstance(message.getResponseBody()))));
        assertThat(
                copy.getResponseBody().toString(),
                is(equalTo(message.getResponseBody().toString())));

        assertThat(copy.getUserObject(), is(nullValue()));
        assertThat(copy.getTimeSentMillis(), is(equalTo(0L)));
        assertThat(copy.getTimeElapsedMillis(), is(equalTo(0)));
        assertThat(copy.getNote(), is(equalTo("")));
        assertThat(copy.getHistoryRef(), is(nullValue()));
        assertThat(copy.getHttpSession(), is(nullValue()));
        assertThat(copy.getRequestingUser(), is(nullValue()));
        assertThat(copy.isForceIntercept(), is(equalTo(false)));
        assertThat(copy.isResponseFromTargetHost(), is(equalTo(false)));
    }

    @Test
    void shouldCorrectlyMutateFromConnectHttpMethodWhenGenericPort() throws Exception {

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader(
                                "CONNECT "
                                        + "www.example.com:9000 HTTP/1.1\r\nHost: www.example.com:9000"));

        message.mutateHttpMethod(HttpRequestHeader.GET);

        assertThat(message.getRequestHeader().getMethod(), is(HttpRequestHeader.GET));
        assertThat(
                message.getRequestHeader().getURI().toString(), is("http:
        assertThat(
                message.getRequestHeader().getHeader(HttpRequestHeader.HOST),
                is("www.example.com:9000"));
    }

    @Test
    void shouldCorrectlyMutateFromConnectHttpMethodWhenHttpsPort() throws Exception {

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader(
                                "CONNECT "
                                        + "www.example.com:443 HTTP/1.1\r\nHost: www.example.com:443"));

        message.mutateHttpMethod(HttpRequestHeader.GET);

        assertThat(message.getRequestHeader().getMethod(), is(HttpRequestHeader.GET));
        assertThat(
                message.getRequestHeader().getURI().toString(), is("https:
        assertThat(
                message.getRequestHeader().getHeader(HttpRequestHeader.HOST),
                is("www.example.com:443"));
    }

    @Test
    void shouldCorrectlyMutateToConnectHttpMethod() throws Exception {

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader(
                                "GET "
                                        + "http:

        message.mutateHttpMethod(HttpRequestHeader.CONNECT);

        assertThat(message.getRequestHeader().getMethod(), is(HttpRequestHeader.CONNECT));
        assertThat(message.getRequestHeader().getURI().toString(), is("www.example.com:9000"));
        assertThat(
                message.getRequestHeader().getHeader(HttpRequestHeader.HOST),
                is("www.example.com:9000"));
    }

    @Test
    void shouldNotSetContentEncodingsWhenSettingHttpRequestBody() {

        HttpRequestHeader header = mock(HttpRequestHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpRequestBody body = mock(HttpRequestBody.class);
        HttpMessage message = new HttpMessage(header, body);

        message.setRequestBody(body);

        verify(body, times(0)).setContentEncodings(any());
    }

    @ParameterizedTest
    @MethodSource(value = "getNonPostMethods")
    void shouldSetContentTypeWhenMutatingMethodToPost(String method) throws Exception {
        String baseUri = "http:
        String authority = new URI(baseUri, false).getAuthority();
        String urlParams = "param1=param1&param2=param2";

        HttpMessage message;

        if (method.equals(HttpRequestHeader.CONNECT)) {
            message =
                    new HttpMessage(
                            new HttpRequestHeader(
                                    method + " " + authority + " HTTP/1.1\r\nHost: " + authority));
        } else {
            message =
                    new HttpMessage(
                            new HttpRequestHeader(
                                    method
                                            + " "
                                            + baseUri
                                            + "?"
                                            + urlParams
                                            + " HTTP/1.1\r\nHost: "
                                            + authority));
        }

        message.mutateHttpMethod(HttpRequestHeader.POST);

        assertThat(message.getRequestHeader().getMethod(), is(HttpRequestHeader.POST));
        assertThat(
                message.getRequestHeader().getURI().getURI(),
                is(method.equals(HttpRequestHeader.CONNECT) ? "http:
        assertThat(
                message.getRequestHeader().getHeader(HttpRequestHeader.CONTENT_TYPE),
                is(
                        method.equals(HttpRequestHeader.CONNECT)
                                ? null
                                : HttpRequestHeader.FORM_URLENCODED_CONTENT_TYPE));
        assertThat(
                message.getRequestBody().toString(),
                is(method.equals(HttpRequestHeader.CONNECT) ? "" : urlParams));
    }

    @ParameterizedTest
    @MethodSource(value = "getNonPostMethods")
    void shouldRemoveContentTypeWhenMutatingMethodFromPost(String method) throws Exception {
        String baseUri = "http:
        String authority = new URI(baseUri, false).getAuthority();
        String urlParams = "param1=param1&param2=param2";

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader(
                                "POST " + baseUri + " HTTP/1.1\r\nHost: " + authority));
        message.setRequestBody(urlParams);

        message.mutateHttpMethod(method);

        assertThat(message.getRequestHeader().getMethod(), is(method));
        if (method.equals(HttpRequestHeader.CONNECT)) {
            assertThat(
                    message.getRequestHeader().getURI().toString(),
                    is(new URI(baseUri, false).getAuthority()));
        } else {
            assertThat(
                    message.getRequestHeader().getURI().toString(), is(baseUri + "?" + urlParams));
        }
        assertThat(
                message.getRequestHeader().getHeader(HttpRequestHeader.CONTENT_TYPE), nullValue());
    }

    @Test
    void shouldSetContentEncodingsWhenSettingRequestBodyByte() {

        HttpRequestHeader header = mock(HttpRequestHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpRequestBody body = mock(HttpRequestBody.class);
        HttpMessage message = new HttpMessage(header, body);

        message.setRequestBody(new byte[0]);

        assertThat(encodings(body), is(not(empty())));
    }

    @Test
    void shouldSetContentEncodingsWhenSettingRequestBodyString() {

        HttpRequestHeader header = mock(HttpRequestHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpRequestBody body = mock(HttpRequestBody.class);
        HttpMessage message = new HttpMessage(header, body);

        message.setRequestBody("Body");

        assertThat(encodings(body), is(not(empty())));
    }

    @Test
    void shouldNotSetContentEncodingsWhenSettingHttpResponseBody() {

        HttpResponseHeader header = mock(HttpResponseHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpResponseBody body = mock(HttpResponseBody.class);
        HttpMessage message =
                new HttpMessage(
                        mock(HttpRequestHeader.class), mock(HttpRequestBody.class), header, body);

        message.setResponseBody(body);

        verify(body, times(0)).setContentEncodings(any());
    }

    @Test
    void shouldSetContentEncodingsWhenSettingResponseBodyByte() {

        HttpResponseHeader header = mock(HttpResponseHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpResponseBody body = mock(HttpResponseBody.class);
        HttpMessage message =
                new HttpMessage(
                        mock(HttpRequestHeader.class), mock(HttpRequestBody.class), header, body);

        message.setResponseBody(new byte[0]);

        assertThat(encodings(body), is(not(empty())));
    }

    @Test
    void shouldSetContentEncodingsWhenSettingResponseBodyString() {

        HttpResponseHeader header = mock(HttpResponseHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpResponseBody body = mock(HttpResponseBody.class);
        HttpMessage message =
                new HttpMessage(
                        mock(HttpRequestHeader.class), mock(HttpRequestBody.class), header, body);

        message.setResponseBody("Body");

        assertThat(encodings(body), is(not(empty())));
    }

    @ParameterizedTest
    @ValueSource(strings = {HttpHeader.GZIP, "x-gzip"})
    void shouldSetGzipEncodingToBody(String contentEncodingHeader) {

        HttpHeader header = mock(HttpHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(contentEncodingHeader);
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodings(header, body);

        verify(body).setContentEncodings(asList(HttpEncodingGzip.getSingleton()));
    }

    @Test
    void shouldSetDeflateEncodingToBody() {

        HttpHeader header = mock(HttpHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.DEFLATE);
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodings(header, body);

        verify(body).setContentEncodings(asList(HttpEncodingDeflate.getSingleton()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldNotSetContentEncodingToBodyIfContentEncodingIsNotPresentOrIsEmpty(
            String contentEncoding) {

        HttpHeader header = mock(HttpHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(contentEncoding);
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodings(header, body);

        verify(body).setContentEncodings(Collections.emptyList());
    }

    @Test
    void shouldNotSetContentEncodingToBodyIfContentEncodingNotSupported() {

        HttpHeader header = mock(HttpHeader.class);
        given(header.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn("Encoding Not Supported");
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodings(header, body);

        verify(body).setContentEncodings(Collections.emptyList());
    }

    @Test
    void shouldUseContentEncodingsHandlerSet() {

        HttpEncodingsHandler handler = mock(HttpEncodingsHandler.class);
        HttpHeader header = mock(HttpHeader.class);
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodingsHandler(handler);
        HttpMessage.setContentEncodings(header, body);

        verify(handler).handle(header, body);
    }

    @Test
    void shouldNotUseContentEncodingsHandlerOnceUnset() {

        HttpEncodingsHandler handler = mock(HttpEncodingsHandler.class);
        HttpHeader header = mock(HttpHeader.class);
        HttpBody body = mock(HttpBody.class);

        HttpMessage.setContentEncodingsHandler(handler);
        HttpMessage.setContentEncodings(header, body);
        HttpMessage.setContentEncodingsHandler(null);
        HttpMessage.setContentEncodings(header, body);

        verify(handler).handle(header, body);
    }

    @Test
    void
            shouldBeWebSocketUpgradeIfRequestConnectionHeaderContainsUpgradeAndUpgradeHeaderEqualsWebsocket()
                    throws Exception {

        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader(
                                "GET / HTTP/1.1\r\nConnection: keep-alive, Upgrade\r\nUpgrade: websocket"));

        boolean webSocketUpgrade = message.isWebSocketUpgrade();

        assertThat(webSocketUpgrade, is(equalTo(true)));
    }

    @Test
    void
            shouldBeWebSocketUpgradeIfResponseConnectionHeaderEqualsUpgradeAndUpgradeHeaderEqualsWebsocket()
                    throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 101 Switching Protocols\r\nConnection: Upgrade\r\nUpgrade: websocket"));

        boolean webSocketUpgrade = message.isWebSocketUpgrade();

        assertThat(webSocketUpgrade, is(equalTo(true)));
    }

    @Test
    void
            shouldBeWebSocketUpgradeIfResponseConnectionHeaderContainsUpgradeAndUpgradeHeaderEqualsWebsocket()
                    throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 101 Switching Protocols\r\nConnection: keep-alive, Upgrade\r\nUpgrade: websocket"));

        boolean webSocketUpgrade = message.isWebSocketUpgrade();

        assertThat(webSocketUpgrade, is(equalTo(true)));
    }

    @Test
    void shouldNotBeWebSocketUpgradeIfResponseConnectionHeaderMissUpgradeValue() throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 101 Switching Protocols\r\nConnection: keep-alive\r\nUpgrade: websocket"));

        boolean webSocketUpgrade = message.isWebSocketUpgrade();

        assertThat(webSocketUpgrade, is(equalTo(false)));
    }

    @Test
    void shouldNotBeWebSocketUpgradeIfResponseMissUpgradeHeader() throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 101 Switching Protocols\r\nConnection: keep-alive, Upgrade"));

        boolean webSocketUpgrade = message.isWebSocketUpgrade();

        assertThat(webSocketUpgrade, is(equalTo(false)));
    }

    @Test
    void shouldUseCharsetProviderWhenSettingRequestBody() {

        HttpMessage.setCharsetProvider((header, body) -> "UTF-16BE");
        HttpMessage message = new HttpMessage();
        withLoggerAppender();

        message.setRequestBody("");

        assertThat(message.getRequestBody().getCharset(), is(equalTo("UTF-16BE")));
        assertThat(testAppender.getLogEvents(), hasSize(0));
    }

    @ParameterizedTest
    @MethodSource(value = "setBodyData")
    void shouldUseContentTypeCharsetWhenSettingRequestBody(
            String charset, String expectedCharset, String body, String expectedBody)
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setRequestHeader(
                new HttpRequestHeader(
                        "GET / HTTP/1.1\r\nContent-Type: text/plain; charset=" + charset));
        withLoggerAppender();

        message.setRequestBody(body);

        assertThat(message.getRequestBody().getCharset(), is(equalTo(expectedCharset)));
        assertThat(message.getRequestBody().toString(), is(equalTo(expectedBody)));
        assertThat(testAppender.getLogEvents(), hasSize(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"unknown", "!~invalid~name~"})
    void shouldUseDefaultAndWarnOnUnknownCharsetWhenSettingRequestBody(String charset)
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setRequestHeader(
                new HttpRequestHeader(
                        "GET / HTTP/1.1\r\nContent-Type: text/plain; charset=" + charset));
        withLoggerAppender();

        message.setRequestBody("Body");

        assertThat(message.getRequestBody().getCharset(), is(equalTo("ISO-8859-1")));
        assertThat(message.getRequestBody().toString(), is(equalTo("Body")));
        assertThat(testAppender.getLogEvents(), hasSize(1));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                containsString("Failed to set charset"));
    }

    @Test
    void shouldWarnOnceOnSameUnknownCharsetWhenSettingRequestBody() throws Exception {

        HttpMessage message = new HttpMessage();
        message.setRequestHeader(
                new HttpRequestHeader(
                        "GET / HTTP/1.1\r\nContent-Type: text/plain; charset=1st_unknown"));
        withLoggerAppender();

        message.setRequestBody("Body");
        message.setRequestBody("Body");
        message.setRequestHeader(
                new HttpRequestHeader(
                        "GET / HTTP/1.1\r\nContent-Type: text/plain; charset=2nd_unknown"));
        message.setRequestBody("Body");
        message.setRequestBody("Body");

        assertThat(testAppender.getLogEvents(), hasSize(2));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                allOf(
                        containsString("Failed to set charset"),
                        containsString("charset=1st_unknown")));
        assertThat(
                testAppender.getLogEvents().get(1).getMessage(),
                allOf(
                        containsString("Failed to set charset"),
                        containsString("charset=2nd_unknown")));
    }

    @Test
    void shouldWarnOnceAgainOnSameUnknownCharsetWhenSettingRequestBodyAfterResettingWarns()
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setRequestHeader(
                new HttpRequestHeader(
                        "GET / HTTP/1.1\r\nContent-Type: text/plain; charset=unknown"));
        withLoggerAppender();

        message.setRequestBody("Body");
        message.setRequestBody("Body");
        HttpMessage.resetWarnedContentTypeValues();
        message.setRequestBody("Body");
        message.setRequestBody("Body");

        assertThat(testAppender.getLogEvents(), hasSize(2));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                allOf(containsString("Failed to set charset"), containsString("charset=unknown")));
        assertThat(
                testAppender.getLogEvents().get(1).getMessage(),
                allOf(containsString("Failed to set charset"), containsString("charset=unknown")));
    }

    static Stream<Arguments> setBodyData() {
        String iso8851 = StandardCharsets.ISO_8859_1.name();
        String utf8 = StandardCharsets.UTF_8.name();
        return Stream.of(
                arguments(iso8851, iso8851, "J/ψ → VP", "J/????VP"),
                arguments(utf8, utf8, "J/ψ → VP", "J/ψ → VP"),

                arguments("ISO_8859-1:1987", iso8851, "J/ψ → VP", "J/????VP"),
                arguments("utf8", utf8, "J/ψ → VP", "J/ψ → VP"));
    }

    static Stream<Arguments> getNonPostMethods() {
        return Stream.of(HttpRequestHeader.METHODS)
                .filter(method -> !method.equals(HttpRequestHeader.POST))
                .map(Arguments::arguments);
    }

    @Test
    void shouldUseCharsetProviderWhenSettingResponseBody() {

        HttpMessage.setCharsetProvider((header, body) -> "UTF-16LE");
        HttpMessage message = new HttpMessage();
        withLoggerAppender();

        message.setResponseBody("");

        assertThat(message.getResponseBody().getCharset(), is(equalTo("UTF-16LE")));
        assertThat(testAppender.getLogEvents(), hasSize(0));
    }

    @ParameterizedTest
    @MethodSource(value = "setBodyData")
    void shouldUseContentTypeCharsetWhenSettingResponseBody(
            String charset, String expectedCharset, String body, String expectedBody)
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=" + charset));
        withLoggerAppender();

        message.setResponseBody(body);

        assertThat(message.getResponseBody().getCharset(), is(equalTo(expectedCharset)));
        assertThat(message.getResponseBody().toString(), is(equalTo(expectedBody)));
        assertThat(testAppender.getLogEvents(), hasSize(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"unknown", "!~invalid~name~"})
    void shouldUseDefaultAndWarnOnUnknownCharsetWhenSettingResponseBody(String charset)
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=" + charset));
        withLoggerAppender();

        message.setResponseBody("Body");

        assertThat(message.getResponseBody().getCharset(), is(equalTo("UTF-8")));
        assertThat(message.getResponseBody().toString(), is(equalTo("Body")));
        assertThat(testAppender.getLogEvents(), hasSize(1));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                containsString("Failed to set charset"));
    }

    @Test
    void shouldWarnOnceOnSameUnknownCharsetWhenSettingResponseBody() throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=1st_unknown"));
        withLoggerAppender();

        message.setResponseBody("Body");
        message.setResponseBody("Body");
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=2nd_unknown"));
        message.setResponseBody("Body");
        message.setResponseBody("Body");

        assertThat(testAppender.getLogEvents(), hasSize(2));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                allOf(
                        containsString("Failed to set charset"),
                        containsString("charset=1st_unknown")));
        assertThat(
                testAppender.getLogEvents().get(1).getMessage(),
                allOf(
                        containsString("Failed to set charset"),
                        containsString("charset=2nd_unknown")));
    }

    @Test
    void shouldWarnOnceAgainOnSameUnknownCharsetWhenSettingResponseBodyAfterResettingWarns()
            throws Exception {

        HttpMessage message = new HttpMessage();
        message.setResponseHeader(
                new HttpResponseHeader(
                        "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=unknown"));
        withLoggerAppender();

        message.setResponseBody("Body");
        message.setResponseBody("Body");
        HttpMessage.resetWarnedContentTypeValues();
        message.setResponseBody("Body");
        message.setResponseBody("Body");

        assertThat(testAppender.getLogEvents(), hasSize(2));
        assertThat(
                testAppender.getLogEvents().get(0).getMessage(),
                allOf(containsString("Failed to set charset"), containsString("charset=unknown")));
        assertThat(
                testAppender.getLogEvents().get(1).getMessage(),
                allOf(containsString("Failed to set charset"), containsString("charset=unknown")));
    }

    private static HttpMessage newHttpMessage() throws Exception {
        HttpMessage message =
                new HttpMessage(
                        new HttpRequestHeader("GET / HTTP/1.1\r\nHost: example.com\r\n\r\n"),
                        new HttpRequestBody("Request Body"),
                        new HttpResponseHeader("HTTP/1.1 200 OK\r\n"),
                        new HttpResponseBody("Response Body"));
        message.setResponseFromTargetHost(true);
        message.setUserObject(new Object());
        message.setTimeSentMillis(1234L);
        message.setTimeElapsedMillis(50);
        message.setNote("Some Note");
        message.setHistoryRef(mock(HistoryReference.class));
        message.setHttpSession(mock(HttpSession.class));
        message.setRequestingUser(mock(User.class));
        message.setForceIntercept(true);
        message.setResponseFromTargetHost(true);
        return message;
    }

    private static List<HttpEncoding> encodings(HttpBody body) {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<HttpEncoding>> arg = ArgumentCaptor.forClass(List.class);
        verify(body).setContentEncodings(arg.capture());
        return arg.getValue();
    }

    private void withLoggerAppender() {
        testAppender = new Log4jTestAppender();
        LoggerContext context = LoggerContext.getContext();
        Logger logger = context.getLogger(HttpMessage.class.getCanonicalName());
        context.getConfiguration().addLoggerAppender(logger, testAppender);
        logger.setLevel(Level.WARN);
    }
}
