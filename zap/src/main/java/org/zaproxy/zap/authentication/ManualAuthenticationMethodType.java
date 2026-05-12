package org.zaproxy.zap.authentication;

import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import net.sf.json.JSONObject;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.httpclient.Cookie;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.zaproxy.zap.extension.api.ApiDynamicActionImplementor;
import org.zaproxy.zap.extension.api.ApiException;
import org.zaproxy.zap.extension.api.ApiException.Type;
import org.zaproxy.zap.extension.api.ApiResponse;
import org.zaproxy.zap.extension.api.ApiResponseSet;
import org.zaproxy.zap.extension.authentication.AuthenticationAPI;
import org.zaproxy.zap.extension.httpsessions.ExtensionHttpSessions;
import org.zaproxy.zap.extension.httpsessions.HttpSession;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.extension.users.UsersAPI;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.session.CookieBasedSessionManagementMethodType;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.WebSession;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.ApiUtils;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.view.LayoutHelper;

@SuppressWarnings("serial")
public class ManualAuthenticationMethodType extends AuthenticationMethodType {

    private static final int METHOD_IDENTIFIER = 0;

    private static final String METHOD_NAME =
            Constant.messages.getString("authentication.method.manual.name");

    private static final String API_METHOD_NAME = "manualAuthentication";

    public static class ManualAuthenticationMethod extends AuthenticationMethod {
        private int contextId;

        public ManualAuthenticationMethod(int contextId) {
            super();
            this.contextId = contextId;
        }

        protected int getContextId() {
            return contextId;
        }

        @Override
        public boolean isConfigured() {

            return true;
        }

        @Override
        public AuthenticationCredentials createAuthenticationCredentials() {
            return new ManualAuthenticationCredentials();
        }

        @Override
        public WebSession authenticate(
                SessionManagementMethod sessionManagementMethod,
                AuthenticationCredentials credentials,
                User user) {

            if (!(credentials instanceof ManualAuthenticationCredentials)) {
                LogManager.getLogger(ManualAuthenticationMethod.class)
                        .error(
                                "Manual authentication credentials should be used for Manual authentication.");
                throw new UnsupportedAuthenticationCredentialsException(
                        "Manual authentication credentials should be used for Manual authentication.");
            }
            ManualAuthenticationCredentials mc = (ManualAuthenticationCredentials) credentials;
            HttpSession httpSession = mc.getSelectedSession();
            if (httpSession == null) {
                return null;
            }

            WebSession session = new CookieBasedSessionManagementMethodType.CookieBasedSession();
            for (Entry<String, Cookie> v : httpSession.getTokenValuesUnmodifiableMap().entrySet()) {
                session.getHttpState().addCookie(v.getValue());
            }
            return session;
        }

        @Override
        public AuthenticationMethodType getType() {
            return new ManualAuthenticationMethodType();
        }

        @Override
        public AuthenticationMethod duplicate() {
            return new ManualAuthenticationMethod(contextId);
        }

        @Override
        public void onMethodPersisted() {

        }

        @Override
        public void onMethodDiscarded() {

        }

        @Override
        public ApiResponse getApiResponseRepresentation() {
            Map<String, String> values = new HashMap<>();
            values.put("methodName", API_METHOD_NAME);
            return new AuthMethodApiResponseRepresentation<>(values);
        }

        @Override
        public int hashCode() {
            final int prime = 31;
            int result = super.hashCode();
            result = prime * result + contextId;
            return result;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!super.equals(obj)) return false;
            if (getClass() != obj.getClass()) return false;
            ManualAuthenticationMethod other = (ManualAuthenticationMethod) obj;
            if (contextId != other.contextId) return false;
            return true;
        }

        @Override
        public void replaceUserDataInPollRequest(HttpMessage msg, User user) {

        }
    }

    private static class ManualAuthenticationCredentials implements AuthenticationCredentials {

        private static final String API_NAME = "ManualAuthenticationCredentials";

        private HttpSession selectedSession;

        protected HttpSession getSelectedSession() {
            return selectedSession;
        }

        @Override
        public boolean isConfigured() {
            return selectedSession != null;
        }

        protected void setSelectedSession(HttpSession selectedSession) {
            this.selectedSession = selectedSession;
        }

        @Override
        public String encode(String parentStringSeparator) {
            if (selectedSession == null) {
                return "";
            }
            return Base64.getEncoder().encodeToString(selectedSession.getName().getBytes());
        }

        @Override
        public void decode(String encodedCredentials) {

        }

        @Override
        public ApiResponse getApiResponseRepresentation() {
            Map<String, String> values = new HashMap<>();
            values.put("type", API_NAME);
            values.put("sessionName", selectedSession != null ? selectedSession.getName() : "");
            return new ApiResponseSet<>("credentials", values);
        }
    }

    private static class ManualAuthenticationCredentialsOptionsPanel
            extends AbstractCredentialsOptionsPanel<ManualAuthenticationCredentials> {

        private static final long serialVersionUID = -8081914793980311435L;

        private static final Logger LOGGER =
                LogManager.getLogger(ManualAuthenticationCredentialsOptionsPanel.class);
        private JComboBox<HttpSession> sessionsComboBox;
        private Context uiSharedContext;

        public ManualAuthenticationCredentialsOptionsPanel(
                ManualAuthenticationCredentials credentials, Context uiSharedContext) {
            super(credentials);
            this.uiSharedContext = uiSharedContext;
            initialize();
        }

        @SuppressWarnings("unchecked")
        protected void initialize() {
            this.setLayout(new GridBagLayout());

            JLabel sessionsLabel =
                    new JLabel(
                            Constant.messages.getString(
                                    "authentication.method.manual.field.session"));

            this.add(sessionsLabel, LayoutHelper.getGBC(0, 0, 1, 0.5D));
            this.add(getSessionsComboBox(), LayoutHelper.getGBC(1, 0, 1, 0.5D));
            this.getSessionsComboBox().setRenderer(new HttpSessionRenderer());

            this.add(
                    new ZapHtmlLabel(
                            Constant.messages.getString(
                                    "authentication.method.manual.field.description")),
                    LayoutHelper.getGBC(0, 1, 2, 0.0d, 0.0d));
        }

        private static class HttpSessionRenderer extends BasicComboBoxRenderer {
            private static final long serialVersionUID = 3654541772447187317L;

            @Override
            @SuppressWarnings("rawtypes")
            public Component getListCellRendererComponent(
                    JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    HttpSession item = (HttpSession) value;
                    setText(item.getName());
                }
                return this;
            }
        }

        private JComboBox<HttpSession> getSessionsComboBox() {
            if (sessionsComboBox == null) {
                ExtensionHttpSessions extensionHttpSessions =
                        Control.getSingleton()
                                .getExtensionLoader()
                                .getExtension(ExtensionHttpSessions.class);
                List<HttpSession> sessions =
                        extensionHttpSessions.getHttpSessionsForContext(uiSharedContext);
                LOGGER.debug("Found sessions for Manual Authentication Config: {}", sessions);
                sessionsComboBox =
                        new JComboBox<>(sessions.toArray(new HttpSession[sessions.size()]));
                sessionsComboBox.setSelectedItem(this.getCredentials().getSelectedSession());
            }
            return sessionsComboBox;
        }

        @Override
        public boolean validateFields() {

            return true;
        }

        @Override
        public void saveCredentials() {
            LOGGER.info(
                    "Saving Manual Authentication Method: {}",
                    getSessionsComboBox().getSelectedItem());
            getCredentials()
                    .setSelectedSession((HttpSession) getSessionsComboBox().getSelectedItem());
        }
    }

    @Override
    public String getName() {
        return METHOD_NAME;
    }

    @Override
    public boolean hasOptionsPanel() {

        return false;
    }

    @Override
    public boolean hasCredentialsOptionsPanel() {
        return true;
    }

    @Override
    public ManualAuthenticationMethod createAuthenticationMethod(int contextId) {
        return new ManualAuthenticationMethod(contextId);
    }

    @Override
    public AbstractAuthenticationMethodOptionsPanel buildOptionsPanel(Context uiSharedContext) {

        return null;
    }

    @Override
    public AbstractCredentialsOptionsPanel<? extends AuthenticationCredentials>
            buildCredentialsOptionsPanel(
                    AuthenticationCredentials credentials, Context uiSharedContext) {
        return new ManualAuthenticationCredentialsOptionsPanel(
                (ManualAuthenticationCredentials) credentials, uiSharedContext);
    }

    @Override
    public boolean isTypeForMethod(AuthenticationMethod method) {
        return method != null && ManualAuthenticationMethod.class.equals(method.getClass());
    }

    @Override
    public void hook(ExtensionHook extensionHook) {

    }

    @Override
    public AuthenticationMethod loadMethodFromSession(Session session, int contextId) {
        return new ManualAuthenticationMethod(contextId);
    }

    @Override
    public void persistMethodToSession(
            Session session, int contextId, AuthenticationMethod authMethod) {

    }

    @Override
    public int getUniqueIdentifier() {
        return METHOD_IDENTIFIER;
    }

    @Override
    public ManualAuthenticationCredentials createAuthenticationCredentials() {
        return new ManualAuthenticationCredentials();
    }

    @Override
    public Class<ManualAuthenticationCredentials> getAuthenticationCredentialsType() {
        return ManualAuthenticationCredentials.class;
    }

    public static ManualAuthenticationCredentials createAuthenticationCredentials(
            HttpSession session) {
        ManualAuthenticationCredentials c = new ManualAuthenticationCredentials();
        c.setSelectedSession(session);
        return c;
    }

    private static final String ACTION_SET_CREDENTIALS = "manualAuthenticationCredentials";
    private static final String PARAM_SESSION_NAME = "sessionName";

    @Override
    public ApiDynamicActionImplementor getSetMethodForContextApiAction() {
        return new ApiDynamicActionImplementor(API_METHOD_NAME, List.of(), List.of()) {
            @Override
            public void handleAction(JSONObject params) throws ApiException {
                Context context =
                        ApiUtils.getContextByParamId(params, AuthenticationAPI.PARAM_CONTEXT_ID);
                ManualAuthenticationMethod method = createAuthenticationMethod(context.getId());
                context.setAuthenticationMethod(method);
            }
        };
    }

    @Override
    public ApiDynamicActionImplementor getSetCredentialsForUserApiAction() {
        return new ApiDynamicActionImplementor(
                ACTION_SET_CREDENTIALS, new String[] {PARAM_SESSION_NAME}, null) {

            @Override
            public void handleAction(JSONObject params) throws ApiException {
                Context context = ApiUtils.getContextByParamId(params, UsersAPI.PARAM_CONTEXT_ID);
                int userId = ApiUtils.getIntParam(params, UsersAPI.PARAM_USER_ID);

                if (!isTypeForMethod(context.getAuthenticationMethod())) {
                    throw new ApiException(
                            ApiException.Type.ILLEGAL_PARAMETER,
                            "User's credentials should match authentication method type of the context: "
                                    + context.getAuthenticationMethod().getType().getName());
                }

                ExtensionUserManagement extensionUserManagement =
                        Control.getSingleton()
                                .getExtensionLoader()
                                .getExtension(ExtensionUserManagement.class);
                User user =
                        extensionUserManagement
                                .getContextUserAuthManager(context.getId())
                                .getUserById(userId);
                if (user == null) {
                    throw new ApiException(Type.USER_NOT_FOUND, UsersAPI.PARAM_USER_ID);
                }
                String sessionName = ApiUtils.getNonEmptyStringParam(params, PARAM_SESSION_NAME);

                ExtensionHttpSessions extensionHttpSessions =
                        Control.getSingleton()
                                .getExtensionLoader()
                                .getExtension(ExtensionHttpSessions.class);
                if (extensionHttpSessions == null) {
                    throw new ApiException(
                            Type.NO_IMPLEMENTOR, "HttpSessions extension is not loaded.");
                }
                List<HttpSession> sessions =
                        extensionHttpSessions.getHttpSessionsForContext(context);
                HttpSession matchedSession = null;
                for (HttpSession session : sessions) {
                    if (session.getName().equals(sessionName)) {
                        matchedSession = session;
                        break;
                    }
                }
                if (matchedSession == null) {
                    throw new ApiException(ApiException.Type.DOES_NOT_EXIST, PARAM_SESSION_NAME);
                }

                ManualAuthenticationCredentials credentials = createAuthenticationCredentials();
                credentials.setSelectedSession(matchedSession);
                user.setAuthenticationCredentials(credentials);
            }
        };
    }

    @Override
    public void exportData(Configuration config, AuthenticationMethod authMethod) {

    }

    @Override
    public void importData(Configuration config, AuthenticationMethod authMethod)
            throws ConfigurationException {

    }
}
