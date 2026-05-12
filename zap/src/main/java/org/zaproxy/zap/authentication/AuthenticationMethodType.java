package org.zaproxy.zap.authentication;

import java.util.function.UnaryOperator;
import net.sf.json.JSONObject;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.extension.api.ApiAction;
import org.zaproxy.zap.extension.api.ApiDynamicActionImplementor;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;

public abstract class AuthenticationMethodType {

    public static final UnaryOperator<String> NULL_ENCODER = value -> value;

    public abstract AuthenticationMethod createAuthenticationMethod(int contextId);

    public abstract String getName();

    public abstract int getUniqueIdentifier();

    public abstract AbstractAuthenticationMethodOptionsPanel buildOptionsPanel(
            Context uiSharedContext);

    public abstract boolean hasOptionsPanel();

    public abstract AbstractCredentialsOptionsPanel<? extends AuthenticationCredentials>
            buildCredentialsOptionsPanel(
                    AuthenticationCredentials credentials, Context uiSharedContext);

    public abstract boolean hasCredentialsOptionsPanel();

    public abstract boolean isTypeForMethod(AuthenticationMethod method);

    public abstract void hook(ExtensionHook extensionHook);

    public abstract AuthenticationMethod loadMethodFromSession(Session session, int contextId)
            throws DatabaseException;

    public abstract void persistMethodToSession(
            Session session, int contextId, AuthenticationMethod authMethod)
            throws DatabaseException;

    public abstract void exportData(Configuration config, AuthenticationMethod authMethod);

    public abstract void importData(Configuration config, AuthenticationMethod authMethod)
            throws ConfigurationException;

    @Override
    public String toString() {
        return getName();
    }

    public abstract AuthenticationCredentials createAuthenticationCredentials();

    public abstract Class<? extends AuthenticationCredentials> getAuthenticationCredentialsType();

    public abstract ApiDynamicActionImplementor getSetMethodForContextApiAction();

    public abstract ApiDynamicActionImplementor getSetCredentialsForUserApiAction();

    @Override
    public int hashCode() {
        return getUniqueIdentifier();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        return true;
    }

    public static class UnsupportedAuthenticationMethodException extends RuntimeException {

        private static final long serialVersionUID = -9023988233854612561L;

        public UnsupportedAuthenticationMethodException(String message) {
            super(message);
        }
    }
}
