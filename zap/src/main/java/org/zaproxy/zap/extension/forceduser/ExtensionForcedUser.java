package org.zaproxy.zap.extension.forceduser;

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JToggleButton;
import org.apache.commons.configuration.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.db.RecordContext;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.ExtensionAdaptor;
import org.parosproxy.paros.extension.ExtensionHook;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.model.Session;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpSender;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.model.ContextDataFactory;
import org.zaproxy.zap.network.HttpSenderListener;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.Stats;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.ContextPanelFactory;
import org.zaproxy.zap.view.ZapToggleButton;

public class ExtensionForcedUser extends ExtensionAdaptor
        implements ContextPanelFactory, HttpSenderListener, ContextDataFactory {

    private static final List<Class<? extends Extension>> EXTENSION_DEPENDENCIES;

    static {

        List<Class<? extends Extension>> dependencies = new ArrayList<>(1);
        dependencies.add(ExtensionUserManagement.class);
        EXTENSION_DEPENDENCIES = Collections.unmodifiableList(dependencies);
    }

    private static final String FORCED_USER_MODE_OFF_ICON_RESOURCE =
            "/resource/icon/16/forcedUserOff.png";
    private static final String FORCED_USER_MODE_ON_ICON_RESOURCE =
            "/resource/icon/16/forcedUserOn.png";
    private static final String BUTTON_LABEL_ON =
            Constant.messages.getString("forceduser.toolbar.button.on");
    private static final String BUTTON_LABEL_OFF =
            Constant.messages.getString("forceduser.toolbar.button.off");
    private static final String BUTTON_LABEL_DISABLED =
            Constant.messages.getString("forceduser.toolbar.button.disabled");
    private static final String MENU_ITEM_LABEL =
            Constant.messages.getString("forceduser.menuitem.label");

    public static final String NAME = "ExtensionForcedUser";

    private static final int NO_FORCED_USER = -1;

    private static final Logger LOGGER = LogManager.getLogger(ExtensionForcedUser.class);

    private Map<Integer, ContextForcedUserPanel> contextPanelsMap = new HashMap<>();

    private Map<Integer, User> contextForcedUsersMap = new HashMap<>();

    private ExtensionUserManagement extensionUserManagement;

    private boolean forcedUserModeEnabled = false;

    private ZapToggleButton forcedUserModeButton;
    private JCheckBoxMenuItem forcedUserModeMenuItem;
    private ForcedUserAPI api;

    public ExtensionForcedUser() {
        super();
        initialize();
    }

    private void initialize() {
        this.setName(NAME);
        this.setOrder(202);
    }

    @Override
    public String getUIName() {
        return Constant.messages.getString("forcedUser.name");
    }

    @Override
    @SuppressWarnings("deprecation")
    public void hook(ExtensionHook extensionHook) {
        super.hook(extensionHook);

        extensionHook.addContextDataFactory(this);

        if (getView() != null) {

            extensionHook.getHookView().addContextPanelFactory(this);

            extensionHook.getHookView().addMainToolBarComponent(getForcedUserModeToggleButton());
            extensionHook
                    .getHookMenu()
                    .addEditMenuItem(extensionHook.getHookMenu().getMenuSeparator());
            extensionHook.getHookMenu().addEditMenuItem(getForcedUserModeMenuItem());
        }

        extensionHook.addHttpSenderListener(this);

        this.api = new ForcedUserAPI(this);
        extensionHook.addApiImplementor(api);
    }

    private void updateForcedUserModeToggleButtonEnabledState() {
        if (getView() != null) {
            forcedUserModeButton.setSelected(forcedUserModeEnabled);
            forcedUserModeMenuItem.setSelected(forcedUserModeEnabled);
            forcedUserModeMenuItem.setToolTipText(
                    forcedUserModeEnabled ? BUTTON_LABEL_ON : BUTTON_LABEL_OFF);
        }
    }

    protected void setForcedUserModeEnabled(boolean forcedUserModeEnabled) {
        this.forcedUserModeEnabled = forcedUserModeEnabled;
        updateForcedUserModeToggleButtonEnabledState();
    }

    private void setForcedUserModeToggleButtonState(boolean enabled) {
        if (enabled) {
            updateForcedUserModeToggleButtonEnabledState();
            this.getForcedUserModeToggleButton().setEnabled(true);
            this.getForcedUserModeMenuItem().setEnabled(true);
        } else {
            this.forcedUserModeEnabled = false;
            this.getForcedUserModeToggleButton().setSelected(false);
            this.getForcedUserModeToggleButton().setEnabled(false);
            this.getForcedUserModeMenuItem().setSelected(false);
            this.getForcedUserModeMenuItem().setEnabled(false);
            this.getForcedUserModeMenuItem().setToolTipText(BUTTON_LABEL_DISABLED);
        }
    }

    private void updateForcedUserModeToggleButtonState() {
        if (contextForcedUsersMap.isEmpty()) {
            if (this.getForcedUserModeToggleButton().isEnabled())
                this.setForcedUserModeToggleButtonState(false);
        } else {
            if (!this.getForcedUserModeToggleButton().isEnabled())
                this.setForcedUserModeToggleButtonState(true);
        }
    }

    private JToggleButton getForcedUserModeToggleButton() {
        if (forcedUserModeButton == null) {
            forcedUserModeButton = new ZapToggleButton();
            forcedUserModeButton.setIcon(
                    new ImageIcon(
                            ExtensionForcedUser.class.getResource(
                                    FORCED_USER_MODE_OFF_ICON_RESOURCE)));
            forcedUserModeButton.setSelectedIcon(
                    new ImageIcon(
                            ExtensionForcedUser.class.getResource(
                                    FORCED_USER_MODE_ON_ICON_RESOURCE)));
            forcedUserModeButton.setToolTipText(BUTTON_LABEL_OFF);
            forcedUserModeButton.setSelectedToolTipText(BUTTON_LABEL_ON);
            forcedUserModeButton.setDisabledToolTipText(BUTTON_LABEL_DISABLED);
            forcedUserModeButton.setEnabled(false); 

            forcedUserModeButton.addActionListener(
                    new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            setForcedUserModeEnabled(getForcedUserModeToggleButton().isSelected());
                            Stats.incCounter("stats.ui.maintoolbar.toggle.forceduser");
                        }
                    });
        }
        return forcedUserModeButton;
    }

    private JCheckBoxMenuItem getForcedUserModeMenuItem() {
        if (forcedUserModeMenuItem == null) {
            forcedUserModeMenuItem = new JCheckBoxMenuItem(MENU_ITEM_LABEL);
            forcedUserModeMenuItem.setToolTipText(BUTTON_LABEL_DISABLED);
            forcedUserModeMenuItem.setEnabled(false);
            forcedUserModeMenuItem.addActionListener(
                    e -> setForcedUserModeEnabled(forcedUserModeMenuItem.isSelected()));
        }
        return forcedUserModeMenuItem;
    }

    protected ExtensionUserManagement getUserManagementExtension() {
        if (extensionUserManagement == null) {
            extensionUserManagement =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionUserManagement.class);
        }
        return extensionUserManagement;
    }

    public boolean isForcedUserModeEnabled() {
        return forcedUserModeEnabled;
    }

    public void setForcedUser(int contextId, User user) {
        if (user != null) this.contextForcedUsersMap.put(contextId, user);
        else this.contextForcedUsersMap.remove(contextId);
        this.updateForcedUserModeToggleButtonState();
    }

    public void setForcedUser(int contextId, int userId) throws IllegalStateException {
        User user =
                getUserManagementExtension()
                        .getContextUserAuthManager(contextId)
                        .getUserById(userId);
        if (user == null)
            throw new IllegalStateException("No user matching the provided id was found.");
        setForcedUser(contextId, user);
    }

    public User getForcedUser(int contextId) {
        return this.contextForcedUsersMap.get(contextId);
    }

    @Override
    public List<Class<? extends Extension>> getDependencies() {
        return EXTENSION_DEPENDENCIES;
    }

    @Override
    public AbstractContextPropertiesPanel getContextPanel(Context context) {
        ContextForcedUserPanel panel = this.contextPanelsMap.get(context.getId());
        if (panel == null) {
            panel = new ContextForcedUserPanel(this, context.getId());
            this.contextPanelsMap.put(context.getId(), panel);
        }
        return panel;
    }

    @Override
    public int getOrder() {

        return ExtensionUserManagement.EXTENSION_ORDER + 10;
    }

    @Override
    public String getAuthor() {
        return Constant.ZAP_TEAM;
    }

    @Override
    public void discardContexts() {
        this.contextForcedUsersMap.clear();
        this.contextPanelsMap.clear();

        updateForcedUserModeToggleButtonState();
    }

    @Override
    public void discardContext(Context ctx) {
        this.contextForcedUsersMap.remove(ctx.getId());
        this.contextPanelsMap.remove(ctx.getId());

        updateForcedUserModeToggleButtonState();
    }

    @Override
    public int getListenerOrder() {

        return 9998;
    }

    @Override
    public void onHttpRequestSend(HttpMessage msg, int initiator, HttpSender sender) {
        if (!forcedUserModeEnabled
                || msg.getRequestHeader().isImage()
                || (initiator == HttpSender.AUTHENTICATION_INITIATOR
                        || initiator == HttpSender.AUTHENTICATION_POLL_INITIATOR)) {

            return;
        }

        if (msg.getRequestingUser() != null) return;

        List<Context> contexts = Model.getSingleton().getSession().getContexts();
        User requestingUser = null;
        for (Context context : contexts) {
            if (context.isInContext(msg.getRequestHeader().getURI().toString())) {

                if (contextForcedUsersMap.containsKey(context.getId())) {
                    requestingUser = contextForcedUsersMap.get(context.getId());
                    break;
                }
            }
        }

        if (requestingUser == null || !requestingUser.isEnabled()) return;

        LOGGER.debug(
                "Modifying request message ({}) to match user: {}",
                msg.getRequestHeader().getURI(),
                requestingUser);
        msg.setRequestingUser(requestingUser);
    }

    @Override
    public void onHttpResponseReceive(HttpMessage msg, int initiator, HttpSender sender) {

    }

    @Override
    public void loadContextData(Session session, Context context) {
        try {

            List<String> forcedUserS =
                    session.getContextDataStrings(
                            context.getId(), RecordContext.TYPE_FORCED_USER_ID);
            if (forcedUserS != null && forcedUserS.size() > 0) {
                int forcedUserId = Integer.parseInt(forcedUserS.get(0));
                setForcedUser(context.getId(), forcedUserId);
            }
        } catch (Exception e) {
            LOGGER.error("Unable to load forced user.", e);
        }
    }

    @Override
    public void persistContextData(Session session, Context context) {
        try {

            if (getForcedUser(context.getId()) != null) {
                session.setContextData(
                        context.getId(),
                        RecordContext.TYPE_FORCED_USER_ID,
                        Integer.toString(getForcedUser(context.getId()).getId()));

            } else {

                session.clearContextDataForType(context.getId(), RecordContext.TYPE_FORCED_USER_ID);
            }
        } catch (Exception e) {
            LOGGER.error("Unable to persist forced user.", e);
        }
    }

    @Override
    public void exportContextData(Context ctx, Configuration config) {
        User user = getForcedUser(ctx.getId());
        if (user != null) {
            config.setProperty("context.forceduser", user.getId());
        } else {
            config.setProperty("context.forceduser", NO_FORCED_USER);
        }
    }

    @Override
    public void importContextData(Context ctx, Configuration config) {
        int id = config.getInt("context.forceduser", NO_FORCED_USER);
        if (id == NO_FORCED_USER) {
            return;
        }
        this.setForcedUser(ctx.getId(), id);
    }

    @Override
    public boolean supportsDb(String type) {
        return true;
    }
}
