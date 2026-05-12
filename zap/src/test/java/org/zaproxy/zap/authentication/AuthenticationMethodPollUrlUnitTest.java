package org.zaproxy.zap.authentication;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.authentication.AuthenticationMethod.AuthCheckingStrategy;
import org.zaproxy.zap.authentication.AuthenticationMethod.AuthPollFrequencyUnits;
import org.zaproxy.zap.testutils.TestUtils;
import org.zaproxy.zap.users.AuthenticationState;
import org.zaproxy.zap.users.User;

class AuthenticationMethodPollUrlUnitTest extends TestUtils {

    private static final String LOGGED_IN_INDICATOR = "logged in";
    private static final String LOGGED_IN_BODY =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
                    + "Pellentesque auctor nulla id turpis placerat vulputate."
                    + LOGGED_IN_INDICATOR
                    + " Proin tempor bibendum eros rutrum. ";

    private HttpMessage loginMessage;
    private AuthenticationMethod method;

    @BeforeEach
    void setUp() throws Exception {
        loginMessage = new HttpMessage();
        HttpRequestHeader header = new HttpRequestHeader();
        header.setURI(new URI("http:
        loginMessage.setRequestHeader(header);
        method = Mockito.mock(AuthenticationMethod.class, Mockito.CALLS_REAL_METHODS);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_RESP);
    }

    @Test
    void shouldPollOnFirstRequest() throws NullPointerException, IOException {

        String test = "/shouldPollOnFirstRequest/test";
        String pollUrl = "/shouldPollOnFirstRequest/pollUrl";
        final List<String> orderedReqs = new ArrayList<>();

        setMessageHandler(
                msg -> {
                    String path = msg.getRequestHeader().getURI().getPath();
                    if (pollUrl.equals(path)) {
                        orderedReqs.add(path);
                        msg.setResponseBody(LOGGED_IN_BODY);
                    }
                });
        HttpMessage testMsg = this.getHttpMessage(test);
        HttpMessage pollMsg = this.getHttpMessage(pollUrl);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(pollMsg.getRequestHeader().getURI().toString());
        method.setPollFrequencyUnits(AuthPollFrequencyUnits.REQUESTS);
        method.setPollFrequency(5);
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(1));
        assertThat(orderedReqs.get(0), is(pollUrl));
    }

    @Test
    void shouldPollOnSpecifiedNumberOfRequests() throws NullPointerException, IOException {

        String test = "/shouldPollOnFirstRequest/test";
        String pollUrl = "/shouldPollOnFirstRequest/pollUrl";
        final List<String> orderedReqs = new ArrayList<>();

        setMessageHandler(
                msg -> {
                    String path = msg.getRequestHeader().getURI().getPath();
                    if (pollUrl.equals(path)) {
                        orderedReqs.add(path);
                        msg.setResponseBody(LOGGED_IN_BODY);
                    }
                });
        HttpMessage testMsg = this.getHttpMessage(test);
        HttpMessage pollMsg = this.getHttpMessage(pollUrl);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(pollMsg.getRequestHeader().getURI().toString());
        method.setPollFrequencyUnits(AuthPollFrequencyUnits.REQUESTS);
        method.setPollFrequency(5);
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(1));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(1));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(2));
        assertThat(orderedReqs.get(0), is(pollUrl));
        assertThat(orderedReqs.get(1), is(pollUrl));
    }

    @Test
    void shouldPollEveryFailingRequest() throws NullPointerException, IOException {

        String test = "/shouldPollEveryFailingRequest/test";
        String pollUrl = "/shouldPollEveryFailingRequest/pollUrl";
        final List<String> orderedReqs = new ArrayList<>();

        setMessageHandler(
                msg -> {
                    String path = msg.getRequestHeader().getURI().getPath();
                    if (pollUrl.equals(path)) {
                        orderedReqs.add(path);
                    }
                });
        HttpMessage testMsg = this.getHttpMessage(test);
        HttpMessage pollMsg = this.getHttpMessage(pollUrl);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(pollMsg.getRequestHeader().getURI().toString());
        method.setPollFrequencyUnits(AuthPollFrequencyUnits.REQUESTS);
        method.setPollFrequency(5);
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(testMsg, user), is(false));
        assertThat(orderedReqs.size(), is(1));
        assertThat(method.isAuthenticated(testMsg, user), is(false));
        assertThat(orderedReqs.size(), is(2));
        assertThat(method.isAuthenticated(testMsg, user), is(false));
        assertThat(orderedReqs.size(), is(3));
        assertThat(method.isAuthenticated(testMsg, user), is(false));
        assertThat(orderedReqs.size(), is(4));
    }

    @Test
    void shouldPollWhenForced() throws NullPointerException, IOException {

        String test = "/shouldPollWhenForced/test";
        String pollUrl = "/shouldPollWhenForced/pollUrl";
        final List<String> orderedReqs = new ArrayList<>();

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        setMessageHandler(
                msg -> {
                    String path = msg.getRequestHeader().getURI().getPath();
                    if (pollUrl.equals(path)) {
                        orderedReqs.add(path);
                        msg.setResponseBody(LOGGED_IN_BODY);
                    }
                });
        HttpMessage testMsg = this.getHttpMessage(test);
        HttpMessage pollMsg = this.getHttpMessage(pollUrl);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(pollMsg.getRequestHeader().getURI().toString());
        method.setPollFrequencyUnits(AuthPollFrequencyUnits.REQUESTS);
        method.setPollFrequency(500);
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(1));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(1));
        user.getAuthenticationState().setLastPollResult(false);
        assertThat(method.isAuthenticated(testMsg, user), is(true));
        assertThat(orderedReqs.size(), is(2));
        assertThat(orderedReqs.get(0), is(pollUrl));
        assertThat(orderedReqs.get(1), is(pollUrl));
    }

    @Test
    void shouldPollOnSpecifiedNumberOfRequestsPerUser() throws NullPointerException, IOException {

        String test = "/shouldPollOnFirstRequest/test";
        String pollUrl = "/shouldPollOnFirstRequest/pollUrl";
        final List<String> orderedReqs = new ArrayList<>();

        setMessageHandler(
                msg -> {
                    String path = msg.getRequestHeader().getURI().getPath();
                    if (pollUrl.equals(path)) {
                        orderedReqs.add(path);
                        msg.setResponseBody(LOGGED_IN_BODY);
                    }
                });
        HttpMessage testMsg = this.getHttpMessage(test);
        HttpMessage pollMsg = this.getHttpMessage(pollUrl);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(pollMsg.getRequestHeader().getURI().toString() + "?");
        method.setPollFrequencyUnits(AuthPollFrequencyUnits.REQUESTS);
        method.setPollFrequency(5);
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        User user1 = mock(User.class);
        given(user1.getAuthenticationState()).willReturn(new AuthenticationState());
        User user2 = mock(User.class);
        given(user2.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(testMsg, user1), is(true));

        assertThat(orderedReqs.size(), is(1));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));

        assertThat(method.isAuthenticated(testMsg, user2), is(true));

        assertThat(orderedReqs.size(), is(2));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));

        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));

        assertThat(orderedReqs.size(), is(2));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));

        assertThat(orderedReqs.size(), is(3));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user1), is(true));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));

        assertThat(orderedReqs.size(), is(3));
        assertThat(method.isAuthenticated(testMsg, user2), is(true));

        assertThat(orderedReqs.size(), is(4));
    }

    @Test
    void shouldHandlePollHeadersWithColonsInValues() throws Exception {

        String test = "/test";
        String pollUrl = "/pollUrl";
        List<HttpMessage> pollMessages = new ArrayList<>();

        setMessageHandler(pollMessages::add);

        HttpMessage testMsg = this.getHttpMessage(test);

        method.setAuthCheckingStrategy(AuthCheckingStrategy.POLL_URL);
        method.setPollUrl(getHttpMessage(pollUrl).getRequestHeader().getURI().toString());
        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        method.setPollHeaders(
                """
                Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIn0:signature
                X-Custom-Time: 2025-07-19T10:30:45.123Z
                Content-Type: application/json
                """);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        method.isAuthenticated(testMsg, user);

        assertThat(pollMessages, hasSize(1));
        HttpRequestHeader requestHeader = pollMessages.get(0).getRequestHeader();
        assertThat(
                requestHeader.getHeader("Authorization"),
                is("Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIn0:signature"));
        assertThat(requestHeader.getHeader("X-Custom-Time"), is("2025-07-19T10:30:45.123Z"));
        assertThat(requestHeader.getHeader("Content-Type"), is("application/json"));
    }
}
