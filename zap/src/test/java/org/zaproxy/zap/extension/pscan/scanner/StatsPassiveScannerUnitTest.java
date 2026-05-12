package org.zaproxy.zap.extension.pscan.scanner;

import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import net.htmlparser.jericho.Source;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.pscan.PluginPassiveScanner;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.utils.StatsListener;

@Deprecated
@SuppressWarnings("removal")
class StatsPassiveScannerUnitTest {
    private StatsListener listener;
    private PluginPassiveScanner scanner;

    @BeforeEach
    void setUp() {
        scanner = new StatsPassiveScanner();
        listener = spy(StatsListener.class);
        Stats.addListener(listener);
    }

    @AfterEach
    void cleanup() {
        Stats.removeListener(listener);
    }

    @Test
    void shouldCountOnlyCodeAndTimingGivenNoContentType()
            throws URIException, HttpMalformedHeaderException {

        HttpMessage msg = new HttpMessage(new URI("http:

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc("http:
        verify(listener)
                .counterInc(
                        "http:
        Mockito.verifyNoMoreInteractions(listener);
    }

    @Test
    void shouldCountMessageWithContentTypeOnce() throws URIException, HttpMalformedHeaderException {

        HttpMessage msg = new HttpMessage(new URI("http:
        msg.getResponseHeader().addHeader(HttpHeader.CONTENT_TYPE, "text/html");

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc("http:
        verify(listener)
                .counterInc(
                        "http:
                        StatsPassiveScanner.CONTENT_TYPE_STATS_PREFIX + "text/html");
        verify(listener)
                .counterInc(
                        "http:
    }

    @Test
    void shouldProperlyParseAndCountSegmentedContentType()
            throws URIException, HttpMalformedHeaderException {

        String contentType = "multipart/byteranges; boundary=00000000000000000018";
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.getResponseHeader().addHeader(HttpHeader.CONTENT_TYPE, contentType);

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc(
                        "http:
                        StatsPassiveScanner.CONTENT_TYPE_STATS_PREFIX + "multipart/byteranges");
    }

    @Test
    void shouldProperlyParseAndCountSegmentedContentTypeIncludingCharset()
            throws URIException, HttpMalformedHeaderException {

        String contentType = "multipart/byteranges; charset=UTF-8; boundary=00000000000000000018";
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.getResponseHeader().addHeader(HttpHeader.CONTENT_TYPE, contentType);

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc(
                        "http:
                        StatsPassiveScanner.CONTENT_TYPE_STATS_PREFIX
                                + "multipart/byteranges; charset=UTF-8");
    }

    @Test
    void shouldProperlyParseAndCountSegmentedContentTypeIncludingCharsetAsLastSegment()
            throws URIException, HttpMalformedHeaderException {

        String contentType = "multipart/byteranges; boundary=00000000000000000018; charset=UTF-8";
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.getResponseHeader().addHeader(HttpHeader.CONTENT_TYPE, contentType);

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc(
                        "http:
                        StatsPassiveScanner.CONTENT_TYPE_STATS_PREFIX
                                + "multipart/byteranges; charset=UTF-8");
    }

    @Test
    void
            shouldProperlyParseAndCountSegmentedContentTypeIncludingCharsetAndSpuriousTrailingSeperator()
                    throws URIException, HttpMalformedHeaderException {

        String contentType = "multipart/byteranges; charset=UTF-8; boundary=00000000000000000018; ";
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.getResponseHeader().addHeader(HttpHeader.CONTENT_TYPE, contentType);

        scanner.scanHttpResponseReceive(msg, -1, new Source(""));

        verify(listener)
                .counterInc(
                        "http:
                        StatsPassiveScanner.CONTENT_TYPE_STATS_PREFIX
                                + "multipart/byteranges; charset=UTF-8");
    }
}
