package org.zaproxy.zap.extension.pscan.scanner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import net.htmlparser.jericho.Source;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.model.HistoryReference;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.utils.StatsListener;

@SuppressWarnings("removal")
class RegexAutoTagScannerUnitTest {

    private static final String BODY =
            "<html><head>@@head@@</head><body>@@body_one@@ @@body_two@@</body><html>";
    private static final String TEST_PATTERN = ".*foo\\sbar";
    private static final String TEST_CONFIG = "Test";

    private RegexAutoTagScanner rule;
    private StatsListener listener;

    @BeforeEach
    void setUp() {
        rule =
                new RegexAutoTagScanner(
                        TEST_CONFIG,
                        RegexAutoTagScanner.TYPE.TAG,
                        TEST_CONFIG,
                        null,
                        null,
                        null,
                        TEST_PATTERN,
                        true);
        listener = spy(StatsListener.class);
        Stats.addListener(listener);
    }

    @AfterEach
    void cleanup() {
        Stats.removeListener(listener);
    }

    @Test
    void shouldNotCountTagWhenBodyDoesNotMatch()
            throws URIException, HttpMalformedHeaderException, DatabaseException {

        HttpMessage msg = new HttpMessage(new URI("http:
        msg.setResponseBody(BODY);
        msg.setHistoryRef(mock(HistoryReference.class));

        rule.scanHttpResponseReceive(msg, -1, new Source(BODY));

        Mockito.verifyNoInteractions(listener);
    }

    @Test
    void shouldCountTagWhenBodyHasMatch()
            throws URIException, HttpMalformedHeaderException, DatabaseException {

        HttpMessage msg = new HttpMessage(new URI("http:
        msg.setResponseBody(BODY.replace("@@body_two@@", "Lorem ipsum dolor sit amet, foo bar"));
        msg.setHistoryRef(mock(HistoryReference.class));

        rule.scanHttpResponseReceive(msg, -1, new Source(msg.getResponseBody().toString()));

        verify(listener)
                .counterInc(
                        "http:
        Mockito.verifyNoMoreInteractions(listener);
    }

    @Test
    void shouldNotCountWhenDisabledThoughBodyContainsMatch()
            throws URIException, HttpMalformedHeaderException, DatabaseException {

        rule.setEnabled(false);
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.setResponseBody(BODY.replace("@@body_two@@", "Lorem ipsum dolor sit amet, foo bar"));
        msg.setHistoryRef(mock(HistoryReference.class));

        rule.scanHttpResponseReceive(msg, -1, new Source(msg.getResponseBody().toString()));

        Mockito.verifyNoInteractions(listener);
    }
}
