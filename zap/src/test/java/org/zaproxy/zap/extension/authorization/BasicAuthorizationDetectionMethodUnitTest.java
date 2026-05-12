package org.zaproxy.zap.extension.authorization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.withSettings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpResponseHeader;
import org.zaproxy.zap.extension.authorization.BasicAuthorizationDetectionMethod.LogicalOperator;
import org.zaproxy.zap.network.HttpResponseBody;

@ExtendWith(MockitoExtension.class)
class BasicAuthorizationDetectionMethodUnitTest {

    private static final String RESPONSE_TARGET_TEXT = "Unauthorized";
    private static final String LOCATION_URL = "http:
    private static final int STATUS_CODE = 302;
    private static final String RESPONSE_HEADER =
            "HTTP/1.1 "
                    + STATUS_CODE
                    + " Found\n"
                    + "Content-Type: text/html; charset=utf-8\n"
                    + "Location: "
                    + LOCATION_URL
                    + "\n"
                    + "Date: Sun, 18 May 2014 16:16:45 GMT\n"
                    + "Server: Google Frontend\n"
                    + "Content-Length: 0\n"
                    + "Alternate-Protocol: 80:quic,80:quic\n";
    private static final String RESPONSE_BODY =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
                    + "Pellentesque auctor nulla id turpis placerat vulputate."
                    + RESPONSE_TARGET_TEXT
                    + " Proin tempor bibendum eros rutrum. ";

    private HttpMessage message;
    private BasicAuthorizationDetectionMethod authorizationMethod;

    @BeforeEach
    void setUp() throws Exception {
        message = Mockito.mock(HttpMessage.class, withSettings().strictness(Strictness.LENIENT));
        HttpResponseHeader mockedHeader =
                Mockito.mock(
                        HttpResponseHeader.class, withSettings().strictness(Strictness.LENIENT));
        HttpResponseBody mockedBody =
                Mockito.mock(HttpResponseBody.class, withSettings().strictness(Strictness.LENIENT));
        Mockito.when(message.getResponseHeader()).thenReturn(mockedHeader);
        Mockito.when(message.getResponseBody()).thenReturn(mockedBody);
        Mockito.when(mockedBody.toString()).thenReturn(RESPONSE_BODY);
        Mockito.when(mockedHeader.getStatusCode()).thenReturn(STATUS_CODE);
        Mockito.when(mockedHeader.toString()).thenReturn(RESPONSE_HEADER);
    }

    @Test
    void shouldNotReturnUnauthorizeWhenNothingIsSetWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(null, null, null, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldNotReturnUnauthorizeWhenNothingIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(null, "", "", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustStatusCodeIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(STATUS_CODE, "", "", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustBodyIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "", RESPONSE_TARGET_TEXT, LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustHeaderIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "Location: " + LOCATION_URL, null, LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldNotReturnUnauthorizeWhenJustStatusCodeIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(STATUS_CODE + 1, "", "", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldNotReturnUnauthorizeWhenJustBodyIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "", RESPONSE_TARGET_TEXT + "RANDOM", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldReturnNotUnauthorizeWhenJustHeaderIsSetWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "Location: " + LOCATION_URL + "/extra", null, LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustStatusCodeIsSetWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(STATUS_CODE, "", "", LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustBodyIsSetWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "", RESPONSE_TARGET_TEXT, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldReturnUnauthorizeWhenJustHeaderIsSetWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        null, "Location: " + LOCATION_URL, null, LogicalOperator.AND);

        assertEquals(true, authorizationMethod.isResponseForUnauthorizedRequest(message));
    }

    @Test
    void shouldReturnUnauthorizedWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE + 1, "", RESPONSE_TARGET_TEXT, LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE, null, RESPONSE_TARGET_TEXT + "?TEST", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE + 1,
                        LOCATION_URL,
                        RESPONSE_TARGET_TEXT + "??",
                        LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldNotReturnUnauthorizedWithOr() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE + 1, "", RESPONSE_TARGET_TEXT + "EXTRA", LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE + 1,
                        "Location: wrongUrl",
                        RESPONSE_TARGET_TEXT + "EXTRA",
                        LogicalOperator.OR);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }

    @Test
    void shouldReturnUnauthorizedWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE, "", RESPONSE_TARGET_TEXT, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE, LOCATION_URL, RESPONSE_TARGET_TEXT, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), true);
    }

    @Test
    void shouldNotReturnUnauthorizedWithAnd() {

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE + 2, null, RESPONSE_TARGET_TEXT, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);

        authorizationMethod =
                new BasicAuthorizationDetectionMethod(
                        STATUS_CODE, "No Location", RESPONSE_TARGET_TEXT, LogicalOperator.AND);

        assertEquals(authorizationMethod.isResponseForUnauthorizedRequest(message), false);
    }
}
