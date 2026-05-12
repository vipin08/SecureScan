package org.zaproxy.zap.extension.users;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.management.relation.Role;
import org.apache.commons.configuration.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.db.RecordContext;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.authentication.AuthenticationMethodType;
import org.zaproxy.zap.control.ExtensionFactory;
import org.zaproxy.zap.extension.authentication.ExtensionAuthentication;
import org.zaproxy.zap.extension.httpsessions.ExtensionHttpSessions;
import org.zaproxy.zap.extension.sessions.ExtensionSessionManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.ContextDataFactory;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.ContextPanelFactory;

public class ExtensionUserManagement extends ExtensionAdaptor
        implements ContextPanelFactory, ContextDataFactory {

    public static final String CONTEXT_CONFIG_USERS = Context.CONTEXT_CONFIG + ".users";
    public static final String CONTEXT_CONFIG_USERS_USER = CONTEXT_CONFIG_USERS + ".user";

    public static final int EXTENSION_ORDER = ExtensionAuthentication.EXTENSION_ORDER + 5;

    public static final String NAME = "ExtensionUserManagement";

    private static final Logger LOGGER = LogManager.getLogger(ExtensionUserManagement.class);

    private Map<Integer, ContextUsersPanel> userPanelsMap = new HashMap<>();

    private Map<Integer, ContextUserAuthManager> contextManagers = new HashMap<>();

    private UsersAPI api;

    private static final List<Class<? extends Extension>> EXTENSION_DEPENDENCIES;

    static {

        List<Class<? extends Extension>> dependencies = new ArrayList<>(3);
        dependencies.add(ExtensionHttpSessions.class);
        dependencies.add(ExtensionAuthentication.class);
        dependencies.add(ExtensionSessionManagement.class);
        EXTENSION_DEPENDENCIES = Collections.unmodifiableList(dependencies);
    }

    private ExtensionHttpSessions extensionHttpSessions;

    public ExtensionUserManagement() {
        initialize();
    }

    protected ExtensionHttpSessions getExtensionHttpSessions() {
        if (extensionHttpSessions == null) {
            extensionHttpSessions =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionHttpSessions.class);
            if (extensionHttpSessions == null)
                LOGGER.error(
                        "Http Sessions Extension should be enabled for the {} to work.",
                        ExtensionUserManagement.class.getSimpleName());
        }
        return extensionHttpSessions;
    }

    private void initialize() {
        this.setName(NAME);

        this.setOrder(EXTENSION_ORDER);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("users.name");
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        extensionHook.addContextDataFactory(this);

        if (getView() != null) {

            extensionHook.getHookView().addContextPanelFactory(this);
        }

        this.api = new UsersAPI(this);
        extensionHook.addApiImplementor(api);
    }

    @Override
    public List<Class<? extends Extension>> getDependencies() {
        return EXTENSION_DEPENDENCIES;
    }

    @Override
    public AbstractContextPropertiesPanel getContextPanel(Context ctx) {
        return getContextPanel(ctx.getId());
    }

    private ContextUsersPanel getContextPanel(int contextId) {
        ContextUsersPanel panel = this.userPanelsMap.get(contextId);
        if (panel == null) {
            panel = new ContextUsersPanel(this, contextId);
            this.userPanelsMap.put(contextId, panel);
        }
        return panel;
    }

    public ContextUserAuthManager getContextUserAuthManager(int contextId) {
        ContextUserAuthManager manager = contextManagers.get(contextId);
        if (manager == null) {
            manager = new ContextUserAuthManager(contextId);
            contextManagers.put(contextId, manager);
        }
        return manager;
    }

    public List<User> getUIConfiguredUsers(int contextId) {
        ContextUsersPanel panel = this.userPanelsMap.get(contextId);
        if (panel != null) {
            return Collections.unmodifiableList(panel.getUsersTableModel().getUsers());
        }
        return null;
    }

    public UsersTableModel getUIConfiguredUsersModel(int contextId) {
        ContextUsersPanel panel = this.userPanelsMap.get(contextId);
        if (panel != null) {
            return panel.getUsersTableModel();
        }
        return null;
    }

    @Override
    public void discardContexts() {
        this.contextManagers.clear();
        this.userPanelsMap.clear();
    }

    @Override
    public void discardContext(Context ctx) {
        this.contextManagers.remove(ctx.getId());
        this.userPanelsMap.remove(ctx.getId());
    }

    @Override
    public void loadContextData(Session session, Context context) {
        try {
            List<String> encodedUsers =
                    session.getContextDataStrings(context.getId(), RecordContext.TYPE_USER);
            ContextUserAuthManager usersManager = getContextUserAuthManager(context.getId());
            for (String e : encodedUsers) {
                User u = User.decode(context.getId(), e);
                usersManager.addUser(u);
            }
        } catch (Exception ex) {
            LOGGER.error("Unable to load Users.", ex);
        }
    }

    @Override
    public void persistContextData(Session session, Context context) {
        try {
            List<String> encodedUsers = new ArrayList<>();
            ContextUserAuthManager m = contextManagers.get(context.getId());
            if (m != null) {
                for (User u : m.getUsers()) {
                    encodedUsers.add(User.encode(u));
                }
                session.setContextData(context.getId(), RecordContext.TYPE_USER, encodedUsers);
            }
        } catch (Exception ex) {
            LOGGER.error("Unable to persist Users.", ex);
        }
    }

    public void removeSharedContextUsers(Context sharedContext) {
        this.getContextPanel(sharedContext.getId()).getUsersTableModel().removeAllUsers();
    }

    public void addSharedContextUser(Context sharedContext, User user) {
        this.getContextPanel(sharedContext.getId()).getUsersTableModel().addUser(user);
    }

    public List<User> getSharedContextUsers(Context sharedContext) {
        return getContextPanel(sharedContext.getId()).getUsersTableModel().getUsers();
    }

    public void removeContextUsers(int contextId) {
        this.getContextUserAuthManager(contextId).removeAllUsers();
    }

    @Override
    public void exportContextData(Context ctx, Configuration config) {
        ContextUserAuthManager m = contextManagers.get(ctx.getId());
        if (m != null) {
            for (User u : m.getUsers()) {
                config.addProperty(CONTEXT_CONFIG_USERS_USER, User.encode(u));
            }
        }
    }

    @Override
    public void importContextData(Context ctx, Configuration config) {
        List<Object> list = config.getList(CONTEXT_CONFIG_USERS_USER);
        ContextUserAuthManager m = getContextUserAuthManager(ctx.getId());
        for (Object o : list) {
            User usersManager = User.decode(ctx.getId(), o.toString());
            m.addUser(usersManager);
        }
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
