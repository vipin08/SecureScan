package org.parosproxy.paros.network;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.parosproxy.paros.network.HttpInputStream.BUFFER_SIZE;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.zaproxy.zap.network.HttpEncodingDeflate;
import org.zaproxy.zap.network.HttpEncodingGzip;
import org.zaproxy.zap.network.HttpRequestBody;

class HttpInputStreamUnitTest {

    private static final int UNKOWN_LENGTH = -1;
    private static final byte[] EMPTY_BODY = {};

    @ParameterizedTest
    @ValueSource(
            ints = {0, 5, 10, 100, 1_000, BUFFER_SIZE - 1, BUFFER_SIZE, BUFFER_SIZE + 1, 10_000})
    void shouldReadRequestBodyWithKnownLength(int length) throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(length);
        byte[] data = data(length);
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(data));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(httpBody, is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(data)));
    }

    @ParameterizedTest
    @ValueSource(
            ints = {0, 5, 10, 100, 1_000, BUFFER_SIZE - 1, BUFFER_SIZE, BUFFER_SIZE + 1, 10_000})
    void shouldReadRequestBodyWithUnknownLength(int length) throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(UNKOWN_LENGTH);
        byte[] data = data(length);
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(data));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(httpBody, is(not(nullValue())));
        assertThat(httpBody.getBytes(), is(equalTo(data)));
    }

    @Test
    void shouldSetGzipEncodingToBody() throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(0);
        given(httpHeader.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.GZIP);
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(EMPTY_BODY));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(
                httpBody.getContentEncodings(),
                is(equalTo(asList(HttpEncodingGzip.getSingleton()))));
    }

    @Test
    void shouldSetDeflateEncodingToBody() throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(0);
        given(httpHeader.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(HttpHeader.DEFLATE);
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(EMPTY_BODY));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(
                httpBody.getContentEncodings(),
                is(equalTo(asList(HttpEncodingDeflate.getSingleton()))));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldNotSetContentEncodingToBodyIfContentEncodingIsNotPresentOrIsEmpty(
            String contentEncoding) throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(0);
        given(httpHeader.getHeader(HttpHeader.CONTENT_ENCODING)).willReturn(contentEncoding);
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(EMPTY_BODY));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(httpBody.getContentEncodings(), is(empty()));
    }

    @Test
    void shouldNotSetContentEncodingToBodyIfContentEncodingNotSupported() throws Exception {

        HttpHeader httpHeader = mock(HttpHeader.class);
        given(httpHeader.getContentLength()).willReturn(0);
        given(httpHeader.getHeader(HttpHeader.CONTENT_ENCODING))
                .willReturn("Encoding Not Supported");
        HttpInputStream httpInputStream = new HttpInputStream(createSocket(EMPTY_BODY));

        HttpRequestBody httpBody = httpInputStream.readRequestBody(httpHeader);

        assertThat(httpBody.getContentEncodings(), is(empty()));
    }

    private static Socket createSocket(byte[] data) throws IOException {
        InputStream inputStream = new ByteArrayInputStream(data);
        Socket socket = mock(Socket.class);
        given(socket.getInputStream()).willReturn(inputStream);
        return socket;
    }

    private static byte[] data(int length) {
        byte[] data = new byte[length];
        Arrays.fill(data, (byte) 1);
        return data;
    }
}
