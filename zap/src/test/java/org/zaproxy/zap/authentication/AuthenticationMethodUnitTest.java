package org.zaproxy.zap.authentication;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

import org.apache.commons.httpclient.URI;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.authentication.AuthenticationMethod.AuthCheckingStrategy;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.WebSession;
import org.zaproxy.zap.users.User;

class AuthenticationMethodUnitTest {

    @Test
    void shouldBeEqualToItself() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();

        boolean equals = authMethod.equals(authMethod);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentAuthenticationMethodWithSameContents() {

        String loggedInIndicator = "loggedInIndicator";
        String loggedOutIndicator = "loggedOutIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) & otherAuthMethod.equals(authMethod);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentAuthenticationMethodWithNullLoggedInIndicator() {

        String loggedInIndicator = null;
        String loggedOutIndicator = "loggedOutIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) & otherAuthMethod.equals(authMethod);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentAuthenticationMethodWithNullLoggedOutIndicator() {

        String loggedInIndicator = "loggedInIndicator";
        String loggedOutIndicator = null;
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) & otherAuthMethod.equals(authMethod);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentAuthenticationMethodWithNullIndicators() {

        String loggedInIndicator = null;
        String loggedOutIndicator = null;
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod(loggedInIndicator, loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) & otherAuthMethod.equals(authMethod);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEqualToNull() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();

        boolean equals = authMethod.equals(null);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToAuthenticationMethodWithJustDifferentLoggedInIndicator() {

        String loggedOutIndicator = "loggedOutIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod("loggedInIndicator", loggedOutIndicator);
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod("otherLoggedInIndicator", loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) | otherAuthMethod.equals(authMethod);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToAuthenticationMethodWithJustDifferentNullLoggedInIndicator() {

        String loggedOutIndicator = "loggedOutIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod("loggedInIndicator", loggedOutIndicator);
        AuthenticationMethod otherAuthMethod = createAuthenticationMethod(null, loggedOutIndicator);

        boolean equals = authMethod.equals(otherAuthMethod) | otherAuthMethod.equals(authMethod);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToAuthenticationMethodWithJustDifferentLoggedOutIndicator() {

        String loggedInIndicator = "loggedInIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, "loggedOutIndicator");
        AuthenticationMethod otherAuthMethod =
                createAuthenticationMethod(loggedInIndicator, "otherLoggedOutIndicator");

        boolean equals = authMethod.equals(otherAuthMethod) | otherAuthMethod.equals(authMethod);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToAuthenticationMethodWithJustDifferentNullLoggedOutIndicator() {

        String loggedInIndicator = "loggedInIndicator";
        AuthenticationMethod authMethod =
                createAuthenticationMethod(loggedInIndicator, "loggedOutIndicator");
        AuthenticationMethod otherAuthMethod = createAuthenticationMethod(loggedInIndicator, null);

        boolean equals = authMethod.equals(otherAuthMethod) | otherAuthMethod.equals(authMethod);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToExtendedAuthenticationMethod() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        AuthenticationMethod otherAuthMethod = new AuthenticationMethodTest() {

                };

        boolean equals = authMethod.equals(otherAuthMethod) | otherAuthMethod.equals(authMethod);

        assertThat(equals, is(false));
    }

    @Test
    void shouldFailAuthIfMessageNull() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        User user = mock(User.class);

        boolean auth = authMethod.isAuthenticated(null, user);

        assertThat(auth, is(false));
    }

    @Test
    void shouldFailAuthIfUserNull() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        HttpMessage msg = mock(HttpMessage.class);

        boolean auth = authMethod.isAuthenticated(msg, null);

        assertThat(auth, is(false));
    }

    @Test
    void shouldFailAuthIfVerifIsAutoDetect() {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        authMethod.setAuthCheckingStrategy(AuthCheckingStrategy.AUTO_DETECT);
        HttpMessage msg = mock(HttpMessage.class);
        User user = mock(User.class);

        boolean auth = authMethod.isAuthenticated(msg, user);

        assertThat(auth, is(false));
    }

    @Test
    void shouldPassAuthIfMsgContainsLoggedInIndicator() throws Exception {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        authMethod.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_RESP);
        authMethod.setLoggedInIndicatorPattern("loggedin");
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.setResponseBody("The user is loggedin again.");
        User user = mock(User.class);

        boolean auth = authMethod.isAuthenticated(msg, user);

        assertThat(auth, is(true));
    }

    @Test
    void shouldFailAuthIfMsgContainsLoggedOutIndicator() throws Exception {

        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        authMethod.setAuthCheckingStrategy(AuthCheckingStrategy.EACH_RESP);
        authMethod.setLoggedOutIndicatorPattern("loggedout");
        HttpMessage msg = new HttpMessage(new URI("http:
        msg.setResponseBody("The user is loggedout this time.");
        User user = mock(User.class);

        boolean auth = authMethod.isAuthenticated(msg, user);

        assertThat(auth, is(false));
    }

    private static AuthenticationMethod createAuthenticationMethod(
            String loggedInIndicator, String loggedOutIndicator) {
        AuthenticationMethod authMethod = new AuthenticationMethodTest();
        authMethod.setLoggedInIndicatorPattern(loggedInIndicator);
        authMethod.setLoggedOutIndicatorPattern(loggedOutIndicator);
        return authMethod;
    }

    private static class AuthenticationMethodTest extends AuthenticationMethod {

        @Override
        public boolean isConfigured() {
            return false;
        }

        @Override
        protected org.zaproxy.zap.authentication.AuthenticationMethod duplicate() {
            return null;
        }

        @Override
        public AuthenticationCredentials createAuthenticationCredentials() {
            return null;
        }

        @Override
        public AuthenticationMethodType getType() {
            return null;
        }

        @Override
        public WebSession authenticate(
                SessionManagementMethod sessionManagementMethod,
                AuthenticationCredentials credentials,
                User user)
                throws UnsupportedAuthenticationCredentialsException {
            return null;
        }

        @Override
        public ApiResponse getApiResponseRepresentation() {
            return null;
        }

        @Override
        public void replaceUserDataInPollRequest(HttpMessage msg, User user) {}
    }
}
