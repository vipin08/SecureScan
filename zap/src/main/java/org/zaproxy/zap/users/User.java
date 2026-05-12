package org.zaproxy.zap.users;

import java.util.Base64;
import java.util.List;
import org.apache.commons.httpclient.HttpState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.authentication.AuthenticationCredentials;
import org.zaproxy.zap.authentication.AuthenticationMethod;
import org.zaproxy.zap.authentication.AuthenticationMethod.UnsupportedAuthenticationCredentialsException;
import org.zaproxy.zap.extension.authentication.ExtensionAuthentication;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.WebSession;
import org.zaproxy.zap.utils.Enableable;

public class User extends Enableable {

    private static final Logger LOGGER = LogManager.getLogger(User.class);

    private static int ID_SOURCE = 0;

    private static final String FIELD_SEPARATOR = ";";

    private int id;

    private String name;

    private int contextId;

    @SuppressWarnings("unused")
    private List<Role> roles;

    private WebSession authenticatedSession;

    private AuthenticationCredentials authenticationCredentials;

    private static ExtensionAuthentication extensionAuth;

    private Context context;

    private AuthenticationState authenticationState = new AuthenticationState();

    public User(int contextId, String name) {
        super();
        this.id = ID_SOURCE++;
        this.contextId = contextId;
        this.name = name;
    }

    public User(int contextId, String name, int id) {
        super();
        this.id = id;
        if (this.id >= ID_SOURCE) ID_SOURCE = this.id + 1;
        this.contextId = contextId;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getContextId() {
        return contextId;
    }

    @Override
    public String toString() {
        return "User [id="
                + id
                + ", name="
                + name
                + ", contextId="
                + contextId
                + ", enabled="
                + isEnabled()
                + "]";
    }

    public Context getContext() {
        if (context == null) {
            context = Model.getSingleton().getSession().getContext(this.contextId);
        }
        return context;
    }

    public int getId() {
        return this.id;
    }

    public void processMessageToMatchUser(HttpMessage message) {

        synchronized (this) {
            if (this.requiresAuthentication()) {
                this.authenticate();
                if (this.requiresAuthentication()) {
                    LOGGER.info("Authentication failed for user: {}", name);
                    return;
                }
            }
        }
        processMessageToMatchAuthenticatedSession(message);
    }

    public void processMessageToMatchAuthenticatedSession(HttpMessage message) {
        getContext()
                .getSessionManagementMethod()
                .processMessageToMatchSession(message, authenticatedSession);
    }

    public AuthenticationCredentials getAuthenticationCredentials() {
        return authenticationCredentials;
    }

    public void setAuthenticationCredentials(AuthenticationCredentials authenticationCredentials) {
        this.authenticationCredentials = authenticationCredentials;
    }

    public boolean requiresAuthentication() {
        return authenticatedSession == null;
    }

    public void queueAuthentication(HttpMessage unauthenticatedMessage) {
        synchronized (this) {
            if (unauthenticatedMessage.getTimeSentMillis()
                    >= this.getAuthenticationState().getLastSuccessfulAuthTime())
                authenticatedSession = null;
        }
    }

    @Deprecated
    protected long getLastSuccessfulAuthTime() {
        return this.getAuthenticationState().getLastSuccessfulAuthTime();
    }

    public boolean isAuthenticated(HttpMessage msg) {
        return getContext().getAuthenticationMethod().isAuthenticated(msg, this);
    }

    public void authenticate() {
        LOGGER.info("Authenticating user: {}", this.name);
        WebSession result = null;
        try {
            result =
                    getContext()
                            .getAuthenticationMethod()
                            .authenticate(
                                    getContext().getSessionManagementMethod(),
                                    this.authenticationCredentials,
                                    this);
        } catch (UnsupportedAuthenticationCredentialsException e) {
            LOGGER.error("User does not have the expected type of credentials:", e);
        } catch (Exception e) {
            LOGGER.error("An error occurred while authenticating:", e);
            return;
        }

        synchronized (this) {
            this.getAuthenticationState().setLastSuccessfulAuthTime(System.currentTimeMillis());
            this.authenticatedSession = result;
        }
    }

    private static ExtensionAuthentication getAuthenticationExtension() {
        if (extensionAuth == null) {
            extensionAuth =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionAuthentication.class);
        }
        return extensionAuth;
    }

    public static String encode(User user) {
        StringBuilder out = new StringBuilder();
        out.append(user.id).append(FIELD_SEPARATOR);
        out.append(user.isEnabled()).append(FIELD_SEPARATOR);
        out.append(Base64.getEncoder().encodeToString(user.name.getBytes()))
                .append(FIELD_SEPARATOR);
        out.append(user.getContext().getAuthenticationMethod().getType().getUniqueIdentifier())
                .append(FIELD_SEPARATOR);
        if (user.authenticationCredentials != null) {
            out.append(user.authenticationCredentials.encode(FIELD_SEPARATOR));
        } else {
            out.append(FIELD_SEPARATOR);
        }
        LOGGER.debug("Encoded user: {}", out);
        return out.toString();
    }

    public static User decode(int contextId, String encodedString) {

        return decode(contextId, encodedString, User.getAuthenticationExtension());
    }

    protected static User decode(
            int contextId, String encodedString, ExtensionAuthentication authenticationExtension) {
        String[] pieces = encodedString.split(FIELD_SEPARATOR, -1);
        User user = null;
        try {
            int id = Integer.parseInt(pieces[0]);
            if (id >= ID_SOURCE) ID_SOURCE = id + 1;
            boolean enabled = pieces[1].equals("true");
            String name = new String(Base64.getDecoder().decode(pieces[2]));
            int authTypeId = Integer.parseInt(pieces[3]);
            user = new User(contextId, name, id);
            user.setEnabled(enabled);

            AuthenticationCredentials cred =
                    authenticationExtension
                            .getAuthenticationMethodTypeForIdentifier(authTypeId)
                            .createAuthenticationCredentials();
            cred.decode(pieces[4]);
            user.setAuthenticationCredentials(cred);
        } catch (Exception ex) {
            LOGGER.error("An error occurred while decoding user from: {}", encodedString, ex);
            return null;
        }
        LOGGER.debug("Decoded user: {}", user);
        return user;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        User other = (User) obj;
        if (id != other.id) {
            return false;
        }
        return true;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HttpState getCorrespondingHttpState() {
        if (authenticatedSession != null) return authenticatedSession.getHttpState();
        else return null;
    }

    public WebSession getAuthenticatedSession() {
        return authenticatedSession;
    }

    public void setAuthenticatedSession(WebSession session) {
        this.authenticatedSession = session;
    }

    public AuthenticationState getAuthenticationState() {
        return authenticationState;
    }
}
