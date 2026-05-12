package org.zaproxy.zap.extension.forceduser;

import java.awt.CardLayout;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.model.Session;
import org.zaproxy.zap.model.Context;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.utils.ZapHtmlLabel;
import org.zaproxy.zap.view.AbstractContextPropertiesPanel;
import org.zaproxy.zap.view.LayoutHelper;
import org.zaproxy.zap.view.widgets.ContextPanelUsersSelectComboBox;

@SuppressWarnings("serial")
public class ContextForcedUserPanel extends AbstractContextPropertiesPanel {

    private static final long serialVersionUID = -6668491574669367809L;

    private static final String PANEL_NAME = Constant.messages.getString("forceduser.panel.title");

    private ExtensionForcedUser extension;

    private ContextPanelUsersSelectComboBox usersComboBox;

    public ContextForcedUserPanel(ExtensionForcedUser extensionForcedUser, int contextId) {
        super(contextId);
        this.extension = extensionForcedUser;
        initialize();
    }

    private void initialize() {
        this.setLayout(new CardLayout());
        this.setName(getContextId() + ": " + PANEL_NAME);
        this.setLayout(new GridBagLayout());
        this.setBorder(new EmptyBorder(2, 2, 2, 2));

        this.add(
                new ZapHtmlLabel(Constant.messages.getString("forceduser.panel.label.description")),
                LayoutHelper.getGBC(0, 0, 1, 1.0D));

        this.add(getUsersComboBox(), LayoutHelper.getGBC(0, 2, 1, 1.0D, new Insets(5, 0, 0, 0)));

        this.add(new JLabel(), LayoutHelper.getGBC(0, 99, 1, 1.0D, 1.0D));
    }

    private ContextPanelUsersSelectComboBox getUsersComboBox() {
        if (usersComboBox == null) {
            usersComboBox = new ContextPanelUsersSelectComboBox(getContextId());
        }
        return usersComboBox;
    }

    @Override
    public void initContextData(Session session, Context uiSharedContext) {
        usersComboBox.setSelectedInternalItem(extension.getForcedUser(getContextId()));
    }

    @Override
    public void validateContextData(Session session) throws Exception {

    }

    @Override
    public void saveTemporaryContextData(Context uiSharedContext) {

    }

    @Override
    public void saveContextData(Session session) throws Exception {
        extension.setForcedUser(getContextId(), (User) getUsersComboBox().getSelectedItem());
    }

    @Override
    public String getHelpIndex() {

        return null;
    }
}
