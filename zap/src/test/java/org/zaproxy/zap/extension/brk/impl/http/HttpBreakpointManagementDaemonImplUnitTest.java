package org.zaproxy.zap.extension.brk.impl.http;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.WithConfigsTest;

class HttpBreakpointManagementDaemonImplUnitTest extends WithConfigsTest {

    private static String OK_RESPONSE =
            "HTTP/1.1 200 OK"
                    + HttpHeader.CRLF
                    + "Connection: close"
                    + HttpHeader.CRLF
                    + HttpHeader.CRLF;

    private HttpBreakpointManagementDaemonImpl impl;

    @BeforeEach
    void setUp() throws Exception {
        impl = new HttpBreakpointManagementDaemonImpl();
    }

    @Test
    void shouldInitBreakPointsToFalseOnInit() {
        assertFalse(impl.isBreakAll());
        assertFalse(impl.isBreakRequest());
        assertFalse(impl.isBreakResponse());
    }

    @Test
    void shouldBreakOnAllHttpRequestsAndResponses() throws HttpMalformedHeaderException {
        impl.setBreakAll(true);
        HttpMessage msg = new HttpMessage();
        assertTrue(impl.isHoldMessage(msg));

        HttpResponseHeader resHeader = new HttpResponseHeader(OK_RESPONSE);
        msg.setResponseHeader(resHeader);
        assertTrue(impl.isHoldMessage(msg));
    }

    @Test
    void shouldBreakOnJustHttpRequests() throws HttpMalformedHeaderException {
        impl.setBreakAllRequests(true);
        HttpMessage msg = new HttpMessage();
        assertTrue(impl.isHoldMessage(msg));

        HttpResponseHeader resHeader = new HttpResponseHeader(OK_RESPONSE);
        msg.setResponseHeader(resHeader);
        assertFalse(impl.isHoldMessage(msg));
    }

    @Test
    void shouldBreakOnJustHttpResponses() throws HttpMalformedHeaderException {
        impl.setBreakAllResponses(true);
        HttpMessage msg = new HttpMessage();
        assertFalse(impl.isHoldMessage(msg));

        HttpResponseHeader resHeader = new HttpResponseHeader(OK_RESPONSE);
        msg.setResponseHeader(resHeader);
        assertTrue(impl.isHoldMessage(msg));
    }

    @Test
    void shouldStep() throws HttpMalformedHeaderException {
        impl.setBreakAll(true);
        HttpMessage msg = new HttpMessage();
        assertTrue(impl.isHoldMessage(msg));

        impl.step();
        assertTrue(impl.isStepping());

        assertFalse(impl.isHoldMessage(msg));

        assertTrue(impl.isHoldMessage(msg));
        assertTrue(impl.isStepping());

        HttpResponseHeader resHeader = new HttpResponseHeader(OK_RESPONSE);
        msg.setResponseHeader(resHeader);

        impl.step();
        assertTrue(impl.isStepping());

        assertFalse(impl.isHoldMessage(msg));

        assertTrue(impl.isHoldMessage(msg));
        assertTrue(impl.isStepping());
    }

    @Test
    void shouldClearBreaksOnContinue() throws HttpMalformedHeaderException {
        impl.setBreakAll(true);
        HttpMessage msg = new HttpMessage();
        assertTrue(impl.isHoldMessage(msg));

        impl.cont();
        assertFalse(impl.isHoldMessage(msg));
        assertFalse(impl.isBreakAll());
        assertFalse(impl.isBreakRequest());
        assertFalse(impl.isBreakResponse());

        assertFalse(impl.isHoldMessage(msg));

        assertFalse(impl.isHoldMessage(msg));
        assertFalse(impl.isStepping());
    }

    @Test
    void shouldDrop() throws HttpMalformedHeaderException {
        impl.setBreakAll(true);
        HttpMessage msg = new HttpMessage();
        assertTrue(impl.isHoldMessage(msg));

        impl.drop();
        assertTrue(impl.isToBeDropped());
        assertFalse(impl.isToBeDropped());
        assertFalse(impl.isToBeDropped());

        impl.drop();
        assertTrue(impl.isToBeDropped());
        assertFalse(impl.isToBeDropped());
        assertFalse(impl.isToBeDropped());
    }
}
