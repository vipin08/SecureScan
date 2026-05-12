package org.zaproxy.zap.extension.sessions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.db.RecordContext;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.ContextDataFactory;
import org.zaproxy.zap.session.CookieBasedSessionManagementMethodType;
import org.zaproxy.zap.session.HttpAuthSessionManagementMethodType;
import org.zaproxy.zap.session.ScriptBasedSessionManagementMethodType;
import org.zaproxy.zap.session.SessionManagementMethod;
import org.zaproxy.zap.session.SessionManagementMethodType;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.ContextPanelFactory;

public class ExtensionSessionManagement extends ExtensionAdaptor
        implements ContextPanelFactory, ContextDataFactory {

    public static final String NAME = "ExtensionSessionManagement";

    public static final String CONTEXT_CONFIG_SESSION = Context.CONTEXT_CONFIG + ".session";
    public static final String CONTEXT_CONFIG_SESSION_TYPE = CONTEXT_CONFIG_SESSION + ".type";

    private static final Logger LOGGER = LogManager.getLogger(ExtensionSessionManagement.class);

    List<SessionManagementMethodType> sessionManagementMethodTypes;

    private Map<Integer, ContextSessionManagementPanel> contextPanelsMap = new HashMap<>();

    private SessionManagementAPI api;

    public ExtensionSessionManagement() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(NAME);
        this.setOrder(103);
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("sessionmanagement.name");
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        extensionHook.addContextDataFactory(this);

        if (getView() != null) {

            extensionHook.getHookView().addContextPanelFactory(this);
        }

        this.loadSessionManagementMethodTypes(extensionHook);

        this.api = new SessionManagementAPI(this);
        extensionHook.addApiImplementor(api);
    }

    @Override
    public AbstractContextPropertiesPanel getContextPanel(Context context) {
        ContextSessionManagementPanel panel = this.contextPanelsMap.get(context.getId());
        if (panel == null) {
            panel = new ContextSessionManagementPanel(this, context);
            this.contextPanelsMap.put(context.getId(), panel);
        }
        return panel;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    public List<SessionManagementMethodType> getSessionManagementMethodTypes() {
        return sessionManagementMethodTypes;
    }

    private void loadSessionManagementMethodTypes(ExtensionHook extensionHook) {
        this.sessionManagementMethodTypes = new ArrayList<>();
        this.sessionManagementMethodTypes.add(new CookieBasedSessionManagementMethodType());
        this.sessionManagementMethodTypes.add(new HttpAuthSessionManagementMethodType());
        this.sessionManagementMethodTypes.add(new ScriptBasedSessionManagementMethodType());

        for (SessionManagementMethodType t : sessionManagementMethodTypes) {
            t.hook(extensionHook);
        }

        LOGGER.info("Loaded session management method types: {}", sessionManagementMethodTypes);
    }

    @Override
    public void discardContexts() {
        this.contextPanelsMap.clear();
    }

    @Override
    public void discardContext(Context c) {
        this.contextPanelsMap.remove(c.getId());
    }

    public SessionManagementMethodType getSessionManagementMethodTypeForIdentifier(int id) {
        for (SessionManagementMethodType t : getSessionManagementMethodTypes())
            if (t.getUniqueIdentifier() == id) return t;
        return null;
    }

    @Override
    public void loadContextData(Session session, Context context) {
        try {
            List<String> typeL =
                    session.getContextDataStrings(
                            context.getId(), RecordContext.TYPE_SESSION_MANAGEMENT_TYPE);
            if (typeL != null && typeL.size() > 0) {
                SessionManagementMethodType t =
                        getSessionManagementMethodTypeForIdentifier(Integer.parseInt(typeL.get(0)));
                if (t != null) {
                    context.setSessionManagementMethod(
                            t.loadMethodFromSession(session, context.getId()));
                }
            }
        } catch (DatabaseException e) {
            LOGGER.error("Unable to load Session Management method.", e);
        }
    }

    @Override
    public void persistContextData(Session session, Context context) {
        try {
            SessionManagementMethodType t = context.getSessionManagementMethod().getType();
            session.setContextData(
                    context.getId(),
                    RecordContext.TYPE_SESSION_MANAGEMENT_TYPE,
                    Integer.toString(t.getUniqueIdentifier()));
            t.persistMethodToSession(
                    session, context.getId(), context.getSessionManagementMethod());
        } catch (DatabaseException e) {
            LOGGER.error("Unable to persist Session Management method.", e);
        }
    }

    @Override
    public void exportContextData(Context ctx, Configuration config) {
        SessionManagementMethodType type = ctx.getSessionManagementMethod().getType();
        config.setProperty(CONTEXT_CONFIG_SESSION_TYPE, type.getUniqueIdentifier());
        type.exportData(config, ctx.getSessionManagementMethod());
    }

    @Override
    public void importContextData(Context ctx, Configuration config) throws ConfigurationException {
        int type = config.getInt(CONTEXT_CONFIG_SESSION_TYPE, -1);
        if (type > -1) {
            SessionManagementMethodType t = getSessionManagementMethodTypeForIdentifier(type);
            if (t != null) {
                SessionManagementMethod method = t.createSessionManagementMethod(ctx.getId());
                t.importData(config, method);
                ctx.setSessionManagementMethod(method);
            }
        }
    }
}
