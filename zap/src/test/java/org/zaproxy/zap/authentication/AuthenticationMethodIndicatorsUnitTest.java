package org.zaproxy.zap.authentication;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.zaproxy.zap.authentication.AuthenticationMethod.AuthCheckingStrategy;
import org.zaproxy.zap.users.AuthenticationState;
import org.zaproxy.zap.users.User;

@ExtendWith(MockitoExtension.class)
class AuthenticationMethodIndicatorsUnitTest {

    private static final String LOGGED_OUT_COMPLEX_INDICATOR = "User [^\\s]* logged out";
    private static final String LOGGED_OUT_COMPLEX_BODY =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
                    + "Pellentesque auctor nulla id turpis placerat vulputate. User Test logged out. "
                    + " Proin tempor bibendum eros rutrum. ";
    private static final String LOGGED_IN_INDICATOR = "logged in";
    private static final String LOGGED_OUT_INDICATOR = "logged out";
    private static final String LOGGED_IN_BODY =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
                    + "Pellentesque auctor nulla id turpis placerat vulputate."
                    + LOGGED_IN_INDICATOR
                    + " Proin tempor bibendum eros rutrum. ";
    private static final String LOGGED_OUT_BODY =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
                    + "Pellentesque auctor nulla id turpis placerat vulputate."
                    + LOGGED_OUT_INDICATOR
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
    void shouldStoreSetLoggedInIndicator() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);

        assertEquals(LOGGED_IN_INDICATOR, method.getLoggedInIndicatorPattern().pattern());
    }

    @Test
    void shouldStoreSetLoggedOutIndicator() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);

        assertEquals(LOGGED_OUT_INDICATOR, method.getLoggedOutIndicatorPattern().pattern());
    }

    @Test
    void shouldNotStoreNullOrEmptyLoggedInIndicator() {

        method.setLoggedInIndicatorPattern(null);

        assertNull(method.getLoggedInIndicatorPattern());

        method.setLoggedInIndicatorPattern("  ");

        assertNull(method.getLoggedInIndicatorPattern());
    }

    @Test
    void shouldNotStoreNullOrEmptyLoggedOutIndicator() {

        method.setLoggedOutIndicatorPattern(null);

        assertNull(method.getLoggedOutIndicatorPattern());

        method.setLoggedOutIndicatorPattern("  ");

        assertNull(method.getLoggedOutIndicatorPattern());
    }

    @Test
    void shouldIdentifyLoggedInResponseBodyWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        loginMessage.setResponseBody(LOGGED_IN_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutResponseBodyWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        loginMessage.setResponseBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInResponseHeaderWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        loginMessage.getResponseHeader().addHeader("test", LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutResponseHeaderWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        loginMessage.getResponseHeader().addHeader("test", LOGGED_OUT_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedOutResponseBodyWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        loginMessage.setResponseBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInResponseBodyWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        loginMessage.setResponseBody(LOGGED_IN_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutResponseHeaderWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        loginMessage.getResponseHeader().addHeader("test", LOGGED_OUT_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInResponseHeaderWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        loginMessage.getResponseHeader().addHeader("test", LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutResponseWithComplexRegex() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_COMPLEX_INDICATOR);
        loginMessage.setResponseBody(LOGGED_OUT_COMPLEX_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInResponseWithComplexRegex() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_COMPLEX_INDICATOR);
        loginMessage.setResponseBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyResponseAsLoggedInWhenNoIndicatorIsSet() {

        loginMessage.setResponseBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedInRequestBodyWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_IN_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutRequestBodyWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInRequestHeaderWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.getRequestHeader().addHeader("test", LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutRequestHeaderWhenLoggedInIndicatorIsSet() {

        method.setLoggedInIndicatorPattern(LOGGED_IN_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.getRequestHeader().addHeader("test", LOGGED_OUT_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedOutRequestBodyWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInRequestBodyWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_IN_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutRequestHeaderWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.getRequestHeader().addHeader("test", LOGGED_OUT_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInRequestHeaderWhenLoggedOutIndicatorIsSet() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.getRequestHeader().addHeader("test", LOGGED_IN_INDICATOR);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyLoggedOutRequestWithComplexRegex() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_COMPLEX_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_OUT_COMPLEX_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(false));
    }

    @Test
    void shouldIdentifyLoggedInRequestWithComplexRegex() {

        method.setLoggedOutIndicatorPattern(LOGGED_OUT_COMPLEX_INDICATOR);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);
        loginMessage.setRequestBody(LOGGED_OUT_BODY);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }

    @Test
    void shouldIdentifyRequestAsLoggedInWhenNoIndicatorIsSet() {

        loginMessage.setRequestBody(LOGGED_OUT_BODY);
        method.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_REQ);

        User user = mock(User.class);
        given(user.getAuthenticationState()).willReturn(new AuthenticationState());

        assertThat(method.isAuthenticated(loginMessage, user), is(true));
    }
}
