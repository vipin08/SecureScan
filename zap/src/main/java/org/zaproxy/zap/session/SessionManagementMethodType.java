package org.zaproxy.zap.session;

import net.sf.json.JSONObject;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.extension.api.ApiDynamicActionImplementor;
import org.zaproxy.zap.model.Context;

public abstract class SessionManagementMethodType {

    public abstract SessionManagementMethod createSessionManagementMethod(int contextId);

    public abstract String getName();

    public abstract int getUniqueIdentifier();

    public abstract AbstractSessionManagementMethodOptionsPanel buildOptionsPanel(
            Context uiSharedContext);

    public abstract boolean hasOptionsPanel();

    public abstract boolean isTypeForMethod(SessionManagementMethod method);

    @Override
    public String toString() {
        return getName();
    }

    public abstract void hook(ExtensionHook extensionHook);

    public abstract SessionManagementMethod loadMethodFromSession(Session session, int contextId)
            throws DatabaseException;

    public abstract void persistMethodToSession(
            Session session, int contextId, SessionManagementMethod method)
            throws DatabaseException;

    public abstract void exportData(Configuration config, SessionManagementMethod sessionMethod);

    public abstract void importData(Configuration config, SessionManagementMethod sessionMethod)
            throws ConfigurationException;

    public class UnsupportedSessionManagementMethodException extends RuntimeException {

        private static final long serialVersionUID = 4802501809913124766L;

        public UnsupportedSessionManagementMethodException(String message) {
            super(message);
        }
    }

    public abstract ApiDynamicActionImplementor getSetMethodForContextApiAction();
}
