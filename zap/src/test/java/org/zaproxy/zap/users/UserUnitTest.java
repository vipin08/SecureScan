package org.zaproxy.zap.users;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.authentication.AuthenticationCredentials;
import org.zaproxy.zap.authentication.AuthenticationMethod;
import org.zaproxy.zap.authentication.AuthenticationMethodType;
import org.zaproxy.zap.extension.authentication.ExtensionAuthentication;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.WebSession;

@ExtendWith(MockitoExtension.class)
class UserUnitTest {

    private static final String USER_NAME = "username";
    private static int CONTEXT_ID = 23;
    private static ExtensionAuthentication mockedExtension;
    private static AuthenticationMethodType mockedType;
    private static AuthenticationMethod mockedAuthenticationMethod;
    private static Context mockedContext;
    private static AuthenticationCredentials mockedCredentials;
    private static SessionManagementMethod mockedSessionManagementMethod;

    @BeforeAll
    static void classSetUp() {

        mockedCredentials = Mockito.mock(AuthenticationCredentials.class);
        when(mockedCredentials.encode(anyString())).thenReturn("[credentials]");

        mockedType = Mockito.mock(AuthenticationMethodType.class);
        when(mockedType.getUniqueIdentifier()).thenReturn(99);
        when(mockedType.createAuthenticationCredentials()).thenReturn(mockedCredentials);

        mockedAuthenticationMethod = Mockito.mock(AuthenticationMethod.class);
        when(mockedAuthenticationMethod.getType()).thenReturn(mockedType);
        when(mockedAuthenticationMethod.authenticate(
                        (SessionManagementMethod) any(),
                        (AuthenticationCredentials) any(),
                        (User) any()))
                .thenReturn(Mockito.mock(WebSession.class));

        mockedSessionManagementMethod = Mockito.mock(SessionManagementMethod.class);
        doNothing()
                .when(mockedSessionManagementMethod)
                .processMessageToMatchSession((HttpMessage) any(), (WebSession) any());

        mockedContext = Mockito.mock(Context.class);
        when(mockedContext.getAuthenticationMethod()).thenReturn(mockedAuthenticationMethod);
        when(mockedContext.getSessionManagementMethod()).thenReturn(mockedSessionManagementMethod);

        mockedExtension = Mockito.mock(ExtensionAuthentication.class);
        when(mockedExtension.getAuthenticationMethodTypeForIdentifier(anyInt()))
                .thenReturn(mockedType);
    }

    @Test
    void shouldEncodeAndDecodeProperly() {

        User user = spy(new User(CONTEXT_ID, USER_NAME));
        user.setAuthenticationCredentials(mockedCredentials);
        doReturn(mockedContext).when(user).getContext();

        String encoded = User.encode(user);
        User result = User.decode(CONTEXT_ID, encoded, mockedExtension);

        assertEquals(user.getName(), result.getName());
        assertEquals(user.isEnabled(), result.isEnabled());
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getContextId(), result.getContextId());
    }

    @Test
    void shouldEncodeAndDecodeProperlyWithNoCreds() {

        User user = spy(new User(CONTEXT_ID, USER_NAME));
        doReturn(mockedContext).when(user).getContext();

        String encoded = User.encode(user);
        User result = User.decode(CONTEXT_ID, encoded, mockedExtension);

        assertEquals(user.getName(), result.getName());
        assertEquals(user.isEnabled(), result.isEnabled());
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getContextId(), result.getContextId());
    }

    @Test
    void shouldGenerateUniqueIds() {

        User u1 = new User(CONTEXT_ID, USER_NAME);
        User u2 = new User(CONTEXT_ID, USER_NAME);
        User u3 = new User(CONTEXT_ID, USER_NAME);
        User u4 = new User(CONTEXT_ID, USER_NAME);

        assertThat(u1.getId(), not(anyOf(is(u2.getId()), is(u3.getId()), is(u4.getId()))));
        assertThat(u2.getId(), not(anyOf(is(u3.getId()), is(u4.getId()))));
        assertThat(u3.getId(), not(is(u4.getId())));
        User u5 = new User(CONTEXT_ID, USER_NAME, u4.getId() + 5);
        User u6 = new User(CONTEXT_ID, USER_NAME);
        assertThat(u6.getId(), greaterThan(u5.getId()));
    }

    @Test
    void shouldRequireAuthenticationAfterInitialization() {

        User u = new User(CONTEXT_ID, USER_NAME);

        assertTrue(u.requiresAuthentication());
    }

    @Test
    void shouldRequireAuthenticationAfterAuthentication() {

        User u = new User(CONTEXT_ID, USER_NAME);

        u.setAuthenticatedSession(Mockito.mock(WebSession.class));

        assertFalse(u.requiresAuthentication());
    }

    @Test
    void shouldRequireAuthenticationAfterResetWithNewerMessage() {

        User u = spy(new User(CONTEXT_ID, USER_NAME));
        u.setAuthenticatedSession(Mockito.mock(WebSession.class));
        AuthenticationState authState = Mockito.mock(AuthenticationState.class);
        doReturn(authState).when(u).getAuthenticationState();
        doReturn(3500l).when(authState).getLastSuccessfulAuthTime();

        HttpMessage msg = Mockito.mock(HttpMessage.class);
        when(msg.getTimeSentMillis()).thenReturn(5000l);
        u.queueAuthentication(msg);

        assertTrue(u.requiresAuthentication());
    }

    @Test
    void shouldRequireAuthenticationAfterResetWithOlderMessage() {

        User u = spy(new User(CONTEXT_ID, USER_NAME));
        u.setAuthenticatedSession(Mockito.mock(WebSession.class));
        AuthenticationState authState = Mockito.mock(AuthenticationState.class);
        doReturn(authState).when(u).getAuthenticationState();
        doReturn(3500l).when(authState).getLastSuccessfulAuthTime();

        HttpMessage msg = Mockito.mock(HttpMessage.class);
        when(msg.getTimeSentMillis()).thenReturn(3200l);
        u.queueAuthentication(msg);

        verify(msg).getTimeSentMillis();
        assertFalse(u.requiresAuthentication());
    }

    @Test
    void shouldAuthenticateWhenRequired() {

        User user = spy(new User(CONTEXT_ID, USER_NAME));

        doReturn(true).when(user).requiresAuthentication();
        doNothing().when(user).authenticate();
        user.processMessageToMatchUser(Mockito.mock(HttpMessage.class));

        verify(user).authenticate();
    }

    @Test
    void shouldNotAuthenticateIfNotRequired() {

        User user = spy(new User(CONTEXT_ID, USER_NAME));
        doReturn(mockedContext).when(user).getContext();

        doReturn(false).when(user).requiresAuthentication();
        user.processMessageToMatchUser(Mockito.mock(HttpMessage.class));

        verify(user, never()).authenticate();
    }

    @Test
    void shouldNotRequireAuthenticationAfterAuthentication() {

        User user = spy(new User(CONTEXT_ID, USER_NAME));
        doReturn(mockedContext).when(user).getContext();

        user.authenticate();

        assertFalse(user.requiresAuthentication());
    }
}
