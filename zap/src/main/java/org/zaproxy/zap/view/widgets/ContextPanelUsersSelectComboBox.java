package org.zaproxy.zap.view.widgets;

import javax.swing.JComboBox;
import org.parosproxy.paros.control.Control;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.extension.users.UsersTableModel;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.view.renderer.UserListCellRenderer;

public class ContextPanelUsersSelectComboBox extends JComboBox<User> {

    private static final long serialVersionUID = 7254245073685076020L;
    private static ExtensionUserManagement usersExtension;

    private static void loadUsersManagementExtension() {
        if (usersExtension == null) {
            usersExtension =
                    Control.getSingleton()
                            .getExtensionLoader()
                            .getExtension(ExtensionUserManagement.class);
            if (usersExtension == null)
                throw new IllegalStateException(
                        "Trying to create MultiUserSelectBox without the ExtensionUsersManagement"
                                + " being enabled.");
        }
    }

    private final UsersListModel usersListModel;

    @SuppressWarnings("unchecked")
    public ContextPanelUsersSelectComboBox(int contextId) {
        super();

        loadUsersManagementExtension();
        UsersTableModel usersTableModel = usersExtension.getUIConfiguredUsersModel(contextId);
        this.usersListModel = new UsersListModel(usersTableModel);
        this.setModel(usersListModel);
        this.setRenderer(new UserListCellRenderer());
    }

    public void unload() {
        this.usersListModel.unload();
    }

    public User getSelectedUser() {
        return (User) getSelectedItem();
    }

    public void setCustomUsers(User[] customUsers) {
        ((UsersListModel) getModel()).setCustomUsers(customUsers);
    }

    public void setSelectedInternalItem(User user) {
        ((UsersListModel) getModel()).setSelectedInternalItem(user);
    }
}
