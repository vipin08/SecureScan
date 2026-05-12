package org.zaproxy.zap.view.widgets;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JList;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;
import org.parosproxy.paros.control.Control;
import org.zaproxy.zap.extension.users.ExtensionUserManagement;
import org.zaproxy.zap.users.User;
import org.zaproxy.zap.view.renderer.UserListCellRenderer;

public class UsersMultiSelectList extends JList<User> {

    private static final long serialVersionUID = 7473652413044348214L;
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

    @SuppressWarnings("unchecked")
    public UsersMultiSelectList(int contextId, int selectionModel) {
        super();

        loadUsersManagementExtension();
        reloadUsers(contextId);
        this.setSelectionMode(selectionModel);
        this.setCellRenderer(new UserListCellRenderer());
    }

    public void reloadUsers(int contextId) {
        List<User> users = usersExtension.getContextUserAuthManager(contextId).getUsers();
        User[] usersArray = users.toArray(new User[users.size()]);
        ListModel<User> usersModel = new DefaultComboBoxModel<>(usersArray);
        this.setModel(usersModel);
    }
}
